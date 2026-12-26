package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/**
 * Khung vẽ hiển thị màn hình Server trên Client.
 *
 * <p>Ảnh được vẽ giữa khung và giữ đúng tỷ lệ của màn hình Server. Khung bắt
 * sự kiện chuột/bàn phím, quy đổi tọa độ sang màn hình Server và báo cho
 * {@link EventListener}.</p>
 */
public class RemoteScreenPanel extends JPanel {

    /**
     * Nhận sự kiện chuột/bàn phím đã quy đổi. Tọa độ đã nằm trong màn hình
     * Server: {@code 0..screenW-1}, {@code 0..screenH-1}.
     */
    public interface EventListener {

        void onMouseMove(int x, int y);

        void onMousePress(int x, int y, int awtButton);

        void onMouseRelease(int x, int y, int awtButton);

        void onMouseWheel(int x, int y, int steps);

        void onKeyPress(int keyCode);

        void onKeyRelease(int keyCode);
    }

    private static final Color BACKGROUND = new Color(30, 30, 30);
    private static final Color FOCUS_BORDER = new Color(90, 170, 255);

    private BufferedImage image;
    private int screenWidth;
    private int screenHeight;
    private EventListener eventListener;

    public RemoteScreenPanel() {
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(960, 540));
        setFocusable(true);
        // Để các phím như Tab, Ctrl+Tab vẫn được gửi tới KeyListener.
        setFocusTraversalKeysEnabled(false);

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                sendMouseMove(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                sendMouseMove(e.getX(), e.getY());
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (!isFocusOwner()) {
                    requestFocusInWindow();
                }
                EventListener l = eventListener;
                int[] p = toScreenPoint(e.getX(), e.getY());
                if (l != null && p != null) {
                    l.onMousePress(p[0], p[1], e.getButton());
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                EventListener l = eventListener;
                int[] p = toScreenPoint(e.getX(), e.getY());
                if (l != null && p != null) {
                    l.onMouseRelease(p[0], p[1], e.getButton());
                }
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                EventListener l = eventListener;
                int[] p = toScreenPoint(e.getX(), e.getY());
                if (l != null && p != null && e.getWheelRotation() != 0) {
                    l.onMouseWheel(p[0], p[1], e.getWheelRotation());
                }
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
        addMouseWheelListener(mouseHandler);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                EventListener l = eventListener;
                if (l != null) {
                    l.onKeyPress(e.getKeyCode());
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                EventListener l = eventListener;
                if (l != null) {
                    l.onKeyRelease(e.getKeyCode());
                }
            }
        });
    }

    private void sendMouseMove(int panelX, int panelY) {
        EventListener l = eventListener;
        int[] p = toScreenPoint(panelX, panelY);
        if (l != null && p != null) {
            l.onMouseMove(p[0], p[1]);
        }
    }

    /**
     * Đặt đối tượng nhận sự kiện. Dùng {@code null} để tạm ngừng gửi sự kiện.
     */
    public void setEventListener(EventListener listener) {
        this.eventListener = listener;
    }

    public EventListener getEventListener() {
        return eventListener;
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

    /**
     * Quy đổi tọa độ trên khung vẽ sang tọa độ màn hình Server, dựa trên vùng
     * ảnh đang hiển thị và kích thước gốc từ {@code SCREEN_INFO}.
     *
     * <p>Công thức: {@code x = (panelX - bounds.x) * screenW / bounds.width},
     * tương tự cho y. Kết quả được giới hạn trong {@code 0..screenW-1} và
     * {@code 0..screenH-1}.</p>
     *
     * @return {@code [x, y]} hoặc {@code null} nếu chưa có ảnh hoặc chưa biết
     * kích thước màn hình Server
     */
    public int[] toScreenPoint(int panelX, int panelY) {
        Rectangle bounds = getImageBounds();
        if (bounds == null || screenWidth <= 0 || screenHeight <= 0) {
            return null;
        }
        long sx = (long) (panelX - bounds.x) * screenWidth / bounds.width;
        long sy = (long) (panelY - bounds.y) * screenHeight / bounds.height;
        int x = (int) Math.max(0, Math.min(screenWidth - 1, sx));
        int y = (int) Math.max(0, Math.min(screenHeight - 1, sy));
        return new int[]{x, y};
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

    @Override
    protected void paintBorder(Graphics g) {
        super.paintBorder(g);
        if (isFocusOwner()) {
            g.setColor(FOCUS_BORDER);
            g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        }
    }
}
