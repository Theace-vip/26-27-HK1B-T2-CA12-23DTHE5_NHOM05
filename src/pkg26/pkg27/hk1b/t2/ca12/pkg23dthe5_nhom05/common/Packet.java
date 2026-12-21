package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common;

/**
 * Một gói tin đọc được từ kết nối TCP.
 *
 * @param type mã loại gói (xem {@link PacketType})
 * @param data dữ liệu của gói
 */
public record Packet(byte type, byte[] data) {
}
