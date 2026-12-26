package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Kết nối TCP của Client tới Server.
 *
 * <p>Một đối tượng giữ một {@link Socket} dùng chung cho luồng nhận khung
 * hình và luồng gửi sự kiện.</p>
 */
public class RemoteClient {

    /** Cổng mặc định của Server. */
    public static final int DEFAULT_PORT = 12345;

    /** Thời gian chờ tối đa khi kết nối (mili giây). */
    public static final int CONNECT_TIMEOUT_MS = 5000;

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    /**
     * Mở kết nối TCP tới Server.
     *
     * @param host địa chỉ IP hoặc tên máy Server
     * @param port cổng của Server
     * @throws IOException nếu không kết nối được
     */
    public void connect(String host, int port) throws IOException {
        if (host == null || host.isBlank()) {
            throw new IOException("Địa chỉ IP không được để trống");
        }
        if (port < 1 || port > 65535) {
            throw new IOException("Cổng phải trong khoảng 1 đến 65535");
        }
        disconnect();
        Socket s = new Socket();
        try {
            s.connect(new InetSocketAddress(host.trim(), port), CONNECT_TIMEOUT_MS);
            s.setTcpNoDelay(true);
            this.socket = s;
            this.in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
            this.out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
        } catch (IOException e) {
            try {
                s.close();
            } catch (IOException ignored) {
                // Không cần xử lý khi đóng socket.
            }
            throw e;
        }
    }

    /**
     * Đóng kết nối nếu đang mở. Gọi nhiều lần vẫn an toàn.
     */
    public synchronized void disconnect() {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Không cần xử lý khi đóng kết nối.
            }
        }
        socket = null;
        in = null;
        out = null;
    }

    /**
     * Kiểm tra kết nối còn mở hay không.
     */
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    /**
     * Luồng nhận dữ liệu từ Server. Có thể null nếu chưa kết nối.
     */
    public DataInputStream getInputStream() {
        return in;
    }

    /**
     * Luồng gửi dữ liệu tới Server. Có thể null nếu chưa kết nối.
     */
    public DataOutputStream getOutputStream() {
        return out;
    }
}
