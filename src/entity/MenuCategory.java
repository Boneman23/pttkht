package entity;

/**
 * Nhóm thực đơn của nhà hàng bia hơi.
 */
public enum MenuCategory {
    BIA("Bia hơi / Bia chai"),
    DO_UONG("Đồ uống khác"),
    MON_NHAU("Món nhậu / Khai vị"),
    MON_CHINH("Món chính / Lẩu");

    private final String displayName;

    MenuCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
