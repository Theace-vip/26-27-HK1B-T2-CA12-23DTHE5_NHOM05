package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;

/**
 * Khung vẽ hiển thị màn hình Server trên Client.
 */
public class RemoteScreenPanel extends JPanel {

    private static final Color BACKGROUND = new Color(30, 30, 30);

    public RemoteScreenPanel() {
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(960, 540));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}
