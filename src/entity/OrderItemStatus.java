package entity;

/**
 * Trạng thái xử lý của từng dòng món trong order (NV05, NV06, NV07, NV10).
 */
public enum OrderItemStatus {
    DA_DAT("Đã đặt"),
    DANG_CHUAN_BI("Đang chuẩn bị"),
    SAN_SANG("Sẵn sàng"),
    DA_PHUC_VU("Đã phục vụ"),
    HET_MON("Hết món"),
    DA_HUY("Đã hủy");

    private final String displayName;

    OrderItemStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
