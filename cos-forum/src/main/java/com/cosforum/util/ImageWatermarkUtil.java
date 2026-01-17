package com.cosforum.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.AlphaComposite;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

/**
 * 图片水印工具类
 */
@Component
public class ImageWatermarkUtil {

    private static final Logger logger = LoggerFactory.getLogger(ImageWatermarkUtil.class);

    @Value("${watermark.text:cosplay-forum.com}")
    private String watermarkText;

    @Value("${watermark.opacity:0.3}")
    private float watermarkOpacity;

    @Value("${watermark.font.size:24}")
    private int watermarkFontSize;

    /**
     * 给图片添加水印
     * 
     * @param imagePath 图片路径
     * @param watermarkText 水印文字（如果为null，使用默认配置）
     * @return 是否成功
     */
    public boolean addWatermark(Path imagePath, String watermarkText) {
        try {
            logger.info("开始处理水印，图片路径: {}", imagePath);
            File imageFile = imagePath.toFile();
            if (!imageFile.exists()) {
                logger.error("图片文件不存在: {}", imagePath);
                return false;
            }

            // 读取原始图片
            BufferedImage originalImage = ImageIO.read(imageFile);
            if (originalImage == null) {
                logger.error("无法读取图片: {}", imagePath);
                return false;
            }
            
            logger.info("图片尺寸: {}x{}", originalImage.getWidth(), originalImage.getHeight());

            // 创建带透明度的图片副本
            // 根据原图类型决定使用RGB还是ARGB
            int imageType = originalImage.getType();
            if (imageType == BufferedImage.TYPE_INT_ARGB || 
                imageType == BufferedImage.TYPE_4BYTE_ABGR ||
                imagePath.toString().toLowerCase().endsWith(".png")) {
                // PNG图片保持透明度
                imageType = BufferedImage.TYPE_INT_ARGB;
            } else {
                // 其他格式使用RGB
                imageType = BufferedImage.TYPE_INT_RGB;
            }
            
            BufferedImage watermarkedImage = new BufferedImage(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    imageType
            );

            Graphics2D g2d = watermarkedImage.createGraphics();
            
            // 设置高质量渲染
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 如果是透明图片，先填充白色背景
            if (imageType == BufferedImage.TYPE_INT_RGB) {
                g2d.setColor(Color.WHITE);
                g2d.fillRect(0, 0, originalImage.getWidth(), originalImage.getHeight());
            } else {
                // 透明图片保持透明度
                g2d.setComposite(AlphaComposite.Src);
            }

            // 绘制原始图片
            g2d.drawImage(originalImage, 0, 0, null);
            
            // 设置混合模式，使水印可以叠加
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, watermarkOpacity));

            // 设置水印文字
            String text = watermarkText != null && !watermarkText.trim().isEmpty() 
                    ? watermarkText.trim() 
                    : this.watermarkText;
            
            logger.info("水印文字: {}", text);

            // 设置水印字体和颜色（使用系统默认字体，避免字体不存在的问题）
            Font font;
            try {
                // 尝试使用中文字体
                font = new Font("Microsoft YaHei", Font.BOLD, watermarkFontSize);
                // 验证字体是否可用
                if (!font.getFamily().equals("Microsoft YaHei")) {
                    font = new Font(Font.SANS_SERIF, Font.BOLD, watermarkFontSize);
                }
            } catch (Exception e) {
                // 如果字体不可用，使用系统默认字体
                font = new Font(Font.SANS_SERIF, Font.BOLD, watermarkFontSize);
            }
            g2d.setFont(font);
            
            // 计算水印位置（右下角，带边距）
            FontMetrics fontMetrics = g2d.getFontMetrics();
            int textWidth = fontMetrics.stringWidth(text);
            int textHeight = fontMetrics.getHeight();
            int padding = 20;
            int x = originalImage.getWidth() - textWidth - padding;
            int y = originalImage.getHeight() - padding;
            
            logger.info("水印位置: x={}, y={}, 文字宽度={}, 文字高度={}", x, y, textWidth, textHeight);

            // 绘制半透明背景（可选，让水印更清晰）
            int bgPadding = 5;
            g2d.setColor(new Color(0, 0, 0, (int) (128 * watermarkOpacity)));
            g2d.fillRoundRect(
                    x - bgPadding,
                    y - textHeight - bgPadding,
                    textWidth + bgPadding * 2,
                    textHeight + bgPadding * 2,
                    5,
                    5
            );

            // 绘制水印文字（白色，带透明度）
            g2d.setColor(new Color(255, 255, 255, (int) (255 * watermarkOpacity)));
            g2d.drawString(text, x, y);
            
            logger.info("水印文字已绘制: {}", text);

            g2d.dispose();

            // 保存带水印的图片（覆盖原文件）
            String formatName = getImageFormat(imagePath);
            ImageIO.write(watermarkedImage, formatName, imageFile);

            logger.info("成功添加水印到图片: {}", imagePath);
            return true;

        } catch (IOException e) {
            logger.error("添加水印失败: {}", imagePath, e);
            return false;
        } catch (Exception e) {
            logger.error("添加水印时发生未知错误: {}", imagePath, e);
            return false;
        }
    }

    /**
     * 根据文件扩展名获取图片格式
     */
    private String getImageFormat(Path imagePath) {
        String filename = imagePath.getFileName().toString().toLowerCase();
        if (filename.endsWith(".png")) {
            return "png";
        } else if (filename.endsWith(".gif")) {
            return "gif";
        } else if (filename.endsWith(".bmp")) {
            return "bmp";
        } else {
            return "jpg"; // 默认使用jpg格式（包括.jpg和.jpeg）
        }
    }
}
