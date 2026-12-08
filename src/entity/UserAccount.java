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
    private final UserRole role;
    private final String assignedArea;

    public UserAccount(
        String username,
        String passwordHash,
        String fullName,
        AccountStatus status,
        int failedAttempts
    ) {
        this(username, passwordHash, fullName, status, failedAttempts, UserRole.WAITER, "Tất cả khu vực");
    }

    public UserAccount(
        String username,
        String passwordHash,
        String fullName,
        AccountStatus status,
        int failedAttempts,
        UserRole role,
        String assignedArea
    ) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.status = status;
        this.failedAttempts = failedAttempts;
        this.role = role != null ? role : UserRole.WAITER;
        this.assignedArea = assignedArea != null ? assignedArea : "Tất cả khu vực";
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

    public UserRole getRole() {
        return role;
    }

    public String getAssignedArea() {
        return assignedArea;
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
