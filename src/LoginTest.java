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
