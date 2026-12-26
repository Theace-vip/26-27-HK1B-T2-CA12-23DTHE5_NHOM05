import java.io.*;
import java.net.*;
import java.nio.file.*;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.*;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.capture.ScreenCapture;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.network.FrameSender;

public class Demo {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
        ScreenCapture capture = new ScreenCapture();
        Socket senderSide = new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort());
        FrameSender sender = new FrameSender(senderSide, capture);
        Socket receiverSide = server.accept();
        sender.start();
        DataInputStream in = new DataInputStream(new BufferedInputStream(receiverSide.getInputStream()));
        Packet info = PacketIO.readPacket(in);
        int[] size = PacketIO.toInts(info.data());
        System.out.println("SCREEN_INFO: " + size[0] + "x" + size[1]);
        for (int i = 0; i < 5; i++) {
            Packet p = PacketIO.readPacket(in);
            Path out = Paths.get(args[0], "frame" + i + ".jpg");
            Files.write(out, p.data());
            System.out.println("FRAME #" + (i + 1) + ": " + p.data().length + " bytes | quality=" + sender.getActiveJpegQuality());
        }
        sender.shutdown();
        receiverSide.close();
        server.close();
        System.out.println("DEMO_OK");
    }
}
