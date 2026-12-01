
package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.*;

public class frm_Menu extends JFrame {

    private JButton btn_alice;
    private JButton btn_bob;
    private JButton btn_descs;
    private JButton btn_server;
    private JButton btn_client;
    private JButton btn_sql;
    private JButton btn_history;

    public frm_Menu() {

        setTitle("LAB 4 - Diffie-Hellman và TCP Socket");

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        setSize(680, 430);
        setMinimumSize(new Dimension(600, 380));
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {

        JPanel main = new JPanel(new BorderLayout(15, 18));

        main.setBorder(BorderFactory.createEmptyBorder(
                20, 25, 20, 25));

        // Tiêu đề
        JLabel title = new JLabel(
                "LAB 4 - DIFFIE-HELLMAN VÀ TCP SOCKET",
                SwingConstants.CENTER);

        title.setFont(new Font(
                "Segoe UI", Font.BOLD, 20));

        JLabel subtitle = new JLabel(
                "Chọn form cần mở để thực hiện các chức năng:",
                SwingConstants.CENTER);

        subtitle.setFont(new Font(
                "Segoe UI", Font.PLAIN, 14));

        JPanel heading = new JPanel(new GridLayout(2, 1, 5, 5));

        heading.add(title);
        heading.add(subtitle);

        main.add(heading, BorderLayout.NORTH);

        // Các nút chức năng
        JPanel buttons = new JPanel(new GridLayout(4, 3, 12, 12));

        btn_alice = new JButton("4.1 Alice");
        btn_bob = new JButton("4.1 Bob");
        btn_descs = new JButton("4.1 DESCS");

        btn_server = new JButton("4.2 Socket Server");
        btn_client = new JButton("4.2 Socket Client");

        btn_sql = new JButton("Kết nối SQL Server");
        btn_history = new JButton("Xem lịch sử");

        Font buttonFont = new Font(
                "Segoe UI", Font.BOLD, 13);

        JButton[] allButtons = {
            btn_alice,
            btn_bob,
            btn_descs,
            btn_server,
            btn_client,
            btn_sql,
            btn_history
        };

        for (JButton button : allButtons) {

            button.setFont(buttonFont);
            button.setFocusPainted(false);
            button.setMargin(new Insets(10, 8, 10, 8));
        }

        buttons.add(btn_alice);
        buttons.add(btn_bob);
        buttons.add(btn_descs);

        buttons.add(btn_server);
        buttons.add(btn_client);
        buttons.add(btn_sql);

        buttons.add(btn_history);
        buttons.add(new JLabel());
        buttons.add(new JLabel());

        main.add(buttons, BorderLayout.CENTER);

        add(main);

        // Sự kiện mở Alice
        btn_alice.addActionListener(e -> {
            new frm_Alice().setVisible(true);
        });

        // Sự kiện mở Bob
        btn_bob.addActionListener(e -> {
            new frm_Bob().setVisible(true);
        });

        // Sự kiện mở DESCS
        btn_descs.addActionListener(e -> {
            new frm_DESCS().setVisible(true);
        });

        // Sự kiện mở Socket Server
        btn_server.addActionListener(e -> {
            new frm_socket_Server().setVisible(true);
        });

        // Sự kiện mở Socket Client
        btn_client.addActionListener(e -> {
            new frm_socket_Client().setVisible(true);
        });

        // Sự kiện kết nối SQL Server
        btn_sql.addActionListener(e -> {
            new frm_KetNoiSQL().setVisible(true);
        });

        // Sự kiện xem lịch sử
        btn_history.addActionListener(e -> {
            new frm_LichSu().setVisible(true);
        });
    }

    // Chạy menu chính
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_Menu().setVisible(true);
        });
    }
}
