package entity;

/**
 * Thực thể Bàn ăn trong nhà hàng bia hơi.
 */
public class DiningTable {
    private final String tableId;
    private final String tableName;
    private final String area;
    private final int capacity;
    private TableStatus status;
    private int guestCount;
    private String assignedStaff;
    private String openedAt;
    private String serviceNotes;

    public DiningTable(
        String tableId,
        String tableName,
        String area,
        int capacity,
        TableStatus status,
        int guestCount,
        String assignedStaff,
        String openedAt,
        String serviceNotes
    ) {
        this.tableId = tableId;
        this.tableName = tableName;
        this.area = area;
        this.capacity = capacity;
        this.status = status;
        this.guestCount = guestCount;
        this.assignedStaff = assignedStaff == null ? "" : assignedStaff;
        this.openedAt = openedAt == null ? "" : openedAt;
        this.serviceNotes = serviceNotes == null ? "" : serviceNotes;
    }

    public String getTableId() {
        return tableId;
    }

    public String getTableName() {
        return tableName;
    }

    public String getArea() {
        return area;
    }

    public int getCapacity() {
        return capacity;
    }

    public TableStatus getStatus() {
        return status;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public String getAssignedStaff() {
        return assignedStaff;
    }

    public String getOpenedAt() {
        return openedAt;
    }

    public String getServiceNotes() {
        return serviceNotes;
    }

    public void openForGuests(int guestCount, String staffName, String timeStr) {
        this.status = TableStatus.CO_KHACH;
        this.guestCount = guestCount;
        this.assignedStaff = staffName;
        this.openedAt = timeStr;
        this.serviceNotes = "";
    }

    public void appendServiceNote(String note) {
        if (note == null || note.trim().isEmpty()) {
            return;
        }
        String clean = note.trim();
        if (this.serviceNotes.isEmpty()) {
            this.serviceNotes = clean;
        } else {
            this.serviceNotes = this.serviceNotes + "; " + clean;
        }
    }

    public void markWaitingClean() {
        this.status = TableStatus.CHO_DON;
    }

    public void markCleanedAndReady() {
        this.status = TableStatus.TRONG;
        this.guestCount = 0;
        this.assignedStaff = "";
        this.openedAt = "";
        this.serviceNotes = "";
    }
}
