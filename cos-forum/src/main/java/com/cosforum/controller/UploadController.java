package com.cosforum.controller;

import com.cosforum.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private static final Logger logger = LoggerFactory.getLogger(UploadController.class);

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Value("${file.upload.url-prefix:http://localhost:8080/uploads}")
    private String urlPrefix;

    @PostMapping
    public ApiResponse<UploadResponse> uploadFile(MultipartFile file, Authentication authentication) {
        try {
            logger.info("收到文件上传请求，认证用户: {}", authentication != null ? authentication.getName() : "未认证");
            logger.info("文件名: {}, 文件大小: {}", file != null ? file.getOriginalFilename() : "null", file != null ? file.getSize() : 0);
            
            if (file == null || file.isEmpty()) {
                logger.warn("文件为空");
                return ApiResponse.error(400, "文件不能为空");
            }

            // 检查文件类型
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                return ApiResponse.error(400, "文件名不能为空");
            }

            // 检查文件扩展名
            int lastDotIndex = originalFilename.lastIndexOf(".");
            if (lastDotIndex == -1 || lastDotIndex == originalFilename.length() - 1) {
                return ApiResponse.error(400, "文件必须包含扩展名");
            }
            
            String extension = originalFilename.substring(lastDotIndex).toLowerCase();
            if (!isAllowedExtension(extension)) {
                return ApiResponse.error(400, "不支持的文件类型，仅支持: jpg, jpeg, png, gif, webp, bmp");
            }

        // 检查文件大小（限制为20MB）
        if (file.getSize() > 20 * 1024 * 1024) {
            return ApiResponse.error(400, "文件大小不能超过20MB");
        }

            // 创建上传目录（使用相对路径，自动转换为绝对路径）
            Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            logger.info("上传目录路径: {}", uploadDir);
            
            // 确保目录存在
            if (!Files.exists(uploadDir)) {
                logger.info("创建上传目录: {}", uploadDir);
                Files.createDirectories(uploadDir);
            }

            // 生成唯一文件名
            String filename = UUID.randomUUID().toString() + extension;
            Path filePath = uploadDir.resolve(filename);
            logger.info("文件保存路径: {}", filePath);

            // 保存文件（使用 try-with-resources 确保流正确关闭）
            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                logger.info("文件保存成功: {}", filename);
            }

            // 返回文件URL
            String url = urlPrefix + "/" + filename;
            logger.info("文件上传成功，URL: {}", url);
            return ApiResponse.success(new UploadResponse(url, filename, file.getSize()));

        } catch (IllegalStateException e) {
            logger.error("文件上传失败 - 状态异常", e);
            return ApiResponse.error(500, "文件上传失败: " + e.getMessage());
        } catch (IOException e) {
            logger.error("文件上传失败 - IO异常", e);
            return ApiResponse.error(500, "文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("文件上传失败 - 未知异常", e);
            e.printStackTrace();
            return ApiResponse.error(500, "文件上传失败: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    private boolean isAllowedExtension(String extension) {
        String[] allowedExtensions = {".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp"};
        extension = extension.toLowerCase();
        for (String allowed : allowedExtensions) {
            if (allowed.equals(extension)) {
                return true;
            }
        }
        return false;
    }

    public static class UploadResponse {
        private String url;
        private String filename;
        private Long size;

        public UploadResponse(String url, String filename, Long size) {
            this.url = url;
            this.filename = filename;
            this.size = size;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getFilename() {
            return filename;
        }

        public void setFilename(String filename) {
            this.filename = filename;
        }

        public Long getSize() {
            return size;
        }

        public void setSize(Long size) {
            this.size = size;
        }
    }
}

