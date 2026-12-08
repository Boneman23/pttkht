package repository;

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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Cài đặt lưu trữ dữ liệu nhà hàng bia hơi xuống các tệp văn bản UTF-8 trong thư mục data/.
 */
public class FileRestaurantRepository implements IRestaurantRepository {
    private final Path dataDir;
    private final Path tablesFile;
    private final Path menuFile;
    private final Path ordersFile;
    private final Path invoicesFile;
    private final Path logsFile;

    public FileRestaurantRepository(Path dataDir) {
        this.dataDir = dataDir;
        this.tablesFile = dataDir.resolve("tables.txt");
        this.menuFile = dataDir.resolve("menu.txt");
        this.ordersFile = dataDir.resolve("orders.txt");
        this.invoicesFile = dataDir.resolve("invoices.txt");
        this.logsFile = dataDir.resolve("shift_logs.txt");
        seedDefaultsIfEmpty();
    }

    private void seedDefaultsIfEmpty() {
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new IllegalStateException("Không thể tạo thư mục dữ liệu " + dataDir, e);
        }

        if (!Files.exists(tablesFile)) {
            Map<String, DiningTable> tables = new LinkedHashMap<>();
            tables.put("B01", new DiningTable("B01", "Bàn 01", "Khu A - Trong nhà", 4, TableStatus.CO_KHACH, 4, "Trần Thị Lan", "18:35", "Khách xin thêm cốc đá"));
            tables.put("B02", new DiningTable("B02", "Bàn 02", "Khu A - Trong nhà", 4, TableStatus.TRONG, 0, "", "", ""));
            tables.put("B03", new DiningTable("B03", "Bàn 03", "Khu A - Trong nhà", 6, TableStatus.CHO_DON, 0, "", "", "Khách vừa thanh toán"));
            tables.put("B04", new DiningTable("B04", "Bàn 04", "Khu A - Trong nhà", 6, TableStatus.TRONG, 0, "", "", ""));
            tables.put("B05", new DiningTable("B05", "Bàn 05", "Khu B - Sân vườn", 4, TableStatus.CO_KHACH, 3, "Trần Thị Lan", "19:05", ""));
            tables.put("B06", new DiningTable("B06", "Bàn 06", "Khu B - Sân vườn", 4, TableStatus.TRONG, 0, "", "", ""));
            tables.put("B07", new DiningTable("B07", "Bàn 07", "Khu B - Sân vườn", 8, TableStatus.TRONG, 0, "", "", ""));
            tables.put("B08", new DiningTable("B08", "Bàn 08", "Khu B - Sân vườn", 8, TableStatus.TRONG, 0, "", "", ""));
            tables.put("B09", new DiningTable("B09", "Bàn 09", "Khu C - VIP", 10, TableStatus.TRONG, 0, "", "", ""));
            tables.put("B10", new DiningTable("B10", "Bàn 10", "Khu C - VIP", 10, TableStatus.TRONG, 0, "", "", ""));
            tables.put("B11", new DiningTable("B11", "Bàn 11", "Khu C - VIP", 12, TableStatus.TRONG, 0, "", "", ""));
            tables.put("B12", new DiningTable("B12", "Bàn 12", "Khu C - VIP", 6, TableStatus.TRONG, 0, "", "", ""));
            writeTables(tables);
        }

        if (!Files.exists(menuFile)) {
            Map<String, MenuItem> menu = new LinkedHashMap<>();
            menu.put("M01", new MenuItem("M01", "Bia hơi Hà Nội (Cốc 350ml)", MenuCategory.BIA, Station.QUAY, 15000, true, 1, true, "Bia tươi ướp lạnh chuẩn vị"));
            menu.put("M02", new MenuItem("M02", "Bia hơi Hà Nội (Ca 1 Lít)", MenuCategory.BIA, Station.QUAY, 42000, true, 2, true, "Ca giữ nhiệt kèm đá"));
            menu.put("M03", new MenuItem("M03", "Bia chai Trúc Bạch", MenuCategory.BIA, Station.QUAY, 28000, true, 1, false, "Ướp lạnh"));
            menu.put("M04", new MenuItem("M04", "Nước ngọt / Trà đá (Bình)", MenuCategory.DO_UONG, Station.QUAY, 20000, true, 1, false, "Coca, Pepsi, Trà đá"));
            menu.put("M05", new MenuItem("M05", "Nước suối Aquafina", MenuCategory.DO_UONG, Station.QUAY, 12000, true, 1, false, "Chai 500ml"));
            menu.put("M06", new MenuItem("M06", "Lạc luộc / Lạc rang húng lìu", MenuCategory.MON_NHAU, Station.BEP, 25000, true, 3, false, "Món khai vị truyền thống"));
            menu.put("M07", new MenuItem("M07", "Nem chua rán Hà Nội", MenuCategory.MON_NHAU, Station.BEP, 65000, true, 10, true, "Đĩa 10 chiếc kèm tương ớt"));
            menu.put("M08", new MenuItem("M08", "Đậu phụ tẩm hành", MenuCategory.MON_NHAU, Station.BEP, 45000, true, 8, false, "Giòn nóng, ăn kèm bia"));
            menu.put("M09", new MenuItem("M09", "Trâu xào rau muống", MenuCategory.MON_NHAU, Station.BEP, 165000, true, 15, true, "Món đặc biệt bán chạy"));
            menu.put("M10", new MenuItem("M10", "Mực khô nướng cồn", MenuCategory.MON_NHAU, Station.BEP, 190000, true, 12, false, "Kèm tương ớt"));
            menu.put("M11", new MenuItem("M11", "Chân giò hầm bia", MenuCategory.MON_CHINH, Station.BEP, 220000, true, 25, true, "Món nấu lâu (~25 phút)"));
            menu.put("M12", new MenuItem("M12", "Lẩu riêu cua bắp bò", MenuCategory.MON_CHINH, Station.BEP, 380000, true, 20, true, "Nồi 4 người, kèm rau bún"));
            menu.put("M13", new MenuItem("M13", "Sụn gà rang muối", MenuCategory.MON_NHAU, Station.BEP, 120000, false, 12, false, "Tạm hết nguyên liệu hôm nay"));
            writeMenu(menu);
        }

        if (!Files.exists(ordersFile)) {
            Map<String, OrderItem> orders = new LinkedHashMap<>();
            orders.put("ORD-1001", new OrderItem("ORD-1001", "B01", "M02", "Bia hơi Hà Nội (Ca 1 Lít)", Station.QUAY, 42000, 2, "Ít bọt", OrderItemStatus.DA_PHUC_VU, "18:38", ""));
            orders.put("ORD-1002", new OrderItem("ORD-1002", "B01", "M06", "Lạc luộc / Lạc rang húng lìu", Station.BEP, 25000, 2, "", OrderItemStatus.DA_PHUC_VU, "18:38", ""));
            orders.put("ORD-1003", new OrderItem("ORD-1003", "B01", "M09", "Trâu xào rau muống", Station.BEP, 165000, 1, "Ít cay", OrderItemStatus.SAN_SANG, "18:45", ""));
            orders.put("ORD-1004", new OrderItem("ORD-1004", "B05", "M01", "Bia hơi Hà Nội (Cốc 350ml)", Station.QUAY, 15000, 6, "Cốc lạnh", OrderItemStatus.DANG_CHUAN_BI, "19:07", ""));
            orders.put("ORD-1005", new OrderItem("ORD-1005", "B05", "M07", "Nem chua rán Hà Nội", Station.BEP, 65000, 1, "", OrderItemStatus.DA_DAT, "19:08", ""));
            writeOrders(orders);
        }

        if (!Files.exists(invoicesFile)) {
            List<Invoice> invoices = new ArrayList<>();
            invoices.add(new Invoice(
                "HD-0001",
                "B03",
                "Bàn 03",
                "Trần Thị Lan (Phục vụ)",
                245000,
                0,
                245000,
                PaymentMethod.CHUYEN_KHOAN,
                245000,
                0,
                "18:20",
                "Bia hơi Hà Nội (Ca 1 Lít) x3, Đậu phụ tẩm hành x1, Nem chua rán x1"
            ));
            writeInvoices(invoices);
        }

        if (!Files.exists(logsFile)) {
            List<ShiftLog> logs = new ArrayList<>();
            logs.add(new ShiftLog("17:30", "Nguyễn Minh Quản (Quản lý)", "NHẬN CA", "-", "Mở ca tối: Khu A, Khu B, Khu C hoạt động bình thường. Món M13 (Sụn gà rang muối) tạm hết."));
            writeLogs(logs);
        }
    }

    @Override
    public List<DiningTable> findAllTables() {
        return new ArrayList<>(loadTables().values());
    }

    @Override
    public DiningTable findTableById(String tableId) {
        return loadTables().get(tableId);
    }

    @Override
    public void saveTable(DiningTable table) {
        Map<String, DiningTable> tables = loadTables();
        tables.put(table.getTableId(), table);
        writeTables(tables);
    }

    @Override
    public List<MenuItem> findAllMenuItems() {
        return new ArrayList<>(loadMenu().values());
    }

    @Override
    public MenuItem findMenuItemById(String itemId) {
        return loadMenu().get(itemId);
    }

    @Override
    public void saveMenuItem(MenuItem item) {
        Map<String, MenuItem> menu = loadMenu();
        menu.put(item.getItemId(), item);
        writeMenu(menu);
    }

    @Override
    public List<OrderItem> findOrdersByTable(String tableId) {
        return loadOrders().values().stream()
            .filter(o -> o.getTableId().equals(tableId))
            .collect(Collectors.toList());
    }

    @Override
    public List<OrderItem> findAllOrders() {
        return new ArrayList<>(loadOrders().values());
    }

    @Override
    public OrderItem findOrderItemById(String orderItemId) {
        return loadOrders().get(orderItemId);
    }

    @Override
    public void saveOrderItem(OrderItem orderItem) {
        Map<String, OrderItem> orders = loadOrders();
        orders.put(orderItem.getOrderItemId(), orderItem);
        writeOrders(orders);
    }

    @Override
    public void removeOrdersByTable(String tableId) {
        Map<String, OrderItem> orders = loadOrders();
        orders.entrySet().removeIf(e -> e.getValue().getTableId().equals(tableId));
        writeOrders(orders);
    }

    @Override
    public List<Invoice> findAllInvoices() {
        return loadInvoices();
    }

    @Override
    public void saveInvoice(Invoice invoice) {
        List<Invoice> invoices = loadInvoices();
        invoices.add(invoice);
        writeInvoices(invoices);
    }

    @Override
    public List<ShiftLog> findAllShiftLogs() {
        return loadLogs();
    }

    @Override
    public void addShiftLog(ShiftLog log) {
        List<ShiftLog> logs = loadLogs();
        logs.add(log);
        writeLogs(logs);
    }

    private Map<String, DiningTable> loadTables() {
        Map<String, DiningTable> map = new LinkedHashMap<>();
        for (String line : readLines(tablesFile)) {
            String[] p = line.split("\\|", 9);
            if (p.length < 9) {
                continue;
            }
            map.put(p[0], new DiningTable(
                p[0], p[1], p[2],
                Integer.parseInt(p[3]),
                TableStatus.valueOf(p[4]),
                Integer.parseInt(p[5]),
                p[6], p[7], p[8]
            ));
        }
        return map;
    }

    private void writeTables(Map<String, DiningTable> tables) {
        List<String> lines = tables.values().stream()
            .map(t -> String.join("|",
                sanitize(t.getTableId()),
                sanitize(t.getTableName()),
                sanitize(t.getArea()),
                String.valueOf(t.getCapacity()),
                t.getStatus().name(),
                String.valueOf(t.getGuestCount()),
                sanitize(t.getAssignedStaff()),
                sanitize(t.getOpenedAt()),
                sanitize(t.getServiceNotes())
            ))
            .collect(Collectors.toList());
        writeLines(tablesFile, lines);
    }

    private Map<String, MenuItem> loadMenu() {
        Map<String, MenuItem> map = new LinkedHashMap<>();
        for (String line : readLines(menuFile)) {
            String[] p = line.split("\\|", 9);
            if (p.length < 9) {
                continue;
            }
            map.put(p[0], new MenuItem(
                p[0], p[1],
                MenuCategory.valueOf(p[2]),
                Station.valueOf(p[3]),
                Long.parseLong(p[4]),
                Boolean.parseBoolean(p[5]),
                Integer.parseInt(p[6]),
                Boolean.parseBoolean(p[7]),
                p[8]
            ));
        }
        return map;
    }

    private void writeMenu(Map<String, MenuItem> menu) {
        List<String> lines = menu.values().stream()
            .map(m -> String.join("|",
                sanitize(m.getItemId()),
                sanitize(m.getName()),
                m.getCategory().name(),
                m.getStation().name(),
                String.valueOf(m.getPrice()),
                String.valueOf(m.isAvailable()),
                String.valueOf(m.getPrepTimeMinutes()),
                String.valueOf(m.isSpecial()),
                sanitize(m.getDescription())
            ))
            .collect(Collectors.toList());
        writeLines(menuFile, lines);
    }

    private Map<String, OrderItem> loadOrders() {
        Map<String, OrderItem> map = new LinkedHashMap<>();
        for (String line : readLines(ordersFile)) {
            String[] p = line.split("\\|", 11);
            if (p.length < 11) {
                continue;
            }
            map.put(p[0], new OrderItem(
                p[0], p[1], p[2], p[3],
                Station.valueOf(p[4]),
                Long.parseLong(p[5]),
                Integer.parseInt(p[6]),
                p[7],
                OrderItemStatus.valueOf(p[8]),
                p[9],
                p[10]
            ));
        }
        return map;
    }

    private void writeOrders(Map<String, OrderItem> orders) {
        List<String> lines = orders.values().stream()
            .map(o -> String.join("|",
                sanitize(o.getOrderItemId()),
                sanitize(o.getTableId()),
                sanitize(o.getMenuItemId()),
                sanitize(o.getItemName()),
                o.getStation().name(),
                String.valueOf(o.getUnitPrice()),
                String.valueOf(o.getQuantity()),
                sanitize(o.getNote()),
                o.getStatus().name(),
                sanitize(o.getOrderedAt()),
                sanitize(o.getIssueNote())
            ))
            .collect(Collectors.toList());
        writeLines(ordersFile, lines);
    }

    private List<Invoice> loadInvoices() {
        List<Invoice> list = new ArrayList<>();
        for (String line : readLines(invoicesFile)) {
            String[] p = line.split("\\|", 12);
            if (p.length < 12) {
                continue;
            }
            list.add(new Invoice(
                p[0], p[1], p[2], p[3],
                Long.parseLong(p[4]),
                Integer.parseInt(p[5]),
                Long.parseLong(p[6]),
                PaymentMethod.valueOf(p[7]),
                Long.parseLong(p[8]),
                Long.parseLong(p[9]),
                p[10],
                p[11]
            ));
        }
        return list;
    }

    private void writeInvoices(List<Invoice> invoices) {
        List<String> lines = invoices.stream()
            .map(inv -> String.join("|",
                sanitize(inv.getInvoiceId()),
                sanitize(inv.getTableId()),
                sanitize(inv.getTableName()),
                sanitize(inv.getStaffName()),
                String.valueOf(inv.getSubtotal()),
                String.valueOf(inv.getDiscountPercent()),
                String.valueOf(inv.getTotalAmount()),
                inv.getPaymentMethod().name(),
                String.valueOf(inv.getAmountReceived()),
                String.valueOf(inv.getChangeAmount()),
                sanitize(inv.getPaidAt()),
                sanitize(inv.getItemsSummary())
            ))
            .collect(Collectors.toList());
        writeLines(invoicesFile, lines);
    }

    private List<ShiftLog> loadLogs() {
        List<ShiftLog> list = new ArrayList<>();
        for (String line : readLines(logsFile)) {
            String[] p = line.split("\\|", 5);
            if (p.length < 5) {
                continue;
            }
            list.add(new ShiftLog(p[0], p[1], p[2], p[3], p[4]));
        }
        return list;
    }

    private void writeLogs(List<ShiftLog> logs) {
        List<String> lines = logs.stream()
            .map(l -> String.join("|",
                sanitize(l.getTimestamp()),
                sanitize(l.getStaffName()),
                sanitize(l.getCategory()),
                sanitize(l.getTableName()),
                sanitize(l.getDetail())
            ))
            .collect(Collectors.toList());
        writeLines(logsFile, lines);
    }

    private List<String> readLines(Path file) {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                .filter(l -> !l.trim().isEmpty())
                .collect(Collectors.toList());
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc tệp " + file, e);
        }
    }

    private void writeLines(Path file, List<String> lines) {
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi ghi tệp " + file, e);
        }
    }

    private String sanitize(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }
}
