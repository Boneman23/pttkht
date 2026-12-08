package boundary;

import control.TableServiceController;
import entity.MenuCategory;
import entity.MenuItem;
import entity.Station;
import entity.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Tab 3: Quản lý Thực đơn & Trạng thái Còn/Hết món (NV03, NV06).
 */
public class MenuManagerPanel extends JPanel {
    private final TableServiceController controller;
    private final UserAccount currentUser;
    private final Runnable onDataChanged;

    private final DefaultTableModel model;
    private final JTable table;

    public MenuManagerPanel(
        TableServiceController controller,
        UserAccount currentUser,
        Runnable onDataChanged
    ) {
        this.controller = controller;
        this.currentUser = currentUser;
        this.onDataChanged = onDataChanged;

        this.model = new DefaultTableModel(
            new Object[]{"Mã", "Tên món", "Nhóm", "Bộ phận", "Đơn giá", "Thời gian", "Đặc biệt", "Tình trạng", "Mô tả"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        this.table = new JTable(model);

        buildLayout();
        refresh();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8, 8));
        setBackground(UiTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel listCard = UiTheme.createCardPanel("Danh sách thực đơn nhà hàng (NV03)");
        listCard.setLayout(new BorderLayout(8, 8));

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(7).setCellRenderer(UiTheme.createStatusBadgeRenderer());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT));
        listCard.add(scroll, BorderLayout.CENTER);

        JPanel toggleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        toggleBar.setBackground(UiTheme.BG_CARD);
        JButton btnToggle = UiTheme.createButton("Đổi trạng thái Còn món / Hết món", UiTheme.WARNING, Color.WHITE);
        btnToggle.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một món trong bảng.");
                return;
            }
            String itemId = (String) model.getValueAt(row, 0);
            controller.toggleMenuAvailability(itemId, currentUser);
            onDataChanged.run();
        });
        toggleBar.add(btnToggle);
        listCard.add(toggleBar, BorderLayout.SOUTH);
        add(listCard, BorderLayout.CENTER);

        JPanel addPanel = UiTheme.createCardPanel("Thêm món mới vào thực đơn");
        addPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtName = new JTextField(16);
        txtName.setFont(UiTheme.FONT_REGULAR);
        txtName.setPreferredSize(new Dimension(180, 30));

        JComboBox<MenuCategory> cboCat = new JComboBox<>(MenuCategory.values());
        JComboBox<Station> cboStation = new JComboBox<>(Station.values());
        JTextField txtPrice = new JTextField("50000", 8);
        txtPrice.setFont(UiTheme.FONT_REGULAR);
        txtPrice.setPreferredSize(new Dimension(100, 30));

        JSpinner spnPrep = new JSpinner(new SpinnerNumberModel(10, 1, 120, 1));
        JCheckBox chkSpecial = new JCheckBox("Món đặc biệt");
        chkSpecial.setBackground(UiTheme.BG_CARD);
        chkSpecial.setFont(UiTheme.FONT_BOLD);

        JTextField txtDesc = new JTextField(18);
        txtDesc.setFont(UiTheme.FONT_REGULAR);
        txtDesc.setPreferredSize(new Dimension(200, 30));

        JButton btnAdd = UiTheme.createButton("+ Thêm món mới", UiTheme.SUCCESS, Color.WHITE);

        gbc.gridx = 0; gbc.gridy = 0; addPanel.add(boldLabel("Tên món:"), gbc);
        gbc.gridx = 1; addPanel.add(txtName, gbc);
        gbc.gridx = 2; addPanel.add(boldLabel("Nhóm:"), gbc);
        gbc.gridx = 3; addPanel.add(cboCat, gbc);
        gbc.gridx = 4; addPanel.add(boldLabel("Bộ phận:"), gbc);
        gbc.gridx = 5; addPanel.add(cboStation, gbc);

        gbc.gridx = 0; gbc.gridy = 1; addPanel.add(boldLabel("Đơn giá (đ):"), gbc);
        gbc.gridx = 1; addPanel.add(txtPrice, gbc);
        gbc.gridx = 2; addPanel.add(boldLabel("Thời gian (phút):"), gbc);
        gbc.gridx = 3; addPanel.add(spnPrep, gbc);
        gbc.gridx = 4; gbc.gridwidth = 2; addPanel.add(chkSpecial, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; addPanel.add(boldLabel("Mô tả:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; addPanel.add(txtDesc, gbc);
        gbc.gridx = 4; gbc.gridwidth = 2; addPanel.add(btnAdd, gbc);

        btnAdd.addActionListener(e -> {
            try {
                long price = Long.parseLong(txtPrice.getText().trim());
                String err = controller.addMenuItem(
                    txtName.getText(),
                    (MenuCategory) cboCat.getSelectedItem(),
                    (Station) cboStation.getSelectedItem(),
                    price,
                    (Integer) spnPrep.getValue(),
                    chkSpecial.isSelected(),
                    txtDesc.getText()
                );
                if (err != null) {
                    JOptionPane.showMessageDialog(this, err, "Lỗi", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                txtName.setText("");
                txtDesc.setText("");
                onDataChanged.run();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Đơn giá phải là số nguyên.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(addPanel, BorderLayout.SOUTH);
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.FONT_BOLD);
        l.setForeground(UiTheme.TEXT_PRIMARY);
        return l;
    }

    public void refresh() {
        model.setRowCount(0);
        for (MenuItem m : controller.getAllMenuItems()) {
            model.addRow(new Object[]{
                m.getItemId(),
                m.getName(),
                m.getCategory().getDisplayName(),
                m.getStation().getDisplayName(),
                TableServiceController.formatMoney(m.getPrice()),
                m.getPrepTimeMinutes() + " phút",
                m.isSpecial() ? "Có" : "-",
                m.isAvailable() ? "Còn món" : "HẾT MÓN",
                m.getDescription()
            });
        }
    }
}
