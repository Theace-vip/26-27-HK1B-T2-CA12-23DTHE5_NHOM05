package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network;

import java.io.DataOutputStream;
import java.io.IOException;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketType;

/**
 * Gửi sự kiện chuột/bàn phím tới Server qua kết nối TCP.
 *
 * <p>Dùng chung {@link DataOutputStream} với kết nối của {@link FrameReceiver}.
 * Mỗi sự kiện được ghi thành một gói tin theo giao thức trong
 * {@link PacketType}.</p>
 */
public class EventSender {

    /**
     * Nhận thông báo khi gửi sự kiện bị lỗi.
     */
    public interface ErrorListener {

        void onSendError(IOException error);
    }

    /** Mã nút chuột theo giao thức: 1 = trái, 2 = giữa, 3 = phải. */
    public static final int BUTTON_LEFT = 1;
    public static final int BUTTON_MIDDLE = 2;
    public static final int BUTTON_RIGHT = 3;

    private final DataOutputStream out;
    private final ErrorListener errorListener;

    /**
     * @param out luồng gửi của kết nối TCP đang mở
     * @param errorListener callback khi ghi lỗi, có thể null
     */
    public EventSender(DataOutputStream out, ErrorListener errorListener) {
        if (out == null) {
            throw new IllegalArgumentException("Luồng gửi không được null");
        }
        this.out = out;
        this.errorListener = errorListener;
    }

    /**
     * Đổi mã nút chuột của AWT ({@code MouseEvent.BUTTON1/2/3}) sang mã giao
     * thức. Trả về 0 nếu nút không được hỗ trợ.
     */
    public static int toProtocolButton(int awtButton) {
        switch (awtButton) {
            case java.awt.event.MouseEvent.BUTTON1:
                return BUTTON_LEFT;
            case java.awt.event.MouseEvent.BUTTON2:
                return BUTTON_MIDDLE;
            case java.awt.event.MouseEvent.BUTTON3:
                return BUTTON_RIGHT;
            default:
                return 0;
        }
    }

    /**
     * Gửi vị trí chuột trên màn hình Server.
     */
    public void sendMouseMove(int x, int y) {
        send(PacketType.MOUSE_MOVE, PacketIO.toBytes(x, y));
    }

    /**
     * Gửi nhấn chuột: cập nhật vị trí trước rồi gửi mã nút.
     */
    public void sendMousePress(int x, int y, int awtButton) {
        int button = toProtocolButton(awtButton);
        if (button == 0) {
            return;
        }
        sendMouseMove(x, y);
        send(PacketType.MOUSE_PRESS, new byte[]{(byte) button});
    }

    /**
     * Gửi nhả chuột: cập nhật vị trí trước rồi gửi mã nút.
     */
    public void sendMouseRelease(int x, int y, int awtButton) {
        int button = toProtocolButton(awtButton);
        if (button == 0) {
            return;
        }
        sendMouseMove(x, y);
        send(PacketType.MOUSE_RELEASE, new byte[]{(byte) button});
    }

    /**
     * Gửi số bước cuộn chuột (âm = cuộn lên, dương = cuộn xuống).
     */
    public void sendMouseWheel(int x, int y, int steps) {
        if (steps == 0) {
            return;
        }
        sendMouseMove(x, y);
        send(PacketType.MOUSE_WHEEL, PacketIO.toBytes(steps));
    }

    /**
     * Gửi nhấn phím. Mã phím là {@code KeyEvent.getKeyCode()}.
     */
    public void sendKeyPress(int keyCode) {
        if (keyCode == java.awt.event.KeyEvent.VK_UNDEFINED) {
            return;
        }
        send(PacketType.KEY_PRESS, PacketIO.toBytes(keyCode));
    }

    /**
     * Gửi nhả phím. Mã phím là {@code KeyEvent.getKeyCode()}.
     */
    public void sendKeyRelease(int keyCode) {
        if (keyCode == java.awt.event.KeyEvent.VK_UNDEFINED) {
            return;
        }
        send(PacketType.KEY_RELEASE, PacketIO.toBytes(keyCode));
    }

    private void send(byte type, byte[] data) {
        // Khoá trên chính luồng gửi để không xen với gói clipboard (ClipboardSync).
        synchronized (out) {
            try {
                PacketIO.writePacket(out, type, data);
            } catch (IOException e) {
                if (errorListener != null) {
                    errorListener.onSendError(e);
                }
            }
        }
    }
}
