package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05;

import javax.swing.SwingUtilities;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.ui.RemoteClientFrame;

/**
 * Điểm khởi động chính của chương trình.
 *
 * <p>Hiện tại mở giao diện Client (máy điều khiển). Phần Server sẽ được gọi
 * từ đây khi có lớp {@code RemoteServer} (Issue #11).</p>
 */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RemoteClientFrame().setVisible(true));
    }
}
