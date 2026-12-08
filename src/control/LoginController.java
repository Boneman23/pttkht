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
