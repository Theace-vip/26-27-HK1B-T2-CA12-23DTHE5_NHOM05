package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.Packet;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketType;

/**
 * Luồng nhận khung hình từ Server.
 *
 * <p>Đọc lần lượt các gói {@link PacketType#SCREEN_INFO} và
 * {@link PacketType#FRAME}, giải nén JPEG và báo cho {@link Listener} trên
 * luồng giao diện Swing.</p>
 */
public class FrameReceiver extends Thread {

    /**
     * Nhận kết quả nhận khung hình. Các hàm được gọi trên luồng giao diện Swing.
     */
    public interface Listener {

        void onScreenInfo(int width, int height);

        /**
         * Một khung hình đã giải nén xong và sẵn sàng hiển thị.
         *
         * @param image ảnh JPEG đã giải nén
         * @param compressedBytes kích thước gói FRAME nhận được (byte)
         * @param latencyNanos thời gian từ lúc nhận gói đến khi gọi hàm này
         * (gồm giải nén JPEG và chờ luồng giao diện), tính bằng nano giây
         */
        void onFrame(BufferedImage image, int compressedBytes, long latencyNanos);

        /**
         * Nhận nội dung clipboard Server gửi về (gói {@link PacketType#CLIPBOARD_DATA}).
         *
         * @param data dữ liệu thô (UTF-8) của gói clipboard; dùng
         * {@code ClipboardCodec.decode(data)} để đổi thành chuỗi
         */
        void onClipboardData(byte[] data);

        void onDisconnected(String reason);
    }

    private final DataInputStream in;
    private final Listener listener;
    private volatile boolean running = true;

    public FrameReceiver(DataInputStream in, Listener listener) {
        super("FrameReceiver");
        this.in = in;
        this.listener = listener;
        setDaemon(true);
    }

    /**
     * Yêu cầu luồng dừng. Luồng sẽ thoát khi gói hiện tại đọc xong
     * hoặc khi kết nối bị đóng.
     */
    public void shutdown() {
        running = false;
    }

    @Override
    public void run() {
        String reason = "Đã ngắt kết nối";
        try {
            while (running) {
                Packet packet = PacketIO.readPacket(in);
                if (packet.type() == PacketType.SCREEN_INFO) {
                    int[] size = PacketIO.toInts(packet.data());
                    if (size.length >= 2) {
                        int width = size[0];
                        int height = size[1];
                        SwingUtilities.invokeLater(() -> listener.onScreenInfo(width, height));
                    }
                } else if (packet.type() == PacketType.FRAME) {
                    long receivedNanos = System.nanoTime();
                    int compressedBytes = packet.data().length;
                    BufferedImage image = ImageIO.read(new ByteArrayInputStream(packet.data()));
                    if (image != null) {
                        SwingUtilities.invokeLater(() -> {
                            long latencyNanos = System.nanoTime() - receivedNanos;
                            listener.onFrame(image, compressedBytes, latencyNanos);
                        });
                    }
                } else if (packet.type() == PacketType.CLIPBOARD_DATA) {
                    byte[] data = packet.data();
                    SwingUtilities.invokeLater(() -> listener.onClipboardData(data));
                }
            }
        } catch (EOFException e) {
            reason = "Server đã đóng kết nối";
        } catch (IOException e) {
            if (running) {
                reason = "Mất kết nối: " + e.getMessage();
            }
        } finally {
            running = false;
            if (listener != null) {
                String finalReason = reason;
                SwingUtilities.invokeLater(() -> listener.onDisconnected(finalReason));
            }
        }
    }
}
