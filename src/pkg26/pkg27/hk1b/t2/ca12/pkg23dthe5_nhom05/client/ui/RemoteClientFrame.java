package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network.ConnectionStats;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network.EventSender;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network.FrameReceiver;
import pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network.RemoteClient;

/**
 * Giao diện Client điều khiển màn hình từ xa.
 *
 * <p>Hỗ trợ hiển thị FPS/độ trễ/băng thông, bật/tắt toàn màn hình bằng F11 và
 * tự kết nối lại khi mất kết nối.</p>
 */
public class RemoteClientFrame extends JFrame {

    private static final int STATS_INTERVAL_MS = 1000;
    private static final int RECONNECT_MIN_DELAY_MS = 1000;
    private static final int RECONNECT_MAX_DELAY_MS = 5000;

    private final RemoteScreenPanel screenPanel = new RemoteScreenPanel();
    private final JTextField hostField = new JTextField("127.0.0.1", 12);
    private final JTextField portField = new JTextField(String.valueOf(RemoteClient.DEFAULT_PORT), 5);
    private final JButton connectButton = new JButton("Kết nối");
    private final JButton disconnectButton = new JButton("Ngắt kết nối");
    private final JLabel statusLabel = new JLabel("Chưa kết nối");
    private final ConnectionStats stats = new ConnectionStats();
    private final Timer statsTimer = new Timer(STATS_INTERVAL_MS, e -> updateStatsStatus());

    private RemoteClient client;
    private FrameReceiver frameReceiver;
    private EventSender eventSender;
    private Timer reconnectTimer;

    /** Người dùng chủ động ngắt -> không tự kết nối lại. */
    private boolean userDisconnected = true;

    /** Tăng mỗi lần kết nối/ngắt để bỏ qua callback cũ. */
    private long connectionId;
    private String lastHost = "";
    private int lastPort;
    private int reconnectAttempt;

    private boolean fullScreen;
    private Rectangle windowedBounds;
    private final KeyEventDispatcher fullScreenKeyDispatcher = this::handleGlobalKey;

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
        topBar.add(new JLabel("(F11: toàn màn hình)"));

        disconnectButton.setEnabled(false);

        add(topBar, BorderLayout.NORTH);
        add(screenPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        connectButton.addActionListener(e -> connect());
        disconnectButton.addActionListener(e -> disconnect());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                // dispose() cũng được gọi khi bật/tắt toàn màn hình (sau đó
                // cửa sổ được hiện lại). Chỉ dọn khi cửa sổ thật sự đóng.
                if (!isDisplayable()) {
                    shutdown();
                }
            }
        });
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(fullScreenKeyDispatcher);

        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void connect() {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            setStatus("Cổng không hợp lệ");
            return;
        }
        if (host.isEmpty()) {
            setStatus("Địa chỉ IP không được để trống");
            return;
        }
        lastHost = host;
        lastPort = port;
        userDisconnected = false;
        reconnectAttempt = 0;
        cancelReconnect();
        startConnect(false);
    }

    /**
     * Mở kết nối tới {@code lastHost:lastPort}. Nếu thất bại và không phải
     * người dùng chủ động ngắt thì hẹn tự kết nối lại.
     */
    private void startConnect(boolean isReconnect) {
        final long id = ++connectionId;
        final RemoteClient attemptClient = new RemoteClient();
        final String host = lastHost;
        final int port = lastPort;

        setControlsEnabled(false);
        connectButton.setEnabled(false);
        disconnectButton.setEnabled(true);
        if (isReconnect) {
            setStatus("Đang thử kết nối lại (lần " + reconnectAttempt + ") tới "
                    + host + ":" + port + "...");
        } else {
            setStatus("Đang kết nối tới " + host + ":" + port + "...");
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                attemptClient.connect(host, port);
                return null;
            }

            @Override
            protected void done() {
                if (id != connectionId || userDisconnected) {
                    attemptClient.disconnect();
                    return;
                }
                try {
                    get();
                    client = attemptClient;
                    onConnected();
                } catch (Exception e) {
                    attemptClient.disconnect();
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    String message = cause instanceof IOException && cause.getMessage() != null
                            ? cause.getMessage() : "Không kết nối được";
                    if (isReconnect) {
                        scheduleReconnect("Kết nối lại thất bại: " + message);
                    } else {
                        setStatus("Kết nối thất bại: " + message);
                        setControlsEnabled(true);
                        connectButton.setEnabled(true);
                        disconnectButton.setEnabled(false);
                    }
                }
            }
        };
        worker.execute();
    }

    private void onConnected() {
        reconnectAttempt = 0;
        stats.reset();
        screenPanel.clearFrame();
        setStatus("Đã kết nối tới " + lastHost + ":" + lastPort);
        connectButton.setEnabled(false);
        disconnectButton.setEnabled(true);
        hostField.setEnabled(false);
        portField.setEnabled(false);
        startEventSender();
        startReceiver();
        statsTimer.start();
        screenPanel.requestFocusInWindow();
    }

    /**
     * Xử lý khi mất kết nối ngoài ý muốn: dọn kết nối cũ và hẹn thử lại.
     */
    private void handleConnectionLost(String reason) {
        connectionId++;
        cleanupConnection();
        if (userDisconnected) {
            return;
        }
        scheduleReconnect(reason);
    }

    private void scheduleReconnect(String reason) {
        if (userDisconnected) {
            return;
        }
        cancelReconnect();
        int delay = Math.min(RECONNECT_MAX_DELAY_MS,
                RECONNECT_MIN_DELAY_MS * Math.max(1, reconnectAttempt));
        setStatus(reason + " - tự kết nối lại sau " + (delay / 1000)
                + " giây (lần " + (reconnectAttempt + 1) + ")");
        connectButton.setEnabled(false);
        disconnectButton.setEnabled(true);
        hostField.setEnabled(false);
        portField.setEnabled(false);
        reconnectTimer = new Timer(delay, e -> {
            cancelReconnect();
            if (!userDisconnected) {
                reconnectAttempt++;
                startConnect(true);
            }
        });
        reconnectTimer.setRepeats(false);
        reconnectTimer.start();
    }

    private void cancelReconnect() {
        if (reconnectTimer != null) {
            reconnectTimer.stop();
            reconnectTimer = null;
        }
    }

    private void startReceiver() {
        final long id = connectionId;
        FrameReceiver.Listener listener = new FrameReceiver.Listener() {
            @Override
            public void onScreenInfo(int width, int height) {
                if (id != connectionId) {
                    return;
                }
                screenPanel.setScreenInfo(width, height);
            }

            @Override
            public void onFrame(BufferedImage image, int compressedBytes, long latencyNanos) {
                if (id != connectionId) {
                    return;
                }
                stats.recordFrame(compressedBytes, latencyNanos);
                screenPanel.setFrameImage(image);
            }

            @Override
            public void onDisconnected(String reason) {
                if (id != connectionId) {
                    return;
                }
                handleConnectionLost(reason);
            }
        };
        frameReceiver = new FrameReceiver(client.getInputStream(), listener);
        frameReceiver.start();
    }

    private void startEventSender() {
        final long id = connectionId;
        EventSender.ErrorListener errorListener = error -> SwingUtilities.invokeLater(() -> {
            if (id != connectionId) {
                return;
            }
            handleConnectionLost("Mất kết nối: " + error.getMessage());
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

    /**
     * Dọn tài nguyên của kết nối hiện tại (không đổi trạng thái người dùng).
     */
    private void cleanupConnection() {
        statsTimer.stop();
        cancelReconnect();
        stopReceiver();
        stopEventSender();
        if (client != null) {
            client.disconnect();
            client = null;
        }
        screenPanel.clearFrame();
    }

    private void disconnect() {
        userDisconnected = true;
        connectionId++;
        reconnectAttempt = 0;
        cleanupConnection();
        setStatus("Đã ngắt kết nối");
        setControlsEnabled(true);
        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
    }

    private void shutdown() {
        userDisconnected = true;
        connectionId++;
        statsTimer.stop();
        cleanupConnection();
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .removeKeyEventDispatcher(fullScreenKeyDispatcher);
    }

    private void updateStatsStatus() {
        if (userDisconnected) {
            return;
        }
        ConnectionStats.Snapshot s = stats.takeSnapshot();
        setStatus(String.format(Locale.ROOT,
                "Đã kết nối tới %s:%d  |  FPS: %.1f  |  Độ trễ: %.0f ms  |  Băng thông: %.0f KB/s",
                lastHost, lastPort, s.fps(), s.latencyMs(), s.bandwidthKBps()));
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    private void setControlsEnabled(boolean enabled) {
        hostField.setEnabled(enabled);
        portField.setEnabled(enabled);
        connectButton.setEnabled(enabled);
    }

    /**
     * Bắt phím F11 ở mọi nơi trong ứng dụng để bật/tắt toàn màn hình.
     */
    private boolean handleGlobalKey(KeyEvent e) {
        if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_F11) {
            toggleFullScreen();
            return true;
        }
        return false;
    }

    private void toggleFullScreen() {
        GraphicsDevice device = getGraphicsConfiguration() == null
                ? null : getGraphicsConfiguration().getDevice();
        if (device == null) {
            return;
        }
        if (!fullScreen) {
            windowedBounds = getBounds();
            try {
                dispose();
                setUndecorated(true);
                setVisible(true);
                device.setFullScreenWindow(this);
                fullScreen = true;
            } catch (RuntimeException ex) {
                // Nếu không vào được toàn màn hình thì trở lại cửa sổ bình thường.
                device.setFullScreenWindow(null);
                setUndecorated(false);
                setBounds(windowedBounds);
                setVisible(true);
                fullScreen = false;
            }
        } else {
            device.setFullScreenWindow(null);
            dispose();
            setUndecorated(false);
            setVisible(true);
            if (windowedBounds != null) {
                setBounds(windowedBounds);
                validate();
            }
            fullScreen = false;
        }
        SwingUtilities.invokeLater(screenPanel::requestFocusInWindow);
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Không chạy giao diện trong môi trường headless");
            return;
        }
        SwingUtilities.invokeLater(() -> new RemoteClientFrame().setVisible(true));
    }
}
