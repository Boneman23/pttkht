package boundary;

import control.TableServiceController;
import entity.DiningTable;
import entity.Invoice;
import entity.MenuCategory;
import entity.MenuItem;
import entity.OrderItem;
import entity.OrderItemStatus;
import entity.PaymentMethod;
import entity.TableStatus;
import entity.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tab 1: Sơ đồ bàn, Tiếp nhận order, Chăm sóc, Xử lý sự cố và Thanh toán (NV02-NV04, NV07-NV16).
 */
public class FloorAndOrderPanel extends JPanel {
    private final TableServiceController controller;
    private final UserAccount currentUser;
    private final Runnable onDataChanged;

    private String selectedTableId = "B01";
    private final JComboBox<String> cboAreaFilter;
    private final JComboBox<String> cboStatusFilter;
    private final JPanel tableGridPanel;

    private final JLabel lblTableHeader;
    private final JLabel lblTableSubInfo;
    private final JLabel lblSubtotal;
    private final DefaultTableModel orderTableModel;
    private final JTable orderTable;

    private final JButton btnOpenTable;
    private final JButton btnServeReady;
    private final JButton btnEditQty;
    private final JButton btnCancelOrReplace;
    private final JButton btnCareAndIssue;
    private final JButton btnCheckout;
    private final JButton btnMarkCleaned;

    private final JTextField txtMenuSearch;
    private final JComboBox<String> cboCategoryFilter;
    private final DefaultTableModel menuTableModel;
    private final JTable menuTable;
    private final JSpinner spnOrderQty;
    private final JTextField txtOrderNote;
    private final JButton btnAddOrder;

    public FloorAndOrderPanel(
        TableServiceController controller,
        UserAccount currentUser,
        Runnable onDataChanged
    ) {
        this.controller = controller;
        this.currentUser = currentUser;
        this.onDataChanged = onDataChanged;

        this.cboAreaFilter = new JComboBox<>(new String[]{
            "Tất cả khu vực", "Khu A - Trong nhà", "Khu B - Sân vườn", "Khu C - VIP"
        });
        this.cboStatusFilter = new JComboBox<>(new String[]{
            "Tất cả trạng thái", "Trống", "Có khách", "Chờ dọn"
        });
        this.tableGridPanel = new JPanel(new GridLayout(0, 3, 10, 10));

        this.lblTableHeader = new JLabel("Chọn một bàn");
        this.lblTableSubInfo = new JLabel(" ");
        this.lblSubtotal = new JLabel("Tạm tính: 0 đ");

        this.orderTableModel = new DefaultTableModel(
            new Object[]{"Mã", "Tên món / Bia", "Nơi làm", "SL", "Đơn giá", "Thành tiền", "Trạng thái", "Ghi chú / Sự cố"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.orderTable = new JTable(orderTableModel);

        this.btnOpenTable = UiTheme.createButton("Mở bàn / Đón khách", UiTheme.SUCCESS, Color.WHITE);
        this.btnServeReady = UiTheme.createButton("Phục vụ món xong", UiTheme.PRIMARY, Color.WHITE);
        this.btnEditQty = UiTheme.createSecondaryButton("Sửa số lượng");
        this.btnCancelOrReplace = UiTheme.createButton("Hủy / Đổi món", UiTheme.DANGER, Color.WHITE);
        this.btnCareAndIssue = UiTheme.createButton("Chăm sóc & Sự cố", UiTheme.SLATE, Color.WHITE);
        this.btnCheckout = UiTheme.createButton("Thanh toán", UiTheme.INDIGO, Color.WHITE);
        this.btnMarkCleaned = UiTheme.createButton("Dọn bàn xong", UiTheme.WARNING, Color.WHITE);

        this.txtMenuSearch = new JTextField(14);
        this.cboCategoryFilter = new JComboBox<>(new String[]{
            "Tất cả nhóm",
            MenuCategory.BIA.getDisplayName(),
            MenuCategory.DO_UONG.getDisplayName(),
            MenuCategory.MON_NHAU.getDisplayName(),
            MenuCategory.MON_CHINH.getDisplayName()
        });
        this.menuTableModel = new DefaultTableModel(
            new Object[]{"Mã", "Tên món", "Giá", "TG", "Tình trạng"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.menuTable = new JTable(menuTableModel);
        this.spnOrderQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        this.txtOrderNote = new JTextField(14);
        this.btnAddOrder = UiTheme.createButton("+ Thêm món vào bàn", UiTheme.SUCCESS, Color.WHITE);

        buildLayout();
        wireEvents();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UiTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Left: Table Map (NV01, NV02, NV12)
        JPanel leftPanel = UiTheme.createCardPanel("Sơ đồ bàn phục vụ (NV01, NV02, NV12)");
        leftPanel.setLayout(new BorderLayout(8, 8));
        leftPanel.setPreferredSize(new Dimension(385, 0));

        JPanel filterPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        filterPanel.setBackground(UiTheme.BG_CARD);
        JPanel filterComboRow = new JPanel(new GridLayout(1, 2, 6, 6));
        filterComboRow.setBackground(UiTheme.BG_CARD);
        cboAreaFilter.setFont(UiTheme.FONT_SMALL);
        cboStatusFilter.setFont(UiTheme.FONT_SMALL);
        filterComboRow.add(cboAreaFilter);
        filterComboRow.add(cboStatusFilter);
        filterPanel.add(filterComboRow);

        JLabel legend = new JLabel(
            "<html><font color='#16a34a'><b>● Trống</b></font> &nbsp;&nbsp; "
                + "<font color='#2563eb'><b>● Có khách</b></font> &nbsp;&nbsp; "
                + "<font color='#d97706'><b>● Chờ dọn</b></font></html>"
        );
        legend.setFont(UiTheme.FONT_SMALL);
        filterPanel.add(legend);
        leftPanel.add(filterPanel, BorderLayout.NORTH);

        tableGridPanel.setBackground(UiTheme.BG_CARD);
        tableGridPanel.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        JScrollPane gridScroll = new JScrollPane(tableGridPanel);
        gridScroll.setBorder(BorderFactory.createEmptyBorder());
        gridScroll.getVerticalScrollBar().setUnitIncrement(16);
        leftPanel.add(gridScroll, BorderLayout.CENTER);

        // Center: Selected Table Order Detail + Actions
        JPanel centerPanel = UiTheme.createCardPanel("Chi tiết phục vụ bàn đang chọn");
        centerPanel.setLayout(new BorderLayout(8, 8));

        JPanel tableInfoBar = new JPanel(new BorderLayout(6, 4));
        tableInfoBar.setBackground(new Color(248, 250, 252));
        tableInfoBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        lblTableHeader.setFont(UiTheme.FONT_TITLE);
        lblTableHeader.setForeground(UiTheme.TEXT_PRIMARY);
        lblSubtotal.setFont(UiTheme.FONT_TITLE);
        lblSubtotal.setForeground(UiTheme.DANGER);
        lblTableSubInfo.setFont(UiTheme.FONT_SMALL);
        lblTableSubInfo.setForeground(UiTheme.TEXT_MUTED);

        tableInfoBar.add(lblTableHeader, BorderLayout.WEST);
        tableInfoBar.add(lblSubtotal, BorderLayout.EAST);
        tableInfoBar.add(lblTableSubInfo, BorderLayout.SOUTH);
        centerPanel.add(tableInfoBar, BorderLayout.NORTH);

        UiTheme.styleTable(orderTable);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.getColumnModel().getColumn(0).setPreferredWidth(68);
        orderTable.getColumnModel().getColumn(1).setPreferredWidth(175);
        orderTable.getColumnModel().getColumn(2).setPreferredWidth(85);
        orderTable.getColumnModel().getColumn(3).setPreferredWidth(36);
        orderTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        orderTable.getColumnModel().getColumn(5).setPreferredWidth(88);
        orderTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        orderTable.getColumnModel().getColumn(7).setPreferredWidth(145);
        orderTable.getColumnModel().getColumn(6).setCellRenderer(UiTheme.createStatusBadgeRenderer());

        JScrollPane orderScroll = new JScrollPane(orderTable);
        orderScroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        centerPanel.add(orderScroll, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        actionPanel.setBackground(UiTheme.BG_CARD);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        actionPanel.add(btnOpenTable);
        actionPanel.add(btnServeReady);
        actionPanel.add(btnEditQty);
        actionPanel.add(btnCancelOrReplace);
        actionPanel.add(btnCareAndIssue);
        actionPanel.add(btnCheckout);
        actionPanel.add(btnMarkCleaned);
        centerPanel.add(actionPanel, BorderLayout.SOUTH);

        // Right: Menu & Order Entry (NV03, NV04, NV09)
        JPanel rightPanel = UiTheme.createCardPanel("Thực đơn & Gọi món (NV03, NV04, NV09)");
        rightPanel.setLayout(new BorderLayout(8, 8));
        rightPanel.setPreferredSize(new Dimension(370, 0));

        JPanel menuFilter = new JPanel(new GridLayout(2, 1, 6, 6));
        menuFilter.setBackground(UiTheme.BG_CARD);
        JPanel searchRow = new JPanel(new BorderLayout(6, 4));
        searchRow.setBackground(UiTheme.BG_CARD);
        JLabel lblFind = new JLabel("Tìm món:");
        lblFind.setFont(UiTheme.FONT_BOLD);
        txtMenuSearch.setFont(UiTheme.FONT_REGULAR);
        txtMenuSearch.setPreferredSize(new Dimension(180, 30));
        searchRow.add(lblFind, BorderLayout.WEST);
        searchRow.add(txtMenuSearch, BorderLayout.CENTER);
        cboCategoryFilter.setFont(UiTheme.FONT_SMALL);
        menuFilter.add(searchRow);
        menuFilter.add(cboCategoryFilter);
        rightPanel.add(menuFilter, BorderLayout.NORTH);

        UiTheme.styleTable(menuTable);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(42);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(155);
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(72);
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(38);
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(72);
        menuTable.getColumnModel().getColumn(4).setCellRenderer(UiTheme.createStatusBadgeRenderer());

        JScrollPane menuScroll = new JScrollPane(menuTable);
        menuScroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        rightPanel.add(menuScroll, BorderLayout.CENTER);

        JPanel orderEntry = new JPanel(new GridBagLayout());
        orderEntry.setBackground(new Color(248, 250, 252));
        orderEntry.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        spnOrderQty.setFont(UiTheme.FONT_REGULAR);
        txtOrderNote.setFont(UiTheme.FONT_REGULAR);
        txtOrderNote.setPreferredSize(new Dimension(160, 30));

        JLabel lblQty = new JLabel("Số lượng:");
        lblQty.setFont(UiTheme.FONT_BOLD);
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        orderEntry.add(lblQty, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        orderEntry.add(spnOrderQty, gbc);

        JLabel lblNote = new JLabel("Ghi chú:");
        lblNote.setFont(UiTheme.FONT_BOLD);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        orderEntry.add(lblNote, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        orderEntry.add(txtOrderNote, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 4, 2, 4);
        btnAddOrder.setPreferredSize(new Dimension(200, 38));
        orderEntry.add(btnAddOrder, gbc);
        rightPanel.add(orderEntry, BorderLayout.SOUTH);

        JSplitPane rightSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, centerPanel, rightPanel);
        rightSplit.setResizeWeight(0.64);
        rightSplit.setBorder(null);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightSplit);
        mainSplit.setResizeWeight(0.28);
        mainSplit.setBorder(null);
        add(mainSplit, BorderLayout.CENTER);
    }

    private void wireEvents() {
        cboAreaFilter.addActionListener(e -> refreshTableGrid());
        cboStatusFilter.addActionListener(e -> refreshTableGrid());
        txtMenuSearch.getDocument().addDocumentListener((SimpleDocumentListener) e -> refreshMenuTable());
        cboCategoryFilter.addActionListener(e -> refreshMenuTable());

        btnOpenTable.addActionListener(e -> handleOpenTable());
        btnAddOrder.addActionListener(e -> handleAddOrder());
        menuTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    handleAddOrder();
                }
            }
        });
        btnServeReady.addActionListener(e -> handleServeReady());
        btnEditQty.addActionListener(e -> handleEditQty());
        btnCancelOrReplace.addActionListener(e -> handleCancelOrReplace());
        btnCareAndIssue.addActionListener(e -> handleCareAndIssue());
        btnCheckout.addActionListener(e -> handleCheckout());
        btnMarkCleaned.addActionListener(e -> handleMarkCleaned());
    }

    public void refresh() {
        refreshTableGrid();
        refreshSelectedTableDetail();
        refreshMenuTable();
    }

    private void refreshTableGrid() {
        tableGridPanel.removeAll();
        String areaFilter = (String) cboAreaFilter.getSelectedItem();
        String statusFilter = (String) cboStatusFilter.getSelectedItem();

        List<DiningTable> tables = controller.getAllTables().stream()
            .filter(t -> "Tất cả khu vực".equals(areaFilter) || t.getArea().equals(areaFilter))
            .filter(t -> "Tất cả trạng thái".equals(statusFilter) || t.getStatus().getDisplayName().equals(statusFilter))
            .collect(Collectors.toList());

        for (DiningTable t : tables) {
            boolean isSelected = t.getTableId().equals(selectedTableId);
            Color fillBg;
            Color accentColor;
            if (t.getStatus() == TableStatus.TRONG) {
                fillBg = new Color(236, 253, 245);
                accentColor = UiTheme.SUCCESS;
            } else if (t.getStatus() == TableStatus.CO_KHACH) {
                fillBg = new Color(239, 246, 255);
                accentColor = UiTheme.PRIMARY;
            } else {
                fillBg = new Color(255, 251, 235);
                accentColor = UiTheme.WARNING;
            }

            JButton card = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getModel().isRollover() ? fillBg.darker() : fillBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                    // Top accent bar
                    g2.setColor(accentColor);
                    g2.fillRoundRect(0, 0, getWidth(), 6, 6, 6);

                    // Border
                    if (isSelected) {
                        g2.setStroke(new BasicStroke(2.5f));
                        g2.setColor(new Color(30, 58, 138));
                    } else {
                        g2.setStroke(new BasicStroke(1f));
                        g2.setColor(UiTheme.BORDER_LIGHT);
                    }
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setContentAreaFilled(false);
            card.setBorderPainted(false);
            card.setFocusPainted(false);
            card.setOpaque(false);
            card.setRolloverEnabled(true);
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.setPreferredSize(new Dimension(112, 92));
            card.setBorder(BorderFactory.createEmptyBorder(8, 6, 6, 6));

            long readyCount = controller.countReadyItems(t.getTableId());
            long oosCount = controller.countOutOfStockItems(t.getTableId());
            long subtotal = controller.getTableSubtotal(t.getTableId());

            String line2 = t.getStatus() == TableStatus.CO_KHACH
                ? (t.getGuestCount() + " khách<br><b>" + TableServiceController.formatMoney(subtotal) + "</b>")
                : "<font color='#475569'>" + t.getStatus().getDisplayName() + "</font>";

            String alertHtml = "";
            if (readyCount > 0) {
                alertHtml = "<br><font color='#1d4ed8'><b>▶ Bưng " + readyCount + " món</b></font>";
            } else if (oosCount > 0) {
                alertHtml = "<br><font color='#dc2626'><b>! Hết " + oosCount + " món</b></font>";
            }

            JLabel lbl = new JLabel(
                "<html><center><span style='font-size:11px;'><b>" + t.getTableName() + "</b></span>"
                    + " <font color='#64748b'>(" + t.getCapacity() + ")</font><br>"
                    + line2 + alertHtml + "</center></html>"
            );
            lbl.setFont(UiTheme.FONT_SMALL);
            lbl.setForeground(UiTheme.TEXT_PRIMARY);
            lbl.setAlignmentX(CENTER_ALIGNMENT);
            card.add(Box.createVerticalGlue());
            card.add(lbl);
            card.add(Box.createVerticalGlue());

            card.addActionListener(e -> {
                selectedTableId = t.getTableId();
                refreshTableGrid();
                refreshSelectedTableDetail();
            });
            tableGridPanel.add(card);
        }
        tableGridPanel.revalidate();
        tableGridPanel.repaint();
    }

    private void refreshSelectedTableDetail() {
        DiningTable table = controller.getTableById(selectedTableId);
        if (table == null) {
            return;
        }
        lblTableHeader.setText(
            table.getTableName() + " — " + table.getArea() + " [" + table.getStatus().getDisplayName() + "]"
        );

        String sub = "Sức chứa: " + table.getCapacity() + " khách";
        if (table.getStatus() == TableStatus.CO_KHACH) {
            sub += " • Đang phục vụ: " + table.getGuestCount() + " khách • Mở lúc: " + table.getOpenedAt()
                + " • NV: " + table.getAssignedStaff();
            if (!table.getServiceNotes().isEmpty()) {
                sub += " • Ghi chú bàn: " + table.getServiceNotes();
            }
        }
        lblTableSubInfo.setText(sub);
        lblSubtotal.setText("Tạm tính: " + TableServiceController.formatMoney(controller.getTableSubtotal(table.getTableId())));

        orderTableModel.setRowCount(0);
        List<OrderItem> orders = controller.getOrdersByTable(table.getTableId());
        for (OrderItem o : orders) {
            String noteCol = o.getNote();
            if (!o.getIssueNote().isEmpty()) {
                noteCol = (noteCol.isEmpty() ? "" : noteCol + " | ") + o.getIssueNote();
            }
            orderTableModel.addRow(new Object[]{
                o.getOrderItemId(),
                o.getItemName(),
                o.getStation().getDisplayName(),
                o.getQuantity(),
                TableServiceController.formatMoney(o.getUnitPrice()),
                TableServiceController.formatMoney(o.getLineTotal()),
                o.getStatus().getDisplayName(),
                noteCol
            });
        }

        boolean isEmpty = table.getStatus() == TableStatus.TRONG;
        boolean isOccupied = table.getStatus() == TableStatus.CO_KHACH;
        boolean isWaitingClean = table.getStatus() == TableStatus.CHO_DON;

        btnOpenTable.setEnabled(isEmpty);
        btnAddOrder.setEnabled(isOccupied);
        btnServeReady.setEnabled(isOccupied);
        btnEditQty.setEnabled(isOccupied);
        btnCancelOrReplace.setEnabled(isOccupied);
        btnCareAndIssue.setEnabled(isOccupied);
        btnCheckout.setEnabled(isOccupied);
        btnMarkCleaned.setEnabled(isWaitingClean);
    }

    private void refreshMenuTable() {
        menuTableModel.setRowCount(0);
        String q = txtMenuSearch.getText().trim().toLowerCase();
        String cat = (String) cboCategoryFilter.getSelectedItem();

        for (MenuItem m : controller.getAllMenuItems()) {
            if (!"Tất cả nhóm".equals(cat) && !m.getCategory().getDisplayName().equals(cat)) {
                continue;
            }
            if (!q.isEmpty() && !m.getName().toLowerCase().contains(q) && !m.getItemId().toLowerCase().contains(q)) {
                continue;
            }
            String displayName = m.isSpecial() ? "★ " + m.getName() : m.getName();
            String statusText = m.isAvailable() ? "Còn" : "HẾT MÓN";
            menuTableModel.addRow(new Object[]{
                m.getItemId(),
                displayName,
                TableServiceController.formatMoney(m.getPrice()),
                m.getPrepTimeMinutes() + "p",
                statusText
            });
        }
    }

    private void handleOpenTable() {
        DiningTable table = controller.getTableById(selectedTableId);
        if (table == null) {
            return;
        }
        String input = JOptionPane.showInputDialog(
            this,
            "Nhập số lượng khách vào " + table.getTableName() + " (sức chứa " + table.getCapacity() + "):",
            String.valueOf(Math.min(4, table.getCapacity()))
        );
        if (input == null) {
            return;
        }
        try {
            int guests = Integer.parseInt(input.trim());
            String err = controller.openTable(selectedTableId, guests, currentUser);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            onDataChanged.run();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng khách phải là số nguyên dương.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddOrder() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một món trong Thực đơn bên phải.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String menuItemId = (String) menuTableModel.getValueAt(row, 0);
        int qty = (Integer) spnOrderQty.getValue();
        String note = txtOrderNote.getText();

        String err = controller.addOrderItem(selectedTableId, menuItemId, qty, note);
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Không thể gọi món", JOptionPane.WARNING_MESSAGE);
            return;
        }
        spnOrderQty.setValue(1);
        txtOrderNote.setText("");
        onDataChanged.run();
    }

    private void handleServeReady() {
        int row = orderTable.getSelectedRow();
        if (row >= 0) {
            String orderId = (String) orderTableModel.getValueAt(row, 0);
            OrderItem item = controller.getOrdersByTable(selectedTableId).stream()
                .filter(o -> o.getOrderItemId().equals(orderId))
                .findFirst().orElse(null);
            if (item != null && item.getStatus() == OrderItemStatus.SAN_SANG) {
                controller.serveOrderItem(orderId);
                onDataChanged.run();
                return;
            }
        }
        int servedCount = controller.serveAllReadyForTable(selectedTableId);
        if (servedCount == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Hiện chưa có món nào ở trạng thái 'Sẵn sàng' tại bàn này.\nHãy chuyển món sang Sẵn sàng ở tab '2. Bếp & Quầy Bia' trước (NV05 -> NV07).",
                "Chưa có món sẵn sàng",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(this, "Đã phục vụ " + servedCount + " món ra bàn!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            onDataChanged.run();
        }
    }

    private void handleEditQty() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng món trong bảng chi tiết.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String orderId = (String) orderTableModel.getValueAt(row, 0);
        String currentQty = String.valueOf(orderTableModel.getValueAt(row, 3));
        String input = JOptionPane.showInputDialog(this, "Nhập số lượng mới (NV10):", currentQty);
        if (input == null) {
            return;
        }
        try {
            int newQty = Integer.parseInt(input.trim());
            String err = controller.updateOrderQuantity(orderId, newQty);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Không thể sửa", JOptionPane.WARNING_MESSAGE);
                return;
            }
            onDataChanged.run();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCancelOrReplace() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng món cần hủy hoặc đổi.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String orderId = (String) orderTableModel.getValueAt(row, 0);
        String itemName = (String) orderTableModel.getValueAt(row, 1);
        String statusText = (String) orderTableModel.getValueAt(row, 6);

        if (OrderItemStatus.HET_MON.getDisplayName().equals(statusText)) {
            List<MenuItem> availableItems = controller.getAllMenuItems().stream()
                .filter(MenuItem::isAvailable)
                .collect(Collectors.toList());
            if (!availableItems.isEmpty()) {
                String[] options = {"Đổi sang món khác (NV06)", "Hủy luôn món này", "Đóng"};
                int choice = JOptionPane.showOptionDialog(
                    this,
                    "Món \"" + itemName + "\" bị Bếp/Quầy báo hết. Bạn muốn xử lý thế nào?",
                    "Xử lý món hết (NV06)",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
                );
                if (choice == 0) {
                    String[] menuNames = availableItems.stream()
                        .map(m -> m.getItemId() + " - " + m.getName() + " (" + TableServiceController.formatMoney(m.getPrice()) + ")")
                        .toArray(String[]::new);
                    String picked = (String) JOptionPane.showInputDialog(
                        this, "Chọn món thay thế cho khách:", "Đổi món (NV06)",
                        JOptionPane.PLAIN_MESSAGE, null, menuNames, menuNames[0]
                    );
                    if (picked != null) {
                        String newMenuId = picked.split(" - ")[0];
                        String err = controller.replaceOutOfStockItem(orderId, newMenuId, 1, "Đổi thay thế cho " + itemName);
                        if (err != null) {
                            JOptionPane.showMessageDialog(this, err, "Lỗi", JOptionPane.WARNING_MESSAGE);
                        } else {
                            onDataChanged.run();
                        }
                    }
                    return;
                } else if (choice != 1) {
                    return;
                }
            }
        }

        String reason = JOptionPane.showInputDialog(this, "Lý do hủy món \"" + itemName + "\" (NV10):", "Khách đổi ý");
        if (reason == null) {
            return;
        }
        String err = controller.cancelOrderItem(orderId, reason, currentUser);
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Không thể hủy", JOptionPane.WARNING_MESSAGE);
            return;
        }
        onDataChanged.run();
    }

    private void handleCareAndIssue() {
        String[] options = {"Chăm sóc bàn (NV08)", "Báo sự cố món / bàn (NV11)", "Đóng"};
        int choice = JOptionPane.showOptionDialog(
            this,
            "Chọn nghiệp vụ hỗ trợ tại " + selectedTableId + ":",
            "Chăm sóc bàn & Xử lý sự cố",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );
        if (choice == 0) {
            String note = JOptionPane.showInputDialog(
                this,
                "Nhập yêu cầu chăm sóc bàn (VD: Thêm cốc lạnh, thêm đá, khăn giấy, thu dọn đĩa...):",
                "Thêm đá + khăn giấy"
            );
            if (note != null) {
                String err = controller.addTableCareNote(selectedTableId, note, currentUser);
                if (err != null) {
                    JOptionPane.showMessageDialog(this, err, "Thông báo", JOptionPane.WARNING_MESSAGE);
                } else {
                    onDataChanged.run();
                }
            }
        } else if (choice == 1) {
            int row = orderTable.getSelectedRow();
            String orderId = row >= 0 ? (String) orderTableModel.getValueAt(row, 0) : "";
            JTextField txtDetail = new JTextField(24);
            JCheckBox chkWaive = new JCheckBox("Miễn tính tiền / trả lại món đang chọn");
            chkWaive.setEnabled(!orderId.isEmpty());

            JPanel p = new JPanel(new GridLayout(0, 1, 4, 4));
            p.add(new JLabel("Mô tả sự cố (VD: Bia ấm, món ra chậm, nhầm món...):"));
            p.add(txtDetail);
            if (!orderId.isEmpty()) {
                p.add(new JLabel("Dòng món đang chọn: " + orderTableModel.getValueAt(row, 1)));
            }
            p.add(chkWaive);

            int ok = JOptionPane.showConfirmDialog(this, p, "Xử lý sự cố phục vụ (NV11)", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION) {
                String err = controller.reportServiceIssue(selectedTableId, orderId, txtDetail.getText(), chkWaive.isSelected(), currentUser);
                if (err != null) {
                    JOptionPane.showMessageDialog(this, err, "Lỗi", JOptionPane.WARNING_MESSAGE);
                } else {
                    onDataChanged.run();
                }
            }
        }
    }

    private void handleCheckout() {
        DiningTable table = controller.getTableById(selectedTableId);
        if (table == null) {
            return;
        }
        long subtotal = controller.getTableSubtotal(selectedTableId);

        JDialog dialog = new JDialog((java.awt.Frame) null, "Thanh toán " + table.getTableName() + " (NV13, NV14)", true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JSpinner spnDiscount = new JSpinner(new SpinnerNumberModel(0, 0, 100, 5));
        JLabel lblTotalVal = new JLabel(TableServiceController.formatMoney(subtotal));
        lblTotalVal.setFont(UiTheme.FONT_TITLE);
        lblTotalVal.setForeground(UiTheme.DANGER);

        JComboBox<PaymentMethod> cboMethod = new JComboBox<>(PaymentMethod.values());
        JTextField txtReceived = new JTextField(String.valueOf(subtotal), 12);
        JLabel lblChange = new JLabel("0 đ");
        lblChange.setFont(UiTheme.FONT_BOLD);
        lblChange.setForeground(UiTheme.SUCCESS);

        Runnable recalc = () -> {
            int disc = (Integer) spnDiscount.getValue();
            long total = Math.round(subtotal * (100.0 - disc) / 100.0);
            lblTotalVal.setText(TableServiceController.formatMoney(total));
            boolean isCash = cboMethod.getSelectedItem() == PaymentMethod.TIEN_MAT;
            txtReceived.setEnabled(isCash);
            if (!isCash) {
                txtReceived.setText(String.valueOf(total));
                lblChange.setText("0 đ");
            } else {
                try {
                    long rec = Long.parseLong(txtReceived.getText().trim());
                    long chg = rec - total;
                    lblChange.setText(chg >= 0 ? TableServiceController.formatMoney(chg) : "Thiếu tiền!");
                } catch (NumberFormatException ex) {
                    lblChange.setText("Không hợp lệ");
                }
            }
        };

        spnDiscount.addChangeListener(e -> recalc.run());
        cboMethod.addActionListener(e -> recalc.run());
        txtReceived.getDocument().addDocumentListener((SimpleDocumentListener) e -> recalc.run());

        int r = 0;
        gbc.gridx = 0; gbc.gridy = r; form.add(new JLabel("Tạm tính:"), gbc);
        gbc.gridx = 1; form.add(new JLabel(TableServiceController.formatMoney(subtotal)), gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; form.add(new JLabel("Giảm giá (%):"), gbc);
        gbc.gridx = 1; form.add(spnDiscount, gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; form.add(new JLabel("Tổng thanh toán:"), gbc);
        gbc.gridx = 1; form.add(lblTotalVal, gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; form.add(new JLabel("Hình thức:"), gbc);
        gbc.gridx = 1; form.add(cboMethod, gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; form.add(new JLabel("Tiền khách đưa:"), gbc);
        gbc.gridx = 1; form.add(txtReceived, gbc);

        r++;
        gbc.gridx = 0; gbc.gridy = r; form.add(new JLabel("Tiền thừa trả khách:"), gbc);
        gbc.gridx = 1; form.add(lblChange, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        btns.setBackground(UiTheme.BG_APP);
        JButton btnPay = UiTheme.createButton("Xác nhận Thanh toán & Giải phóng bàn", UiTheme.SUCCESS, Color.WHITE);
        JButton btnClose = UiTheme.createSecondaryButton("Hủy");
        btns.add(btnClose);
        btns.add(btnPay);

        btnClose.addActionListener(e -> dialog.dispose());
        btnPay.addActionListener(e -> {
            long rec;
            try {
                rec = Long.parseLong(txtReceived.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Số tiền khách đưa không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            StringBuilder err = new StringBuilder();
            Invoice inv = controller.checkoutTable(
                selectedTableId,
                (Integer) spnDiscount.getValue(),
                (PaymentMethod) cboMethod.getSelectedItem(),
                rec,
                currentUser,
                err
            );
            if (inv == null) {
                JOptionPane.showMessageDialog(dialog, err.toString(), "Chưa thể thanh toán", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dialog.dispose();
            JTextArea billArea = new JTextArea(
                "========= HÓA ĐƠN THANH TOÁN =========\n"
                    + "Mã HĐ: " + inv.getInvoiceId() + " | Bàn: " + inv.getTableName() + "\n"
                    + "Thu ngân/NV: " + inv.getStaffName() + " | Lúc: " + inv.getPaidAt() + "\n"
                    + "--------------------------------------\n"
                    + "Món đã dùng: " + inv.getItemsSummary() + "\n"
                    + "--------------------------------------\n"
                    + "Tạm tính: " + TableServiceController.formatMoney(inv.getSubtotal()) + "\n"
                    + "Giảm giá: " + inv.getDiscountPercent() + "%\n"
                    + "TỔNG CỘNG: " + TableServiceController.formatMoney(inv.getTotalAmount()) + "\n"
                    + "Hình thức: " + inv.getPaymentMethod().getDisplayName() + "\n"
                    + "Khách đưa: " + TableServiceController.formatMoney(inv.getAmountReceived()) + "\n"
                    + "Tiền thừa: " + TableServiceController.formatMoney(inv.getChangeAmount()) + "\n"
                    + "======================================\n"
                    + "Bàn đã chuyển sang trạng thái [Chờ dọn] (NV15)."
            );
            billArea.setEditable(false);
            billArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(billArea), "Thanh toán thành công", JOptionPane.INFORMATION_MESSAGE);
            onDataChanged.run();
        });

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btns, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void handleMarkCleaned() {
        String err = controller.markTableCleaned(selectedTableId, currentUser);
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        onDataChanged.run();
    }
}
