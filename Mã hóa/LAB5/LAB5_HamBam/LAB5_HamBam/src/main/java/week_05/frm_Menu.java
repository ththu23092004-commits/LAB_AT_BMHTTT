
package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class frm_Menu extends JFrame {

    private JButton btn_md5;
    private JButton btn_sha;
    private JButton btn_file;
    private JButton btn_ssl;
    private JButton btn_bcrypt;
    private JButton btn_sql;
    private JButton btn_history;

    public frm_Menu() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {

        setTitle("LAB 5 - Hàm băm");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 650);
        setMinimumSize(new Dimension(580, 580));
        setResizable(false);

        // Tiêu đề chính
        JLabel lbl_title = new JLabel(
                "LAB 5 - HÀM BĂM, CHỨNG CHỈ SỐ, BCRYPT",
                SwingConstants.CENTER);

        lbl_title.setFont(
                new Font("Segoe UI", Font.BOLD, 20));

        lbl_title.setPreferredSize(
                new Dimension(640, 65));

        // Hướng dẫn
        JLabel lbl_subtitle = new JLabel(
                "Chọn bài để mở form tương ứng:",
                SwingConstants.CENTER);

        lbl_subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 14));

        lbl_subtitle.setPreferredSize(
                new Dimension(640, 35));

        // Tạo các nút chức năng
        btn_md5 = new JButton("5.1 MD5");
        btn_sha = new JButton("5.2 SHA");
        btn_file = new JButton("5.3 File Hash");
        btn_ssl = new JButton("5.4 Chứng chỉ X.509");
        btn_bcrypt = new JButton("5.5 BCrypt");
        btn_sql = new JButton("Kết nối SQL Server");
        btn_history = new JButton("Xem lịch sử băm");

        JButton[] buttons = {
            btn_md5,
            btn_sha,
            btn_file,
            btn_ssl,
            btn_bcrypt,
            btn_sql,
            btn_history
        };

        // Thiết lập kích thước và font cho nút
        for (JButton button : buttons) {

            button.setPreferredSize(
                    new Dimension(250, 38));

            button.setFont(
                    new Font("Segoe UI", Font.PLAIN, 14));

            button.setFocusPainted(false);
        }

        // Panel chứa các nút
        JPanel pnl_buttons = new JPanel(
                new GridLayout(7, 1, 10, 10));

        pnl_buttons.setBorder(
                BorderFactory.createEmptyBorder(15, 120, 20, 120));

        for (JButton button : buttons) {
            pnl_buttons.add(button);
        }

        // Chú thích cuối form
        JLabel lbl_footer = new JLabel(
                "Ứng dụng thực hành An toàn và Bảo mật Hệ thống thông tin",
                SwingConstants.CENTER);

        lbl_footer.setFont(
                new Font("Segoe UI", Font.ITALIC, 11));

        lbl_footer.setPreferredSize(
                new Dimension(640, 35));

        // Bố cục tổng thể
        JPanel pnl_header = new JPanel(new BorderLayout());

        pnl_header.add(lbl_title, BorderLayout.NORTH);
        pnl_header.add(lbl_subtitle, BorderLayout.SOUTH);

        add(pnl_header, BorderLayout.NORTH);
        add(pnl_buttons, BorderLayout.CENTER);
        add(lbl_footer, BorderLayout.SOUTH);

        // Sự kiện mở form MD5
        btn_md5.addActionListener(e -> {
            new frm_MD5().setVisible(true);
        });

        // Sự kiện mở form SHA
        btn_sha.addActionListener(e -> {
            new frm_SHA().setVisible(true);
        });

        // Sự kiện mở form File Hash
        btn_file.addActionListener(e -> {
            new frm_FileHash().setVisible(true);
        });

        // Sự kiện mở form chứng chỉ X.509
        btn_ssl.addActionListener(e -> {
            new frm_SSL().setVisible(true);
        });

        // Sự kiện mở form BCrypt
        btn_bcrypt.addActionListener(e -> {
            new frm_BCrypt().setVisible(true);
        });

        // Sự kiện mở form kết nối SQL Server
        btn_sql.addActionListener(e -> {
            new frm_KetNoiSQL().setVisible(true);
        });

        // Sự kiện mở form lịch sử
        btn_history.addActionListener(e -> {
            new frm_LichSu().setVisible(true);
        });
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_Menu().setVisible(true);
        });
    }
}
