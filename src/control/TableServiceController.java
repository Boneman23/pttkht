package control;

import entity.DiningTable;
import entity.Invoice;
import entity.MenuCategory;
import entity.MenuItem;
import entity.OrderItem;
import entity.OrderItemStatus;
import entity.PaymentMethod;
import entity.ShiftLog;
import entity.Station;
import entity.TableStatus;
import entity.UserAccount;
import repository.IRestaurantRepository;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Bộ điều khiển trung tâm cho toàn bộ quy trình phục vụ bàn nhà hàng bia hơi (NV01 - NV17).
 */
public class TableServiceController {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private final IRestaurantRepository repository;

    public TableServiceController(IRestaurantRepository repository) {
        this.repository = repository;
    }

    public List<DiningTable> getAllTables() {
        return repository.findAllTables();
    }

    public DiningTable getTableById(String tableId) {
        return repository.findTableById(tableId);
    }

    public List<MenuItem> getAllMenuItems() {
        return repository.findAllMenuItems();
    }

    public MenuItem getMenuItemById(String itemId) {
        return repository.findMenuItemById(itemId);
    }

    public List<OrderItem> getOrdersByTable(String tableId) {
        return repository.findOrdersByTable(tableId);
    }

    public List<OrderItem> getAllOrders() {
        return repository.findAllOrders();
    }

    public List<Invoice> getAllInvoices() {
        return repository.findAllInvoices();
    }

    public List<ShiftLog> getAllShiftLogs() {
        return repository.findAllShiftLogs();
    }

    // NV01: Ghi nhận nhận ca làm việc
    public void recordShiftStart(UserAccount user) {
        long activeCount = getAllTables().stream()
            .filter(t -> t.getStatus() == TableStatus.CO_KHACH)
            .count();
        long cleanCount = getAllTables().stream()
            .filter(t -> t.getStatus() == TableStatus.CHO_DON)
            .count();
        repository.addShiftLog(new ShiftLog(
            nowTime(),
            user.getFullName(),
            "NHẬN CA",
            "-",
            user.getRole().getDisplayName() + " nhận ca (" + user.getAssignedArea()
                + "). Hiện có " + activeCount + " bàn đang có khách, " + cleanCount + " bàn chờ dọn."
        ));
    }

    // NV02: Đón khách và bố trí bàn
    public String openTable(String tableId, int guestCount, UserAccount staff) {
        DiningTable table = repository.findTableById(tableId);
        if (table == null) {
            return "Không tìm thấy bàn.";
        }
        if (table.getStatus() != TableStatus.TRONG) {
            return "Chỉ có thể mở bàn đang ở trạng thái Trống (bàn hiện tại: " + table.getStatus().getDisplayName() + ").";
        }
        if (guestCount <= 0) {
            return "Số lượng khách phải lớn hơn 0.";
        }
        table.openForGuests(guestCount, staff.getFullName(), nowTime());
        repository.saveTable(table);
        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "ĐÓN KHÁCH", table.getTableName(),
            "Mở bàn cho " + guestCount + " khách (sức chứa " + table.getCapacity() + ")."
        ));
        return null;
    }

    // NV03: Bật/tắt trạng thái còn món / hết món
    public void toggleMenuAvailability(String itemId, UserAccount staff) {
        MenuItem item = repository.findMenuItemById(itemId);
        if (item == null) {
            return;
        }
        item.setAvailable(!item.isAvailable());
        repository.saveMenuItem(item);
        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "THỰC ĐƠN", "-",
            "Cập nhật món \"" + item.getName() + "\" -> " + (item.isAvailable() ? "Còn món" : "Hết món")
        ));
    }

    // NV03: Thêm món mới vào thực đơn
    public String addMenuItem(
        String name,
        MenuCategory category,
        Station station,
        long price,
        int prepMinutes,
        boolean special,
        String description
    ) {
        if (name == null || name.trim().isEmpty()) {
            return "Tên món không được để trống.";
        }
        if (price <= 0) {
            return "Đơn giá phải lớn hơn 0.";
        }
        int nextNum = repository.findAllMenuItems().size() + 1;
        String id = String.format("M%02d", nextNum);
        while (repository.findMenuItemById(id) != null) {
            nextNum++;
            id = String.format("M%02d", nextNum);
        }
        MenuItem item = new MenuItem(id, name.trim(), category, station, price, true, Math.max(1, prepMinutes), special, description);
        repository.saveMenuItem(item);
        return null;
    }

    // NV04 & NV09: Gọi món / Gọi thêm món gửi tới Bếp hoặc Quầy
    public String addOrderItem(String tableId, String menuItemId, int quantity, String note) {
        DiningTable table = repository.findTableById(tableId);
        if (table == null) {
            return "Không tìm thấy bàn.";
        }
        if (table.getStatus() != TableStatus.CO_KHACH) {
            return "Bàn chưa mở khách! Hãy thực hiện 'Đón khách / Mở bàn' trước khi gọi món.";
        }
        MenuItem menuItem = repository.findMenuItemById(menuItemId);
        if (menuItem == null) {
            return "Không tìm thấy món trong thực đơn.";
        }
        if (!menuItem.isAvailable()) {
            return "Món \"" + menuItem.getName() + "\" hiện đang Hết món, vui lòng tư vấn món khác (NV03).";
        }
        if (quantity <= 0) {
            return "Số lượng gọi phải lớn hơn 0.";
        }

        String orderItemId = "ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        OrderItem order = new OrderItem(
            orderItemId,
            tableId,
            menuItem.getItemId(),
            menuItem.getName(),
            menuItem.getStation(),
            menuItem.getPrice(),
            quantity,
            note,
            OrderItemStatus.DA_DAT,
            nowTime(),
            ""
        );
        repository.saveOrderItem(order);
        return null;
    }

    // NV05: Bếp/Quầy chuyển trạng thái chế biến: Đã đặt -> Đang chuẩn bị -> Sẵn sàng
    public String advanceStationStatus(String orderItemId) {
        OrderItem item = repository.findOrderItemById(orderItemId);
        if (item == null) {
            return "Không tìm thấy dòng order.";
        }
        if (item.getStatus() == OrderItemStatus.DA_DAT) {
            item.setStatus(OrderItemStatus.DANG_CHUAN_BI);
            repository.saveOrderItem(item);
            return null;
        }
        if (item.getStatus() == OrderItemStatus.DANG_CHUAN_BI) {
            item.setStatus(OrderItemStatus.SAN_SANG);
            repository.saveOrderItem(item);
            return null;
        }
        return "Món đang ở trạng thái \"" + item.getStatus().getDisplayName() + "\", không thể chuyển tiếp tại Bếp/Quầy.";
    }

    // NV06: Bếp/Quầy báo hết món không thể phục vụ
    public String markOutOfStock(String orderItemId, String reason, UserAccount staff) {
        OrderItem item = repository.findOrderItemById(orderItemId);
        if (item == null) {
            return "Không tìm thấy dòng order.";
        }
        if (item.getStatus() == OrderItemStatus.DA_PHUC_VU || item.getStatus() == OrderItemStatus.DA_HUY) {
            return "Món đã phục vụ hoặc đã hủy, không thể báo hết.";
        }
        item.setStatus(OrderItemStatus.HET_MON);
        item.setIssueNote(reason == null || reason.trim().isEmpty() ? "Hết nguyên liệu tại bếp/quầy" : reason.trim());
        repository.saveOrderItem(item);

        MenuItem menuItem = repository.findMenuItemById(item.getMenuItemId());
        if (menuItem != null) {
            menuItem.setAvailable(false);
            repository.saveMenuItem(menuItem);
        }

        DiningTable table = repository.findTableById(item.getTableId());
        String tableName = table != null ? table.getTableName() : item.getTableId();
        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "HẾT MÓN (NV06)", tableName,
            item.getItemName() + " - " + item.getIssueNote()
        ));
        return null;
    }

    // NV06: Đổi món thay thế khi món cũ bị báo hết
    public String replaceOutOfStockItem(String oldOrderItemId, String newMenuItemId, int quantity, String note) {
        OrderItem oldItem = repository.findOrderItemById(oldOrderItemId);
        if (oldItem == null) {
            return "Không tìm thấy món cần đổi.";
        }
        String err = addOrderItem(oldItem.getTableId(), newMenuItemId, quantity, note);
        if (err != null) {
            return err;
        }
        oldItem.setStatus(OrderItemStatus.DA_HUY);
        oldItem.setIssueNote("Đã đổi sang món khác theo yêu cầu khách");
        repository.saveOrderItem(oldItem);
        return null;
    }

    // NV07: Nhân viên phục vụ nhận món Sẵn sàng và bưng ra bàn
    public String serveOrderItem(String orderItemId) {
        OrderItem item = repository.findOrderItemById(orderItemId);
        if (item == null) {
            return "Không tìm thấy dòng order.";
        }
        if (item.getStatus() != OrderItemStatus.SAN_SANG) {
            return "Món \"" + item.getItemName() + "\" chưa ở trạng thái Sẵn sàng (hiện tại: " + item.getStatus().getDisplayName() + ").";
        }
        item.setStatus(OrderItemStatus.DA_PHUC_VU);
        repository.saveOrderItem(item);
        return null;
    }

    // NV07: Phục vụ nhanh tất cả món Sẵn sàng của một bàn
    public int serveAllReadyForTable(String tableId) {
        int count = 0;
        for (OrderItem item : repository.findOrdersByTable(tableId)) {
            if (item.getStatus() == OrderItemStatus.SAN_SANG) {
                item.setStatus(OrderItemStatus.DA_PHUC_VU);
                repository.saveOrderItem(item);
                count++;
            }
        }
        return count;
    }

    // NV08: Ghi nhận chăm sóc bàn (thêm đá, cốc lạnh, khăn giấy...)
    public String addTableCareNote(String tableId, String careNote, UserAccount staff) {
        DiningTable table = repository.findTableById(tableId);
        if (table == null || table.getStatus() != TableStatus.CO_KHACH) {
            return "Chỉ ghi nhận chăm sóc cho bàn đang có khách.";
        }
        if (careNote == null || careNote.trim().isEmpty()) {
            return "Vui lòng nhập nội dung chăm sóc bàn.";
        }
        table.appendServiceNote(careNote);
        repository.saveTable(table);
        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "CHĂM SÓC (NV08)", table.getTableName(), careNote.trim()
        ));
        return null;
    }

    // NV10: Sửa số lượng món (trước khi Đã phục vụ)
    public String updateOrderQuantity(String orderItemId, int newQuantity) {
        OrderItem item = repository.findOrderItemById(orderItemId);
        if (item == null) {
            return "Không tìm thấy món.";
        }
        if (item.getStatus() == OrderItemStatus.DA_PHUC_VU || item.getStatus() == OrderItemStatus.DA_HUY) {
            return "Không thể sửa số lượng món đã phục vụ hoặc đã hủy.";
        }
        if (newQuantity <= 0) {
            return "Số lượng mới phải lớn hơn 0 (hoặc chọn Hủy món).";
        }
        item.setQuantity(newQuantity);
        repository.saveOrderItem(item);
        return null;
    }

    // NV10: Hủy món đã gọi
    public String cancelOrderItem(String orderItemId, String reason, UserAccount staff) {
        OrderItem item = repository.findOrderItemById(orderItemId);
        if (item == null) {
            return "Không tìm thấy món.";
        }
        if (item.getStatus() == OrderItemStatus.DA_PHUC_VU) {
            return "Món đã phục vụ ra bàn. Nếu có sai sót chất lượng/nhầm món, hãy dùng chức năng 'Xử lý sự cố (NV11)'.";
        }
        if (item.getStatus() == OrderItemStatus.DA_HUY) {
            return "Món này đã được hủy trước đó.";
        }
        item.setStatus(OrderItemStatus.DA_HUY);
        item.setIssueNote(reason == null || reason.trim().isEmpty() ? "Khách hủy món" : reason.trim());
        repository.saveOrderItem(item);

        DiningTable table = repository.findTableById(item.getTableId());
        String tableName = table != null ? table.getTableName() : item.getTableId();
        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "HỦY MÓN (NV10)", tableName,
            item.getItemName() + " x" + item.getQuantity() + " - " + item.getIssueNote()
        ));
        return null;
    }

    // NV11: Xử lý sự cố phục vụ (món sai, thiếu, chậm, bia ấm...)
    public String reportServiceIssue(
        String tableId,
        String orderItemId,
        String issueDetail,
        boolean waiveCharge,
        UserAccount staff
    ) {
        DiningTable table = repository.findTableById(tableId);
        if (table == null) {
            return "Không tìm thấy bàn.";
        }
        if (issueDetail == null || issueDetail.trim().isEmpty()) {
            return "Vui lòng mô tả sự cố cần xử lý.";
        }
        if (orderItemId != null && !orderItemId.isEmpty()) {
            OrderItem item = repository.findOrderItemById(orderItemId);
            if (item != null) {
                item.setIssueNote("Sự cố: " + issueDetail.trim());
                if (waiveCharge) {
                    item.setStatus(OrderItemStatus.DA_HUY);
                }
                repository.saveOrderItem(item);
            }
        }
        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "SỰ CỐ (NV11)", table.getTableName(),
            issueDetail.trim() + (waiveCharge ? " [Đã miễn tính tiền món]" : "")
        ));
        return null;
    }

    // NV12: Đếm số món Sẵn sàng của bàn để cảnh báo nhân viên
    public long countReadyItems(String tableId) {
        return repository.findOrdersByTable(tableId).stream()
            .filter(o -> o.getStatus() == OrderItemStatus.SAN_SANG)
            .count();
    }

    public long countOutOfStockItems(String tableId) {
        return repository.findOrdersByTable(tableId).stream()
            .filter(o -> o.getStatus() == OrderItemStatus.HET_MON)
            .count();
    }

    public long getTableSubtotal(String tableId) {
        return repository.findOrdersByTable(tableId).stream()
            .mapToLong(OrderItem::getLineTotal)
            .sum();
    }

    // NV13, NV14, NV15: Kiểm tra order, lập hóa đơn, thanh toán và giải phóng bàn sang Chờ dọn
    public Invoice checkoutTable(
        String tableId,
        int discountPercent,
        PaymentMethod method,
        long amountReceived,
        UserAccount staff,
        StringBuilder errorOut
    ) {
        DiningTable table = repository.findTableById(tableId);
        if (table == null || table.getStatus() != TableStatus.CO_KHACH) {
            errorOut.append("Chỉ thanh toán được bàn đang có khách.");
            return null;
        }
        List<OrderItem> items = repository.findOrdersByTable(tableId);
        boolean hasPending = items.stream().anyMatch(o ->
            o.getStatus() == OrderItemStatus.DA_DAT
                || o.getStatus() == OrderItemStatus.DANG_CHUAN_BI
                || o.getStatus() == OrderItemStatus.SAN_SANG
                || o.getStatus() == OrderItemStatus.HET_MON
        );
        if (hasPending) {
            errorOut.append("Bàn còn món chưa phục vụ hoặc đang báo hết món. Vui lòng phục vụ xong hoặc hủy món trước khi chốt hóa đơn (NV13).");
            return null;
        }

        long subtotal = items.stream().mapToLong(OrderItem::getLineTotal).sum();
        if (discountPercent < 0 || discountPercent > 100) {
            errorOut.append("Phần trăm giảm giá phải từ 0 đến 100%.");
            return null;
        }
        long total = Math.round(subtotal * (100.0 - discountPercent) / 100.0);
        long received = method == PaymentMethod.TIEN_MAT ? amountReceived : total;
        if (received < total) {
            errorOut.append("Số tiền khách đưa chưa đủ để thanh toán hóa đơn.");
            return null;
        }
        long change = received - total;

        String summary = items.stream()
            .filter(OrderItem::isBillable)
            .map(o -> o.getItemName() + " x" + o.getQuantity())
            .collect(Collectors.joining(", "));
        if (summary.isEmpty()) {
            summary = "Không có món tính tiền";
        }

        String invoiceId = String.format("HD-%04d", repository.findAllInvoices().size() + 1);
        Invoice invoice = new Invoice(
            invoiceId,
            table.getTableId(),
            table.getTableName(),
            staff.getFullName(),
            subtotal,
            discountPercent,
            total,
            method,
            received,
            change,
            nowTime(),
            summary
        );
        repository.saveInvoice(invoice);
        repository.removeOrdersByTable(tableId);

        // NV15: Giải phóng bàn chuyển sang Chờ dọn
        table.markWaitingClean();
        repository.saveTable(table);

        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "THANH TOÁN (NV14)", table.getTableName(),
            "Hóa đơn " + invoiceId + " | Tổng: " + formatMoney(total) + " | " + method.getDisplayName()
        ));
        return invoice;
    }

    // NV16: Bộ phận dọn bàn hoàn tất vệ sinh -> Trống / Sẵn sàng phục vụ
    public String markTableCleaned(String tableId, UserAccount staff) {
        DiningTable table = repository.findTableById(tableId);
        if (table == null) {
            return "Không tìm thấy bàn.";
        }
        if (table.getStatus() != TableStatus.CHO_DON) {
            return "Chỉ bàn đang ở trạng thái Chờ dọn mới xác nhận dọn xong.";
        }
        table.markCleanedAndReady();
        repository.saveTable(table);
        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "DỌN BÀN (NV16)", table.getTableName(),
            "Đã dọn sạch và chuyển bàn sang Trống / Sẵn sàng phục vụ."
        ));
        return null;
    }

    // NV17: Tổng kết & bàn giao ca
    public String buildShiftSummaryText() {
        List<DiningTable> tables = getAllTables();
        long occupied = tables.stream().filter(t -> t.getStatus() == TableStatus.CO_KHACH).count();
        long waitingClean = tables.stream().filter(t -> t.getStatus() == TableStatus.CHO_DON).count();
        long empty = tables.stream().filter(t -> t.getStatus() == TableStatus.TRONG).count();

        List<OrderItem> allOrders = getAllOrders();
        long activeOrders = allOrders.stream()
            .filter(o -> o.getStatus() == OrderItemStatus.DA_DAT
                || o.getStatus() == OrderItemStatus.DANG_CHUAN_BI
                || o.getStatus() == OrderItemStatus.SAN_SANG)
            .count();

        List<Invoice> invoices = getAllInvoices();
        long revenue = invoices.stream().mapToLong(Invoice::getTotalAmount).sum();

        return String.format(
            "TỔNG KẾT CA LÀM VIỆC (NV17)\n"
                + "- Bàn Trống: %d | Đang có khách: %d | Chờ dọn: %d\n"
                + "- Món đang chờ bếp/quầy hoặc chờ bưng: %d\n"
                + "- Số hóa đơn đã thanh toán: %d\n"
                + "- Tổng doanh thu ghi nhận: %s",
            empty, occupied, waitingClean, activeOrders, invoices.size(), formatMoney(revenue)
        );
    }

    public void recordShiftHandover(UserAccount staff, String handoverNote) {
        String note = (handoverNote == null || handoverNote.trim().isEmpty())
            ? "Bàn giao ca bình thường."
            : handoverNote.trim();
        repository.addShiftLog(new ShiftLog(
            nowTime(), staff.getFullName(), "BÀN GIAO CA (NV17)", "-", note
        ));
    }

    public static String formatMoney(long amount) {
        return String.format("%,d đ", amount).replace(',', '.');
    }

    private String nowTime() {
        return LocalTime.now().format(TIME_FMT);
    }
}
