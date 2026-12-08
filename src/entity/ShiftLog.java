package entity;

/**
 * Nhật ký sự cố phục vụ và bàn giao ca (NV01, NV11, NV17).
 */
public class ShiftLog {
    private final String timestamp;
    private final String staffName;
    private final String category;
    private final String tableName;
    private final String detail;

    public ShiftLog(String timestamp, String staffName, String category, String tableName, String detail) {
        this.timestamp = timestamp;
        this.staffName = staffName;
        this.category = category;
        this.tableName = tableName == null ? "" : tableName;
        this.detail = detail == null ? "" : detail;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getCategory() {
        return category;
    }

    public String getTableName() {
        return tableName;
    }

    public String getDetail() {
        return detail;
    }
}
