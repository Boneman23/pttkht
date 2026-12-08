package repository;

import entity.DiningTable;
import entity.Invoice;
import entity.MenuItem;
import entity.OrderItem;
import entity.ShiftLog;

import java.util.List;

/**
 * Giao diện lưu trữ dữ liệu vận hành nhà hàng bia hơi (Bàn, Thực đơn, Order, Hóa đơn, Nhật ký ca).
 */
public interface IRestaurantRepository {
    List<DiningTable> findAllTables();

    DiningTable findTableById(String tableId);

    void saveTable(DiningTable table);

    List<MenuItem> findAllMenuItems();

    MenuItem findMenuItemById(String itemId);

    void saveMenuItem(MenuItem item);

    List<OrderItem> findOrdersByTable(String tableId);

    List<OrderItem> findAllOrders();

    OrderItem findOrderItemById(String orderItemId);

    void saveOrderItem(OrderItem orderItem);

    void removeOrdersByTable(String tableId);

    List<Invoice> findAllInvoices();

    void saveInvoice(Invoice invoice);

    List<ShiftLog> findAllShiftLogs();

    void addShiftLog(ShiftLog log);
}
