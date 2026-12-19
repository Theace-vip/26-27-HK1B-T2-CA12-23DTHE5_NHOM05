package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server;

import java.awt.image.BufferedImage;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketType;

/**
 * Luồng gửi khung hình màn hình của Server tới một Client qua TCP.
 *
 * <p>Ngay khi bắt đầu, luồng gửi gói {@link PacketType#SCREEN_INFO}. Sau đó
 * luồng lặp lại: chụp màn hình, nén JPEG và gửi gói {@link PacketType#FRAME}
 * theo tốc độ khung hình đã cấu hình.</p>
 */
public class FrameSender extends Thread {

    /** Số khung hình mỗi giây mặc định. */
    public static final int DEFAULT_FPS = 20;

    /** Chất lượng JPEG mặc định. */
    public static final float DEFAULT_JPEG_QUALITY = 0.7f;

    private static final int MIN_FPS = 1;
    private static final int MAX_FPS = 60;

    private final Socket socket;
    private final ScreenCapture capture;
    private volatile int targetFps = DEFAULT_FPS;
    private volatile float jpegQuality = DEFAULT_JPEG_QUALITY;
    private volatile boolean running = true;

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
        this.jpegQuality = Math.max(0.05f, Math.min(1.0f, quality));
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
                byte[] jpeg = ImageEncoder.encodeJpeg(image, jpegQuality);
                PacketIO.writePacket(out, PacketType.FRAME, jpeg);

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
