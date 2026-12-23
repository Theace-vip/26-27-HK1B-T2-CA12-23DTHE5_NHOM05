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

## Thành viên và bảng đóng góp

| MSSV | Họ và Tên | Công việc đã thực hiện | Merge Requests |
|---|---|---|---|
| 2380614494 | Nguyễn Thiếu Bảo | Giao thức gói tin dùng chung; chụp màn hình, nén JPEG, gửi khung hình qua TCP; tự điều chỉnh chất lượng JPEG; thu nhỏ khung hình | #5, #6 |
| 2380614548 | Võ Quốc Trí | Giao diện Client, nhận/hiển thị khung hình, gửi sự kiện chuột/bàn phím | (cập nhật) |
| (cập nhật) | (Thành viên 3) | Server quản lý kết nối, nhận sự kiện, giả lập chuột/bàn phím | (cập nhật) |

> Hai thành viên còn lại cập nhật MSSV, họ tên và các Pull Request đã thực hiện khi làm xong phần của mình.

### Phần đã hoàn thành của Người 1 (Nguyễn Thiếu Bảo - 2380614494)

| Issue | Nội dung | Nhánh | Pull Request | Trạng thái |
|---|---|---|---|---|
| #1 | Giao thức gói tin dùng chung (`Packet`, `PacketType`, `PacketIO`) | `feature/2380614494-issue-1-giao-thuc-goi-tin` | #5 | Đã merge |
| #2 | Chụp màn hình, nén JPEG, gửi khung hình qua TCP | `feature/2380614494-issue-2-chup-man-hinh-gui-khung-hinh` | #6 | Chờ duyệt |
| #3 | Tài liệu dự án (`README.md`, `PLAN.md`) | `feature/2380614494-issue-3-tai-lieu-du-an` | #7 | Chờ duyệt |
| #4 | Bỏ qua khung hình trùng lặp để giảm băng thông | `feature/2380614494-issue-4-bo-qua-khung-trung-lap` | #19 | Chờ duyệt |
| #12 | Nâng cấp Server: scale ảnh, chỉnh JPEG/FPS theo mạng, nhiều Client | - | - | Tuần 3 |
| #18 | Cập nhật README, bảng đóng góp, kịch bản demo, vấn đáp | - | - | Tuần 4 |

- Issue #2 và #4 dùng chung file `server/FrameSender.java` (nhánh #4 tạo từ nhánh #2), nên merge PR #6 trước PR #19.

## Cấu trúc mã nguồn

```
src/pkg26/pkg27/hk1b/t2/ca12/pkg23dthe5_nhom05/
├── common/
│   ├── Packet.java          # Gói tin (loại gói, dữ liệu)
│   ├── PacketType.java      # Mã loại gói tin
│   └── PacketIO.java        # Ghi/đọc gói tin, đổi số nguyên <-> byte
├── server/
│   ├── ScreenCapture.java   # Chụp màn hình bằng Robot
│   ├── ImageEncoder.java    # Nén JPEG, thu nhỏ ảnh
│   ├── FrameSender.java     # Luồng gửi SCREEN_INFO + FRAME cho một Client
│   ├── RemoteServer.java    # (kế hoạch) ServerSocket, quản lý kết nối
│   ├── EventReceiver.java   # (kế hoạch) Nhận sự kiện chuột/bàn phím
│   └── InputController.java # (kế hoạch) Giả lập chuột/bàn phím bằng Robot
├── client/                  # (kế hoạch)
│   ├── RemoteClientFrame.java # Giao diện Swing
│   ├── RemoteClient.java    # Kết nối TCP
│   ├── FrameReceiver.java   # Nhận khung hình
│   ├── RemoteScreenPanel.java # Hiển thị khung hình
│   └── EventSender.java     # Gửi sự kiện chuột/bàn phím
└── HK1BT2CA1223DTHE5_NHOM05.java
```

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

- Mã nút chuột: `1` = trái, `2` = giữa, `3` = phải.
- Mã phím dùng `java.awt.event.KeyEvent` keyCode.
- Cổng mặc định: `12345`.
- Ảnh `FRAME` có thể được thu nhỏ tối đa còn chiều rộng `1280` px. Client vẫn dùng `SCREEN_INFO` (kích thước gốc) để quy đổi tọa độ chuột.

> Không tự ý sửa đổi loại gói hoặc cấu trúc gói trong `common`. Nếu cần thay đổi, báo cả nhóm trước.

## Cách chạy (sau khi hoàn thiện)

- Build bằng NetBeans hoặc:

```bash
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
```

- Chạy `RemoteServer` trên máy Server (máy được điều khiển).
- Chạy `RemoteClientFrame` trên máy Client, nhập IP và cổng `12345` của máy Server.
