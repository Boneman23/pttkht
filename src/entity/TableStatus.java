package entity;

/**
 * Trạng thái bàn phục vụ tại nhà hàng bia hơi.
 */
public enum TableStatus {
    TRONG("Trống"),
    CO_KHACH("Có khách"),
    CHO_DON("Chờ dọn");

    private final String displayName;

    TableStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
