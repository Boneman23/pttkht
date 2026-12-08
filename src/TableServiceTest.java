import control.TableServiceController;
import entity.DiningTable;
import entity.Invoice;
import entity.MenuItem;
import entity.OrderItem;
import entity.OrderItemStatus;
import entity.PaymentMethod;
import entity.TableStatus;
import entity.UserAccount;
import entity.UserRole;
import entity.AccountStatus;
import repository.FileRestaurantRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Kiểm thử tự động toàn bộ quy trình nghiệp vụ phục vụ bàn nhà hàng bia hơi (NV01 - NV17).
 */
public class TableServiceTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        Path tempDir = Files.createTempDirectory("ptt_restaurant_test_");
        try {
            FileRestaurantRepository repo = new FileRestaurantRepository(tempDir);
            TableServiceController controller = new TableServiceController(repo);
            UserAccount waiter = new UserAccount("phucvu1", "hash", "Trần Thị Lan", AccountStatus.ACTIVE, 0, UserRole.WAITER, "Khu A");

            // NV01: Nhận ca
            controller.recordShiftStart(waiter);
            assertTrue("NV01_shift_log_added", !controller.getAllShiftLogs().isEmpty());

            // NV02: Mở bàn B02 (đang Trống)
            String openErr = controller.openTable("B02", 4, waiter);
            assertTrue("NV02_open_empty_table", openErr == null);
            assertTrue("NV02_table_status_CO_KHACH", controller.getTableById("B02").getStatus() == TableStatus.CO_KHACH);

            // NV04 & NV09: Gọi bia (M02) và món ăn (M07) cho B02
            String ordErr1 = controller.addOrderItem("B02", "M02", 2, "Ít bọt");
            String ordErr2 = controller.addOrderItem("B02", "M07", 1, "");
            assertTrue("NV04_add_orders_success", ordErr1 == null && ordErr2 == null);
            List<OrderItem> b02Orders = controller.getOrdersByTable("B02");
            assertTrue("NV04_order_count_is_2", b02Orders.size() == 2);

            // Thử gọi món đang Hết (M13) -> bị từ chối
            String oosOrderErr = controller.addOrderItem("B02", "M13", 1, "");
            assertTrue("NV03_reject_unavailable_item", oosOrderErr != null);

            // NV05: Bếp/Quầy chuyển trạng thái M02 -> Đang chuẩn bị -> Sẵn sàng
            OrderItem beerOrder = b02Orders.get(0);
            assertTrue("NV05_advance_to_preparing", controller.advanceStationStatus(beerOrder.getOrderItemId()) == null);
            assertTrue("NV05_advance_to_ready", controller.advanceStationStatus(beerOrder.getOrderItemId()) == null);
            assertTrue("NV12_ready_count_is_1", controller.countReadyItems("B02") == 1);

            // NV06: Báo hết món M07 -> đổi sang M08
            OrderItem foodOrder = b02Orders.get(1);
            assertTrue("NV06_mark_out_of_stock", controller.markOutOfStock(foodOrder.getOrderItemId(), "Hết nem", waiter) == null);
            assertTrue("NV06_menu_marked_unavailable", !controller.getMenuItemById("M07").isAvailable());
            assertTrue("NV06_replace_item", controller.replaceOutOfStockItem(foodOrder.getOrderItemId(), "M08", 1, "Đổi đậu phụ") == null);

            // NV07: Phục vụ bia đã Sẵn sàng
            assertTrue("NV07_serve_ready_beer", controller.serveOrderItem(beerOrder.getOrderItemId()) == null);

            // NV13: Chưa phục vụ hết món (M08 mới Đã đặt) -> không cho thanh toán
            StringBuilder checkoutErr = new StringBuilder();
            Invoice blockedInv = controller.checkoutTable("B02", 0, PaymentMethod.TIEN_MAT, 200000, waiter, checkoutErr);
            assertTrue("NV13_block_checkout_with_pending_items", blockedInv == null && checkoutErr.length() > 0);

            // Đưa M08 qua Bếp -> Sẵn sàng -> Phục vụ
            OrderItem replacement = controller.getOrdersByTable("B02").stream()
                .filter(o -> o.getMenuItemId().equals("M08"))
                .findFirst().orElse(null);
            assertTrue("NV06_replacement_exists", replacement != null);
            controller.advanceStationStatus(replacement.getOrderItemId());
            controller.advanceStationStatus(replacement.getOrderItemId());
            controller.serveOrderItem(replacement.getOrderItemId());

            // NV08 & NV11: Chăm sóc bàn + ghi nhận sự cố
            assertTrue("NV08_care_note", controller.addTableCareNote("B02", "Thêm cốc đá", waiter) == null);
            assertTrue("NV11_report_issue", controller.reportServiceIssue("B02", "", "Đổi đá mới vì hơi tan", false, waiter) == null);

            // NV14 & NV15: Thanh toán thành công (2 * 42.000 + 1 * 45.000 = 129.000 đ), khách đưa 150.000 -> thừa 21.000 đ
            StringBuilder payErr = new StringBuilder();
            Invoice inv = controller.checkoutTable("B02", 0, PaymentMethod.TIEN_MAT, 150000, waiter, payErr);
            assertTrue("NV14_checkout_success", inv != null && inv.getTotalAmount() == 129000 && inv.getChangeAmount() == 21000);
            assertTrue("NV15_table_waiting_clean", controller.getTableById("B02").getStatus() == TableStatus.CHO_DON);

            // NV16: Dọn bàn xong -> Trống
            assertTrue("NV16_table_cleaned", controller.markTableCleaned("B02", waiter) == null);
            DiningTable cleaned = controller.getTableById("B02");
            assertTrue("NV16_table_status_TRONG", cleaned.getStatus() == TableStatus.TRONG && cleaned.getGuestCount() == 0);

            // NV17: Bàn giao ca
            controller.recordShiftHandover(waiter, "Ca tối bàn giao đầy đủ.");
            assertTrue("NV17_handover_logged", controller.buildShiftSummaryText().contains("TỔNG KẾT CA"));

            System.out.println("\nKET QUA KIEM THU PHUC VU BAN: " + passed + " PASS, " + failed + " FAIL");
            if (failed > 0) {
                System.exit(1);
            }
        } finally {
            Files.walk(tempDir)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
        }
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }
}
