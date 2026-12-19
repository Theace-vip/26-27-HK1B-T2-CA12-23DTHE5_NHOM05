package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server;

import java.awt.AWTException;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;

/**
 * Chụp màn hình chính của máy Server bằng {@link Robot}.
 */
public class ScreenCapture {

    private final Robot robot;
    private final Rectangle screenBounds;

    /**
     * Tạo bộ chụp màn hình và xác định kích thước màn hình chính.
     *
     * @throws AWTException nếu hệ điều hành không cho phép dùng Robot
     */
    public ScreenCapture() throws AWTException {
        GraphicsDevice device = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice();
        this.screenBounds = device.getDefaultConfiguration().getBounds();
        this.robot = new Robot();
        this.robot.setAutoDelay(0);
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
     * Chụp toàn bộ màn hình chính thành một ảnh.
     */
    public BufferedImage capture() {
        return robot.createScreenCapture(screenBounds);
    }
}
