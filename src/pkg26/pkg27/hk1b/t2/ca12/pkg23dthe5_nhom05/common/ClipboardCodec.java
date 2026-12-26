package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/**
 * Đổi nội dung clipboard văn bản sang mảng byte UTF-8 và ngược lại.
 *
 * <p>Giới hạn kích thước: {@link #MAX_CLIPBOARD_BYTES} byte cho một gói
 * clipboard. Chuỗi lớn hơn sẽ bị từ chối bằng {@link IOException} để không
 * làm treo chương trình hay gửi gói quá lớn qua TCP.</p>
 */
public final class ClipboardCodec {

    /** Kích thước tối đa của nội dung clipboard (64 KB, tính theo byte UTF-8). */
    public static final int MAX_CLIPBOARD_BYTES = 64 * 1024;

    private ClipboardCodec() {
    }

    /**
     * Mã hoá chuỗi clipboard thành UTF-8.
     *
     * @param text nội dung clipboard (không được null, có thể rỗng)
     * @return mảng byte UTF-8
     * @throws IOException nếu {@code text} null hoặc vượt quá
     * {@link #MAX_CLIPBOARD_BYTES} byte
     */
    public static byte[] encode(String text) throws IOException {
        if (text == null) {
            throw new IOException("Nội dung clipboard trống");
        }
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_CLIPBOARD_BYTES) {
            throw new IOException("Nội dung clipboard quá lớn: " + data.length
                    + " byte (tối đa " + MAX_CLIPBOARD_BYTES + " byte)");
        }
        return data;
    }

    /**
     * Giải mã dữ liệu clipboard từ UTF-8.
     *
     * @param data dữ liệu của gói clipboard
     * @return nội dung clipboard
     * @throws IOException nếu {@code data} null, quá lớn hoặc không phải UTF-8
     * hợp lệ
     */
    public static String decode(byte[] data) throws IOException {
        if (data == null) {
            throw new IOException("Dữ liệu clipboard rỗng");
        }
        if (data.length > MAX_CLIPBOARD_BYTES) {
            throw new IOException("Nội dung clipboard quá lớn: " + data.length
                    + " byte (tối đa " + MAX_CLIPBOARD_BYTES + " byte)");
        }
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            return decoder.decode(ByteBuffer.wrap(data)).toString();
        } catch (CharacterCodingException e) {
            throw new IOException("Nội dung clipboard không đúng UTF-8", e);
        }
    }
}
