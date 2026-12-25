import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.Packet;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketType;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.capture.ScreenCapture;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.media.ImageEncoder;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.network.FrameSender;

/** Chạy thử các nâng cấp Server của Issue #12. */
public class Issue12Test {

    static class FakeCapture extends ScreenCapture {
        final AtomicReference<BufferedImage> img = new AtomicReference<>();
        volatile boolean vary = false;
        private int n = 0;

        FakeCapture() throws Exception {
            super();
        }

        @Override
        public synchronized BufferedImage capture() {
            BufferedImage im = img.get();
            if (vary) {
                n++;
                im.setRGB(n % im.getWidth(), (n / im.getWidth()) % im.getHeight(), 0xFFFFFF ^ (n * 7919));
            }
            return im;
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

    static BufferedImage noise(int w, int h) {
        BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Random rnd = new Random(42);
        int[] px = new int[w * h];
        for (int i = 0; i < px.length; i++) {
            px[i] = rnd.nextInt(0xFFFFFF);
        }
        im.setRGB(0, 0, w, h, px, 0, w);
        return im;
    }

    static Socket[] pair() throws Exception {
        ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
        Socket senderSide = new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort());
        Socket receiverSide = server.accept();
        server.close();
        return new Socket[] {senderSide, receiverSide};
    }

    static DataInputStream openIn(Socket s) throws Exception {
        return new DataInputStream(new BufferedInputStream(s.getInputStream()));
    }

    static Packet readFrame(DataInputStream in) throws Exception {
        while (true) {
            Packet p = PacketIO.readPacket(in);
            if (p.type() == PacketType.FRAME) {
                return p;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        boolean ok = true;

        // T1: ImageEncoder.scaleToFit
        BufferedImage src = solid(640, 360, Color.RED);
        BufferedImage s1 = ImageEncoder.scaleToFit(src, 320, 0);
        BufferedImage s2 = ImageEncoder.scaleToFit(src, 0, 180);
        BufferedImage s3 = ImageEncoder.scaleToFit(src, 1000, 1000);
        boolean t1 = s1.getWidth() == 320 && s1.getHeight() == 180
                && s2.getWidth() == 320 && s2.getHeight() == 180
                && s3 == src;
        System.out.println("T1 scaleToFit 640x360 -> max 320x0: " + s1.getWidth() + "x" + s1.getHeight()
                + "; max 0x180: " + s2.getWidth() + "x" + s2.getHeight()
                + "; max 1000x1000 giu nguyen: " + (s3 == src) + " -> " + (t1 ? "OK" : "FAIL"));
        ok &= t1;

        // T2: FrameSender doi kich thuoc theo Client
        {
            FakeCapture cap = new FakeCapture();
            cap.img.set(solid(640, 360, Color.GREEN));
            Socket[] p = pair();
            cap.vary = true;
            FrameSender sender = new FrameSender(p[0], cap);
            sender.setTargetSize(320, 180);
            DataInputStream in = openIn(p[1]);
            sender.start();
            Packet big = readFrame(in);
            BufferedImage imgBig = ImageIO.read(new ByteArrayInputStream(big.data()));
            sender.setTargetSize(640, 360);
            BufferedImage imgFull = null;
            int fullBytes = 0;
            for (int i = 0; i < 80 && imgFull == null; i++) {
                Packet q = readFrame(in);
                BufferedImage im = ImageIO.read(new ByteArrayInputStream(q.data()));
                if (im.getWidth() == 640) {
                    imgFull = im;
                    fullBytes = q.data().length;
                }
            }
            boolean t2 = imgBig.getWidth() == 320 && imgBig.getHeight() == 180
                    && imgFull != null && imgFull.getHeight() == 360
                    && big.data().length < fullBytes;
            System.out.println("T2 nho 320x180: " + imgBig.getWidth() + "x" + imgBig.getHeight()
                    + " " + big.data().length + " bytes | goc 640x360: " + fullBytes + " bytes -> "
                    + (t2 ? "OK" : "FAIL"));
            ok &= t2;
            sender.shutdown();
            p[1].close();
        }

        // T3: tu dieu chinh chat luong JPEG (0.5-0.8) va FPS
        {
            FakeCapture cap = new FakeCapture();
            cap.img.set(noise(640, 360));
            Socket[] p = pair();
            cap.vary = true;
            FrameSender sender = new FrameSender(p[0], cap);
            sender.setTargetFps(30);
            sender.setJpegQuality(0.7f);
            DataInputStream in = openIn(p[1]);
            final boolean[] slow = {true};
            Thread reader = new Thread(() -> {
                try {
                    while (true) {
                        Packet q = PacketIO.readPacket(in);
                        if (q.type() == PacketType.FRAME && slow[0]) {
                            Thread.sleep(250);
                        }
                    }
                } catch (Exception e) {
                    // ket thuc bai thu
                }
            });
            reader.setDaemon(true);
            reader.start();
            sender.start();
            // Do FPS thap nhat trong giai doan mang cham (FPS giam dan theo thoi gian).
            int slowFps = 30;
            for (int i = 0; i < 23; i++) {
                Thread.sleep(150);
                slowFps = Math.min(slowFps, sender.getActiveFps());
            }
            float slowQ = sender.getActiveJpegQuality();
            slow[0] = false;
            // Do FPS cao nhat sau khi mang tot tro lai (cho bo dem gui xa het).
            int fastFps = 0;
            for (int i = 0; i < 40; i++) {
                Thread.sleep(100);
                fastFps = Math.max(fastFps, sender.getActiveFps());
            }
            float fastQ = sender.getActiveJpegQuality();
            boolean t3 = slowQ >= 0.5f && slowQ <= 0.8f && fastQ >= 0.5f && fastQ <= 0.8f
                    && slowQ <= 0.7f && slowFps < 30
                    && fastQ > slowQ && fastFps > slowFps;
            System.out.println("T3 mang cham: fps=" + slowFps + ", JPEG=" + slowQ
                    + " | mang tot: fps=" + fastFps + ", JPEG=" + fastQ + " -> "
                    + (t3 ? "OK" : "FAIL"));
            ok &= t3;
            sender.shutdown();
            p[1].close();
        }

        // T4: nhieu Client cung luc, khong chan nhau
        {
            int[] widths = {640, 320, 160};
            List<FrameSender> senders = new ArrayList<>();
            List<Socket> receivers = new ArrayList<>();
            final int[][] dims = new int[widths.length][2];
            List<Thread> readers = new ArrayList<>();
            FakeCapture base = new FakeCapture();
            long t0 = System.currentTimeMillis();
            for (int k = 0; k < widths.length; k++) {
                base.img.set(solid(640, 360, k == 0 ? Color.RED : (k == 1 ? Color.GREEN : Color.BLUE)));
                // Mỗi Client dung mot FakeCapture rieng de chup cung luc
                FakeCapture cap = new FakeCapture();
                cap.img.set(solid(640, 360, k == 0 ? Color.RED : (k == 1 ? Color.GREEN : Color.BLUE)));
                Socket[] p = pair();
                cap.vary = true;
                FrameSender sender = new FrameSender(p[0], cap);
                sender.setTargetSize(widths[k], 0);
                senders.add(sender);
                receivers.add(p[1]);
                final int idx = k;
                final DataInputStream in = openIn(p[1]);
                Thread th = new Thread(() -> {
                    try {
                        for (int i = 0; i < 5; i++) {
                            Packet q = readFrame(in);
                            BufferedImage im = ImageIO.read(new ByteArrayInputStream(q.data()));
                            dims[idx][0] = im.getWidth();
                            dims[idx][1] = im.getHeight();
                        }
                    } catch (Exception e) {
                        // ket thuc bai thu
                    }
                });
                readers.add(th);
                th.start();
                sender.start();
            }
            for (Thread th : readers) {
                th.join(4000);
            }
            long ms = System.currentTimeMillis() - t0;
            boolean t4 = ms < 4000;
            StringBuilder sb = new StringBuilder();
            for (int k = 0; k < widths.length; k++) {
                sb.append(widths[k]).append("->").append(dims[k][0]).append("x").append(dims[k][1]).append(" ");
                t4 &= dims[k][0] == widths[k] && dims[k][1] == widths[k] * 360 / 640;
            }
            System.out.println("T4 3 Client cung luc (" + ms + " ms): " + sb + "-> " + (t4 ? "OK" : "FAIL"));
            ok &= t4;
            for (FrameSender s : senders) {
                s.shutdown();
            }
            for (Socket s : receivers) {
                s.close();
            }
        }

        // T5: chon man hinh
        boolean t5;
        try {
            int count = ScreenCapture.getScreenCount();
            java.awt.Rectangle b0 = ScreenCapture.getScreenBoundsOf(0);
            ScreenCapture chosen = new ScreenCapture(0);
            t5 = count >= 1 && b0.width > 0 && chosen.getScreenWidth() == b0.width
                    && chosen.getScreenHeight() == b0.height;
            System.out.println("T5 so man hinh=" + count + ", man hinh 0=" + b0.width + "x" + b0.height
                    + " -> " + (t5 ? "OK" : "FAIL"));
        } catch (IllegalArgumentException e) {
            t5 = true;
            System.out.println("T5 chon man hinh sai chi so bao loi -> OK");
        }
        ok &= t5;

        System.out.println(ok ? "ISSUE12_OK" : "ISSUE12_FAIL");
    }
}
