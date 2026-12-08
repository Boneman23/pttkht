package boundary;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Hệ thống màu sắc, font chữ và component tùy biến giúp giao diện Swing hiện đại, dễ nhìn trên Windows.
 */
public final class UiTheme {
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    public static final Color BG_APP = new Color(241, 245, 249);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER = new Color(15, 23, 42);
    public static final Color BORDER_LIGHT = new Color(203, 213, 225);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color INDIGO = new Color(79, 70, 229);
    public static final Color SLATE = new Color(71, 85, 105);
    public static final Color SECONDARY_BG = new Color(226, 232, 240);

    private UiTheme() {
    }

    /**
     * Tạo nút bấm bo tròn tự vẽ nền để tránh lỗi Windows LookAndFeel làm mất màu nút.
     */
    public static JButton createButton(String text, Color bgColor, Color fgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill;
                if (!isEnabled()) {
                    fill = new Color(226, 232, 240);
                } else if (getModel().isPressed()) {
                    fill = bgColor.darker();
                } else if (getModel().isRollover()) {
                    fill = darken(bgColor, 0.10f);
                } else {
                    fill = bgColor;
                }

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                if (bgColor.equals(SECONDARY_BG) && isEnabled()) {
                    g2.setColor(BORDER_LIGHT);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(FONT_BOLD);
        btn.setForeground(fgColor);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(7, 12, 7, 12));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 8, 36));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text, SECONDARY_BG, TEXT_PRIMARY);
    }

    public static JPanel createCardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        Border outer = BorderFactory.createLineBorder(BORDER_LIGHT, 1);
        Border titled = BorderFactory.createTitledBorder(
            outer,
            " " + title + " ",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            FONT_BOLD,
            TEXT_PRIMARY
        );
        panel.setBorder(BorderFactory.createCompoundBorder(
            titled,
            BorderFactory.createEmptyBorder(6, 8, 8, 8)
        ));
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(30);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(6, 2));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        header.setReorderingAllowed(false);
    }

    /**
     * Renderer tô màu chữ trạng thái món trong bảng để dễ nhận biết ngay.
     */
    public static DefaultTableCellRenderer createStatusBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setFont(FONT_BOLD);
                lbl.setHorizontalAlignment(CENTER);
                String text = value == null ? "" : value.toString();

                if (!isSelected) {
                    if (text.contains("Sẵn sàng") || text.contains("Còn")) {
                        lbl.setForeground(new Color(21, 128, 61));
                        lbl.setBackground(new Color(220, 252, 231));
                    } else if (text.contains("Hết") || text.contains("HẾT") || text.contains("Đã hủy")) {
                        lbl.setForeground(new Color(185, 28, 28));
                        lbl.setBackground(new Color(254, 226, 226));
                    } else if (text.contains("Đang chuẩn bị")) {
                        lbl.setForeground(new Color(29, 78, 216));
                        lbl.setBackground(new Color(219, 234, 254));
                    } else if (text.contains("Đã đặt")) {
                        lbl.setForeground(new Color(180, 83, 9));
                        lbl.setBackground(new Color(254, 243, 199));
                    } else if (text.contains("Đã phục vụ")) {
                        lbl.setForeground(new Color(71, 85, 105));
                        lbl.setBackground(new Color(241, 245, 249));
                    } else {
                        lbl.setForeground(TEXT_PRIMARY);
                        lbl.setBackground(Color.WHITE);
                    }
                }
                lbl.setOpaque(true);
                return lbl;
            }
        };
    }

    public static JLabel createPillLabel(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(FONT_SMALL.deriveFont(Font.BOLD));
        lbl.setForeground(fg);
        lbl.setOpaque(false);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return lbl;
    }

    private static Color darken(Color color, float fraction) {
        int r = Math.max(0, Math.round(color.getRed() * (1 - fraction)));
        int g = Math.max(0, Math.round(color.getGreen() * (1 - fraction)));
        int b = Math.max(0, Math.round(color.getBlue() * (1 - fraction)));
        return new Color(r, g, b);
    }
}
