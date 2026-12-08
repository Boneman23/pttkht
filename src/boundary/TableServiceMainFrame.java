package boundary;

import control.TableServiceController;
import entity.DiningTable;
import entity.Invoice;
import entity.OrderItemStatus;
import entity.TableStatus;
import entity.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Cửa sổ chính của Hệ thống Quản lý Phục vụ Bàn Nhà hàng Bia hơi sau khi đăng nhập thành công.
 */
public class TableServiceMainFrame extends JFrame {
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final TableServiceController controller;
    private final UserAccount currentUser;
    private final Runnable onLogout;

    private final JLabel lblEmptyPill;
    private final JLabel lblOccupiedPill;
    private final JLabel lblCleanPill;
    private final JLabel lblReadyPill;
    private final JLabel lblRevenuePill;
    private final JLabel lblClock;

    private final FloorAndOrderPanel floorPanel;
    private final KitchenBarPanel kitchenPanel;
    private final MenuManagerPanel menuPanel;
    private final InvoicesAndShiftPanel invoicesPanel;

    public TableServiceMainFrame(
        TableServiceController controller,
        UserAccount currentUser,
        Runnable onLogout
    ) {
        this.controller = controller;
        this.currentUser = currentUser;
        this.onLogout = onLogout;

        this.lblEmptyPill = UiTheme.createPillLabel("Trống: 0", new Color(22, 163, 74), Color.WHITE);
        this.lblOccupiedPill = UiTheme.createPillLabel("Có khách: 0", new Color(37, 99, 235), Color.WHITE);
        this.lblCleanPill = UiTheme.createPillLabel("Chờ dọn: 0", new Color(217, 119, 6), Color.WHITE);
        this.lblReadyPill = UiTheme.createPillLabel("Món xong: 0", new Color(14, 116, 144), Color.WHITE);
        this.lblRevenuePill = UiTheme.createPillLabel("Doanh thu: 0 đ", new Color(79, 70, 229), Color.WHITE);
        this.lblClock = new JLabel();

        Runnable refreshAll = this::refreshAllTabs;
        this.floorPanel = new FloorAndOrderPanel(controller, currentUser, refreshAll);
        this.kitchenPanel = new KitchenBarPanel(controller, currentUser, refreshAll);
        this.menuPanel = new MenuManagerPanel(controller, currentUser, refreshAll);
        this.invoicesPanel = new InvoicesAndShiftPanel(controller, currentUser, refreshAll, this::logout);

        buildFrame();
        controller.recordShiftStart(currentUser);
        refreshAllTabs();
    }

    private void buildFrame() {
        setTitle("Quản Lý Phục Vụ Bàn - Nhà Hàng Bia Hơi | " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 820);
        setMinimumSize(new Dimension(1140, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_APP);

        // Top Header Bar
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(UiTheme.BG_HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel leftHeader = new JPanel(new BorderLayout(2, 2));
        leftHeader.setOpaque(false);
        JLabel brand = new JLabel("BIA HƠI BÁCH KHOA");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 17));

        JLabel userInfo = new JLabel(
            currentUser.getFullName() + " • " + currentUser.getRole().getDisplayName() + " • " + currentUser.getAssignedArea()
        );
        userInfo.setFont(UiTheme.FONT_SMALL);
        userInfo.setForeground(new Color(148, 163, 184));
        leftHeader.add(brand, BorderLayout.NORTH);
        leftHeader.add(userInfo, BorderLayout.SOUTH);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        rightHeader.setOpaque(false);

        lblClock.setFont(UiTheme.FONT_BOLD);
        lblClock.setForeground(new Color(226, 232, 240));
        lblClock.setText(LocalDateTime.now().format(CLOCK_FMT));

        JButton btnLogout = UiTheme.createButton("Đăng xuất", UiTheme.DANGER, Color.WHITE);
        btnLogout.setPreferredSize(new Dimension(105, 32));
        btnLogout.addActionListener(e -> logout());

        rightHeader.add(lblEmptyPill);
        rightHeader.add(lblOccupiedPill);
        rightHeader.add(lblCleanPill);
        rightHeader.add(lblReadyPill);
        rightHeader.add(lblRevenuePill);
        rightHeader.add(lblClock);
        rightHeader.add(btnLogout);

        header.add(leftHeader, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UiTheme.FONT_BOLD);
        tabs.setBackground(UiTheme.BG_APP);
        tabs.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        tabs.addTab("  1. Sơ đồ Bàn & Order  ", floorPanel);
        tabs.addTab("  2. Bếp & Quầy Bia  ", kitchenPanel);
        tabs.addTab("  3. Quản lý Thực đơn  ", menuPanel);
        tabs.addTab("  4. Hóa đơn & Bàn giao ca  ", invoicesPanel);
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);

        Timer clockTimer = new Timer(1000, e -> lblClock.setText(LocalDateTime.now().format(CLOCK_FMT)));
        clockTimer.start();
    }

    public void refreshAllTabs() {
        floorPanel.refresh();
        kitchenPanel.refresh();
        menuPanel.refresh();
        invoicesPanel.refresh();
        updateKpiBanner();
    }

    private void updateKpiBanner() {
        List<DiningTable> tables = controller.getAllTables();
        long empty = tables.stream().filter(t -> t.getStatus() == TableStatus.TRONG).count();
        long occupied = tables.stream().filter(t -> t.getStatus() == TableStatus.CO_KHACH).count();
        long clean = tables.stream().filter(t -> t.getStatus() == TableStatus.CHO_DON).count();
        long ready = controller.getAllOrders().stream()
            .filter(o -> o.getStatus() == OrderItemStatus.SAN_SANG)
            .count();
        long revenue = controller.getAllInvoices().stream()
            .mapToLong(Invoice::getTotalAmount)
            .sum();

        lblEmptyPill.setText("Trống: " + empty);
        lblOccupiedPill.setText("Có khách: " + occupied);
        lblCleanPill.setText("Chờ dọn: " + clean);
        lblReadyPill.setText("Món sẵn sàng: " + ready);
        lblRevenuePill.setText("Doanh thu: " + TableServiceController.formatMoney(revenue));
    }

    private void logout() {
        dispose();
        if (onLogout != null) {
            onLogout.run();
        }
    }
}
