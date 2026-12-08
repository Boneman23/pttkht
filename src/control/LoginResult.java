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
