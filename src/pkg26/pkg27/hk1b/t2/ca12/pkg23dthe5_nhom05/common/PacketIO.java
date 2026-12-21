package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Đọc và ghi gói tin theo giao thức dùng chung.
 */
public final class PacketIO {

    /** Kích thước phần đầu gói: 1 byte loại gói + 4 byte độ dài. */
    public static final int HEADER_SIZE = 5;

    /** Giới hạn kích thước dữ liệu của một gói (16 MB). */
    public static final int MAX_PAYLOAD_SIZE = 16 * 1024 * 1024;

    private PacketIO() {
    }

    /**
     * Ghi một gói tin và đẩy dữ liệu ra khỏi bộ đệm.
     */
    public static void writePacket(DataOutputStream out, byte type, byte[] data) throws IOException {
        if (data == null) {
            throw new IllegalArgumentException("Dữ liệu của gói không được null");
        }
        out.writeByte(type);
        out.writeInt(data.length);
        out.write(data);
        out.flush();
    }

    /**
     * Đọc một gói tin. Ném {@link java.io.EOFException} nếu luồng đã đóng.
     */
    public static Packet readPacket(DataInputStream in) throws IOException {
        byte type = in.readByte();
        int length = in.readInt();
        if (length < 0 || length > MAX_PAYLOAD_SIZE) {
            throw new IOException("Độ dài gói không hợp lệ: " + length);
        }
        byte[] data = new byte[length];
        in.readFully(data);
        return new Packet(type, data);
    }

    /**
     * Đổi các số nguyên thành mảng byte (thứ tự byte lớn trước).
     */
    public static byte[] toBytes(int... values) {
        ByteBuffer buffer = ByteBuffer.allocate(Integer.BYTES * values.length);
        for (int value : values) {
            buffer.putInt(value);
        }
        return buffer.array();
    }

    /**
     * Đổi mảng byte thành các số nguyên.
     */
    public static int[] toInts(byte[] data) throws IOException {
        if (data == null || data.length % Integer.BYTES != 0) {
            throw new IOException("Dữ liệu số nguyên không hợp lệ");
        }
        ByteBuffer buffer = ByteBuffer.wrap(data);
        int[] values = new int[data.length / Integer.BYTES];
        for (int i = 0; i < values.length; i++) {
            values[i] = buffer.getInt();
        }
        return values;
    }
}
