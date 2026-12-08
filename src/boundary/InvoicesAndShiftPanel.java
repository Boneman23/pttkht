package boundary;

import control.TableServiceController;
import entity.Invoice;
import entity.ShiftLog;
import entity.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

/**
 * Tab 4: Lịch sử Hóa đơn, Nhật ký phục vụ và Bàn giao ca (NV13, NV14, NV17).
 */
public class InvoicesAndShiftPanel extends JPanel {
    private final TableServiceController controller;
    private final UserAccount currentUser;
    private final Runnable onDataChanged;
    private final Runnable onLogoutRequested;

    private final DefaultTableModel invoiceModel;
    private final JTable invoiceTable;
    private final DefaultTableModel logModel;
    private final JTable logTable;
    private final JTextArea txtShiftSummary;

    public InvoicesAndShiftPanel(
        TableServiceController controller,
        UserAccount currentUser,
        Runnable onDataChanged,
        Runnable onLogoutRequested
    ) {
        this.controller = controller;
        this.currentUser = currentUser;
        this.onDataChanged = onDataChanged;
        this.onLogoutRequested = onLogoutRequested;

        this.invoiceModel = new DefaultTableModel(
            new Object[]{"Mã HĐ", "Bàn", "Giờ TT", "Thu ngân/NV", "Tạm tính", "Giảm", "Tổng tiền", "Hình thức", "Chi tiết món"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        this.invoiceTable = new JTable(invoiceModel);

        this.logModel = new DefaultTableModel(
            new Object[]{"Thời gian", "Nhân viên", "Nghiệp vụ", "Bàn", "Nội dung"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        this.logTable = new JTable(logModel);
        this.txtShiftSummary = new JTextArea(5, 40);

        buildLayout();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UiTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = UiTheme.createCardPanel("Danh sách Hóa đơn đã thanh toán (NV13, NV14)");
        top.setLayout(new BorderLayout(6, 6));
        UiTheme.styleTable(invoiceTable);
        invoiceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane invScroll = new JScrollPane(invoiceTable);
        invScroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        top.add(invScroll, BorderLayout.CENTER);

        JPanel bottom = UiTheme.createCardPanel("Nhật ký vận hành & Bàn giao ca (NV01, NV11, NV17)");
        bottom.setLayout(new BorderLayout(8, 8));
        UiTheme.styleTable(logTable);
        JScrollPane logScroll = new JScrollPane(logTable);
        logScroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        bottom.add(logScroll, BorderLayout.CENTER);

        JPanel handoverBox = new JPanel(new BorderLayout(8, 8));
        handoverBox.setBackground(UiTheme.BG_CARD);
        txtShiftSummary.setEditable(false);
        txtShiftSummary.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtShiftSummary.setForeground(UiTheme.TEXT_PRIMARY);
        txtShiftSummary.setBackground(new Color(248, 250, 252));
        txtShiftSummary.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane sumScroll = new JScrollPane(txtShiftSummary);
        sumScroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        handoverBox.add(sumScroll, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        btns.setBackground(UiTheme.BG_CARD);
        JButton btnHandoverAndLogout = UiTheme.createButton(
            "Ghi nhận Bàn giao ca & Đăng xuất (NV17)", UiTheme.DANGER, Color.WHITE
        );
        btnHandoverAndLogout.addActionListener(e -> {
            String note = JOptionPane.showInputDialog(
                this,
                controller.buildShiftSummaryText() + "\n\nNhập ghi chú bàn giao ca cho ca sau / quản lý:",
                "Bàn giao ca ổn định."
            );
            if (note != null) {
                controller.recordShiftHandover(currentUser, note);
                onDataChanged.run();
                onLogoutRequested.run();
            }
        });
        btns.add(btnHandoverAndLogout);
        handoverBox.add(btns, BorderLayout.SOUTH);

        bottom.add(handoverBox, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        split.setResizeWeight(0.42);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    public void refresh() {
        invoiceModel.setRowCount(0);
        List<Invoice> invoices = controller.getAllInvoices();
        for (int i = invoices.size() - 1; i >= 0; i--) {
            Invoice inv = invoices.get(i);
            invoiceModel.addRow(new Object[]{
                inv.getInvoiceId(),
                inv.getTableName(),
                inv.getPaidAt(),
                inv.getStaffName(),
                TableServiceController.formatMoney(inv.getSubtotal()),
                inv.getDiscountPercent() + "%",
                TableServiceController.formatMoney(inv.getTotalAmount()),
                inv.getPaymentMethod().getDisplayName(),
                inv.getItemsSummary()
            });
        }

        logModel.setRowCount(0);
        List<ShiftLog> logs = controller.getAllShiftLogs();
        for (int i = logs.size() - 1; i >= 0; i--) {
            ShiftLog l = logs.get(i);
            logModel.addRow(new Object[]{
                l.getTimestamp(),
                l.getStaffName(),
                l.getCategory(),
                l.getTableName(),
                l.getDetail()
            });
        }

        txtShiftSummary.setText(controller.buildShiftSummaryText());
    }
}
