package pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.network;

/**
 * Thống kê quá trình nhận khung hình của Client: FPS, băng thông và độ trễ
 * hiển thị.
 *
 * <p>Số liệu được gom theo một cửa sổ thời gian. Mỗi lần gọi
 * {@link #takeSnapshot()} sẽ trả về số liệu trung bình trong cửa sổ vừa qua
 * và mở cửa sổ mới.</p>
 */
public final class ConnectionStats {

    /**
     * Số liệu trong một cửa sổ thời gian.
     *
     * @param fps số khung hình mỗi giây
     * @param bandwidthKBps băng thông trung bình (KB/s)
     * @param latencyMs độ trễ hiển thị trung bình (ms)
     * @param frames số khung hình đã nhận trong cửa sổ
     */
    public record Snapshot(double fps, double bandwidthKBps, double latencyMs, int frames) {
    }

    private long windowStartNanos = System.nanoTime();
    private int frames;
    private long bytes;
    private long latencyNanosTotal;
    private int latencySamples;

    /**
     * Ghi nhận một khung hình vừa hiển thị xong.
     *
     * @param compressedBytes kích thước ảnh JPEG đã nhận (byte)
     * @param latencyNanos thời gian từ lúc nhận gói đến lúc hiển thị (nano giây)
     */
    public synchronized void recordFrame(int compressedBytes, long latencyNanos) {
        frames++;
        if (compressedBytes > 0) {
            bytes += compressedBytes;
        }
        if (latencyNanos > 0) {
            latencyNanosTotal += latencyNanos;
            latencySamples++;
        }
    }

    /**
     * Lấy số liệu của cửa sổ hiện tại rồi bắt đầu cửa sổ mới.
     */
    public synchronized Snapshot takeSnapshot() {
        long now = System.nanoTime();
        double seconds = Math.max(0.001, (now - windowStartNanos) / 1_000_000_000.0);
        double fps = frames / seconds;
        double bandwidthKBps = bytes / 1024.0 / seconds;
        double latencyMs = latencySamples == 0
                ? 0.0 : latencyNanosTotal / (double) latencySamples / 1_000_000.0;
        Snapshot snapshot = new Snapshot(fps, bandwidthKBps, latencyMs, frames);
        windowStartNanos = now;
        frames = 0;
        bytes = 0;
        latencyNanosTotal = 0;
        latencySamples = 0;
        return snapshot;
    }

    /**
     * Xoá toàn bộ số liệu và bắt đầu cửa sổ mới (dùng khi kết nối lại).
     */
    public synchronized void reset() {
        windowStartNanos = System.nanoTime();
        frames = 0;
        bytes = 0;
        latencyNanosTotal = 0;
        latencySamples = 0;
    }
}
