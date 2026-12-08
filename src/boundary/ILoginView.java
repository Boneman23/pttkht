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
