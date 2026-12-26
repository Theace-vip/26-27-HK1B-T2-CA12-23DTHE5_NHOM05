# Phần mềm Truy cập Màn hình Máy tính Từ xa (Remote Desktop Access)

- **Lớp:** 26-27-HK1B-T2-CA12-23DTHE5
- **Nhóm:** NHOM05
- **Ngôn ngữ:** Java 21 (project NetBeans)
- **Repository:** https://github.com/Theace-vip/26-27-HK1B-T2-CA12-23DTHE5_NHOM05

## Giới thiệu

Chương trình gồm 2 phần:

- **Server:** chụp màn hình, nén JPEG, gửi khung hình qua TCP Socket. Nhận sự kiện chuột/bàn phím từ Client và giả lập thao tác trên máy Server.
- **Client:** nhận khung hình, giải nén, hiển thị màn hình Server. Bắt sự kiện chuột/bàn phím và gửi về Server.

Kế hoạch chi tiết: [PLAN.md](PLAN.md).

## Quy trình làm việc nhóm (Git/GitHub)

### 1. Định danh cá nhân

Mỗi thành viên tự cấu hình Git trên máy của mình trước khi commit:

```bash
git config --global user.name "MSSV_HoVaTen"
git config --global user.email "email_sinh_vien@domain"
```

Ví dụ: `2380614494_Nguyễn Thiếu Bảo` / `bao25122005@gmail.com`.

Không dùng máy hoặc tài khoản của người khác để commit. Không commit hộ thành viên khác.

### 2. Quản lý công việc bằng Issue

- Mọi đầu việc phải có Issue trước khi viết code.
- Mỗi Issue assign cho **đúng 1 người** chịu trách nhiệm chính.
- Mỗi Issue có ít nhất 1 Label (`enhancement`, `documentation`, `bug`, ...) và thuộc 1 Milestone (`Tuần 1`, `Tuần 2`, ...).
- Mô tả Pull Request ghi `Closes #<số Issue>` để Issue tự đóng khi merge.

### 3. Nhánh (Branch)

- Nhánh `main` được **bảo vệ**: không push trực tiếp, bắt buộc phải qua Pull Request và có 1 người khác Approve.
- Mỗi Issue làm trên 1 nhánh riêng, tạo từ `main`, đặt tên:

```
feature/<MSSV>-issue-<Số_Issue>-<Tên_ngắn_gọn>
```

Ví dụ: `feature/2380614494-issue-1-giao-thuc-goi-tin`.

- Merge xong thì **giữ lại nhánh** (đã tắt tự xoá nhánh sau merge) để còn đối chiếu ai làm Issue/PR nào.

### 4. Commit

- Theo Conventional Commits: `<loại>: <mô tả ngắn gọn>`.
- Chỉ dùng 4 loại: `feat` (tính năng mới), `fix` (sửa lỗi), `refactor` (tối ưu code), `docs` (tài liệu).
- Ví dụ: `feat: thêm FrameSender gửi khung hình JPEG qua TCP`.
- Chia commit theo từng bước nhỏ; không dồn toàn bộ code vào 1–2 commit ("Big Bang Commit").
- Không commit thư mục `build/`, cấu hình IDE (`.idea/`, `.vscode/`, `nbproject/private/`), file `.jar`, `.zip`, `.class`. Các file này đã được `.gitignore` bỏ qua.

### 5. Pull Request và review chéo

Mỗi nhánh hoàn thành mở 1 Pull Request vào `main`. Mô tả PR phải có:

- `Closes #<số Issue>`
- Đã làm gì?
- Có ảnh hưởng đến module khác không?
- Cách kiểm tra + **ảnh chụp màn hình chứng minh code chạy thành công**.

Quy tắc duyệt:

- Cột phải của PR chọn ít nhất 1 Reviewer là thành viên khác trong nhóm.
- Reviewer vào **Files changed → Review changes → Approve → Submit review**.
- Cấm tự Approve Pull Request của chính mình. PR chỉ merge được khi có ít nhất 1 Approve.

### 6. Quy trình tóm tắt cho một đầu việc

1. Tạo Issue trên GitHub (assign 1 người, gắn Label + Milestone).
2. `git checkout main && git pull` rồi `git checkout -b feature/<MSSV>-issue-<số>-<tên>`.
3. Code và commit từng phần theo Conventional Commits.
4. `git push -u origin <tên nhánh>`.
5. Mở Pull Request vào `main`: ghi mô tả, `Closes #...`, ảnh chụp màn hình; chọn Reviewer.
6. Nhờ thành viên khác kiểm tra và Approve.
7. Merge PR; giữ lại nhánh; cập nhật bảng đóng góp bên dưới.

## Trạng thái dự án (cập nhật 25/12/2026)

- **Đã merge:** Issue #1 (PR #5), #2 (PR #6), #3 (PR #7), #4 (PR #19), #8 (PR #20), #9 (PR #21), #10 (PR #27), #12 (PR #23), #13 (PR #28), #18 (PR #24).
- **Chờ duyệt:** Issue #25 (PR #26 — phân chia lại mã nguồn thành các thư mục).
- **Chờ bổ sung:** Issue #11 (PR #22 mới có `InputController`, còn thiếu `RemoteServer` và `EventReceiver`).
- **Chưa làm:** Issue #14–#17 (xác thực/mã hóa, đồng bộ clipboard, kiểm thử trên 2 máy LAN).
- Trên `main` hiện chạy được Client (nhận, hiển thị khung hình, gửi sự kiện chuột/bàn phím, FPS/độ trễ/băng thông, F11 toàn màn hình, tự kết nối lại). Server **chưa có** lớp khởi động `RemoteServer` nên chưa chạy end-to-end được.

## Thành viên và bảng đóng góp

| MSSV | Họ và Tên | Công việc đã thực hiện | Merge Requests |
|---|---|---|---|
| 2380614494 | Nguyễn Thiếu Bảo | Giao thức gói tin dùng chung; chụp màn hình, nén JPEG, gửi khung hình qua TCP; tài liệu dự án; bỏ qua khung hình trùng lặp; thu nhỏ ảnh theo kích thước Client, tự chỉnh JPEG/FPS, chọn màn hình; phân chia lại thư mục | #5, #6, #7, #19, #23 (chờ duyệt), #24, #26 (chờ duyệt) |
| 2380614548 | Võ Quốc Trí | Giao diện Client, kết nối TCP, nhận và hiển thị khung hình giữ đúng tỷ lệ; bắt sự kiện chuột/bàn phím gửi về Server; FPS/độ trễ/băng thông, F11 toàn màn hình, tự kết nối lại | #20, #21, #27, #28 |
| 23806114788 | Mai Quốc Lợi | Giả lập chuột/bàn phím bằng Robot; Server quản lý kết nối, nhận sự kiện | #22 (chờ bổ sung) |

### Phần đã hoàn thành của Người 1 (Nguyễn Thiếu Bảo - 2380614494)

| Issue | Nội dung | Nhánh | Pull Request | Trạng thái |
|---|---|---|---|---|
| #1 | Giao thức gói tin dùng chung (`Packet`, `PacketType`, `PacketIO`) | `feature/2380614494-issue-1-giao-thuc-goi-tin` | #5 | Đã merge |
| #2 | Chụp màn hình, nén JPEG, gửi khung hình qua TCP | `feature/2380614494-issue-2-chup-man-hinh-gui-khung-hinh` | #6 | Đã merge |
| #3 | Tài liệu dự án (`README.md`, `PLAN.md`) | `feature/2380614494-issue-3-tai-lieu-du-an` | #7 | Đã merge |
| #4 | Bỏ qua khung hình trùng lặp để giảm băng thông | `feature/2380614494-issue-4-bo-qua-khung-trung-lap` | #19 | Đã merge |
| #12 | Nâng cấp Server: thu nhỏ ảnh theo Client, tự chỉnh JPEG/FPS, chọn màn hình, nhiều Client | `feature/2380614494-issue-12-toi-uu-gui-khung-hinh` | #23 | Chờ duyệt |
| #18 | Cập nhật README, bảng đóng góp, kịch bản demo, vấn đáp | `feature/2380614494-issue-18-cap-nhat-readme-demo` | #24 | Đã merge |
| #25 | Phân chia lại mã nguồn thành các thư mục rõ ràng | `feature/2380614494-issue-25-phan-chia-lai-thu-muc` | #26 | Chờ duyệt |

> PR #23 và #26 đã đồng bộ với `main`. Khi `main` thay đổi, Approve cũ có thể bị GitHub tự huỷ; cần duyệt lại ngay trước khi merge (merge #23 trước #26).

## Cấu trúc mã nguồn

```
src/pkg26/pkg27/hk1b/t2/ca12/pkg23dthe5_nhom05/
├── App.java                     # Điểm khởi động chính (mở giao diện Client)
├── common/
│   ├── Packet.java              # Gói tin (loại gói, dữ liệu)
│   ├── PacketType.java          # Mã loại gói tin
│   ├── PacketIO.java            # Ghi/đọc gói tin, đổi số nguyên <-> byte
│   └── ClipboardCodec.java      # Mã hoá/giải mã clipboard UTF-8, giới hạn 64 KB (Issue #15)
├── server/
│   ├── capture/
│   │   └── ScreenCapture.java   # Chụp màn hình bằng Robot (chọn màn hình: PR #23 chờ duyệt)
│   ├── media/
│   │   └── ImageEncoder.java    # Nén JPEG, thu nhỏ ảnh (scaleToFit: PR #23 chờ duyệt)
│   └── network/
│       └── FrameSender.java     # Gửi SCREEN_INFO + FRAME cho một Client (bỏ qua khung trùng: PR #19; tự chỉnh JPEG/FPS: PR #23 — chờ duyệt)
├── client/
│   ├── network/
│   │   ├── RemoteClient.java    # Kết nối TCP
│   │   ├── FrameReceiver.java   # Nhận SCREEN_INFO + FRAME, giải nén JPEG
│   │   ├── EventSender.java     # Gửi sự kiện chuột/bàn phím (Issue #10)
│   │   ├── ClipboardSync.java   # Gửi/yêu cầu clipboard qua TCP (Issue #15)
│   │   └── ConnectionStats.java # Tính FPS, băng thông, độ trễ (Issue #13)
│   └── ui/
│       ├── RemoteClientFrame.java   # Giao diện Swing: nhập IP/cổng, FPS/độ trễ/băng thông, F11 toàn màn hình, tự kết nối lại
│       └── RemoteScreenPanel.java   # Hiển thị khung hình giữ đúng tỷ lệ, bắt sự kiện chuột/bàn phím
└── demo/                        # Chương trình chạy thử: Demo, Issue4Test, Issue12Test
```

- Phần còn thiếu của Issue #11 (`RemoteServer`, `EventReceiver`, `InputController`) sẽ được thêm vào `server/network`, `server/input` (hoặc vị trí nhóm thống nhất khi làm Issue #11).

## Giao thức gói tin

Mỗi gói gồm: `1 byte loại gói` + `4 byte độ dài dữ liệu` + `dữ liệu`.

| Mã | Loại gói | Hướng | Dữ liệu |
|---|---|---|---|
| 1 | `FRAME` | Server -> Client | Ảnh JPEG |
| 2 | `SCREEN_INFO` | Server -> Client | `[chiều rộng, chiều cao]` màn hình gốc của Server |
| 3 | `MOUSE_MOVE` | Client -> Server | `[x, y]` tọa độ trên màn hình Server |
| 4 | `MOUSE_PRESS` | Client -> Server | `[mã nút chuột]` |
| 5 | `MOUSE_RELEASE` | Client -> Server | `[mã nút chuột]` |
| 6 | `MOUSE_WHEEL` | Client -> Server | `[số bước cuộn]` |
| 7 | `KEY_PRESS` | Client -> Server | `[mã phím]` |
| 8 | `KEY_RELEASE` | Client -> Server | `[mã phím]` |
| 9 | `AUTH` | Client -> Server | Mật khẩu (nâng cấp) |
| 10 | `AUTH_RESULT` | Server -> Client | `1` = đúng, `0` = sai (nâng cấp) |
| 11 | `CLIPBOARD_SET` | Client -> Server | Nội dung clipboard của Client (UTF-8, tối đa 64 KB) |
| 12 | `CLIPBOARD_GET` | Client -> Server | Rỗng — yêu cầu lấy clipboard của Server |
| 13 | `CLIPBOARD_DATA` | Server -> Client | Nội dung clipboard của Server (UTF-8, tối đa 64 KB) |

- Mã nút chuột: `1` = trái, `2` = giữa, `3` = phải.
- Mã phím dùng `java.awt.event.KeyEvent` keyCode.
- Clipboard: mã 11–13 do Issue #15 đề xuất (cần nhóm thống nhất). Giới hạn 64 KB (`ClipboardCodec.MAX_CLIPBOARD_BYTES`), mã hoá UTF-8. Phía Server cần xử lý `CLIPBOARD_SET` (đặt clipboard máy Server) và trả lời `CLIPBOARD_GET` bằng `CLIPBOARD_DATA`.
- Cổng mặc định: `12345`.
- Ảnh `FRAME` có thể được thu nhỏ tối đa còn chiều rộng `1280` px (hoặc theo `setTargetSize` của `FrameSender`, PR #23 chờ duyệt). Client vẫn dùng `SCREEN_INFO` (kích thước gốc) để quy đổi tọa độ chuột.

> Không tự ý sửa đổi loại gói hoặc cấu trúc gói trong `common`. Nếu cần thay đổi, báo cả nhóm trước.

## Cách chạy

- Build bằng NetBeans (lớp chính là `App`) hoặc:

```bash
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
```

- Chạy chương trình (mở giao diện Client trên máy Client):

```bash
java -cp build/classes pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.App
```

  Hoặc chạy riêng `RemoteClientFrame`: `java -cp build/classes pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.client.ui.RemoteClientFrame`.

Nhập IP và cổng `12345` của máy Server trên giao diện Client, bấm **Kết nối**.

- Chạy Server (máy được điều khiển): **chưa có** lớp `RemoteServer` trên `main` (Issue #11 đang chờ bổ sung). Khi Issue #11 xong, lệnh sẽ là:

```bash
java -cp build/classes pkg26.pkg27.hk1b.t2.ca12.pkg23dthe5_nhom05.server.network.RemoteServer
```

- Chương trình chạy thử (`Demo`, `Issue4Test`, `Issue12Test`): xem [demo/README.md](demo/README.md).

- Chạy trên 2 máy trong cùng mạng LAN:
  1. Hai máy nối cùng một mạng Wi-Fi/LAN.
  2. Trên máy Server, chạy `ipconfig` (Windows) để lấy địa chỉ IPv4 (ví dụ `192.168.1.10`). Nếu Windows Firewall hỏi, cho phép Java/JDK ở mạng riêng.
  3. Trên máy Client, nhập IP đó và cổng `12345`, bấm **Kết nối**.
  4. Nếu không kết nối được: kiểm tra firewall của máy Server và thử `ping <IP máy Server>` từ máy Client.

## Kiểm thử đã chạy

Chi tiết ở `PLAN.md` mục 12. Tóm tắt: đã chạy thử trên 1 máy (loopback) cho giao thức gói tin, chụp/nén/gửi khung hình, bỏ qua khung trùng lặp, thu nhỏ ảnh, tự chỉnh JPEG/FPS, nhiều Client và chọn màn hình. Chưa kiểm thử thật giữa 2 máy LAN vì Server chưa có `RemoteServer` (Issue #11).

## Kịch bản demo

1. **Chuẩn bị:** build trên cả 2 máy (hoặc 1 máy), kết nối cùng mạng LAN.
2. **Server:** chạy `RemoteServer` trên máy Server (sau khi Issue #11 hoàn thành).
3. **Client:** chạy `RemoteClientFrame`, nhập IP + cổng `12345`, bấm **Kết nối**.
4. **T2 – truyền khung hình:** mở/chuyển cửa sổ trên Server; hình trên Client cập nhật liên tục và giữ đúng tỷ lệ khi kéo giãn cửa sổ Client.
5. **T3–T5 – điều khiển:** di chuyển chuột, click, gõ phím trên Client; kiểm tra chuột/phím trên Server thực hiện đúng (sau khi Issue #10, #11 hoàn thành).
6. **T6 – ngắt kết nối:** bấm **Ngắt kết nối** hoặc đóng cửa sổ Client; Server phải còn chạy và nhận Client mới.
7. **T7 – 2 máy LAN:** lặp các bước trên với 2 máy khác nhau.

## Câu hỏi vấn đáp ngắn

**Người 1 – Nguyễn Thiếu Bảo (Server: gói tin, chụp, nén, gửi)**

- Vì sao dùng JPEG? Vì ảnh nén nhẹ, giải nén nhanh, phù hợp truyền màn hình liên tục; ảnh màn hình có nhiều vùng ít đổi màu nên JPEG cho tỷ lệ nén tốt.
- Vì sao mỗi gói có 1 byte loại + 4 byte độ dài? TCP là luồng byte, không giữ ranh giới gói; có độ dài để bên nhận đọc đúng số byte của gói tiếp theo.
- `SCREEN_INFO` để làm gì? Để Client biết kích thước màn hình gốc, tính tỷ lệ hiển thị và quy đổi tọa độ chuột khi ảnh bị thu nhỏ.
- Bỏ qua khung trùng lặp thế nào? So sánh mảng điểm ảnh của khung mới với khung đã gửi gần nhất; giống hệt thì không nén, không gửi.
- Tự điều chỉnh JPEG/FPS ra sao? Đo thời gian gửi một khung; nếu lâu hơn thời gian cho phép thì giảm chất lượng JPEG (0.5–0.8) và giảm FPS (thấp nhất 5); nếu nhanh thì tăng lại.
- Vì sao không gửi lại `SCREEN_INFO` mỗi khung? Kích thước màn hình ít đổi; chỉ gửi 1 lần khi kết nối để tiết kiệm băng thông.

**Người 2 – Võ Quốc Trí (Client: giao diện, nhận, hiển thị)**

- Vì sao dùng `SwingUtilities.invokeLater`? Thành phần Swing chỉ được cập nhật trên luồng giao diện (EDT); luồng nhận khung hình chạy nền nên phải chuyển cập nhật sang EDT.
- Vì sao dùng `SwingWorker` khi kết nối? Để thao tác kết nối (có thể chờ tới 5 giây) không làm treo giao diện.
- Giữ tỷ lệ ảnh thế nào? Tính `scale = min(panelWidth / imageWidth, panelHeight / imageHeight)`, vẽ ảnh căn giữa theo kích thước đã nhân tỷ lệ.
- Vì sao dùng `BufferedInputStream` / `DataInputStream`? Đọc gói hiệu quả qua bộ đệm; `DataInputStream` đọc đúng kiểu dữ liệu nhị phân.
- Vì sao `RemoteClient` là một đối tượng dùng chung? Một kết nối TCP dùng cho cả luồng nhận khung hình và luồng gửi sự kiện.

**Người 3 – Mai Quốc Lợi (Server: kết nối, nhận sự kiện, giả lập)**

- `Robot` dùng để làm gì? Giả lập chuột/bàn phím ở cấp hệ điều hành (`mouseMove`, `mousePress`, `keyPress`, ...).
- Vì sao kiểm tra tọa độ chuột trong màn hình? Tránh lỗi khi Client gửi tọa độ ngoài vùng màn hình Server.
- Vì sao mỗi Client cần luồng `EventReceiver` riêng? Để đọc sự kiện liên tục, không chặn luồng gửi khung hình và luồng nhận Client mới.
- Xử lý khi Client ngắt đột ngột thế nào? Bắt `EOFException` / `IOException`, đóng socket và dừng các luồng của Client đó; Server vẫn nhận Client mới.
