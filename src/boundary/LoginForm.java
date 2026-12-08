package boundary;

import control.LoginController;
import control.LoginResult;
import entity.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

/**
 * Lớp biên (<<boundary>>) giao tiếp với tác nhân User thông qua giao diện Swing hiện đại.
 */
public class LoginForm extends JFrame implements ILoginView {
    private final LoginController controller;
    private final Consumer<UserAccount> onLoginSuccess;
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JButton btnLogin;
    private final JLabel lblStatus;

    public LoginForm(LoginController controller) {
        this(controller, null);
    }

    public LoginForm(LoginController controller, Consumer<UserAccount> onLoginSuccess) {
        this.controller = controller;
        this.onLoginSuccess = onLoginSuccess;
        this.txtUsername = new JTextField(22);
        this.txtPassword = new JPasswordField(22);
        this.btnLogin = UiTheme.createButton("ĐĂNG NHẬP", UiTheme.PRIMARY, Color.WHITE);
        this.lblStatus = new JLabel(" ");
        initUI();
    }

    private void initUI() {
        setTitle("Đăng nhập hệ thống — Nhà hàng Bia hơi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_APP);

        // Top banner
        JPanel banner = new JPanel(new BorderLayout(4, 4));
        banner.setBackground(UiTheme.BG_HEADER);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 26, 18, 26));

        JLabel title = new JLabel("BIA HƠI BÁCH KHOA", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Hệ thống Quản lý Phục vụ Bàn & Order", JLabel.CENTER);
        subtitle.setFont(UiTheme.FONT_SMALL);
        subtitle.setForeground(new Color(148, 163, 184));

        banner.add(title, BorderLayout.CENTER);
        banner.add(subtitle, BorderLayout.SOUTH);
        root.add(banner, BorderLayout.NORTH);

        // Center card
        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setBackground(UiTheme.BG_APP);
        cardWrapper.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UiTheme.BG_CARD);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT, 1),
            BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtUsername.setFont(UiTheme.FONT_REGULAR);
        txtUsername.setPreferredSize(new Dimension(250, 34));
        txtPassword.setFont(UiTheme.FONT_REGULAR);
        txtPassword.setPreferredSize(new Dimension(250, 34));

        JLabel lblUser = new JLabel("Tên đăng nhập");
        lblUser.setFont(UiTheme.FONT_BOLD);
        lblUser.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1;
        formPanel.add(lblUser, gbc);

        gbc.gridy = 1;
        formPanel.add(txtUsername, gbc);

        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(UiTheme.FONT_BOLD);
        lblPass.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = 2;
        formPanel.add(lblPass, gbc);

        gbc.gridy = 3;
        formPanel.add(txtPassword, gbc);

        lblStatus.setFont(UiTheme.FONT_SMALL.deriveFont(Font.BOLD));
        lblStatus.setForeground(UiTheme.DANGER);
        gbc.gridy = 4;
        formPanel.add(lblStatus, gbc);

        btnLogin.setPreferredSize(new Dimension(250, 40));
        gbc.gridy = 5;
        gbc.insets = new Insets(10, 4, 10, 4);
        formPanel.add(btnLogin, gbc);

        // Quick-fill helper bar for demoing different roles
        JLabel quickTitle = new JLabel("Chọn nhanh tài khoản mẫu (mật khẩu 123456):");
        quickTitle.setFont(UiTheme.FONT_SMALL);
        quickTitle.setForeground(UiTheme.TEXT_MUTED);
        gbc.gridy = 6;
        gbc.insets = new Insets(6, 4, 4, 4);
        formPanel.add(quickTitle, gbc);

        JPanel quickBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        quickBar.setBackground(UiTheme.BG_CARD);
        quickBar.add(createQuickFillButton("Phục vụ", "phucvu1", "123456"));
        quickBar.add(createQuickFillButton("Bếp/Quầy", "bep1", "123456"));
        quickBar.add(createQuickFillButton("Thu ngân", "thungan", "123456"));
        quickBar.add(createQuickFillButton("Quản lý", "admin", "123456"));
        quickBar.add(createQuickFillButton("Đã khóa", "locked_user", "123456"));
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        formPanel.add(quickBar, gbc);

        cardWrapper.add(formPanel, BorderLayout.CENTER);
        root.add(cardWrapper, BorderLayout.CENTER);
        setContentPane(root);

        btnLogin.addActionListener(e -> submitLogin());
        getRootPane().setDefaultButton(btnLogin);

        pack();
        setLocationRelativeTo(null);
    }

    private JButton createQuickFillButton(String label, String username, String password) {
        JButton b = UiTheme.createSecondaryButton(label);
        b.setFont(UiTheme.FONT_SMALL.deriveFont(Font.BOLD));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width, 28));
        b.addActionListener(e -> {
            txtUsername.setText(username);
            txtPassword.setText(password);
            lblStatus.setText(" ");
            txtPassword.requestFocusInWindow();
        });
        return b;
    }

    @Override
    public void displayLoginForm() {
        setVisible(true);
        txtUsername.requestFocusInWindow();
    }

    /**
     * Tiếp nhận thông tin từ form và chuyển cho LoginController xử lý.
     */
    public void submitLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        LoginResult result = controller.login(username, password);
        if (result.isSuccess()) {
            showSuccessMessage(result.getMessage(), result.getAccount());
        } else {
            showErrorMessage(result.getMessage());
        }
    }

    @Override
    public void showSuccessMessage(String message, UserAccount account) {
        lblStatus.setForeground(UiTheme.SUCCESS);
        lblStatus.setText(message);
        if (onLoginSuccess != null) {
            dispose();
            onLoginSuccess.accept(account);
            return;
        }
        JOptionPane.showMessageDialog(
            this,
            message + "\nTài khoản: " + account.getUsername(),
            "Đăng nhập thành công",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    @Override
    public void showErrorMessage(String message) {
        lblStatus.setForeground(UiTheme.DANGER);
        lblStatus.setText(message);
        txtPassword.setText("");
        txtPassword.requestFocusInWindow();
    }
}
