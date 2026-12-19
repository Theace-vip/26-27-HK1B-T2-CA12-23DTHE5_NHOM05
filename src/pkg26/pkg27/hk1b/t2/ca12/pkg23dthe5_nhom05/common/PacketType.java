package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common;

/**
 * Các loại gói tin dùng trong giao thức giữa Server và Client.
 *
 * <p>Cấu trúc mỗi gói: 1 byte loại gói, 4 byte độ dài dữ liệu, sau đó là dữ liệu.</p>
 */
public final class PacketType {

    /** Server gửi ảnh JPEG của màn hình (Server -> Client). */
    public static final byte FRAME = 1;

    /** Server gửi kích thước màn hình gốc: [chiều rộng, chiều cao] (Server -> Client). */
    public static final byte SCREEN_INFO = 2;

    /** Client di chuyển chuột: [x, y] (Client -> Server). */
    public static final byte MOUSE_MOVE = 3;

    /** Client nhấn chuột: [mã nút] (Client -> Server). */
    public static final byte MOUSE_PRESS = 4;

    /** Client nhả chuột: [mã nút] (Client -> Server). */
    public static final byte MOUSE_RELEASE = 5;

    /** Client cuộn chuột: [số bước cuộn] (Client -> Server). */
    public static final byte MOUSE_WHEEL = 6;

    /** Client nhấn phím: [mã phím] (Client -> Server). */
    public static final byte KEY_PRESS = 7;

    /** Client nhả phím: [mã phím] (Client -> Server). */
    public static final byte KEY_RELEASE = 8;

    /** Client gửi mật khẩu xác thực (Client -> Server). */
    public static final byte AUTH = 9;

    /** Server trả kết quả xác thực: 1 = đúng, 0 = sai (Server -> Client). */
    public static final byte AUTH_RESULT = 10;

    private PacketType() {
    }
}
