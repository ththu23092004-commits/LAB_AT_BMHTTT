
package week_04;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

public class frm_KetNoiSQL extends JFrame {

    private JTextField txt_server;
    private JTextField txt_port;
    private JTextField txt_database;
    private JTextField txt_user;
    private JPasswordField txt_password;

    private JButton btn_test;
    private JButton btn_history;
    private JLabel lbl_status;

    public frm_KetNoiSQL() {

        setTitle("Kết nối Microsoft SQL Server");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(540, 390);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(
                20, 25, 20, 25));

        JLabel title = new JLabel(
                "KẾT NỐI MICROSOFT SQL SERVER",
                SwingConstants.CENTER);

        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());

        txt_server = new JTextField("127.0.0.1", 22);
        txt_port = new JTextField("1433", 22);
        txt_database = new JTextField("LAB4_DHSocket", 22);
        txt_user = new JTextField("lab4_user", 22);
        txt_password = new JPasswordField(22);

        addRow(form, 0, "Server:", txt_server);
        addRow(form, 1, "Port:", txt_port);
        addRow(form, 2, "Database:", txt_database);
        addRow(form, 3, "User:", txt_user);
        addRow(form, 4, "Password:", txt_password);

        btn_test = new JButton("Test Connection");
        btn_history = new JButton("Xem lịch sử");

        JPanel buttons = new JPanel();
        buttons.add(btn_test);
        buttons.add(btn_history);

        lbl_status = new JLabel("Chưa kết nối.");

        JPanel bottom = new JPanel(new BorderLayout(5, 8));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(lbl_status, BorderLayout.CENTER);

        main.add(form, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);

        btn_test.addActionListener(e -> testConnection());

        btn_history.addActionListener(e ->
                new frm_LichSu().setVisible(true));
    }

    private void addRow(
            JPanel panel,
            int y,
            String label,
            JTextField field) {

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.gridy = y;

        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void testConnection() {

        try {

            int port = Integer.parseInt(
                    txt_port.getText().trim());

            DbConfig.set(
                    txt_server.getText().trim(),
                    port,
                    txt_database.getText().trim(),
                    txt_user.getText().trim(),
                    txt_password.getPassword());

            String result = DbConfig.test();

            lbl_status.setText(
                    "<html>" + result + "</html>");

            JOptionPane.showMessageDialog(
                    this,
                    "Kết nối SQL Server thành công!",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {

            DbConfig.clear();

            lbl_status.setText(
                    "<html>Kết nối thất bại: "
                    + ex.getMessage() + "</html>");

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Lỗi kết nối SQL Server",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // MAIN METHOD - BAT BUOC PHAI CO
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            frm_KetNoiSQL form = new frm_KetNoiSQL();
            form.setVisible(true);
        });
    }
}
