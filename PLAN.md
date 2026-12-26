# KẾ HOẠCH DỰ ÁN: PHẦN MỀM TRUY CẬP MÀN HÌNH TỪ XA (REMOTE DESKTOP)

- **Lớp:** 26-27-HK1B-T2-CA12-23DTHE5
- **Nhóm:** NHOM05
- **Repository:** https://github.com/Theace-vip/26-27-HK1B-T2-CA12-23DTHE5_NHOM05
- **Ngôn ngữ:** Java (project NetBeans hiện có)
- **Phạm vi kế hoạch:** 3 tuần thực hiện + 1 tuần đóng gói, demo

---

## 1. Mục tiêu dự án

Xây dựng chương trình gồm **Server** và **Client**:

- Server chụp màn hình, nén khung hình, gửi qua TCP Socket cho Client.
- Client nhận, giải nén và hiển thị màn hình Server.
- Client bắt sự kiện chuột/bàn phím và gửi ngược về Server.
- Server nhận sự kiện và giả lập thao tác chuột/bàn phím trên máy Server.

**Kết quả cuối cùng:** người dùng ngồi ở máy Client điều khiển được máy Server trong mạng LAN, hình ảnh cập nhật liên tục với độ trễ thấp.

---

## 2. Yêu cầu

### 2.1. Yêu cầu bắt buộc (base)

| Mã | Yêu cầu | Mức độ |
|---|---|---|
| R1 | Server chụp khung hình màn hình liên tục bằng `java.awt.Robot` | Bắt buộc |
| R2 | Server nén khung hình trước khi gửi (JPEG, hoặc GZIP) | Bắt buộc |
| R3 | Server truyền khung hình đã nén qua TCP Socket với tốc độ cao | Bắt buộc |
| R4 | Client kết nối TCP, nhận khung hình, giải nén và hiển thị lên giao diện | Bắt buộc |
| R5 | Client bắt sự kiện chuột và bàn phím, gửi về Server qua TCP | Bắt buộc |
| R6 | Server nhận sự kiện và giả lập chuột/bàn phím trên máy Server | Bắt buộc |
| R7 | Server và Client chạy độc lập, điều khiển được trong LAN hoặc trên cùng 1 máy | Bắt buộc |

### 2.2. Yêu cầu nâng cấp (làm sau khi xong base)

| Mã | Yêu cầu | Độ ưu tiên |
|---|---|---|
| A1 | Giảm kích thước ảnh (scale) theo kích thước cửa sổ Client | Cao |
| A2 | Điều chỉnh chất lượng JPEG và FPS theo tốc độ mạng | Cao |
| A3 | Chỉ gửi vùng thay đổi (delta frame) để giảm dữ liệu | Trung bình |
| A4 | Hiển thị FPS, độ trễ, băng thông trên Client | Cao |
| A5 | Chế độ toàn màn hình, cuộn chuột, phím tổ hợp (Ctrl, Alt, Shift) | Cao |
| A6 | Tự kết nối lại khi mất mạng | Trung bình |
| A7 | Xác thực bằng mật khẩu/PIN | Cao |
| A8 | Mã hóa kết nối bằng TLS | Trung bình |
| A9 | Chọn nhiều màn hình, nhiều Client cùng lúc | Thấp |
| A10 | Đồng bộ clipboard | Thấp |

### 2.3. Yêu cầu phi chức năng

- Độ trễ hiển thị trong LAN khoảng dưới 200–300 ms.
- Tốc độ hiển thị tối thiểu 15 FPS trong LAN (mục tiêu 20–30 FPS).
- Không mở kết nối mới cho mỗi khung hình; dùng lại 1 kết nối TCP.
- Chương trình không bị treo khi Client ngắt kết nối.
- Không commit thư mục build, file binary lớn, cấu hình cá nhân.

---

## 3. Kiến trúc hệ thống

```
MÁY SERVER                                         MÁY CLIENT
+---------------------------+                      +---------------------------+
| ScreenCapture (Robot)     |                      | RemoteScreenPanel         |
|      -> ImageEncoder(JPEG)|                      |      ^                    |
|      -> FrameSender ------+--- TCP Socket -------+--> FrameReceiver          |
|          (luồng gửi)      |    gói FRAME         |                           |
|                           |                      | Mouse/Key Listeners       |
| EventReceiver <-----------+--- TCP Socket -------+--- EventSender            |
|      -> InputController   |    gói EVENT         |    (luồng gửi sự kiện)    |
|      -> Robot (chuột/phím)|                      |                           |
+---------------------------+                      +---------------------------+
```

- Mỗi Client có **1 kết nối TCP** và **2 luồng trên Server**:
  - Luồng gửi khung hình (`FrameSender`).
  - Luồng nhận sự kiện (`EventReceiver`).
- Client có **1 luồng nhận khung hình** (`FrameReceiver`) và luồng giao diện Swing.
- Giao diện Client chạy trên luồng riêng, cập nhật ảnh bằng `SwingUtilities.invokeLater`.

---

## 4. Giao thức truyền dữ liệu (thống nhất trước khi code)

### 4.1. Cấu trúc gói tin

Mọi gói tin có dạng:

```
+-----------+----------------+---------------------------+
| 1 byte    | 4 byte (int)   | N byte                    |
| Loại gói  | Độ dài dữ liệu | Dữ liệu                  |
+-----------+----------------+---------------------------+
```

- Dùng `DataOutputStream` / `DataInputStream` để ghi và đọc.
- Thứ tự byte: mặc định của Java (`writeInt`, `readInt`).

### 4.2. Loại gói tin

| Mã | Tên | Hướng | Dữ liệu |
|---|---|---|---|
| 1 | `FRAME` | Server -> Client | Byte ảnh JPEG |
| 2 | `SCREEN_INFO` | Server -> Client | 4 byte chiều rộng + 4 byte chiều cao màn hình gốc |
| 3 | `MOUSE_MOVE` | Client -> Server | 4 byte x + 4 byte y (tọa độ trên màn hình Server) |
| 4 | `MOUSE_PRESS` | Client -> Server | 1 byte nút chuột (1 = trái, 2 = giữa, 3 = phải) |
| 5 | `MOUSE_RELEASE` | Client -> Server | 1 byte nút chuột |
| 6 | `MOUSE_WHEEL` | Client -> Server | 4 byte số bước cuộn |
| 7 | `KEY_PRESS` | Client -> Server | 4 byte mã phím (KeyEvent keyCode) |
| 8 | `KEY_RELEASE` | Client -> Server | 4 byte mã phím |
| 9 | `AUTH` | Client -> Server | Chuỗi mật khẩu (chỉ dùng cho A7) |
| 10 | `AUTH_RESULT` | Server -> Client | 1 byte (1 = đúng, 0 = sai) |
| 11 | `CLIPBOARD_SET` | Client -> Server | Nội dung clipboard của Client (UTF-8, tối đa 64 KB) — đề xuất Issue #15 |
| 12 | `CLIPBOARD_GET` | Client -> Server | Rỗng — yêu cầu lấy clipboard của Server — đề xuất Issue #15 |
| 13 | `CLIPBOARD_DATA` | Server -> Client | Nội dung clipboard của Server (UTF-8, tối đa 64 KB) — đề xuất Issue #15 |

### 4.3. Quy ước tọa độ

- Server gửi `SCREEN_INFO` ngay khi Client kết nối.
- Client nhận ảnh, biết màn hình Server có kích thước `(screenW, screenH)`.
- Ảnh hiển thị trên Client có thể bị thu nhỏ/phóng to theo cửa sổ.
- Khi chuột ở vị trí `(panelX, panelY)` trên khung vẽ, Client đổi sang tọa độ Server:

```
x = panelX * screenW / panelWidth
y = panelY * screenH / panelHeight
```

- Tọa độ gửi đi phải nằm trong khoảng `0..screenW-1` và `0..screenH-1`.

### 4.4. Cấu hình kết nối

- Cổng mặc định: `12345` (có thể sửa trong giao diện Client).
- Client nhập địa chỉ IP và cổng của Server.

---

## 5. Cấu trúc thư mục dự kiến

```
26-27-HK1B-T2-CA12-23DTHE5_NHOM05/
├── README.md, PLAN.md         // Tài liệu dự án
├── build.xml, nbproject/      // Project NetBeans (lớp chính: App)
├── demo/                      // Chương trình chạy thử: Demo, Issue4Test, Issue12Test
└── src/pkg26/pkg27/hk1b/t2/ca12/pkg23dthe5_nhom05/
    ├── App.java               // Điểm khởi động chính (mở giao diện Client)
    ├── common/
    │   ├── Packet.java        // Gói tin (loại gói, dữ liệu)
    │   ├── PacketType.java    // Hằng số loại gói
    │   └── PacketIO.java      // Hàm ghi/đọc gói tin
    ├── server/
    │   ├── capture/
    │   │   └── ScreenCapture.java // Chụp màn hình bằng Robot
    │   ├── media/
    │   │   └── ImageEncoder.java  // Nén JPEG
    │   └── network/
    │       └── FrameSender.java   // Gửi khung hình
    │       // (Issue #11) RemoteServer, EventReceiver, InputController
    └── client/
        ├── network/
        │   ├── RemoteClient.java  // Kết nối TCP
        │   └── FrameReceiver.java // Nhận khung hình
        └── ui/
            ├── RemoteClientFrame.java  // Giao diện Swing
            └── RemoteScreenPanel.java  // Hiển thị khung hình
```

- Tên package có thể giữ như project NetBeans hiện tại.
- Lớp `common` do **Người 1** tạo trước trong Tuần 1 để cả nhóm dùng chung.

---

## 6. Phân công 3 công việc cho 3 người

### Người 1 — Server: chụp, nén, gửi khung hình

**Phần base (bắt buộc):**

1. Tạo package `common`: `PacketType`, `PacketIO` (ghi/đọc gói tin). Viết ví dụ kiểm tra nhanh.
2. `ScreenCapture`: dùng `Robot.createScreenCapture` lấy ảnh toàn màn hình chính.
3. `ImageEncoder`: nén `BufferedImage` thành byte JPEG bằng `ImageIO.write`, dùng `ByteArrayOutputStream`.
4. `FrameSender`:
   - Vòng lặp: chụp -> nén -> gửi `FRAME` -> nghỉ để giới hạn FPS (mục tiêu 20–30 FPS).
   - Gửi bằng `DataOutputStream` trên `BufferedOutputStream`, gọi `flush()` sau mỗi khung.
   - Bật `socket.setTcpNoDelay(true)`.
   - Gửi `SCREEN_INFO` ngay khi kết nối.
   - Dừng luồng an toàn khi Client ngắt kết nối.

**Phần nâng cấp:**

- A1: scale ảnh theo kích thước Client gửi lên.
- A2: điều chỉnh chất lượng JPEG (0.5–0.8) và FPS theo thời gian gửi mỗi khung.
- A3: chỉ gửi vùng thay đổi (delta frame).
- A9: chọn màn hình; hỗ trợ nhiều Client cùng lúc.

**Đầu ra:** Client demo (có thể là chương trình test) nhận được ảnh JPEG màn hình Server liên tục.

---

### Người 2 — Client: nhận, hiển thị, bắt sự kiện

**Phần base (bắt buộc):**

1. Giao diện Swing: ô nhập IP, cổng; nút Kết nối/Ngắt kết nối; vùng hiển thị màn hình; dòng trạng thái.
2. `RemoteClient`: mở `Socket` tới Server.
3. `FrameReceiver`: đọc `SCREEN_INFO` và `FRAME`, giải nén JPEG bằng `ImageIO.read`, cập nhật ảnh lên giao diện bằng `SwingUtilities.invokeLater`.
4. `RemoteScreenPanel`: vẽ ảnh giữ đúng tỷ lệ 16:9 (hoặc tỷ lệ màn hình Server).
5. Bắt sự kiện trên khung vẽ:
   - `MouseMotionListener` -> `MOUSE_MOVE`.
   - `MouseListener` -> `MOUSE_PRESS`, `MOUSE_RELEASE`.
   - `KeyListener` -> `KEY_PRESS`, `KEY_RELEASE` (cho panel nhận focus).
6. Quy đổi tọa độ chuột từ khung vẽ sang tọa độ màn hình Server (mục 4.3).
7. `EventSender`: gửi gói sự kiện qua TCP, dùng chung kết nối với luồng nhận.

**Phần nâng cấp:**

- A4: hiển thị FPS, độ trễ, băng thông.
- A5: toàn màn hình (F11), cuộn chuột (`MOUSE_WHEEL`), phím tổ hợp.
- A6: tự kết nối lại khi mất mạng.
- A10: gửi/nhận clipboard.

**Đầu ra:** Cửa sổ Client hiển thị màn hình Server; thao tác chuột/phím trên Client tạo ra gói sự kiện gửi đi.

---

### Người 3 — Server: nhận sự kiện, giả lập, quản lý kết nối

**Phần base (bắt buộc):**

1. `RemoteServer`: mở `ServerSocket` ở cổng `12345`, chấp nhận Client, mỗi Client có luồng xử lý riêng.
2. Ghép `FrameSender` và `EventReceiver` cho mỗi kết nối; dọn tài nguyên khi Client ngắt.
3. `EventReceiver`: đọc gói sự kiện, chuyển cho `InputController`.
4. `InputController`: dùng `Robot` thực hiện:
   - `MOUSE_MOVE` -> `mouseMove`.
   - `MOUSE_PRESS` / `MOUSE_RELEASE` -> `mousePress` / `mouseRelease` đúng nút.
   - `KEY_PRESS` / `KEY_RELEASE` -> `keyPress` / `keyRelease`.
   - `MOUSE_WHEEL` -> `mouseWheel` (có thể làm sớm).
5. Kiểm tra dữ liệu đầu vào: tọa độ hợp lệ, mã nút hợp lệ, bỏ qua gói lạ.
6. Xử lý ngoại lệ: Client ngắt đột ngột không làm Server dừng.

**Phần nâng cấp:**

- A7: xác thực mật khẩu/PIN bằng gói `AUTH` / `AUTH_RESULT`.
- A8: TLS bằng `SSLServerSocket` và chứng chỉ tự ký.
- Giới hạn 1 Client được điều khiển tại một thời điểm.
- Ghi log kết nối và sự kiện.
- A9: hỗ trợ nhiều Client.

**Đầu ra:** Khi nhận gói sự kiện, chuột/bàn phím trên máy Server thực hiện đúng thao tác.

---

## 7. Tiến độ theo tuần

| Tuần | Người 1 | Người 2 | Người 3 | Mốc kiểm tra |
|---|---|---|---|---|
| **Tuần 1** | Tạo `common`; `ScreenCapture`, `ImageEncoder`, `FrameSender` | Giao diện Client; `RemoteClient`; `FrameReceiver` hiển thị ảnh (test bằng ảnh mẫu) | `RemoteServer`; `EventReceiver`; `InputController` với Robot | Ghép được: Client thấy màn hình Server |
| **Tuần 2** | Hoàn thiện gửi ổn định, xử lý ngắt kết nối | Bắt sự kiện chuột/phím, quy đổi tọa độ, gửi về Server | Nhận sự kiện, giả lập chuột/phím, sửa lỗi | Chạy end-to-end: điều khiển được chuột/phím |
| **Tuần 3** | Nâng cấp A1, A2 (scale, FPS, chất lượng) | Nâng cấp A4, A5, A6 (FPS, toàn màn hình, reconnect) | Nâng cấp A7, A8 (PIN, TLS), log | Kiểm thử trên 2 máy LAN |
| **Tuần 4** | Hỗ trợ ghép code, sửa lỗi | Hỗ trợ ghép code, sửa lỗi | Hỗ trợ ghép code, sửa lỗi | Cập nhật README, bảng đóng góp, demo và vấn đáp |

**Mốc bắt buộc cuối Tuần 2:** toàn bộ yêu cầu base R1–R7 phải chạy được. Không làm nâng cấp khi base chưa xong.

---

## 8. Tiêu chí nghiệm thu và kịch bản kiểm thử

| Mã | Kịch bản | Kết quả mong đợi |
|---|---|---|
| T1 | Client kết nối tới Server | Client hiện màn hình Server trong vòng 2 giây |
| T2 | Cửa sổ trên Server thay đổi liên tục | Hình trên Client cập nhật, đạt từ 15 FPS trở lên trong LAN |
| T3 | Di chuyển chuột trên Client | Con trỏ trên máy Server di chuyển đúng vị trí tương ứng |
| T4 | Click trái, click phải trên Client | Máy Server thực hiện click đúng nút, đúng vị trí |
| T5 | Gõ phím trên Client | Máy Server nhận đúng ký tự/phím |
| T6 | Ngắt kết nối giữa chừng | Server không treo, sẵn sàng nhận Client mới |
| T7 | Chạy giữa 2 máy trong LAN | Hình ảnh và điều khiển hoạt động |
| T8 | Nhập sai mật khẩu/PIN (nâng cấp) | Server từ chối, Client báo lỗi |
| T9 | Rút mạng tạm thời (nâng cấp) | Client tự kết nối lại khi có mạng |

---

## 9. Rủi ro và cách xử lý

| Rủi ro | Cách xử lý |
|---|---|
| Khung hình gửi quá lớn, mạng chậm | Dùng JPEG chất lượng 0.6–0.7; scale ảnh theo Client; giảm FPS |
| Sự kiện phím không khớp giữa Client và Server | Cả hai dùng `java.awt.event.KeyEvent` keyCode và gửi kèm mã phím; kiểm thử với chữ thường, chữ hoa, phím chức năng |
| Lệch tọa độ chuột do ảnh bị thu nhỏ | Quy đổi theo tỷ lệ panel và `SCREEN_INFO`; giới hạn tọa độ trong màn hình |
| 3 người chưa thống nhất giao thức | Hoàn thành `common` trong Tuần 1; không tự ý đổi loại gói khi chưa báo nhóm |
| Lỗi khi Client ngắt đột ngột | Bắt `EOFException`, `IOException`; đóng socket trong `finally`; dừng luồng sạch |
| Commit dồn cục trước hạn (vi phạm quy trình) | Chia Issue nhỏ, commit mỗi ngày, tạo Pull Request đều đặn |

---

## 10. Quy trình Git/GitHub áp dụng

### 10.1. Định danh cá nhân

Mỗi thành viên tự cấu hình trên máy mình, khớp danh sách lớp:

```bash
git config --global user.name "<MSSV>_<HoVaTen>"
git config --global user.email "<email_sinh_vien>"
```

Ví dụ của nhóm trưởng Nguyễn Thiếu Bảo:

```bash
git config --global user.name "2380614494_Nguyễn Thiếu Bảo"
git config --global user.email "bao25122005@gmail.com"
```

Không dùng máy/tài khoản của người khác để commit. Không commit hộ cả nhóm.

### 10.2. Issue, nhãn, milestone

- Mỗi đầu việc nhỏ là 1 Issue, gán cho đúng **1 người**.
- Nhãn dùng: `enhancement`, `documentation`, `bug` (các nhãn có sẵn của GitHub).
- Milestone: `Tuần 1`, `Tuần 2`, `Tuần 3`, `Tuần 4` (đã tạo).
- Danh sách Issue (số Issue là số thật trên GitHub):

| Issue | Nội dung | Người làm | Nhãn | Milestone | Trạng thái |
|---|---|---|---|---|---|
| #1 | Thiết kế giao thức gói tin dùng chung cho Server và Client (`Packet`, `PacketType`, `PacketIO`) | Nguyễn Thiếu Bảo | enhancement | Tuần 1 | Đã xong (PR #5) |
| #2 | Chụp màn hình, nén JPEG và gửi khung hình qua TCP | Nguyễn Thiếu Bảo | enhancement | Tuần 1 | Đã xong (PR #6) |
| #3 | Viết tài liệu dự án: `PLAN.md` và `README.md` | Nguyễn Thiếu Bảo | documentation | Tuần 1 | Đã xong (PR #7) |
| #4 | Nâng cấp Server: bỏ qua khung hình trùng lặp để giảm băng thông | Nguyễn Thiếu Bảo | enhancement | Tuần 2 | Đã xong (PR #19) |
| #8 | Client: tạo giao diện và kết nối TCP tới Server | Võ Quốc Trí | enhancement | Tuần 2 | Đã xong (PR #20) |
| #9 | Client: nhận và hiển thị khung hình màn hình Server | Võ Quốc Trí | enhancement | Tuần 2 | Đã xong (PR #21) |
| #10 | Client: bắt sự kiện chuột/bàn phím và gửi về Server | Võ Quốc Trí | enhancement | Tuần 2 | Đã xong (PR #27) |
| #11 | Server: quản lý kết nối, nhận sự kiện và giả lập chuột/bàn phím | Mai Quốc Lợi (23806114788) | enhancement | Tuần 2 | Chờ bổ sung (PR #22 mới có `InputController`, thiếu `RemoteServer` và `EventReceiver`) |
| #12 | Nâng cấp Server: scale ảnh, chỉnh JPEG/FPS theo mạng và hỗ trợ nhiều Client | Nguyễn Thiếu Bảo | enhancement | Tuần 3 | Chờ duyệt (PR #23) |
| #13 | Nâng cấp Client: hiển thị FPS/độ trễ, toàn màn hình và tự kết nối lại | Võ Quốc Trí | enhancement | Tuần 3 | Đã xong (PR #28) |
| #14 | Nâng cấp Server: xác thực mật khẩu/PIN, mã hóa TLS và ghi log kết nối | Mai Quốc Lợi (23806114788) | enhancement | Tuần 3 | Chưa làm |
| #15 | Nâng cấp Client: đồng bộ clipboard giữa Client và Server | Võ Quốc Trí | enhancement | Tuần 3 | Chưa làm |
| #16 | Kiểm thử end-to-end trên 2 máy LAN (phía Client) và sửa lỗi | Võ Quốc Trí | enhancement | Tuần 4 | Chưa làm |
| #17 | Kiểm thử end-to-end trên 2 máy LAN (phía Server) và sửa lỗi | Mai Quốc Lợi (23806114788) | enhancement | Tuần 4 | Chưa làm |
| #18 | Cập nhật README, bảng đóng góp, kịch bản demo và vấn đáp | Nguyễn Thiếu Bảo | documentation | Tuần 4 | Đã xong (PR #24) |
| #25 | Phân chia lại mã nguồn thành các thư mục rõ ràng | Nguyễn Thiếu Bảo | enhancement | Tuần 4 | Chờ duyệt (PR #26) |

### 10.3. Nhánh và commit

- Nhánh chính `main` được bảo vệ, không push trực tiếp.
- Tạo nhánh từ `main` theo mẫu:

```
feature/<MSSV>-issue-<Số_Issue>-<Tên_ngắn_gọn>
```

Ví dụ:

```
feature/2380614494-issue-2-chup-man-hinh-gui-khung-hinh
```

- Commit theo Conventional Commits, chỉ dùng loại `feat`, `fix`, `refactor`, `docs`:

```
feat: thêm FrameSender gửi ảnh JPEG qua TCP
fix: lỗi lệch tọa độ chuột khi thu nhỏ cửa sổ
```

- Không commit `build/`, `nbproject/private/`, `.idea/`, `.vscode/`, file `.jar`, `.zip`, `.class`.

### 10.4. Pull Request và review chéo

- Mỗi nhánh hoàn thành mở 1 Pull Request vào `main`.
- Mô tả PR phải có: đã làm gì, ảnh hưởng module khác không, ảnh chụp màn hình chứng minh chạy được.
- Cần ít nhất **1 thành viên khác** review, nhận xét và Approve.
- Không tự tạo PR rồi tự Approve cho chính mình.
- Phân công review đề xuất: Người 1 review PR của Người 2; Người 2 review PR của Người 3; Người 3 review PR của Người 1.

### 10.5. README và bảng đóng góp

Cập nhật `README.md` ở thư mục gốc, có bảng:

| MSSV | Họ và Tên | Công việc đã thực hiện | Merge Requests |
|---|---|---|---|
| 2380614494 | Nguyễn Thiếu Bảo | Giao thức gói tin dùng chung; chụp màn hình, nén JPEG, gửi khung hình qua TCP; tài liệu dự án; bỏ qua khung hình trùng lặp; thu nhỏ ảnh theo Client, tự chỉnh JPEG/FPS, chọn màn hình; phân chia lại thư mục | #5, #6, #7, #19, #23 (chờ duyệt), #24, #26 (chờ duyệt) |
| 2380614548 | Võ Quốc Trí | Giao diện Client, kết nối TCP, nhận và hiển thị khung hình giữ đúng tỷ lệ; bắt sự kiện chuột/bàn phím gửi về Server; FPS/độ trễ/băng thông, F11 toàn màn hình, tự kết nối lại | #20, #21, #27, #28 |
| 23806114788 | Mai Quốc Lợi | Giả lập chuột/bàn phím bằng Robot; Server quản lý kết nối, nhận sự kiện | #22 (chờ bổ sung) |

---

## 11. Đồng thuận nội bộ cần chốt trước khi code

Cả 3 người xác nhận các điểm sau trong Tuần 1:

1. Cổng mặc định `12345`; cấu trúc gói tin theo mục 4.1.
2. Mã loại gói tin theo bảng mục 4.2.
3. Dùng JPEG cho phần base (GZIP chỉ thêm nếu còn thời gian và có lý do).
4. Tên lớp và package theo mục 5.
5. Người 1 tạo `common` và thông báo cho nhóm trước khi Người 2, Người 3 dùng.
6. Mỗi người ghi rõ đã làm gì khi mở Pull Request để đối chiếu bảng đóng góp.

---

## 12. Kết quả kiểm thử và trạng thái thực tế (cập nhật 25/12/2026)

### 12.1. Kiểm thử đã chạy (trên 1 máy, loopback)

| Mã | Nội dung | Cách chạy | Kết quả |
|---|---|---|---|
| — | Giao thức gói tin (`Packet`, `PacketIO`, `PacketType`) | `Demo` (Issue #1) | OK: ghi/đọc gói, số nguyên |
| T1 (một phần) | Server gửi `SCREEN_INFO` + `FRAME`, Client nhận ảnh JPEG | `Demo` / `Issue4Test` / `Issue12Test` | OK trên loopback |
| T2 (một phần) | Bỏ qua khung trùng lặp (Issue #4) | `Issue4Test`: màn hình tĩnh 1,2 s → 1 khung; đổi màu → gửi khung mới; tắt bỏ qua → gửi liên tục | `ISSUE4_OK` |
| T2 (một phần) | Thu nhỏ ảnh, tự chỉnh JPEG 0.5–0.8 và FPS, nhiều Client, chọn màn hình (Issue #12) | `Issue12Test`: 640×360 → 320×180 (1590 bytes so với 4328 bytes); mạng chậm fps=21, JPEG=0.52 → mạng tốt fps=30, JPEG=0.8; 3 Client cùng lúc 232 ms | `ISSUE12_OK` |
| T1, T2 | Client nhận và hiển thị khung hình giữ tỷ lệ (Issue #9) | `FrameReceiver` + `RemoteScreenPanel` với Server giả (ảnh 320×180; khung 800×600 vẽ 800×450, khung 300×300 vẽ 300×169) | `ISSUE9_OK` |
| T3–T5 | Điều khiển chuột/bàn phím | Client đã bắt sự kiện và gửi gói đúng giao thức (PR #27) | Chờ Issue #11 (Server nhận sự kiện) |
| T6 | Ngắt kết nối giữa chừng | một phần: Server giả đóng kết nối, Client báo "Server đã đóng kết nối" | OK ở phía Client |
| T7 | Chạy giữa 2 máy LAN | chưa chạy | Chờ `RemoteServer` (Issue #11) |
| T8, T9 | Sai mật khẩu, rút mạng | chưa làm | Nâng cấp A7, A6 chưa thực hiện |

> Ghi chú: `Demo`, `Issue4Test`, `Issue12Test` là chương trình chạy thử đặt trong thư mục `demo/` (PR #26); trước đây để trong `build/demo/` (không commit vì `build/` nằm trong `.gitignore`).

### 12.2. Trạng thái thực tế trên `main`

- Đã merge: Issue #1 (PR #5), #2 (PR #6), #3 (PR #7), #4 (PR #19), #8 (PR #20), #9 (PR #21), #10 (PR #27), #12 (PR #23), #13 (PR #28), #18 (PR #24).
- Chờ duyệt: Issue #25 (PR #26 — phân chia lại mã nguồn thành các thư mục).
- Chờ bổ sung: Issue #11 (PR #22 mới có `InputController`, thiếu `RemoteServer` và `EventReceiver`).
- Chưa làm: Issue #14–#17.
- Trên `main` chạy được Client (nhận, hiển thị khung hình, gửi sự kiện chuột/bàn phím, FPS/độ trễ/băng thông, F11 toàn màn hình, tự kết nối lại); Server chưa có `RemoteServer` nên chưa chạy end-to-end.
