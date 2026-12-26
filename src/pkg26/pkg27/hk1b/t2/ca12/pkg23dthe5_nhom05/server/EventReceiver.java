package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketIO;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.common.PacketType;

/** Đọc và kiểm tra các gói sự kiện của một Client. */
final class EventReceiver {

    private final DataInputStream in;
    private final InputController.Session input;

    EventReceiver(InputStream in, InputController.Session input) {
        this.in = new DataInputStream(new BufferedInputStream(in));
        this.input = input;
    }

    void receive() throws IOException {
        int type;
        while ((type = in.read()) != -1) {
            int length = in.readInt();
            if (length < 0 || length > PacketIO.MAX_PAYLOAD_SIZE) {
                throw new IOException("Độ dài gói không hợp lệ: " + length);
            }

            int expectedLength = switch (type) {
                case PacketType.MOUSE_MOVE -> 2 * Integer.BYTES;
                case PacketType.MOUSE_PRESS, PacketType.MOUSE_RELEASE, PacketType.MOUSE_WHEEL,
                        PacketType.KEY_PRESS, PacketType.KEY_RELEASE -> Integer.BYTES;
                default -> -1;
            };
            if (length != expectedLength) {
                in.skipNBytes(length);
                continue;
            }

            int value = in.readInt();
            try {
                switch (type) {
                    case PacketType.MOUSE_MOVE -> input.moveMouse(value, in.readInt());
                    case PacketType.MOUSE_PRESS -> input.pressMouse(value);
                    case PacketType.MOUSE_RELEASE -> input.releaseMouse(value);
                    case PacketType.MOUSE_WHEEL -> input.scroll(value);
                    case PacketType.KEY_PRESS -> input.pressKey(value);
                    case PacketType.KEY_RELEASE -> input.releaseKey(value);
                    default -> throw new IllegalStateException("Loại sự kiện chưa được xử lý");
                }
            } catch (IllegalArgumentException ignored) {
                // Robot từ chối mã phím không hợp lệ. Tiếp tục đọc gói tiếp theo.
            }
        }
    }
}
