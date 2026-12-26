package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server;

import java.awt.AWTException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.capture.ScreenCapture;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.network.FrameSender;

/** Điểm khởi chạy Server và quản lý vòng đời từng kết nối. */
public final class RemoteServer {

    public static final int DEFAULT_PORT = 12345;

    private RemoteServer() {
    }

    public static void main(String[] args) throws IOException, AWTException {
        int port = args.length == 0 ? DEFAULT_PORT : Integer.parseInt(args[0]);
        ScreenCapture capture = new ScreenCapture();
        InputController input = new InputController(capture.getScreenBounds());

        try (ServerSocket listener = new ServerSocket(port)) {
            System.out.println("Server đang lắng nghe cổng " + listener.getLocalPort());
            while (true) {
                Socket client = listener.accept();
                Thread.ofVirtual().name("Client-" + client.getRemoteSocketAddress())
                        .start(() -> handleClient(client, capture, input));
            }
        }
    }

    private static void handleClient(Socket client, ScreenCapture capture,
            InputController input) {
        FrameSender sender = new FrameSender(client, capture);
        try (client; InputController.Session session = input.openSession()) {
            EventReceiver receiver = new EventReceiver(client.getInputStream(), session);
            sender.start();
            try {
                receiver.receive();
            } catch (IOException e) {
                if (!client.isClosed()) {
                    System.err.println("Lỗi kết nối " + client.getRemoteSocketAddress()
                            + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Lỗi đóng hoặc mở luồng của Client "
                    + client.getRemoteSocketAddress() + ": " + e.getMessage());
        } finally {
            sender.shutdown();
            sender.interrupt();
        }
    }
}
