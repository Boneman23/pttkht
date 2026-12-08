import boundary.LoginForm;
import boundary.TableServiceMainFrame;
import control.LoginController;
import control.TableServiceController;
import entity.UserAccount;
import repository.FileRestaurantRepository;
import repository.FileUserRepository;
import security.PasswordHasher;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Điểm khởi chạy Ứng dụng Đăng nhập & Quản lý Phục vụ Bàn Nhà hàng Bia hơi.
 */
public class Main {
    public static void main(String[] args) {
        PasswordHasher hasher = new PasswordHasher();
        Path dataDir = Paths.get("data");
        FileUserRepository userRepository = new FileUserRepository(dataDir.resolve("users.txt"));
        userRepository.seedDefaultUsersIfEmpty(hasher);

        FileRestaurantRepository restaurantRepository = new FileRestaurantRepository(dataDir);

        LoginController loginController = new LoginController(userRepository, hasher);
        TableServiceController serviceController = new TableServiceController(restaurantRepository);

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Giữ giao diện mặc định
            }
            openLoginScreen(loginController, serviceController);
        });
    }

    private static void openLoginScreen(
        LoginController loginController,
        TableServiceController serviceController
    ) {
        LoginForm loginForm = new LoginForm(loginController, (UserAccount account) -> {
            TableServiceMainFrame mainFrame = new TableServiceMainFrame(
                serviceController,
                account,
                () -> openLoginScreen(loginController, serviceController)
            );
            mainFrame.setVisible(true);
        });
        loginForm.displayLoginForm();
    }
}
