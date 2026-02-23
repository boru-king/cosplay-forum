package com.cosforum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cosforum.common.ApiResponse;
import com.cosforum.entity.User;
import com.cosforum.mapper.UserMapper;
import com.cosforum.util.ImageWatermarkUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    private final ImageWatermarkUtil imageWatermarkUtil;
    private final UserMapper userMapper;

    public UploadController(ImageWatermarkUtil imageWatermarkUtil, UserMapper userMapper) {
        this.imageWatermarkUtil = imageWatermarkUtil;
        this.userMapper = userMapper;
    }

    @PostMapping
    public ApiResponse<UploadResponse> uploadFile(
            MultipartFile file,
            @RequestParam(required = false) String addWatermark,
            @RequestParam(required = false) String category,
            Authentication authentication) {
        try {
            // 处理字符串形式的布尔值参数（Element Plus可能传递字符串）
            Boolean shouldAddWatermark = false;
            if (addWatermark != null) {
                shouldAddWatermark = "true".equalsIgnoreCase(addWatermark) 
                        || Boolean.parseBoolean(addWatermark)
                        || "1".equals(addWatermark);
            }

            String subDir = "post";
            if (category != null) {
                String lower = category.toLowerCase();
                if ("avatar".equals(lower)) {
                    subDir = "avatar";
                } else if ("post".equals(lower) || "work".equals(lower)) {
                    subDir = "post";
                } else {
                    subDir = "post";
                }
            }
            
            logger.info("收到文件上传请求，认证用户: {}", authentication != null ? authentication.getName() : "未认证");
            logger.info("文件名: {}, 文件大小: {}, 添加水印参数(原始): {}, 添加水印(处理后): {}", 
                    file != null ? file.getOriginalFilename() : "null", 
                    file != null ? file.getSize() : 0,
                    addWatermark,
                    shouldAddWatermark);
            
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

            // 检查文件大小（头像等通用上传限制为2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                return ApiResponse.error(400, "文件大小不能超过2MB");
            }

            Path baseDir = Paths.get(uploadPath).toAbsolutePath().normalize();
            Path uploadDir = baseDir.resolve(subDir).normalize();
            logger.info("上传目录路径: {}", uploadDir);
            if (!Files.exists(uploadDir)) {
                logger.info("创建上传目录: {}", uploadDir);
                Files.createDirectories(uploadDir);
            }

            String filename = UUID.randomUUID().toString() + extension;
            Path filePath = uploadDir.resolve(filename);
            logger.info("文件保存路径: {}", filePath);

            // 保存文件（使用 try-with-resources 确保流正确关闭）
            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                logger.info("文件保存成功: {}", filename);
            }

            // 如果需要添加水印且是图片文件
            if (shouldAddWatermark && isImageFile(extension)) {
                logger.info("开始为图片添加水印: {}", filename);
                
                // 获取用户信息作为水印文字
                String watermarkText = null;
                if (authentication != null) {
                    try {
                        String username = authentication.getName();
                        User user = userMapper.selectOne(
                                new LambdaQueryWrapper<User>()
                                        .eq(User::getUsername, username));
                        if (user != null) {
                            // 优先使用昵称，如果没有昵称则使用用户名
                            watermarkText = (user.getNickname() != null && !user.getNickname().trim().isEmpty())
                                    ? user.getNickname()
                                    : user.getUsername();
                            logger.info("使用用户名称作为水印: {}", watermarkText);
                        }
                    } catch (Exception e) {
                        logger.warn("获取用户信息失败，使用默认水印文字", e);
                    }
                }
                
                boolean watermarkSuccess = imageWatermarkUtil.addWatermark(filePath, watermarkText);
                if (watermarkSuccess) {
                    logger.info("水印添加成功: {}, 水印文字: {}", filename, watermarkText);
                } else {
                    logger.warn("水印添加失败，但文件已保存: {}", filename);
                }
            } else {
                if (!Boolean.TRUE.equals(addWatermark)) {
                    logger.info("未启用水印保护，跳过水印处理");
                } else if (!isImageFile(extension)) {
                    logger.info("非图片文件，跳过水印处理: {}", extension);
                }
            }

            String url = urlPrefix + "/" + subDir + "/" + filename;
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

    private boolean isImageFile(String extension) {
        String[] imageExtensions = {".jpg", ".jpeg", ".png", ".gif", ".bmp"};
        extension = extension.toLowerCase();
        for (String imgExt : imageExtensions) {
            if (imgExt.equals(extension)) {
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
