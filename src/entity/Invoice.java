package entity;

/**
 * Thực thể Hóa đơn thanh toán (NV13, NV14).
 */
public class Invoice {
    private final String invoiceId;
    private final String tableId;
    private final String tableName;
    private final String staffName;
    private final long subtotal;
    private final int discountPercent;
    private final long totalAmount;
    private final PaymentMethod paymentMethod;
    private final long amountReceived;
    private final long changeAmount;
    private final String paidAt;
    private final String itemsSummary;

    public Invoice(
        String invoiceId,
        String tableId,
        String tableName,
        String staffName,
        long subtotal,
        int discountPercent,
        long totalAmount,
        PaymentMethod paymentMethod,
        long amountReceived,
        long changeAmount,
        String paidAt,
        String itemsSummary
    ) {
        this.invoiceId = invoiceId;
        this.tableId = tableId;
        this.tableName = tableName;
        this.staffName = staffName;
        this.subtotal = subtotal;
        this.discountPercent = discountPercent;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.amountReceived = amountReceived;
        this.changeAmount = changeAmount;
        this.paidAt = paidAt;
        this.itemsSummary = itemsSummary == null ? "" : itemsSummary;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getTableId() {
        return tableId;
    }

    public String getTableName() {
        return tableName;
    }

    public String getStaffName() {
        return staffName;
    }

    public long getSubtotal() {
        return subtotal;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public long getAmountReceived() {
        return amountReceived;
    }

    public long getChangeAmount() {
        return changeAmount;
    }

    public String getPaidAt() {
        return paidAt;
    }

    public String getItemsSummary() {
        return itemsSummary;
    }
}
