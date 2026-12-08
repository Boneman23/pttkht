package entity;

/**
 * Vai trò người dùng trong nhà hàng bia hơi.
 */
public enum UserRole {
    WAITER("Nhân viên phục vụ"),
    CASHIER("Thu ngân"),
    KITCHEN_BAR("Bếp / Quầy bia"),
    MANAGER("Quản lý");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
