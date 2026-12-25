package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Giao diện Client điều khiển màn hình từ xa.
 */
public class RemoteClientFrame extends JFrame {

    private final RemoteClient client = new RemoteClient();
    private final RemoteScreenPanel screenPanel = new RemoteScreenPanel();
    private final JTextField hostField = new JTextField("127.0.0.1", 12);
    private final JTextField portField = new JTextField(String.valueOf(RemoteClient.DEFAULT_PORT), 5);
    private final JButton connectButton = new JButton("Kết nối");
    private final JButton disconnectButton = new JButton("Ngắt kết nối");
    private final JLabel statusLabel = new JLabel("Chưa kết nối");
    private FrameReceiver frameReceiver;
    private EventSender eventSender;

    public RemoteClientFrame() {
        super("Remote Desktop - Client");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(new JLabel("IP:"));
        topBar.add(hostField);
        topBar.add(new JLabel("Cổng:"));
        topBar.add(portField);
        topBar.add(connectButton);
        topBar.add(disconnectButton);

        disconnectButton.setEnabled(false);

        add(topBar, BorderLayout.NORTH);
        add(screenPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        connectButton.addActionListener(e -> connect());
        disconnectButton.addActionListener(e -> disconnect());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                stopReceiver();
                client.disconnect();
            }
        });

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void connect() {
        String host = hostField.getText();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("Cổng không hợp lệ");
            return;
        }

        setControlsEnabled(false);
        statusLabel.setText("Đang kết nối tới " + host + ":" + port + "...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                client.connect(host, port);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    statusLabel.setText("Đã kết nối tới " + host + ":" + port);
                    connectButton.setEnabled(false);
                    disconnectButton.setEnabled(true);
                    screenPanel.clearFrame();
                    startEventSender();
                    startReceiver();
                    screenPanel.requestFocusInWindow();
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    String message = cause instanceof IOException && cause.getMessage() != null
                            ? cause.getMessage() : "Không kết nối được";
                    statusLabel.setText("Kết nối thất bại: " + message);
                    setControlsEnabled(true);
                    connectButton.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void startReceiver() {
        FrameReceiver.Listener listener = new FrameReceiver.Listener() {
            @Override
            public void onScreenInfo(int width, int height) {
                screenPanel.setScreenInfo(width, height);
            }

            @Override
            public void onFrame(BufferedImage image) {
                screenPanel.setFrameImage(image);
            }

            @Override
            public void onDisconnected(String reason) {
                if (frameReceiver != null) {
                    stopReceiver();
                    statusLabel.setText(reason);
                    connectButton.setEnabled(true);
                    disconnectButton.setEnabled(false);
                    setControlsEnabled(true);
                }
            }
        };
        frameReceiver = new FrameReceiver(client.getInputStream(), listener);
        frameReceiver.start();
    }

    private void startEventSender() {
        EventSender.ErrorListener errorListener = error -> SwingUtilities.invokeLater(() -> {
            if (frameReceiver != null) {
                stopReceiver();
                stopEventSender();
                client.disconnect();
                screenPanel.clearFrame();
                statusLabel.setText("Mất kết nối: " + error.getMessage());
                connectButton.setEnabled(true);
                disconnectButton.setEnabled(false);
                setControlsEnabled(true);
            }
        });
        eventSender = new EventSender(client.getOutputStream(), errorListener);
        screenPanel.setEventListener(new RemoteScreenPanel.EventListener() {
            @Override
            public void onMouseMove(int x, int y) {
                EventSender sender = eventSender;
                if (sender != null) {
                    sender.sendMouseMove(x, y);
                }
            }

            @Override
            public void onMousePress(int x, int y, int awtButton) {
                EventSender sender = eventSender;
                if (sender != null) {
                    sender.sendMousePress(x, y, awtButton);
                }
            }

            @Override
            public void onMouseRelease(int x, int y, int awtButton) {
                EventSender sender = eventSender;
                if (sender != null) {
                    sender.sendMouseRelease(x, y, awtButton);
                }
            }

            @Override
            public void onMouseWheel(int x, int y, int steps) {
                EventSender sender = eventSender;
                if (sender != null) {
                    sender.sendMouseWheel(x, y, steps);
                }
            }

            @Override
            public void onKeyPress(int keyCode) {
                EventSender sender = eventSender;
                if (sender != null) {
                    sender.sendKeyPress(keyCode);
                }
            }

            @Override
            public void onKeyRelease(int keyCode) {
                EventSender sender = eventSender;
                if (sender != null) {
                    sender.sendKeyRelease(keyCode);
                }
            }
        });
    }

    private void stopEventSender() {
        eventSender = null;
        screenPanel.setEventListener(null);
    }

    private void stopReceiver() {
        if (frameReceiver != null) {
            frameReceiver.shutdown();
            frameReceiver = null;
        }
    }

    private void disconnect() {
        stopReceiver();
        stopEventSender();
        client.disconnect();
        screenPanel.clearFrame();
        statusLabel.setText("Đã ngắt kết nối");
        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
        setControlsEnabled(true);
    }

    private void setControlsEnabled(boolean enabled) {
        hostField.setEnabled(enabled);
        portField.setEnabled(enabled);
        connectButton.setEnabled(enabled);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RemoteClientFrame().setVisible(true));
    }
}
