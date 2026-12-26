package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.media;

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
import javax.imageio.stream.MemoryCacheImageOutputStream;

/**
 * Nén ảnh màn hình thành dữ liệu JPEG để gửi qua mạng.
 *
 * <p>Mỗi luồng dùng lại một bộ ghi JPEG riêng để giảm thời gian nén.</p>
 */
public final class ImageEncoder {

    /** Chất lượng JPEG mặc định (0.0 - 1.0). */
    public static final float DEFAULT_QUALITY = 0.7f;

    private static final ThreadLocal<EncoderState> STATES =
            ThreadLocal.withInitial(EncoderState::new);

    private ImageEncoder() {
    }

    /**
     * Bộ ghi JPEG và bộ đệm dùng lại theo từng luồng.
     */
    private static final class EncoderState {

        private final ImageWriter writer;
        private final ImageWriteParam param;
        private final ByteArrayOutputStream output = new ByteArrayOutputStream(64 * 1024);

        private EncoderState() {
            writer = ImageIO.getImageWritersByFormatName("jpeg").next();
            param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        }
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

        EncoderState state = STATES.get();
        state.output.reset();
        state.param.setCompressionQuality(safeQuality);
        try (ImageOutputStream imageOutput =
                new MemoryCacheImageOutputStream(state.output)) {
            state.writer.setOutput(imageOutput);
            state.writer.write(null, new IIOImage(rgbImage, null, null), state.param);
        }
        return state.output.toByteArray();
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
     * Thu nhỏ ảnh để vừa khung tối đa, giữ đúng tỷ lệ và không phóng to ảnh.
     *
     * <p>Dùng {@code maxWidth <= 0} để không giới hạn chiều rộng và
     * {@code maxHeight <= 0} để không giới hạn chiều cao. Ảnh đã nằm trong
     * giới hạn thì trả lại chính ảnh đó, không tạo ảnh mới.</p>
     *
     * @param source ảnh gốc
     * @param maxWidth chiều rộng tối đa (<= 0: không giới hạn)
     * @param maxHeight chiều cao tối đa (<= 0: không giới hạn)
     * @return ảnh đã thu nhỏ (hoặc ảnh gốc nếu đã vừa)
     */
    public static BufferedImage scaleToFit(BufferedImage source, int maxWidth, int maxHeight) {
        if (source == null) {
            throw new IllegalArgumentException("Ảnh không được null");
        }
        int width = source.getWidth();
        int height = source.getHeight();
        double scale = 1.0;
        if (maxWidth > 0) {
            scale = Math.min(scale, maxWidth / (double) width);
        }
        if (maxHeight > 0) {
            scale = Math.min(scale, maxHeight / (double) height);
        }
        if (scale >= 1.0) {
            return source;
        }
        int targetWidth = Math.max(1, (int) Math.round(width * scale));
        int targetHeight = Math.max(1, (int) Math.round(height * scale));
        return resize(source, targetWidth, targetHeight);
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
