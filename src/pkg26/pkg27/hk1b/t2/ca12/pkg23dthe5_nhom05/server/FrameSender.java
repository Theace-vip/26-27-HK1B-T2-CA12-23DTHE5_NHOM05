package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Arrays;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketType;

/**
 * Luồng gửi khung hình màn hình của Server tới một Client qua TCP.
 *
 * <p>Ngay khi bắt đầu, luồng gửi gói {@link PacketType#SCREEN_INFO}. Sau đó
 * luồng lặp lại: chụp màn hình, nén JPEG và gửi gói {@link PacketType#FRAME}
 * theo tốc độ khung hình đã cấu hình.</p>
 *
 * <p>Khi bật tùy chọn bỏ qua khung hình trùng lặp, khung nào có điểm ảnh
 * giống hệt khung đã gửi trước đó sẽ không được nén và không được gửi.</p>
 */
public class FrameSender extends Thread {

    /** Số khung hình mỗi giây mặc định. */
    public static final int DEFAULT_FPS = 20;

    /** Chất lượng JPEG mặc định. */
    public static final float DEFAULT_JPEG_QUALITY = 0.7f;

    /** Chất lượng JPEG thấp nhất khi tự điều chỉnh. */
    public static final float MIN_ADAPTIVE_QUALITY = 0.4f;

    /** Chiều rộng khung hình tối đa mặc định (giúp giảm dữ liệu truyền). */
    public static final int DEFAULT_MAX_WIDTH = 1280;
    private static final int MIN_FPS = 1;
    private static final int MAX_FPS = 60;
    private static final float STEP_DOWN = 0.05f;
    private static final float STEP_UP = 0.02f;

    private final Socket socket;
    private final ScreenCapture capture;
    private volatile int targetFps = DEFAULT_FPS;
    private volatile float jpegQuality = DEFAULT_JPEG_QUALITY;
    private volatile float activeJpegQuality = DEFAULT_JPEG_QUALITY;
    private volatile int maxWidth = DEFAULT_MAX_WIDTH;
    private volatile boolean skipUnchangedFrames = true;
    private volatile boolean running = true;
    private volatile int[] lastSentPixels;
    private int lastSentMaxWidth;

    /**
     * @param socket kết nối TCP tới Client
     * @param capture bộ chụp màn hình của Server
     */
    public FrameSender(Socket socket, ScreenCapture capture) {
        super("FrameSender-" + socket.getRemoteSocketAddress());
        this.socket = socket;
        this.capture = capture;
        setDaemon(true);
    }

    public int getTargetFps() {
        return targetFps;
    }

    public void setTargetFps(int fps) {
        if (fps < MIN_FPS || fps > MAX_FPS) {
            throw new IllegalArgumentException("FPS phải trong khoảng " + MIN_FPS + " đến " + MAX_FPS);
        }
        this.targetFps = fps;
    }

    public float getJpegQuality() {
        return jpegQuality;
    }

    public void setJpegQuality(float quality) {
        float safeQuality = Math.max(0.3f, Math.min(0.9f, quality));
        this.jpegQuality = safeQuality;
        this.activeJpegQuality = safeQuality;
    }

    /**
     * Chất lượng JPEG đang được dùng cho khung hình gần nhất.
     */
    public float getActiveJpegQuality() {
        return activeJpegQuality;
    }

    /**
     * Chiều rộng khung hình tối đa. Dùng 0 để giữ nguyên kích thước màn hình.
     */
    public int getMaxWidth() {
        return maxWidth;
    }

    public void setMaxWidth(int maxWidth) {
        if (maxWidth < 0) {
            throw new IllegalArgumentException("Chiều rộng tối đa không được âm");
        }
        this.maxWidth = maxWidth;
    }

    /**
     * Có đang bỏ qua khung hình trùng lặp hay không (mặc định bật).
     */
    public boolean isSkipUnchangedFrames() {
        return skipUnchangedFrames;
    }

    /**
     * Bật hoặc tắt việc bỏ qua khung hình trùng lặp.
     *
     * <p>Khi bật, khung hình có điểm ảnh giống hệt khung đã gửi gần nhất sẽ
     * không được nén và không được gửi, giúp giảm băng thông và CPU. Tắt tùy
     * chọn này để luôn gửi mọi khung hình.</p>
     */
    public void setSkipUnchangedFrames(boolean skipUnchangedFrames) {
        this.skipUnchangedFrames = skipUnchangedFrames;
        if (!skipUnchangedFrames) {
            lastSentPixels = null;
        }
    }

    /**
     * Dừng luồng gửi và đóng kết nối của Client.
     */
    public void shutdown() {
        running = false;
        closeQuietly();
    }

    @Override
    public void run() {
        try (Socket clientSocket = socket;
                DataOutputStream out = new DataOutputStream(
                        new BufferedOutputStream(clientSocket.getOutputStream()))) {

            clientSocket.setTcpNoDelay(true);
            sendScreenInfo(out);

            while (running && !clientSocket.isClosed()) {
                long frameStart = System.nanoTime();
                long frameInterval = 1_000_000_000L / Math.max(MIN_FPS, targetFps);

                BufferedImage image = capture.capture();
                int limit = maxWidth;
                int[] pixels = skipUnchangedFrames ? copyPixels(image) : null;
                if (pixels != null && isSameAsLastSent(pixels, limit)) {
                    sleepRemaining(frameStart, frameInterval);
                    continue;
                }

                image = scaleIfNeeded(image, limit);
                byte[] jpeg = ImageEncoder.encodeJpeg(image, activeJpegQuality);
                PacketIO.writePacket(out, PacketType.FRAME, jpeg);

                if (pixels != null) {
                    lastSentMaxWidth = limit;
                    lastSentPixels = pixels;
                }

                long elapsed = System.nanoTime() - frameStart;
                adjustQuality(elapsed, frameInterval);
                sleepRemaining(frameStart, frameInterval);
            }
        } catch (IOException e) {
            if (running) {
                System.out.println("[FrameSender] Mất kết nối với "
                        + socket.getRemoteSocketAddress() + ": " + e.getMessage());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            running = false;
            closeQuietly();
        }
    }

    /**
     * Thu nhỏ ảnh theo chiều rộng tối đa đã cấu hình, giữ đúng tỷ lệ.
     */
    private BufferedImage scaleIfNeeded(BufferedImage image, int limit) {
        if (limit <= 0 || image.getWidth() <= limit) {
            return image;
        }
        int targetHeight = Math.max(1,
                Math.round(image.getHeight() * (limit / (float) image.getWidth())));
        return ImageEncoder.resize(image, limit, targetHeight);
    }

    /**
     * Chép điểm ảnh ra mảng int để so sánh với khung đã gửi trước đó.
     */
    private static int[] copyPixels(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        if (image.getType() == BufferedImage.TYPE_INT_RGB) {
            int[] data = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
            return Arrays.copyOf(data, width * height);
        }
        return image.getRGB(0, 0, width, height, null, 0, width);
    }

    /**
     * Kiểm tra khung mới có trùng khớp hoàn toàn với khung đã gửi gần nhất
     * không. Nếu chiều rộng tối đa thay đổi thì coi như khác để gửi lại.
     */
    private boolean isSameAsLastSent(int[] pixels, int limit) {
        int[] lastPixels = lastSentPixels;
        return lastPixels != null
                && limit == lastSentMaxWidth
                && Arrays.equals(pixels, lastPixels);
    }

    /**
     * Giảm chất lượng JPEG khi một khung gửi quá lâu, tăng lại khi đường
     * truyền còn nhanh để giữ tốc độ khung hình ổn định.
     */
    private void adjustQuality(long elapsedNs, long frameIntervalNs) {
        float maxQuality = jpegQuality;
        float minQuality = Math.min(MIN_ADAPTIVE_QUALITY, maxQuality);
        if (elapsedNs > frameIntervalNs) {
            activeJpegQuality = Math.max(minQuality, activeJpegQuality - STEP_DOWN);
        } else if (elapsedNs < (long) (frameIntervalNs * 0.7)) {
            activeJpegQuality = Math.min(maxQuality, activeJpegQuality + STEP_UP);
        }
    }

    /**
     * Gửi kích thước màn hình gốc để Client biết cách quy đổi tọa độ chuột.
     */
    private void sendScreenInfo(DataOutputStream out) throws IOException {
        PacketIO.writePacket(out, PacketType.SCREEN_INFO,
                PacketIO.toBytes(capture.getScreenWidth(), capture.getScreenHeight()));
    }

    /**
     * Nghỉ cho đủ thời gian của một khung để giữ đúng tốc độ FPS.
     */
    private void sleepRemaining(long frameStartNs, long frameIntervalNs) throws InterruptedException {
        long remainingNs = frameIntervalNs - (System.nanoTime() - frameStartNs);
        if (remainingNs > 0) {
            Thread.sleep(remainingNs / 1_000_000L, (int) (remainingNs % 1_000_000L));
        }
    }

    private void closeQuietly() {
        if (!socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Không cần xử lý khi đóng kết nối.
            }
        }
    }
}
