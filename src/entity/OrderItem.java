package entity;

/**
 * Thực thể Một dòng món đã gọi tại bàn.
 */
public class OrderItem {
    private final String orderItemId;
    private final String tableId;
    private final String menuItemId;
    private final String itemName;
    private final Station station;
    private final long unitPrice;
    private int quantity;
    private String note;
    private OrderItemStatus status;
    private final String orderedAt;
    private String issueNote;

    public OrderItem(
        String orderItemId,
        String tableId,
        String menuItemId,
        String itemName,
        Station station,
        long unitPrice,
        int quantity,
        String note,
        OrderItemStatus status,
        String orderedAt,
        String issueNote
    ) {
        this.orderItemId = orderItemId;
        this.tableId = tableId;
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.station = station;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.note = note == null ? "" : note;
        this.status = status;
        this.orderedAt = orderedAt == null ? "" : orderedAt;
        this.issueNote = issueNote == null ? "" : issueNote;
    }

    public String getOrderItemId() {
        return orderItemId;
    }

    public String getTableId() {
        return tableId;
    }

    public String getMenuItemId() {
        return menuItemId;
    }

    public String getItemName() {
        return itemName;
    }

    public Station getStation() {
        return station;
    }

    public long getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note == null ? "" : note;
    }

    public OrderItemStatus getStatus() {
        return status;
    }

    public void setStatus(OrderItemStatus status) {
        this.status = status;
    }

    public String getOrderedAt() {
        return orderedAt;
    }

    public String getIssueNote() {
        return issueNote;
    }

    public void setIssueNote(String issueNote) {
        this.issueNote = issueNote == null ? "" : issueNote;
    }

    public boolean isBillable() {
        return status != OrderItemStatus.DA_HUY && status != OrderItemStatus.HET_MON;
    }

    public long getLineTotal() {
        return isBillable() ? unitPrice * quantity : 0;
    }
}
