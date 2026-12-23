package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/**
 * Khung vẽ hiển thị màn hình Server trên Client.
 *
 * <p>Ảnh được vẽ giữa khung và giữ đúng tỷ lệ của màn hình Server.</p>
 */
public class RemoteScreenPanel extends JPanel {

    private static final Color BACKGROUND = new Color(30, 30, 30);

    private BufferedImage image;
    private int screenWidth;
    private int screenHeight;

    public RemoteScreenPanel() {
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(960, 540));
    }

    /**
     * Lưu kích thước màn hình gốc của Server (từ gói SCREEN_INFO).
     */
    public void setScreenInfo(int width, int height) {
        if (width > 0 && height > 0) {
            this.screenWidth = width;
            this.screenHeight = height;
        }
    }

    public int getScreenWidth() {
        return screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    /**
     * Đặt khung hình mới để hiển thị và vẽ lại. Gọi trên luồng giao diện Swing.
     */
    public void setFrameImage(BufferedImage image) {
        this.image = image;
        repaint();
    }

    public BufferedImage getFrameImage() {
        return image;
    }

    /**
     * Xoá khung hình hiện tại khi ngắt kết nối.
     */
    public void clearFrame() {
        this.image = null;
        repaint();
    }

    /**
     * Vùng vẽ ảnh thực tế trên khung, giữ đúng tỷ lệ ảnh. Có thể null nếu
     * chưa có ảnh hoặc khung chưa có kích thước.
     */
    public Rectangle getImageBounds() {
        if (image == null || getWidth() <= 0 || getHeight() <= 0) {
            return null;
        }
        int imgWidth = image.getWidth();
        int imgHeight = image.getHeight();
        double scale = Math.min(getWidth() / (double) imgWidth, getHeight() / (double) imgHeight);
        int drawWidth = Math.max(1, (int) Math.round(imgWidth * scale));
        int drawHeight = Math.max(1, (int) Math.round(imgHeight * scale));
        int x = (getWidth() - drawWidth) / 2;
        int y = (getHeight() - drawHeight) / 2;
        return new Rectangle(x, y, drawWidth, drawHeight);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        Rectangle bounds = getImageBounds();
        if (bounds == null) {
            return;
        }
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(image, bounds.x, bounds.y, bounds.width, bounds.height, null);
    }
}
