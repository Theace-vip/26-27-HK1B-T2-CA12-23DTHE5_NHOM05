package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.capture;

import java.awt.AWTException;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;

/**
 * Chụp màn hình của máy Server bằng {@link Robot}.
 *
 * <p>Server có thể có nhiều màn hình; tạo đối tượng bằng
 * {@link #ScreenCapture(int)} để chọn màn hình cần chia sẻ. Không truyền chỉ
 * số thì chụp màn hình chính.</p>
 */
public class ScreenCapture {

    private final Robot robot;
    private final Rectangle screenBounds;

    /**
     * Tạo bộ chụp màn hình chính của máy Server.
     *
     * @throws AWTException nếu hệ điều hành không cho phép dùng Robot
     */
    public ScreenCapture() throws AWTException {
        this(primaryScreenIndex());
    }

    /**
     * Tạo bộ chụp cho một màn hình cụ thể.
     *
     * @param screenIndex chỉ số màn hình (0 là màn hình đầu tiên)
     * @throws AWTException nếu hệ điều hành không cho phép dùng Robot
     * @throws IllegalArgumentException nếu chỉ số màn hình không hợp lệ
     */
    public ScreenCapture(int screenIndex) throws AWTException {
        GraphicsDevice[] devices = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getScreenDevices();
        if (screenIndex < 0 || screenIndex >= devices.length) {
            throw new IllegalArgumentException("Chỉ số màn hình không hợp lệ: " + screenIndex
                    + " (máy có " + devices.length + " màn hình)");
        }
        GraphicsDevice device = devices[screenIndex];
        this.screenBounds = device.getDefaultConfiguration().getBounds();
        this.robot = new Robot(device);
        this.robot.setAutoDelay(0);
    }

    /**
     * Số màn hình đang kết nối với máy Server.
     */
    public static int getScreenCount() {
        return GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getScreenDevices().length;
    }

    /**
     * Kích thước của một màn hình theo chỉ số.
     *
     * @param screenIndex chỉ số màn hình (0 là màn hình đầu tiên)
     * @throws IllegalArgumentException nếu chỉ số màn hình không hợp lệ
     */
    public static Rectangle getScreenBoundsOf(int screenIndex) {
        GraphicsDevice[] devices = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getScreenDevices();
        if (screenIndex < 0 || screenIndex >= devices.length) {
            throw new IllegalArgumentException("Chỉ số màn hình không hợp lệ: " + screenIndex
                    + " (máy có " + devices.length + " màn hình)");
        }
        return new Rectangle(devices[screenIndex].getDefaultConfiguration().getBounds());
    }

    /**
     * Kích thước màn hình đang được chụp.
     */
    public Rectangle getScreenBounds() {
        return new Rectangle(screenBounds);
    }

    public int getScreenWidth() {
        return screenBounds.width;
    }

    public int getScreenHeight() {
        return screenBounds.height;
    }

    /**
     * Chụp toàn bộ màn hình đang chọn thành một ảnh.
     */
    public BufferedImage capture() {
        return robot.createScreenCapture(screenBounds);
    }

    /**
     * Tìm chỉ số của màn hình chính trong danh sách màn hình.
     */
    private static int primaryScreenIndex() {
        GraphicsEnvironment environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice primary = environment.getDefaultScreenDevice();
        GraphicsDevice[] devices = environment.getScreenDevices();
        for (int i = 0; i < devices.length; i++) {
            if (devices[i].equals(primary)) {
                return i;
            }
        }
        return 0;
    }
}
