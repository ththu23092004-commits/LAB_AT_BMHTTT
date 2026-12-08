
package week_05;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class frm_BCrypt extends JFrame {

    private JTextField txt_user;
    private JPasswordField txt_password;

    private JButton btn_hash;
    private JButton btn_verify;
    private JButton btn_register;
    private JButton btn_login;

    private JTextArea txt_hash;

    private JLabel lbl_result;
    private JLabel lbl_status;

    public frm_BCrypt() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {

        setTitle("BCrypt Password");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 540);
        setMinimumSize(new Dimension(680, 480));

        // Tiêu đề
        JLabel lbl_title = new JLabel(
                "BĂM MẬT KHẨU BẰNG BCRYPT",
                SwingConstants.CENTER);

        lbl_title.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        lbl_title.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 5));

        // Username và Password
        txt_user = new JTextField("sinhvien01");
        txt_password = new JPasswordField();

        JPanel pnl_input = new JPanel(
                new GridLayout(3, 2, 12, 12));

        pnl_input.setBorder(
                BorderFactory.createEmptyBorder(15, 25, 15, 25));

        pnl_input.add(new JLabel("Username:"));
        pnl_input.add(txt_user);

        pnl_input.add(new JLabel("Password:"));
        pnl_input.add(txt_password);

        pnl_input.add(new JLabel("(Ít nhất 8 ký tự)"));
        pnl_input.add(new JLabel(""));

        // Các nút Hash và Verify
        btn_hash = new JButton("Hash Password");
        btn_verify = new JButton("Verify Password");

        JPanel pnl_hash_buttons = new JPanel();
        pnl_hash_buttons.add(btn_hash);
        pnl_hash_buttons.add(btn_verify);

        // Ô hiển thị BCrypt hash
        txt_hash = new JTextArea(2, 50);
        txt_hash.setLineWrap(true);
        txt_hash.setWrapStyleWord(true);
        txt_hash.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scroll_hash = new JScrollPane(txt_hash);

        JPanel pnl_hash = new JPanel(new BorderLayout(5, 5));
        pnl_hash.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 10, 25));

        pnl_hash.add(
                new JLabel("BCrypt hash:"),
                BorderLayout.NORTH);

        pnl_hash.add(
                scroll_hash,
                BorderLayout.CENTER);

        // Các nút SQL
        btn_register = new JButton("Register SQL");
        btn_login = new JButton("Login SQL");

        JPanel pnl_sql_buttons = new JPanel();
        pnl_sql_buttons.add(btn_register);
        pnl_sql_buttons.add(btn_login);

        // Kết quả
        lbl_result = new JLabel("", SwingConstants.CENTER);

        lbl_result.setFont(
                new Font("Segoe UI", Font.BOLD, 20));

        JPanel pnl_result = new JPanel(new BorderLayout(5, 5));
        pnl_result.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 10, 25));

        pnl_result.add(
                new JLabel("Kết quả:"),
                BorderLayout.NORTH);

        pnl_result.add(
                lbl_result,
                BorderLayout.CENTER);

        // Trạng thái
        lbl_status = new JLabel(
                "Nhập mật khẩu rồi bấm Hash Password.");

        lbl_status.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Bố cục
        JPanel pnl_center = new JPanel(new BorderLayout());

        JPanel pnl_top = new JPanel(new BorderLayout());
        pnl_top.add(pnl_input, BorderLayout.NORTH);
        pnl_top.add(pnl_hash_buttons, BorderLayout.SOUTH);

        JPanel pnl_bottom = new JPanel(new BorderLayout());
        pnl_bottom.add(pnl_hash, BorderLayout.NORTH);
        pnl_bottom.add(pnl_sql_buttons, BorderLayout.CENTER);
        pnl_bottom.add(pnl_result, BorderLayout.SOUTH);

        pnl_center.add(pnl_top, BorderLayout.NORTH);
        pnl_center.add(pnl_bottom, BorderLayout.CENTER);

        add(lbl_title, BorderLayout.NORTH);
        add(pnl_center, BorderLayout.CENTER);
        add(lbl_status, BorderLayout.SOUTH);

        // Sự kiện các nút
        btn_hash.addActionListener(
                e -> btn_hashActionPerformed());

        btn_verify.addActionListener(
                e -> btn_verifyActionPerformed());

        btn_register.addActionListener(
                e -> btn_registerActionPerformed());

        btn_login.addActionListener(
                e -> btn_loginActionPerformed());
    }

    /** Băm mật khẩu. */
    private void btn_hashActionPerformed() {

        String password =
                new String(txt_password.getPassword());

        try {

            long start = System.currentTimeMillis();

            String hash = BCryptUtil.hash(password);

            txt_hash.setText(hash);
            lbl_result.setText("");

            lbl_status.setText(
                    "Băm mất "
                    + (System.currentTimeMillis() - start)
                    + " ms. Bấm lại: chuỗi khác (salt mới).");

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Mật khẩu không hợp lệ",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Kiểm tra mật khẩu với chuỗi BCrypt. */
    private void btn_verifyActionPerformed() {

        String password =
                new String(txt_password.getPassword());

        try {

            boolean ok = BCryptUtil.verify(
                    password,
                    txt_hash.getText().trim());

            lbl_result.setText(
                    ok ? "ĐÚNG mật khẩu" : "SAI mật khẩu");

            lbl_result.setForeground(
                    ok ? new Color(0, 128, 0) : Color.RED);

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Đăng ký tài khoản vào SQL Server. */
    private void btn_registerActionPerformed() {

        String password =
                new String(txt_password.getPassword());

        try {

            UserDao.register(
                    txt_user.getText(),
                    password);

            lbl_result.setText("");
            lbl_status.setText(
                    "Đăng ký thành công (SQL Server chỉ lưu chuỗi BCrypt).");

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);

        } catch (java.sql.SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi SQL Server: " + ex.getMessage(),
                    "Lỗi SQL Server",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Đăng nhập và kiểm tra tài khoản trong SQL Server. */
    private void btn_loginActionPerformed() {

        String password =
                new String(txt_password.getPassword());

        try {

            boolean ok = UserDao.login(
                    txt_user.getText(),
                    password);

            lbl_result.setText(
                    ok ? "ĐĂNG NHẬP THÀNH CÔNG"
                       : "SAI USERNAME/MẬT KHẨU");

            lbl_result.setForeground(
                    ok ? new Color(0, 128, 0) : Color.RED);

        } catch (java.sql.SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi SQL Server: " + ex.getMessage(),
                    "Lỗi SQL Server",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_BCrypt().setVisible(true);
        });
    }
}
