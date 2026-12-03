<div align="center">

# SilentVoix

**Ứng dụng Android giúp người không nói được giao tiếp với người xung quanh:<br>cử chỉ tay thành lời nói, chữ thành giọng nói, giọng nói thành chữ.**

[![CI](https://github.com/NT101-lc/SilentVoixApp/actions/workflows/ci.yml/badge.svg)](https://github.com/NT101-lc/SilentVoixApp/actions/workflows/ci.yml)
![Nền tảng](https://img.shields.io/badge/n%E1%BB%81n%20t%E1%BA%A3ng-Android%207.0%2B-3DDC84?logo=android&logoColor=white)
![Ngôn ngữ](https://img.shields.io/badge/giao%20di%E1%BB%87n-Ti%E1%BA%BFng%20Vi%E1%BB%87t-DA251D)
[![Máy chủ](https://img.shields.io/badge/m%C3%A1y%20ch%E1%BB%A7-Render-46E3B7?logo=render&logoColor=white)](https://silentvoixapp.onrender.com/api/v1/health)

<img src="docs/screenshots/home.png" width="200" alt="Màn hình Trang chủ">&nbsp;
<img src="docs/screenshots/translate_live.png" width="200" alt="Màn hình Dịch cử chỉ tay">&nbsp;
<img src="docs/screenshots/speak.png" width="200" alt="Màn hình Nói bằng chữ">

</div>

---

## Mục lục

- [Vấn đề](#vấn-đề)
- [SilentVoix làm gì](#silentvoix-làm-gì)
- [Tính năng hiện có](#tính-năng-hiện-có)
- [Kết quả đạt được](#kết-quả-đạt-được)
- [Hình ảnh ứng dụng](#hình-ảnh-ứng-dụng)
- [Quyền riêng tư](#quyền-riêng-tư)
- [Kiến trúc hệ thống](#kiến-trúc-hệ-thống)
- [Hạn chế hiện tại và hướng phát triển](#hạn-chế-hiện-tại-và-hướng-phát-triển)
- [Dành cho nhà phát triển](#dành-cho-nhà-phát-triển)

## Vấn đề

Người không nói được, như người khiếm thính, người mất giọng sau bệnh hoặc phẫu thuật, hay người
bệnh nằm một chỗ, thường phải giao tiếp bằng cử chỉ hoặc viết ra giấy. Người đối diện như người
nhà, bác sĩ hay nhân viên bán hàng thường không hiểu ký hiệu tay. Cuộc trò chuyện vì thế chậm,
dễ hiểu nhầm, và rất khó trong lúc khẩn cấp.

## SilentVoix làm gì

SilentVoix biến chiếc điện thoại Android thành "người phiên dịch" đi cùng người dùng, theo cả hai
chiều:

| Chiều giao tiếp | Cách SilentVoix giúp |
|---|---|
| **Người dùng → người đối diện** | Làm cử chỉ tay trước camera, hoặc gõ / chọn một câu có sẵn. Điện thoại **đọc to** câu đó bằng giọng tiếng Việt và **hiện chữ cỡ lớn** cho người đối diện xem. |
| **Người đối diện → người dùng** | Người đối diện chỉ cần nói. Điện thoại **chuyển lời nói thành chữ** ngay trên màn hình để người dùng đọc. |

Toàn bộ phần nhận diện cử chỉ, đọc to và nghe nói đều **chạy ngay trên điện thoại**. Hình ảnh từ
camera và giọng nói không được gửi đi đâu cả.

## Tính năng hiện có

### 🖐️ Dịch cử chỉ tay thành lời nói
- Mở camera, đưa tay vào khung hình. Ứng dụng vẽ **khung xương bàn tay** lên hình để người dùng biết
  máy đang "thấy" tay mình.
- Nhận ra **7 cử chỉ tay cơ bản** và đọc to câu tương ứng:

  | Cử chỉ | Câu nói |
  |---|---|
  | Bàn tay mở | Xin chào |
  | Ngón cái lên | Đồng ý |
  | Ngón cái xuống | Không đồng ý |
  | Chữ V | Tuyệt vời |
  | Ngón trỏ lên | Cho tôi hỏi |
  | Nắm tay | Dừng lại |
  | Ngón cái, trỏ và út | Tôi yêu bạn |

- Phụ đề hiện ngay trong khung camera, kèm **độ tin cậy** của kết quả. Có nút đọc lại, bật/tắt tự
  động đọc, và chế độ **toàn màn hình** để giơ điện thoại cho người đối diện xem.
- Camera chỉ bật khi người dùng bấm nút, không bao giờ tự bật khi mở ứng dụng.

### 💬 Nói bằng chữ
- Gõ một câu bất kỳ hoặc chọn từ **các câu có sẵn**, chia theo nhóm *Chào hỏi*, *Nhu cầu*,
  *Khẩn cấp*. Điện thoại đọc to và hiện chữ lớn toàn màn hình.
- **Lưu câu hay dùng** vào nhóm *Của tôi* để lần sau chỉ cần một chạm.
- Đang đọc có thể **dừng ngay** từ bất kỳ màn hình nào.

### 👂 Nghe giúp
- Chuyển lời người đối diện nói thành chữ theo thời gian thực, bằng tiếng Việt.
- Tự nghe tiếp sau mỗi câu, tự dừng khi im lặng lâu. Những gì nghe được **không được lưu lại**.

### 📊 Trang chủ và Lịch sử
- Trang chủ cho biết hôm nay đã dùng bao nhiêu câu, **biểu đồ 7 ngày**, chuỗi ngày dùng liên tiếp
  và câu hay dùng nhất. Có lời chúc mừng nhỏ khi đạt mốc (chuỗi 3 / 7 / 30 ngày, 10 / 50 / 100 câu).
- Lịch sử ghi lại mọi câu đã dịch, nhóm theo ngày. Có thể lọc *Hôm nay* / *Yêu thích*, đánh dấu yêu
  thích, đọc lại, hoặc xoá tất cả.

### 👤 Tài khoản, góp ý và quản trị
- Đăng ký / đăng nhập bằng e-mail và mật khẩu. Ứng dụng nhớ đăng nhập, vẫn dùng được khi mất mạng.
- Ai cũng có thể **gửi góp ý** (kết quả sai, lỗi, ý tưởng) ngay trong ứng dụng.
- Quản trị viên có thêm tab **Quản trị**: số liệu người dùng, tìm và khoá / mở khoá tài khoản, cấp
  quyền quản trị, hộp thư góp ý, và tình trạng máy chủ.

### ⚙️ Dễ dùng cho mọi người
- Giao diện tiếng Việt hoàn toàn, có **chế độ sáng / tối** và tuỳ chọn **chữ kết quả cỡ lớn**.
- Chỉnh được tốc độ đọc (0,5× đến 2×), nghe thử giọng trước.
- Nút bấm lớn, hỗ trợ trình đọc màn hình TalkBack, màu chữ đạt chuẩn tương phản WCAG AA.
- Tự điều chỉnh bố cục trên máy tính bảng và màn hình lớn.

## Kết quả đạt được

| | Kết quả |
|---|---|
| 📱 **Ứng dụng Android** | Hoàn thiện 6 màn hình: Trang chủ, Dịch, Nói, Lịch sử, Cài đặt và Quản trị. Chạy trên Android 7.0 trở lên. |
| 🖐️ **Nhận diện cử chỉ** | Chạy trực tiếp trên máy, không cần mạng. Một cử chỉ chỉ được chấp nhận khi giữ ổn định 5 khung hình liên tiếp, để tránh đọc nhầm. |
| 🌐 **Máy chủ** | Đang chạy thật tại <https://silentvoixapp.onrender.com>, kèm cơ sở dữ liệu PostgreSQL trên đám mây (Neon). |
| ✅ **Kiểm thử** | **Hơn 320 bài kiểm thử tự động** (198 cho ứng dụng, 129 cho máy chủ), chạy lại tự động sau mỗi lần cập nhật mã nguồn. |
| 🔒 **Bảo mật** | Mật khẩu được mã hoá (BCrypt), giới hạn số lần đăng nhập sai, phân quyền người dùng / quản trị kiểm tra trên máy chủ. |

## Hình ảnh ứng dụng

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/home.png" width="220" alt="Trang chủ"><br><b>Trang chủ</b><br>Thống kê và lối tắt</td>
    <td align="center"><img src="docs/screenshots/translate_live.png" width="220" alt="Dịch cử chỉ"><br><b>Dịch</b><br>Cử chỉ tay thành lời nói</td>
    <td align="center"><img src="docs/screenshots/speak.png" width="220" alt="Nói bằng chữ"><br><b>Nói</b><br>Gõ hoặc chọn câu có sẵn</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/speak_fullscreen_dark.png" width="220" alt="Chữ toàn màn hình"><br><b>Toàn màn hình</b><br>Giơ cho người đối diện xem</td>
    <td align="center"><img src="docs/screenshots/history.png" width="220" alt="Lịch sử"><br><b>Lịch sử</b><br>Các câu đã dịch</td>
    <td align="center"><img src="docs/screenshots/admin_overview.png" width="220" alt="Quản trị"><br><b>Quản trị</b><br>Dành cho quản trị viên</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/auth_sign_in.png" width="220" alt="Đăng nhập"><br><b>Đăng nhập</b></td>
    <td align="center"><img src="docs/screenshots/home_dark.png" width="220" alt="Chế độ tối"><br><b>Chế độ tối</b></td>
    <td></td>
  </tr>
</table>

<sub>Ảnh được dựng từ giao diện thật của ứng dụng với dữ liệu mẫu; các con số trong ảnh là minh hoạ.
Ở màn hình Dịch, khung xương bàn tay được vẽ trên nền giả lập thay cho hình camera.</sub>

## Quyền riêng tư

- **Hình ảnh camera và giọng nói không rời khỏi điện thoại.** Việc nhận diện diễn ra hoàn toàn trên máy.
- Lịch sử, cài đặt và câu đã lưu chỉ nằm trên điện thoại, không đồng bộ lên máy chủ.
- Máy chủ chỉ giữ thông tin tài khoản và góp ý. Ứng dụng không bao giờ kết nối thẳng vào cơ sở dữ liệu.

## Kiến trúc hệ thống

<p align="center">
  <img src="docs/architecture.svg" alt="Kiến trúc SilentVoix: ứng dụng Android xử lý nhận diện, giọng nói và lưu trữ ngay trên máy, gọi máy chủ Spring Boot trên Render qua HTTPS; máy chủ đọc ghi cơ sở dữ liệu Neon PostgreSQL" width="720">
</p>

Nói gọn: **mọi thứ liên quan đến camera, giọng nói và lịch sử đều ở trên điện thoại**. Chỉ các thao tác
tài khoản, góp ý và quản trị mới đi qua Internet (HTTPS) đến máy chủ. Máy chủ kiểm tra đăng nhập và
quyền của từng yêu cầu trước khi đọc / ghi cơ sở dữ liệu.

| Thành phần | Công nghệ |
|---|---|
| Ứng dụng Android | Kotlin, Jetpack Compose, Material 3 |
| Nhận diện cử chỉ | CameraX + MediaPipe Gesture Recognizer (chạy trên máy) |
| Giọng nói | Android TextToSpeech (đọc to) và SpeechRecognizer (nghe), tiếng Việt |
| Lưu trữ trên máy | Room (lịch sử), DataStore (cài đặt, câu đã lưu, phiên đăng nhập) |
| Máy chủ | Java 21, Spring Boot 4, triển khai bằng Docker trên Render |
| Cơ sở dữ liệu | PostgreSQL trên Neon, quản lý phiên bản bằng Flyway |

<sub>Sơ đồ được tạo bằng [Archify](https://github.com/tt-a1i/archify) từ mã nguồn tại commit `a3f6fc2`.</sub>

## Hạn chế hiện tại và hướng phát triển

- **Chưa phải Ngôn ngữ ký hiệu Việt Nam.** Ứng dụng hiện dùng mô hình nhận diện 7 cử chỉ phổ biến có sẵn
  của Google MediaPipe, và giao diện có ghi rõ điều này. Bước tiếp theo là huấn luyện mô hình riêng cho
  ký hiệu tiếng Việt; cơ sở dữ liệu đã có sẵn chỗ cho bộ từ vựng ký hiệu và các mẫu thu thập có sự đồng ý
  của người dùng.
- Lịch sử và câu đã lưu chưa đồng bộ giữa nhiều thiết bị.
- Máy chủ đang dùng gói miễn phí nên sẽ "ngủ" khi không có ai dùng; lần gọi đầu tiên sau đó có thể chậm
  vài giây.

## Dành cho nhà phát triển

Kho mã gồm hai dự án độc lập, mỗi dự án được mở và build riêng:

| Thư mục | Nội dung | Build |
|---|---|---|
| [`android/`](android/README.md) | Ứng dụng Android (`com.silentvoix.app`) | Gradle |
| [`backend-java/`](backend-java/README.md) | Máy chủ REST API (`com.silentvoix.backend`) | Maven |

Cần JDK 21+, Android SDK (platform 37) và Docker (cho kiểm thử máy chủ). Gradle và Maven đã có sẵn
wrapper trong repo, không cần cài thêm.

```bash
# Máy chủ: chạy ở http://localhost:8081
cd backend-java
cp .env.example .env          # điền thông tin cơ sở dữ liệu, hoặc để trống để chạy không cần CSDL
./mvnw spring-boot:run

# Ứng dụng Android: mặc định dùng máy chủ trên Render
cd android
./gradlew assembleDebug
./gradlew assembleDebug -Psilentvoix.backendBaseUrl=http://localhost:8081   # dùng máy chủ chạy ở máy mình
```

Lần build Android đầu tiên cần mạng để tải mô hình nhận diện cử chỉ (đã khoá phiên bản và kiểm tra
SHA-256).

Chạy kiểm thử, giống những gì GitHub Actions ([`ci.yml`](.github/workflows/ci.yml)) chạy cho mỗi pull
request và mỗi lần push lên `main`:

```bash
(cd android && ./gradlew testDebugUnitTest lintDebug assembleDebug)
(cd backend-java && ./mvnw verify)
```

Cả hai dự án chia ba tầng: giao diện → xử lý → lưu trữ, tầng xử lý chỉ phụ thuộc vào interface của
tầng lưu trữ. Chi tiết xem [README Android](android/README.md),
[README máy chủ và danh sách API](backend-java/README.md) và [lược đồ cơ sở dữ liệu](backend-java/docs/schema.md).
