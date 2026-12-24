import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.Packet;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketType;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.capture.ScreenCapture;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.network.FrameSender;

/** Chạy thử tính năng bỏ qua khung hình trùng lặp của Issue #4. */
public class Issue4Test {

    /** Bộ chụp giả lập để kiểm soát nội dung màn hình. */
    static class FakeCapture extends ScreenCapture {
        final AtomicReference<BufferedImage> img = new AtomicReference<>();

        FakeCapture() throws Exception {
            super();
        }

        @Override
        public BufferedImage capture() {
            return img.get();
        }
    }

    static BufferedImage solid(int w, int h, Color c) {
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics();
        g.setColor(c);
        g.fillRect(0, 0, w, h);
        g.dispose();
        return im;
    }

    public static void main(String[] args) throws Exception {
        FakeCapture capture = new FakeCapture();
        capture.img.set(solid(640, 360, Color.WHITE));

        ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
        Socket senderSide = new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort());
        FrameSender sender = new FrameSender(senderSide, capture);
        Socket receiverSide = server.accept();

        AtomicInteger frames = new AtomicInteger();
        AtomicInteger lastLen = new AtomicInteger();
        AtomicInteger screenInfo = new AtomicInteger();
        Thread reader = new Thread(() -> {
            try (DataInputStream in = new DataInputStream(
                    new BufferedInputStream(receiverSide.getInputStream()))) {
                while (true) {
                    Packet p = PacketIO.readPacket(in);
                    if (p.type() == PacketType.SCREEN_INFO) {
                        screenInfo.incrementAndGet();
                    } else if (p.type() == PacketType.FRAME) {
                        lastLen.set(p.data().length);
                        frames.incrementAndGet();
                    }
                }
            } catch (Exception e) {
                // Kết nối đóng khi kết thúc bài thử.
            }
        });
        reader.setDaemon(true);
        reader.start();
        sender.start();

        System.out.println("SCREEN_INFO: " + screenInfo.get()
                + " | skip mặc định: " + sender.isSkipUnchangedFrames());

        Thread.sleep(1200);
        int staticFrames = frames.get();
        System.out.println("T1 man hinh tinh 1.2s -> " + staticFrames + " khung, " + lastLen.get() + " bytes");

        capture.img.set(solid(640, 360, Color.BLUE));
        Thread.sleep(500);
        int changed = frames.get();
        System.out.println("T2 doi mau man hinh -> tong " + changed + " khung, " + lastLen.get() + " bytes");

        sender.setSkipUnchangedFrames(false);
        int before = frames.get();
        Thread.sleep(500);
        int continuous = frames.get() - before;
        System.out.println("T3 tat bo qua, 0.5s -> " + continuous + " khung");

        sender.setSkipUnchangedFrames(true);
        Thread.sleep(300);
        int before2 = frames.get();
        sender.setMaxWidth(320);
        Thread.sleep(500);
        int resized = frames.get() - before2;
        System.out.println("T4 doi maxWidth=320 -> " + resized + " khung, " + lastLen.get() + " bytes");

        boolean ok = screenInfo.get() == 1
                && staticFrames == 1
                && changed == 2
                && continuous >= 3
                && resized >= 1;

        sender.shutdown();
        receiverSide.close();
        server.close();
        System.out.println(ok ? "ISSUE4_OK" : "ISSUE4_FAIL");
    }
}
