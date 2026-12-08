# Phân Tích Và Thiết Kế Trường Hợp Sử Dụng: Đăng Nhập (Login)

> Tài liệu này được xây dựng theo đúng quy trình **Phân tích và Thiết kế Hướng đối tượng (OOAD / RUP)** trong các bài giảng môn **Phân tích Thiết kế Hệ thống** (`A1-UsecaseDiagram`, `A3-SequenceDiagram`, `Lesson8-Architecture Analysis`, `Lesson9-Usecase Analysis`, `Lesson10-IdentifyDesignElements`).

---

## Phần 1. Xác Định Yêu Cầu & Đặc Tả Use Case (Use-Case Model)

### 1.1. Biểu đồ Use Case (Use Case Diagram)

- **Tác nhân (Actor):** `Người dùng` (`User`) — người cần xác thực danh tính để sử dụng các chức năng của hệ thống.
- **Trường hợp sử dụng (Use Case):** `Đăng nhập` (`Login`).

```mermaid
flowchart LR
    User(["👤 Người dùng (User)"]) --- UC(("Đăng nhập (Login)"))
```

### 1.2. Đặc tả Use Case `Đăng nhập` (Use Case Specification)

| Mục | Nội dung |
| :--- | :--- |
| **Tên Use Case** | Đăng nhập (`Login`) |
| **Tác nhân chính** | Người dùng (`User`) |
| **Mô tả tóm tắt** | Cho phép người dùng xác thực danh tính vào hệ thống bằng **tên đăng nhập** và **mật khẩu**. |
| **Tiền điều kiện (Pre-conditions)** | Người dùng đã có tài khoản trong hệ thống và chưa đăng nhập. |
| **Hậu điều kiện (Post-conditions)** | - **Thành công:** Người dùng được xác thực, phiên làm việc được khởi tạo và chuyển vào màn hình chính.<br>- **Thất bại:** Hệ thống hiển thị thông báo lỗi phù hợp; nếu sai mật khẩu vượt quá 3 lần liên tiếp, tài khoản bị khóa tạm thời. |

#### Luồng sự kiện chính (Basic Flow)
1. Người dùng yêu cầu truy cập chức năng đăng nhập của hệ thống.
2. Hệ thống hiển thị biểu mẫu đăng nhập gồm các trường: `Tên đăng nhập` (`username`) và `Mật khẩu` (`password`).
3. Người dùng nhập `username`, `password` và chọn nút **Đăng nhập**.
4. Hệ thống kiểm tra tính hợp lệ của dữ liệu đầu vào (không rỗng).
5. Hệ thống tìm kiếm thông tin tài khoản theo `username` trong cơ sở dữ liệu / kho lưu trữ.
6. Hệ thống kiểm tra trạng thái tài khoản (đang hoạt động, không bị khóa) và đối chiếu mật khẩu (sau khi băm).
7. Thông tin hợp lệ: hệ thống đặt lại bộ đếm số lần nhập sai về `0`, lưu trạng thái tài khoản, tạo phiên làm việc và hiển thị thông báo đăng nhập thành công (chào mừng người dùng). Use Case kết thúc.

#### Các luồng thay thế / ngoại lệ (Alternative / Exception Flows)
- **AF1 — Dữ liệu đầu vào rỗng (tại bước 4):**
  1. Nếu `username` hoặc `password` để trống (hoặc chỉ chứa khoảng trắng), hệ thống không truy vấn kho lưu trữ.
  2. Hệ thống hiển thị thông báo lỗi: *"Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu."* và quay lại bước 2.
- **AF2 — Không tìm thấy tài khoản (tại bước 5):**
  1. Nếu không tồn tại tài khoản ứng với `username`, hệ thống từ chối đăng nhập.
  2. Hệ thống hiển thị thông báo: *"Tên đăng nhập hoặc mật khẩu không đúng."* và quay lại bước 2.
- **AF3 — Tài khoản đã bị khóa (tại bước 6):**
  1. Nếu trạng thái tài khoản là `LOCKED`, hệ thống từ chối xác thực.
  2. Hệ thống hiển thị thông báo: *"Tài khoản đã bị khóa do nhập sai quá 3 lần."* và kết thúc luồng xử lý.
- **AF4 — Sai mật khẩu (tại bước 6):**
  1. Nếu mật khẩu không khớp với `passwordHash` đã lưu, hệ thống tăng số lần nhập sai (`failedAttempts`) thêm `1`.
  2. Nếu `failedAttempts >= 3`, hệ thống chuyển trạng thái tài khoản sang `LOCKED`, lưu lại và thông báo tài khoản đã bị khóa.
  3. Ngược lại, hệ thống lưu lại `failedAttempts` mới và thông báo số lần thử còn lại.

### 1.3. Biểu đồ tuần tự mức hệ thống (System Sequence Diagram - SSD)

Mô tả hệ thống như một **hộp đen (`:System`)** tương tác với tác nhân ngoài (`:User`) theo `A3-SequenceDiagram.pdf` (slide 16–17):

```mermaid
sequenceDiagram
    actor User as :User
    participant System as :System

    User->>System: openLogin()
    System-->>User: displayLoginForm()

    loop Cho đến khi đăng nhập thành công hoặc bị khóa
        User->>System: login(username, password)
        alt Thông tin hợp lệ
            System-->>User: loginSuccess(userInfo)
        else Thiếu thông tin / Sai tài khoản / Bị khóa
            System-->>User: loginError(errorMessage)
        end
    end
```

---

## Phần 2. Phân Tích Use Case (Use-Case Analysis)

Theo bài giảng `Lesson9-Usecase Analysis.pdf`: từ hành vi của Use Case, ta nhận diện các **lớp phân tích (Analysis Classes)** thuộc 3 stereotype chuẩn:

### 2.1. Nhận diện các lớp phân tích (BCE: Boundary – Control – Entity)

| Stereotype | Tên lớp phân tích | Vai trò & Trách nhiệm |
| :--- | :--- | :--- |
| `<<boundary>>` | **LoginForm** | Trung gian giữa tác nhân `User` và hệ thống: hiển thị biểu mẫu nhập tên và mật khẩu, tiếp nhận thao tác gửi thông tin đăng nhập, hiển thị thông báo thành công hoặc lỗi. |
| `<<control>>` | **LoginController** | Điều phối luồng sự kiện của Use Case Đăng nhập: kiểm tra đầu vào, truy xuất tài khoản, gọi kiểm tra mật khẩu, xử lý đếm số lần sai / khóa tài khoản và trả kết quả về lớp biên. |
| `<<entity>>` | **UserAccount** | Trừu tượng thông tin cốt lõi của hệ thống: lưu trữ `username`, `passwordHash`, `fullName`, `status`, `failedAttempts` và đóng gói các hành vi kiểm tra mật khẩu, cập nhật trạng thái khóa. |

### 2.2. Biểu đồ tuần tự mức phân tích (Analysis Sequence Diagram)

#### a) Luồng chính (Basic Flow — Đăng nhập thành công)

```mermaid
sequenceDiagram
    actor User as :User
    participant Form as :LoginForm <<boundary>>
    participant Ctrl as :LoginController <<control>>
    participant Acc as :UserAccount <<entity>>

    User->>Form: 1: // enterCredentialsAndSubmit(username, password)
    activate Form
    Form->>Ctrl: 2: // login(username, password)
    activate Ctrl
    Ctrl->>Acc: 3: // findByUsername(username)
    activate Acc
    Acc-->>Ctrl: account
    deactivate Acc
    Ctrl->>Acc: 4: // isLocked()
    Ctrl->>Acc: 5: // verifyPassword(password)
    Ctrl->>Acc: 6: // resetFailedAttempts()
    Ctrl-->>Form: 7: // loginSuccess(account)
    deactivate Ctrl
    Form->>Form: 8: // showSuccessMessage()
    deactivate Form
```

#### b) Luồng thay thế (Alternative Flow — Sai mật khẩu / Khóa tài khoản)

```mermaid
sequenceDiagram
    actor User as :User
    participant Form as :LoginForm <<boundary>>
    participant Ctrl as :LoginController <<control>>
    participant Acc as :UserAccount <<entity>>

    User->>Form: 1: // enterCredentialsAndSubmit(username, password)
    activate Form
    Form->>Ctrl: 2: // login(username, password)
    activate Ctrl
    Ctrl->>Acc: 3: // findByUsername(username)
    Ctrl->>Acc: 4: // verifyPassword(password) [false]
    Ctrl->>Acc: 5: // recordFailedAttempt()
    Ctrl-->>Form: 6: // loginFailed(errorMessage)
    deactivate Ctrl
    Form->>Form: 7: // showErrorMessage(errorMessage)
    deactivate Form
```

### 2.3. Biểu đồ cộng tác / trao đổi thông tin (Communication Diagram)

Tương đương về mặt ngữ nghĩa với Biểu đồ tuần tự (`Lesson9` slide 25–26, `A3` slide 18–31), thể hiện liên kết giữa các đối tượng:

```mermaid
flowchart LR
    U["👤 :User"] -- "1: submitLogin(username, password)" --> F[":LoginForm\n<<boundary>>"]
    F -- "8: showSuccessMessage() / showErrorMessage()" --> F
    F -- "2: login(username, password)" --> C[":LoginController\n<<control>>"]
    C -- "3: findByUsername(username)\n4: isLocked()\n5: verifyPassword(password)\n6: resetFailedAttempts() / recordFailedAttempt()" --> E[":UserAccount\n<<entity>>"]
```

### 2.4. Biểu đồ lớp phân tích (VOPC — View of Participating Classes)

Chuyển từ các thông báo trên biểu đồ tương tác thành trách nhiệm và thuộc tính của từng lớp (`Lesson9` slide 28–33):

```mermaid
classDiagram
    class LoginForm {
        <<boundary>>
        - username : String
        - password : String
        + // displayLoginForm()
        + // submitLogin()
        + // showSuccessMessage()
        + // showErrorMessage()
    }

    class LoginController {
        <<control>>
        - maxFailedAttempts : int = 3
        + // login(username, password)
    }

    class UserAccount {
        <<entity>>
        - username : String
        - passwordHash : String
        - fullName : String
        - status : AccountStatus
        - failedAttempts : int
        + // verifyPassword(rawPassword)
        + // isLocked()
        + // recordFailedAttempt()
        + // resetFailedAttempts()
    }

    LoginForm "1" --> "1" LoginController : uses
    LoginController "1" --> "0..*" UserAccount : manages
```

---

## Phần 3. Thiết Kế Hệ Thống (Identify Design Elements)

Theo `Lesson10-IdentifyDesignElements.pdf`, các lớp phân tích được tinh chỉnh thành các phần tử thiết kế cụ thể, tổ chức theo tầng kiến trúc và tách biệt cơ chế lưu trữ / bảo mật qua giao diện (`Interface`).

### 3.1. Ánh xạ từ Lớp phân tích sang Phần tử thiết kế

| Lớp phân tích | Phần tử thiết kế (Design Element) | Package / Layer |
| :--- | :--- | :--- |
| `LoginForm` (`<<boundary>>`) | `ILoginView` (Interface), `LoginForm` (Java Swing GUI) | `boundary` (`<<layer>> Application`) |
| `LoginController` (`<<control>>`) | `LoginController`, `LoginResult` | `control` (`<<layer>> Application`) |
| `UserAccount` (`<<entity>>`) | `UserAccount`, `AccountStatus` | `entity` (`<<layer>> Business Services`) |
| *Cơ chế Security* | `PasswordHasher` (SHA-256) | `security` (`<<layer>> Business Services`) |
| *Cơ chế Persistency* | `IUserRepository` (Interface), `FileUserRepository` (Implementation) | `repository` (`<<layer>> Data Access`) |

### 3.2. Kiến trúc phân tầng và gói (Layered Architecture & Package Diagram)

Tuân thủ nguyên tắc không tham chiếu vòng và không vượt tầng ngược (`Lesson10` slide 10–11, 30–33):

```mermaid
flowchart TB
    subgraph L1 ["<<layer>> Presentation / Application"]
        P_B["boundary\n(+ ILoginView, + LoginForm)"]
        P_C["control\n(+ LoginController, + LoginResult)"]
        P_B -.-> P_C
    end

    subgraph L2 ["<<layer>> Business Services"]
        P_E["entity\n(+ UserAccount, + AccountStatus)"]
        P_S["security\n(+ PasswordHasher)"]
        P_E -.-> P_S
    end

    subgraph L3 ["<<layer>> Data Access (Persistency)"]
        P_R["repository\n(+ IUserRepository, + FileUserRepository)"]
        P_R -.-> P_E
    end

    P_C -.-> P_E
    P_C -.-> P_S
    P_C -.-> P_R
```

### 3.3. Biểu đồ lớp thiết kế chi tiết (Design Class Diagram)

```mermaid
classDiagram
    class ILoginView {
        <<interface>>
        + displayLoginForm() void
        + showSuccessMessage(message : String, account : UserAccount) void
        + showErrorMessage(message : String) void
    }

    class LoginForm {
        - controller : LoginController
        - txtUsername : JTextField
        - txtPassword : JPasswordField
        - btnLogin : JButton
        - lblStatus : JLabel
        + LoginForm(controller : LoginController)
        + displayLoginForm() void
        + submitLogin() void
        + showSuccessMessage(message : String, account : UserAccount) void
        + showErrorMessage(message : String) void
    }

    class LoginController {
        - MAX_FAILED_ATTEMPTS : int$ = 3
        - userRepository : IUserRepository
        - passwordHasher : PasswordHasher
        + LoginController(userRepository : IUserRepository, passwordHasher : PasswordHasher)
        + login(username : String, password : String) LoginResult
    }

    class LoginResult {
        - success : boolean
        - message : String
        - account : UserAccount
        + isSuccess() boolean
        + getMessage() String
        + getAccount() UserAccount
    }

    class UserAccount {
        - username : String
        - passwordHash : String
        - fullName : String
        - status : AccountStatus
        - failedAttempts : int
        + getUsername() String
        + getPasswordHash() String
        + getFullName() String
        + getStatus() AccountStatus
        + getFailedAttempts() int
        + isLocked() boolean
        + verifyPassword(rawPassword : String, hasher : PasswordHasher) boolean
        + recordFailedAttempt(maxAttempts : int) void
        + resetFailedAttempts() void
    }

    class AccountStatus {
        <<enumeration>>
        ACTIVE
        LOCKED
    }

    class PasswordHasher {
        + hash(rawPassword : String) String
        + matches(rawPassword : String, storedHash : String) boolean
    }

    class IUserRepository {
        <<interface>>
        + findByUsername(username : String) UserAccount
        + save(account : UserAccount) void
    }

    class FileUserRepository {
        - filePath : Path
        + FileUserRepository(filePath : Path)
        + findByUsername(username : String) UserAccount
        + save(account : UserAccount) void
        + seedDefaultUsersIfEmpty() void
    }

    ILoginView <|.. LoginForm
    LoginForm --> LoginController : -controller
    LoginController --> IUserRepository : -userRepository
    LoginController --> PasswordHasher : -passwordHasher
    LoginController ..> LoginResult : creates
    LoginController ..> UserAccount : uses
    IUserRepository <|.. FileUserRepository
    IUserRepository ..> UserAccount : returns / saves
    UserAccount --> AccountStatus : -status
    UserAccount ..> PasswordHasher : uses
```

### 3.4. Biểu đồ tuần tự thiết kế (Design Sequence Diagram)

Thể hiện đầy đủ tên hàm, tham số, giá trị trả về giữa các phần tử thiết kế (`Lesson10` slide 45–48):

```mermaid
sequenceDiagram
    actor User as :User
    participant Form as :LoginForm
    participant Ctrl as :LoginController
    participant Repo as :IUserRepository
    participant Acc as :UserAccount
    participant Hash as :PasswordHasher

    User->>Form: submitLogin()
    activate Form
    Form->>Ctrl: login(username, password)
    activate Ctrl

    alt username hoặc password rỗng
        Ctrl-->>Form: LoginResult(false, "Vui lòng nhập đầy đủ...", null)
        Form->>Form: showErrorMessage(message)
    else Đầu vào không rỗng
        Ctrl->>Repo: findByUsername(username)
        activate Repo
        Repo-->>Ctrl: account : UserAccount
        deactivate Repo

        alt account == null
            Ctrl-->>Form: LoginResult(false, "Tên đăng nhập hoặc mật khẩu không đúng.", null)
            Form->>Form: showErrorMessage(message)
        else account.isLocked() == true
            Ctrl->>Acc: isLocked()
            Ctrl-->>Form: LoginResult(false, "Tài khoản đã bị khóa...", null)
            Form->>Form: showErrorMessage(message)
        else Tài khoản ACTIVE
            Ctrl->>Acc: verifyPassword(password, passwordHasher)
            activate Acc
            Acc->>Hash: matches(password, passwordHash)
            activate Hash
            Hash-->>Acc: matched : boolean
            deactivate Hash
            Acc-->>Ctrl: matched : boolean
            deactivate Acc

            alt matched == true
                Ctrl->>Acc: resetFailedAttempts()
                Ctrl->>Repo: save(account)
                Ctrl-->>Form: LoginResult(true, "Đăng nhập thành công!", account)
                Form->>Form: showSuccessMessage(message, account)
            else matched == false
                Ctrl->>Acc: recordFailedAttempt(3)
                Ctrl->>Repo: save(account)
                Ctrl-->>Form: LoginResult(false, errorMsg, null)
                Form->>Form: showErrorMessage(errorMsg)
            end
        end
    end
    deactivate Ctrl
    deactivate Form
```

---

## Phần 4. Chương Trình Minh Họa Thiết Kế (Java)

Mã nguồn đầy đủ đặt tại thư mục `BT_Login/src/`, ánh xạ 1-1 với Biểu đồ lớp thiết kế và Biểu đồ tuần tự thiết kế ở Phần 3:

### 4.1. Gói `entity` (`<<layer>> Business Services`)

#### `src/entity/AccountStatus.java`
```java
package entity;

/**
 * Trạng thái hoạt động của tài khoản người dùng.
 */
public enum AccountStatus {
    ACTIVE,
    LOCKED
}
```

#### `src/entity/UserAccount.java`
```java
package entity;

import security.PasswordHasher;

/**
 * Lớp thực thể (<<entity>>) đại diện cho tài khoản người dùng trong hệ thống.
 */
public class UserAccount {
    private final String username;
    private final String passwordHash;
    private final String fullName;
    private AccountStatus status;
    private int failedAttempts;

    public UserAccount(
        String username,
        String passwordHash,
        String fullName,
        AccountStatus status,
        int failedAttempts
    ) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.status = status;
        this.failedAttempts = failedAttempts;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public boolean isLocked() {
        return status == AccountStatus.LOCKED;
    }

    /**
     * Đối chiếu mật khẩu người dùng nhập vào với mật khẩu băm đã lưu.
     */
    public boolean verifyPassword(String rawPassword, PasswordHasher hasher) {
        return hasher.matches(rawPassword, this.passwordHash);
    }

    /**
     * Ghi nhận một lần đăng nhập sai; tự động khóa tài khoản nếu đạt ngưỡng tối đa.
     */
    public void recordFailedAttempt(int maxAttempts) {
        this.failedAttempts++;
        if (this.failedAttempts >= maxAttempts) {
            this.status = AccountStatus.LOCKED;
        }
    }

    /**
     * Đặt lại bộ đếm số lần đăng nhập sai sau khi xác thực thành công.
     */
    public void resetFailedAttempts() {
        this.failedAttempts = 0;
    }
}
```

### 4.2. Gói `security` (`<<layer>> Business Services`)

#### `src/security/PasswordHasher.java`
```java
package security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tiện ích băm và đối chiếu mật khẩu sử dụng thuật toán SHA-256.
 */
public class PasswordHasher {

    /**
     * Băm mật khẩu thô sang chuỗi hexa SHA-256.
     */
    public String hash(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Mật khẩu không được null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encoded.length * 2);
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Không tìm thấy thuật toán SHA-256", e);
        }
    }

    /**
     * Kiểm tra mật khẩu thô có khớp với giá trị băm đã lưu hay không.
     */
    public boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        return MessageDigest.isEqual(
            hash(rawPassword).getBytes(StandardCharsets.UTF_8),
            storedHash.getBytes(StandardCharsets.UTF_8)
        );
    }
}
```

### 4.3. Gói `repository` (`<<layer>> Data Access`)

#### `src/repository/IUserRepository.java`
```java
package repository;

import entity.UserAccount;

/**
 * Giao diện (<<Interface>>) truy xuất và lưu trữ thông tin tài khoản người dùng.
 */
public interface IUserRepository {
    UserAccount findByUsername(String username);

    void save(UserAccount account);
}
```

#### `src/repository/FileUserRepository.java`
```java
package repository;

import entity.AccountStatus;
import entity.UserAccount;
import security.PasswordHasher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cài đặt lưu trữ tài khoản xuống tệp văn bản UTF-8 để minh họa cơ chế bền vững (Persistency).
 * Định dạng mỗi dòng: username|passwordHash|status|failedAttempts|fullName
 */
public class FileUserRepository implements IUserRepository {
    private final Path filePath;

    public FileUserRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public UserAccount findByUsername(String username) {
        if (username == null) {
            return null;
        }
        Map<String, UserAccount> accounts = loadAll();
        return accounts.get(username);
    }

    @Override
    public void save(UserAccount account) {
        if (account == null) {
            throw new IllegalArgumentException("Tài khoản cần lưu không được null");
        }
        Map<String, UserAccount> accounts = loadAll();
        accounts.put(account.getUsername(), account);
        writeAll(accounts);
    }

    /**
     * Khởi tạo dữ liệu tài khoản mẫu nếu tệp lưu trữ chưa tồn tại hoặc rỗng.
     */
    public void seedDefaultUsersIfEmpty(PasswordHasher hasher) {
        Map<String, UserAccount> accounts = loadAll();
        if (!accounts.isEmpty()) {
            return;
        }
        accounts.put("admin", new UserAccount(
            "admin",
            hasher.hash("123456"),
            "Quản trị viên hệ thống",
            AccountStatus.ACTIVE,
            0
        ));
        accounts.put("sinhvien", new UserAccount(
            "sinhvien",
            hasher.hash("Hust@2026"),
            "Nguyễn Văn An",
            AccountStatus.ACTIVE,
            0
        ));
        accounts.put("locked_user", new UserAccount(
            "locked_user",
            hasher.hash("123456"),
            "Tài khoản đang bị khóa",
            AccountStatus.LOCKED,
            3
        ));
        writeAll(accounts);
    }

    private Map<String, UserAccount> loadAll() {
        Map<String, UserAccount> accounts = new LinkedHashMap<>();
        if (!Files.exists(filePath)) {
            return accounts;
        }
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", 5);
                if (parts.length < 5) {
                    continue;
                }
                String username = parts[0];
                String passwordHash = parts[1];
                AccountStatus status = AccountStatus.valueOf(parts[2]);
                int failedAttempts = Integer.parseInt(parts[3]);
                String fullName = parts[4];
                accounts.put(username, new UserAccount(username, passwordHash, fullName, status, failedAttempts));
            }
            return accounts;
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc dữ liệu tài khoản từ " + filePath, e);
        }
    }

    private void writeAll(Map<String, UserAccount> accounts) {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<String> lines = accounts.values().stream()
                .map(acc -> String.join("|",
                    acc.getUsername(),
                    acc.getPasswordHash(),
                    acc.getStatus().name(),
                    String.valueOf(acc.getFailedAttempts()),
                    acc.getFullName()
                ))
                .collect(Collectors.toList());
            Files.write(filePath, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi ghi dữ liệu tài khoản xuống " + filePath, e);
        }
    }
}
```

### 4.4. Gói `control` (`<<layer>> Application`)

#### `src/control/LoginResult.java`
```java
package control;

import entity.UserAccount;

/**
 * Đối tượng đóng gói kết quả xử lý của Use Case Đăng nhập.
 */
public class LoginResult {
    private final boolean success;
    private final String message;
    private final UserAccount account;

    public LoginResult(boolean success, String message, UserAccount account) {
        this.success = success;
        this.message = message;
        this.account = account;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public UserAccount getAccount() {
        return account;
    }
}
```

#### `src/control/LoginController.java`
```java
package control;

import entity.UserAccount;
import repository.IUserRepository;
import security.PasswordHasher;

/**
 * Lớp điều khiển (<<control>>) điều phối toàn bộ luồng sự kiện của Use Case Đăng nhập.
 */
public class LoginController {
    public static final int MAX_FAILED_ATTEMPTS = 3;

    private final IUserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public LoginController(IUserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Thực hiện nghiệp vụ đăng nhập với tên đăng nhập và mật khẩu.
     */
    public LoginResult login(String username, String password) {
        // AF1: Kiểm tra dữ liệu đầu vào rỗng
        if (username == null || username.trim().isEmpty()
            || password == null || password.trim().isEmpty()) {
            return new LoginResult(false, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.", null);
        }

        String normalizedUsername = username.trim();
        UserAccount account = userRepository.findByUsername(normalizedUsername);

        // AF2: Không tìm thấy tài khoản
        if (account == null) {
            return new LoginResult(false, "Tên đăng nhập hoặc mật khẩu không đúng.", null);
        }

        // AF3: Tài khoản đã bị khóa
        if (account.isLocked()) {
            return new LoginResult(false, "Tài khoản đã bị khóa do nhập sai quá " + MAX_FAILED_ATTEMPTS + " lần.", null);
        }

        // Luồng chính: Đối chiếu mật khẩu
        if (account.verifyPassword(password, passwordHasher)) {
            if (account.getFailedAttempts() > 0) {
                account.resetFailedAttempts();
                userRepository.save(account);
            }
            return new LoginResult(true, "Đăng nhập thành công! Xin chào " + account.getFullName() + ".", account);
        }

        // AF4: Sai mật khẩu -> tăng bộ đếm và lưu lại trạng thái
        account.recordFailedAttempt(MAX_FAILED_ATTEMPTS);
        userRepository.save(account);

        if (account.isLocked()) {
            return new LoginResult(
                false,
                "Bạn đã nhập sai " + MAX_FAILED_ATTEMPTS + " lần liên tiếp. Tài khoản đã bị khóa.",
                null
            );
        }

        int remaining = MAX_FAILED_ATTEMPTS - account.getFailedAttempts();
        return new LoginResult(
            false,
            "Tên đăng nhập hoặc mật khẩu không đúng. Còn lại " + remaining + " lần thử.",
            null
        );
    }
}
```

### 4.5. Gói `boundary` (`<<layer>> Application`)

#### `src/boundary/ILoginView.java`
```java
package boundary;

import entity.UserAccount;

/**
 * Giao diện cho lớp biên (<<boundary>>) của Use Case Đăng nhập.
 */
public interface ILoginView {
    void displayLoginForm();

    void showSuccessMessage(String message, UserAccount account);

    void showErrorMessage(String message);
}
```

#### `src/boundary/LoginForm.java`
```java
package boundary;

import control.LoginController;
import control.LoginResult;
import entity.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Lớp biên (<<boundary>>) giao tiếp với tác nhân User thông qua giao diện Swing.
 */
public class LoginForm extends JFrame implements ILoginView {
    private final LoginController controller;
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JButton btnLogin;
    private final JLabel lblStatus;

    public LoginForm(LoginController controller) {
        this.controller = controller;
        this.txtUsername = new JTextField(20);
        this.txtPassword = new JPasswordField(20);
        this.btnLogin = new JButton("Đăng nhập");
        this.lblStatus = new JLabel(" ");
        initUI();
    }

    private void initUI() {
        setTitle("Đăng nhập hệ thống");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("ĐĂNG NHẬP HỆ THỐNG");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setHorizontalAlignment(JLabel.CENTER);
        root.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Tên đăng nhập:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Mật khẩu:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(txtPassword, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        lblStatus.setForeground(new Color(180, 30, 30));
        formPanel.add(lblStatus, gbc);

        gbc.gridy = 3;
        formPanel.add(btnLogin, gbc);

        JLabel hint = new JLabel(
            "<html><i>Tài khoản mẫu: admin / 123456 | sinhvien / Hust@2026 | locked_user / 123456</i></html>"
        );
        hint.setForeground(Color.DARK_GRAY);
        gbc.gridy = 4;
        formPanel.add(hint, gbc);

        root.add(formPanel, BorderLayout.CENTER);
        setContentPane(root);

        btnLogin.addActionListener(e -> submitLogin());
        getRootPane().setDefaultButton(btnLogin);

        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void displayLoginForm() {
        setVisible(true);
        txtUsername.requestFocusInWindow();
    }

    /**
     * Tiếp nhận thông tin từ form và chuyển cho LoginController xử lý.
     */
    public void submitLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        LoginResult result = controller.login(username, password);
        if (result.isSuccess()) {
            showSuccessMessage(result.getMessage(), result.getAccount());
        } else {
            showErrorMessage(result.getMessage());
        }
    }

    @Override
    public void showSuccessMessage(String message, UserAccount account) {
        lblStatus.setForeground(new Color(0, 128, 0));
        lblStatus.setText(message);
        JOptionPane.showMessageDialog(
            this,
            message + "\nTài khoản: " + account.getUsername(),
            "Đăng nhập thành công",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    @Override
    public void showErrorMessage(String message) {
        lblStatus.setForeground(new Color(180, 30, 30));
        lblStatus.setText(message);
        txtPassword.setText("");
        txtPassword.requestFocusInWindow();
    }
}
```

### 4.6. Điểm khởi chạy (`Main.java`) và Kiểm thử (`LoginTest.java`)

#### `src/Main.java`
```java
import boundary.ILoginView;
import boundary.LoginForm;
import control.LoginController;
import repository.FileUserRepository;
import security.PasswordHasher;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Điểm khởi chạy chương trình minh họa thiết kế Use Case Đăng nhập.
 */
public class Main {
    public static void main(String[] args) {
        PasswordHasher hasher = new PasswordHasher();
        Path dataPath = Paths.get("data", "users.txt");
        FileUserRepository repository = new FileUserRepository(dataPath);
        repository.seedDefaultUsersIfEmpty(hasher);

        LoginController controller = new LoginController(repository, hasher);

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Sử dụng giao diện mặc định nếu không nạp được LookAndFeel hệ thống
            }
            ILoginView view = new LoginForm(controller);
            view.displayLoginForm();
        });
    }
}
```

#### `src/LoginTest.java`
```java
import control.LoginController;
import control.LoginResult;
import entity.AccountStatus;
import entity.UserAccount;
import repository.FileUserRepository;
import security.PasswordHasher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Kiểm thử tự động toàn bộ luồng chính và các luồng thay thế của Use Case Đăng nhập.
 */
public class LoginTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        Path tempFile = Files.createTempFile("ptt_login_test_", ".txt");
        Files.deleteIfExists(tempFile);

        try {
            PasswordHasher hasher = new PasswordHasher();
            FileUserRepository repository = new FileUserRepository(tempFile);
            repository.seedDefaultUsersIfEmpty(hasher);
            LoginController controller = new LoginController(repository, hasher);

            // 1. AF1: Đầu vào rỗng
            LoginResult emptyUser = controller.login("   ", "123456");
            assertTrue("AF1_empty_username", !emptyUser.isSuccess());

            LoginResult emptyPass = controller.login("admin", "");
            assertTrue("AF1_empty_password", !emptyPass.isSuccess());

            // 2. AF2: Không tìm thấy tài khoản
            LoginResult unknown = controller.login("khong_ton_tai", "123456");
            assertTrue("AF2_unknown_user", !unknown.isSuccess());

            // 3. AF3: Tài khoản đã bị khóa sẵn
            LoginResult alreadyLocked = controller.login("locked_user", "123456");
            assertTrue("AF3_locked_user", !alreadyLocked.isSuccess() && alreadyLocked.getMessage().contains("khóa"));

            // 4. Luồng chính: Đăng nhập thành công
            LoginResult success = controller.login("admin", "123456");
            assertTrue("BasicFlow_login_success", success.isSuccess() && success.getAccount() != null);

            // 5. AF4: Sai mật khẩu -> thử lại đúng -> reset bộ đếm
            LoginResult wrong1 = controller.login("sinhvien", "sai1");
            assertTrue("AF4_wrong_1_not_locked", !wrong1.isSuccess());
            UserAccount svAfter1 = repository.findByUsername("sinhvien");
            assertTrue("AF4_failed_attempts_is_1", svAfter1.getFailedAttempts() == 1 && !svAfter1.isLocked());

            LoginResult recover = controller.login("sinhvien", "Hust@2026");
            assertTrue("BasicFlow_recover_and_reset", recover.isSuccess());
            UserAccount svRecovered = repository.findByUsername("sinhvien");
            assertTrue("BasicFlow_attempts_reset_to_0", svRecovered.getFailedAttempts() == 0);

            // 6. AF4: Sai mật khẩu 3 lần liên tiếp -> khóa tài khoản và lưu bền vững xuống file
            controller.login("sinhvien", "sai1");
            controller.login("sinhvien", "sai2");
            LoginResult wrong3 = controller.login("sinhvien", "sai3");
            assertTrue("AF4_locked_after_3_attempts", !wrong3.isSuccess() && wrong3.getMessage().contains("khóa"));

            // Tạo repository mới đọc lại từ cùng file để xác minh Persistency
            FileUserRepository reloadedRepo = new FileUserRepository(tempFile);
            UserAccount svPersisted = reloadedRepo.findByUsername("sinhvien");
            assertTrue(
                "Persistency_status_is_LOCKED",
                svPersisted.getStatus() == AccountStatus.LOCKED && svPersisted.getFailedAttempts() == 3
            );

            // Thử đăng nhập lại bằng mật khẩu đúng khi đã bị khóa -> vẫn bị từ chối
            LoginController reloadedController = new LoginController(reloadedRepo, hasher);
            LoginResult blockedEvenCorrect = reloadedController.login("sinhvien", "Hust@2026");
            assertTrue("AF3_blocked_even_with_correct_password", !blockedEvenCorrect.isSuccess());

            System.out.println("\nKET QUA KIEM THU: " + passed + " PASS, " + failed + " FAIL");
            if (failed > 0) {
                System.exit(1);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
}
```

---

## Phần 5. Kết Quả Chạy Thử & Hướng Dẫn Thực Thi

### 5.1. Biên dịch và chạy kiểm thử

Từ thư mục `BT_Login`, chạy `run.bat` hoặc các lệnh:

```cmd
javac -encoding UTF-8 -d out src\entity\*.java src\security\*.java src\repository\*.java src\control\*.java src\boundary\*.java src\Main.java src\LoginTest.java
java -cp out LoginTest
java -cp out Main
```

Kết quả chạy `LoginTest`:

```text
[PASS] AF1_empty_username
[PASS] AF1_empty_password
[PASS] AF2_unknown_user
[PASS] AF3_locked_user
[PASS] BasicFlow_login_success
[PASS] AF4_wrong_1_not_locked
[PASS] AF4_failed_attempts_is_1
[PASS] BasicFlow_recover_and_reset
[PASS] BasicFlow_attempts_reset_to_0
[PASS] AF4_locked_after_3_attempts
[PASS] Persistency_status_is_LOCKED
[PASS] AF3_blocked_even_with_correct_password

KET QUA KIEM THU: 12 PASS, 0 FAIL
```

### 5.2. Tài khoản mẫu khi mở giao diện `Main`

- `admin` / `123456` → Đăng nhập thành công (`ACTIVE`).
- `sinhvien` / `Hust@2026` → Đăng nhập thành công (`ACTIVE`), thử nhập sai 3 lần sẽ chuyển sang `LOCKED` và lưu xuống `data/users.txt`.
- `locked_user` / `123456` → Tài khoản đang ở trạng thái `LOCKED`.
