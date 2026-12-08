package boundary;

import control.TableServiceController;
import entity.DiningTable;
import entity.OrderItem;
import entity.OrderItemStatus;
import entity.Station;
import entity.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tab 2: Màn hình điều phối Bếp & Quầy Bia (NV05, NV06).
 */
public class KitchenBarPanel extends JPanel {
    private final TableServiceController controller;
    private final UserAccount currentUser;
    private final Runnable onDataChanged;

    private final DefaultTableModel kitchenModel;
    private final JTable kitchenTable;
    private final DefaultTableModel barModel;
    private final JTable barTable;

    public KitchenBarPanel(
        TableServiceController controller,
        UserAccount currentUser,
        Runnable onDataChanged
    ) {
        this.controller = controller;
        this.currentUser = currentUser;
        this.onDataChanged = onDataChanged;

        Object[] cols = {"Mã", "Bàn", "Tên món", "SL", "Giờ gọi", "Trạng thái", "Ghi chú"};
        this.kitchenModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        this.kitchenTable = new JTable(kitchenModel);

        this.barModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        this.barTable = new JTable(barModel);

        buildLayout();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UiTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel kitchenPanel = createStationPanel("Bộ phận BẾP (Món ăn / Món nhậu)", kitchenTable, Station.BEP);
        JPanel barPanel = createStationPanel("Bộ phận QUẦY BIA / ĐỒ UỐNG", barTable, Station.QUAY);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kitchenPanel, barPanel);
        split.setResizeWeight(0.5);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    private JPanel createStationPanel(String title, JTable table, Station station) {
        JPanel panel = UiTheme.createCardPanel(title);
        panel.setLayout(new BorderLayout(8, 8));

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(5).setCellRenderer(UiTheme.createStatusBadgeRenderer());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        btns.setBackground(UiTheme.BG_CARD);
        JButton btnOutOfStock = UiTheme.createButton("Báo Hết món (NV06)", UiTheme.DANGER, Color.WHITE);
        JButton btnAdvance = UiTheme.createButton("Chuyển bước tiếp theo (Làm / Sẵn sàng)", UiTheme.PRIMARY, Color.WHITE);

        btnAdvance.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một món trong hàng đợi " + station.getDisplayName() + ".");
                return;
            }
            String orderId = (String) table.getValueAt(row, 0);
            String err = controller.advanceStationStatus(orderId);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            onDataChanged.run();
        });

        btnOutOfStock.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn món không thể phục vụ.");
                return;
            }
            String orderId = (String) table.getValueAt(row, 0);
            String reason = JOptionPane.showInputDialog(this, "Lý do hết món (NV06):", "Hết nguyên liệu");
            if (reason == null) {
                return;
            }
            String err = controller.markOutOfStock(orderId, reason, currentUser);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            onDataChanged.run();
        });

        btns.add(btnOutOfStock);
        btns.add(btnAdvance);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    public void refresh() {
        fillModel(kitchenModel, Station.BEP);
        fillModel(barModel, Station.QUAY);
    }

    private void fillModel(DefaultTableModel model, Station station) {
        model.setRowCount(0);
        List<OrderItem> list = controller.getAllOrders().stream()
            .filter(o -> o.getStation() == station)
            .filter(o -> o.getStatus() == OrderItemStatus.DA_DAT
                || o.getStatus() == OrderItemStatus.DANG_CHUAN_BI
                || o.getStatus() == OrderItemStatus.SAN_SANG)
            .collect(Collectors.toList());

        for (OrderItem o : list) {
            DiningTable t = controller.getTableById(o.getTableId());
            String tName = t != null ? t.getTableName() : o.getTableId();
            model.addRow(new Object[]{
                o.getOrderItemId(),
                tName,
                o.getItemName(),
                o.getQuantity(),
                o.getOrderedAt(),
                o.getStatus().getDisplayName(),
                o.getNote()
            });
        }
    }
}
