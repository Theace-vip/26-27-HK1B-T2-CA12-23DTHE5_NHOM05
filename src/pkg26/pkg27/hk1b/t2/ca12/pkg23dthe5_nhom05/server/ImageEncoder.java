package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

/**
 * Nén ảnh màn hình thành dữ liệu JPEG để gửi qua mạng.
 */
public final class ImageEncoder {

    /** Chất lượng JPEG mặc định (0.0 - 1.0). */
    public static final float DEFAULT_QUALITY = 0.7f;

    private ImageEncoder() {
    }

    /**
     * Nén ảnh thành JPEG với chất lượng cho trước.
     *
     * @param image ảnh cần nén
     * @param quality chất lượng JPEG, trong khoảng 0.0 đến 1.0
     * @return mảng byte ảnh JPEG
     */
    public static byte[] encodeJpeg(BufferedImage image, float quality) throws IOException {
        if (image == null) {
            throw new IllegalArgumentException("Ảnh không được null");
        }
        BufferedImage rgbImage = toRgb(image);
        float safeQuality = Math.max(0.05f, Math.min(1.0f, quality));

        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(safeQuality);

        ByteArrayOutputStream output = new ByteArrayOutputStream(64 * 1024);
        try (ImageOutputStream imageOutput = ImageIO.createImageOutputStream(output)) {
            writer.setOutput(imageOutput);
            writer.write(null, new IIOImage(rgbImage, null, null), param);
        } finally {
            writer.dispose();
        }
        return output.toByteArray();
    }

    /**
     * Nén ảnh thành JPEG với chất lượng mặc định.
     */
    public static byte[] encodeJpeg(BufferedImage image) throws IOException {
        return encodeJpeg(image, DEFAULT_QUALITY);
    }

    /**
     * Thu nhỏ ảnh theo chiều rộng và chiều cao mới, giữ nội dung hiển thị.
     */
    public static BufferedImage resize(BufferedImage source, int targetWidth, int targetHeight) {
        if (source == null) {
            throw new IllegalArgumentException("Ảnh không được null");
        }
        int width = Math.max(1, targetWidth);
        int height = Math.max(1, targetHeight);
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = resized.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(source, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        return resized;
    }

    /**
     * Chuyển ảnh sang hệ màu RGB để bộ ghi JPEG đọc được.
     */
    private static BufferedImage toRgb(BufferedImage image) {
        if (image.getType() == BufferedImage.TYPE_INT_RGB) {
            return image;
        }
        BufferedImage rgbImage = new BufferedImage(
                image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = rgbImage.createGraphics();
        try {
            graphics.drawImage(image, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        return rgbImage;
    }
}
