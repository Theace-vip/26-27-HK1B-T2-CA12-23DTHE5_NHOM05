package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network;

import java.io.DataOutputStream;
import java.io.IOException;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.ClipboardCodec;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketType;

/**
 * Gửi và yêu cầu nội dung clipboard qua kết nối TCP của Client.
 *
 * <p>Dùng chung {@link DataOutputStream} với {@link EventSender} và
 * {@link FrameReceiver}. Mọi lệnh ghi đều khoá trên chính đối tượng
 * {@code out} để gói sự kiện và gói clipboard không xen nhau.</p>
 *
 * <p>Phía Server cần xử lý: nhận {@link PacketType#CLIPBOARD_SET} để đặt
 * clipboard của máy Server, và trả lời {@link PacketType#CLIPBOARD_GET} bằng
 * gói {@link PacketType#CLIPBOARD_DATA}.</p>
 */
public class ClipboardSync {

    private final DataOutputStream out;
    private final EventSender.ErrorListener errorListener;

    /**
     * @param out luồng gửi của kết nối TCP đang mở
     * @param errorListener callback khi ghi lỗi, có thể null
     */
    public ClipboardSync(DataOutputStream out, EventSender.ErrorListener errorListener) {
        if (out == null) {
            throw new IllegalArgumentException("Luồng gửi không được null");
        }
        this.out = out;
        this.errorListener = errorListener;
    }

    /**
     * Gửi nội dung clipboard của Client lên Server.
     *
     * @param text nội dung văn bản cần gửi
     * @throws IOException nếu {@code text} null, rỗng hoặc vượt quá
     * {@link ClipboardCodec#MAX_CLIPBOARD_BYTES} byte
     */
    public void sendText(String text) throws IOException {
        byte[] data = ClipboardCodec.encode(text);
        write(PacketType.CLIPBOARD_SET, data);
    }

    /**
     * Gửi yêu cầu lấy clipboard của Server. Kết quả trả về qua
     * {@link FrameReceiver.Listener#onClipboardData(byte[])}.
     */
    public void requestFromServer() {
        write(PacketType.CLIPBOARD_GET, new byte[0]);
    }

    private void write(byte type, byte[] data) {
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
