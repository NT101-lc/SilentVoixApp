# Cài mobile-mcp + Android emulator trên Linux (không cần Android Studio)

Hướng dẫn này dựng lại trên một máy Linux đúng bộ đã chạy trên máy Windows:
Android SDK dòng lệnh, emulator `silentvoix` (Pixel 7, Android 15), mobile-mcp cho Claude Code,
rồi build và cài app SilentVoix.

Đã viết cho Ubuntu/Debian x86_64. Distro khác thì đổi lệnh `apt` cho phù hợp.

---

## 0. Yêu cầu

| Thứ | Ghi chú |
|---|---|
| CPU x86_64 có ảo hoá (Intel VT-x / AMD-V) | Bật trong BIOS. Máy ARM (Raspberry Pi, VM ARM) dùng emulator x86_64 không được |
| RAM ≥ 8 GB, đĩa trống ≥ 15 GB | SDK + system image khoảng 6–8 GB |
| Có mạng | Lần build đầu tải model MediaPipe |
| Claude Code đã cài | `claude --version` chạy được |

---

## 1. Gói hệ thống

```bash
sudo apt update
sudo apt install -y curl unzip git openjdk-21-jdk \
  qemu-kvm libvirt-daemon-system cpu-checker \
  libpulse0 libgl1 libnss3 libxcomposite1 libxcursor1 libxi6 libxtst6
```

- `openjdk-21-jdk`: build app (CI dùng JDK 21) và chạy `sdkmanager`.
- Nếu distro không có gói 21, cài qua [Adoptium](https://adoptium.net) hoặc `mise use -g java@21`.

### Node.js ≥ 18 (mobile-mcp chạy bằng `npx`)

```bash
curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
sudo apt install -y nodejs
node -v   # phải ≥ v18
```

---

## 2. Bật KVM (tăng tốc cho emulator)

```bash
kvm-ok                         # phải in: "KVM acceleration can be used"
sudo usermod -aG kvm "$USER"   # cho user hiện tại dùng /dev/kvm
```

Sau `usermod`, **đăng xuất rồi đăng nhập lại** (hoặc `newgrp kvm`). Kiểm tra:

```bash
ls -l /dev/kvm   # nhóm kvm, và `groups` có chữ kvm
```

Nếu máy là VM (VirtualBox/VMware/cloud), phải bật *nested virtualization* trên máy chủ, không thì
`kvm-ok` báo lỗi và emulator chạy rất chậm hoặc không chạy.

---

## 3. Android SDK dòng lệnh

Lấy link **"Command line tools only" → Linux** mới nhất tại
<https://developer.android.com/studio#command-line-tools-only>, thay vào dòng `curl` dưới đây
(số `13114758` có thể đã cũ).

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
mkdir -p "$ANDROID_HOME/cmdline-tools"
cd /tmp
curl -LO https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip
unzip -q commandlinetools-linux-*_latest.zip
mv cmdline-tools "$ANDROID_HOME/cmdline-tools/latest"
```

Thêm vào cuối `~/.bashrc` (hoặc `~/.zshrc`), rồi mở terminal mới:

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
```

Cài các gói (giống máy Windows):

```bash
yes | sdkmanager --licenses
sdkmanager "platform-tools" "emulator" \
  "platforms;android-37.0" "build-tools;37.0.0" \
  "system-images;android-35;google_apis_playstore;x86_64"
```

> `sdkmanager --licenses` là chấp nhận điều khoản SDK của Google: bạn tự đọc và đồng ý.

---

## 4. Tạo và chạy emulator

```bash
avdmanager create avd -n silentvoix -d pixel_7 \
  -k "system-images;android-35;google_apis_playstore;x86_64"
```

Chạy (có cửa sổ):

```bash
emulator -avd silentvoix -camera-back webcam0 &
```

- `-camera-back webcam0`: dùng webcam máy thật làm camera sau, để thử nhận diện cử chỉ.
  Không có webcam thì đổi thành `-camera-back emulated`.
- Máy không có màn hình (server/SSH): thêm `-no-window -no-audio`. mobile-mcp vẫn chụp màn hình
  emulator được.

Đợi khởi động xong:

```bash
adb wait-for-device
adb shell getprop sys.boot_completed   # in ra 1 là xong
adb devices                            # thấy emulator-5554  device
```

---

## 5. Cài mobile-mcp cho Claude Code

Một lệnh, phạm vi user (dùng được ở mọi thư mục):

```bash
claude mcp add mobile-mcp -s user \
  -e ANDROID_HOME="$HOME/Android/Sdk" \
  -e MOBILEMCP_DISABLE_TELEMETRY=1 \
  -- npx -y @mobilenext/mobile-mcp@latest
```

- Trên Windows phải bọc bằng `cmd /c`; trên Linux **không cần**.
- `MOBILEMCP_DISABLE_TELEMETRY=1` tắt gửi số liệu sử dụng.
- `ANDROID_HOME` phải là đường dẫn đầy đủ (lệnh trên tự điền).

Kiểm tra:

```bash
claude mcp list          # mobile-mcp: ... ✓ Connected
```

Trong Claude Code gõ `/mcp` để xem trạng thái. Thử nhờ Claude:
*"liệt kê thiết bị bằng mobile-mcp rồi chụp màn hình emulator"*.

Gỡ khi không cần:

```bash
claude mcp remove mobile-mcp -s user
```

---

## 6. Build và cài app SilentVoix

```bash
git clone https://github.com/NT101-lc/SilentVoixApp.git
cd SilentVoixApp/android
echo "sdk.dir=$ANDROID_HOME" > local.properties   # file này đã bị git bỏ qua
./gradlew installDebug          # nói chuyện với backend trên Render
```

- Lần build đầu tải model MediaPipe (`downloadGestureModel`), cần mạng.
- Backend trên Render (gói free) ngủ khi không dùng: lần gọi đầu mất 30–60 giây.
- Muốn trỏ app vào backend chạy trên chính máy Linux này:
  `./gradlew installDebug -Psilentvoix.backendBaseUrl=http://10.0.2.2:8081`
  (`10.0.2.2` là "localhost của máy thật" nhìn từ emulator).

Mở app:

```bash
adb shell monkey -p com.silentvoix.app -c android.intent.category.LAUNCHER 1
```

---

## 7. Lỗi hay gặp

| Triệu chứng | Cách sửa |
|---|---|
| `KVM is required to run this AVD` / `/dev/kvm permission denied` | Làm lại bước 2, nhớ đăng xuất/đăng nhập lại |
| `SDK location not found` khi build | Thiếu `android/local.properties` (bước 6) |
| `sdkmanager: command not found` | Chưa `source ~/.bashrc`, hoặc thư mục không đúng `cmdline-tools/latest/bin` |
| `adb devices` trống | Emulator chưa boot xong; hoặc `adb kill-server && adb start-server` |
| `claude mcp list` báo mobile-mcp lỗi | Kiểm tra `node -v` ≥ 18 và `npx -y @mobilenext/mobile-mcp@latest --help` chạy được |
| Emulator đen màn / crash với lỗi GPU | Chạy thêm `-gpu swiftshader_indirect` |
| Gradle báo sai phiên bản Java | `java -version` phải là 21; đặt `JAVA_HOME` về JDK 21 |
