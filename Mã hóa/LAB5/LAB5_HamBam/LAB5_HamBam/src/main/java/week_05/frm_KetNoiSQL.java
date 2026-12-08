
package week_05;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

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
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {

        setTitle("Kết nối Microsoft SQL Server");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 390);
        setResizable(false);

        // Tiêu đề
        JLabel lbl_title = new JLabel(
                "KẾT NỐI MICROSOFT SQL SERVER",
                SwingConstants.CENTER);

        lbl_title.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        lbl_title.setPreferredSize(new Dimension(520, 55));

        // Các ô nhập thông tin
        txt_server = new JTextField("127.0.0.1");
        txt_port = new JTextField("1433");
        txt_database = new JTextField("LAB5_HamBam");
        txt_user = new JTextField("lab5_user");
        txt_password = new JPasswordField();

        txt_server.setPreferredSize(new Dimension(330, 28));
        txt_port.setPreferredSize(new Dimension(330, 28));
        txt_database.setPreferredSize(new Dimension(330, 28));
        txt_user.setPreferredSize(new Dimension(330, 28));
        txt_password.setPreferredSize(new Dimension(330, 28));

        // Panel nhập liệu
        JPanel pnl_form = new JPanel(
                new GridLayout(5, 2, 12, 12));

        pnl_form.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 10, 25));

        pnl_form.add(new JLabel("Server:"));
        pnl_form.add(txt_server);

        pnl_form.add(new JLabel("Port:"));
        pnl_form.add(txt_port);

        pnl_form.add(new JLabel("Database:"));
        pnl_form.add(txt_database);

        pnl_form.add(new JLabel("User:"));
        pnl_form.add(txt_user);

        pnl_form.add(new JLabel("Password:"));
        pnl_form.add(txt_password);

        // Các nút chức năng
        btn_test = new JButton("Test Connection");
        btn_history = new JButton("Xem lịch sử");

        btn_test.setPreferredSize(new Dimension(160, 32));
        btn_history.setPreferredSize(new Dimension(140, 32));

        JPanel pnl_buttons = new JPanel();
        pnl_buttons.add(btn_test);
        pnl_buttons.add(btn_history);

        // Trạng thái kết nối
        lbl_status = new JLabel("Chưa kết nối.");
        lbl_status.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 10, 10));

        // Sắp xếp giao diện
        add(lbl_title, BorderLayout.NORTH);
        add(pnl_form, BorderLayout.CENTER);

        JPanel pnl_bottom = new JPanel(new BorderLayout());
        pnl_bottom.add(pnl_buttons, BorderLayout.NORTH);
        pnl_bottom.add(lbl_status, BorderLayout.CENTER);

        add(pnl_bottom, BorderLayout.SOUTH);

        // Sự kiện nút Test Connection
        btn_test.addActionListener(e -> btn_testActionPerformed());

        // Sự kiện nút Xem lịch sử
        btn_history.addActionListener(e -> btn_historyActionPerformed());
    }

    private void btn_testActionPerformed() {

        char[] password = txt_password.getPassword();

        try {
            int port = Integer.parseInt(
                    txt_port.getText().trim());

            DbConfig.set(
                    txt_server.getText().trim(),
                    port,
                    txt_database.getText().trim(),
                    txt_user.getText().trim(),
                    password
            );

            String result = DbConfig.test();

            lbl_status.setText(
                    "<html>" + result + "</html>");

        } catch (Exception ex) {

            DbConfig.clear();

            lbl_status.setText(
                    "<html>Kết nối thất bại: "
                    + ex.getMessage() + "</html>");

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Không kết nối được SQL Server",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void btn_historyActionPerformed() {
        new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new frm_KetNoiSQL().setVisible(true);
        });
    }
}
