
package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class frm_socket_Server extends JFrame {

    private ServerWorker worker;

    private JTextField txt_port;
    private JTextArea txt_log;

    private JButton btn_start;
    private JButton btn_stop;

    private JLabel lbl_status;

    public frm_socket_Server() {

        setTitle("Socket Server - DH + AES-GCM");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 540);
        setMinimumSize(new Dimension(650, 450));
        setLocationRelativeTo(null);

        initComponents();

        btn_stop.setEnabled(false);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopServer();
            }
        });
    }

    private void initComponents() {

        JPanel main = new JPanel(new BorderLayout(12, 12));

        main.setBorder(BorderFactory.createEmptyBorder(
                20, 22, 20, 22));

        JLabel title = new JLabel(
                "TCP SOCKET SERVER (DIFFIE-HELLMAN + AES-GCM)",
                SwingConstants.CENTER);

        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        main.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1;

        int y = 0;

        // Port
        JPanel portPanel = new JPanel();

        portPanel.add(new JLabel("Port:"));

        txt_port = new JTextField("12345", 10);

        portPanel.add(txt_port);

        btn_start = new JButton("Start");
        btn_stop = new JButton("Stop");

        portPanel.add(btn_start);
        portPanel.add(btn_stop);

        addComponent(content, gbc, y++, portPanel);

        // Nhật ký
        JLabel logTitle = new JLabel(
                "Nhật ký: bản mã nhận được và bản rõ sau khi giải mã");

        addComponent(content, gbc, y++, logTitle);

        txt_log = new JTextArea(15, 60);

        txt_log.setLineWrap(true);
        txt_log.setWrapStyleWord(true);
        txt_log.setEditable(false);

        txt_log.setFont(
                new Font("Consolas", Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(txt_log);

        addComponent(content, gbc, y++, scroll);

        // Trạng thái
        lbl_status = new JLabel("Server chưa chạy.");

        addComponent(content, gbc, y++, lbl_status);

        main.add(content, BorderLayout.CENTER);

        add(main);

        // Sự kiện
        btn_start.addActionListener(e -> startServer());

        btn_stop.addActionListener(e -> stopServer());
    }

    private void addComponent(
            JPanel panel,
            GridBagConstraints gbc,
            int y,
            java.awt.Component component) {

        gbc.gridy = y;
        gbc.weighty = 0;

        panel.add(component, gbc);
    }

    // Ghi nhật ký an toàn từ luồng nền
    private void log(String line) {

        SwingUtilities.invokeLater(() -> {

            txt_log.append(line + "\n");

            txt_log.setCaretPosition(
                    txt_log.getDocument().getLength());
        });
    }

    // Bắt đầu Server
    private void startServer() {

        try {

            int port = Integer.parseInt(
                    txt_port.getText().trim());

            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException(
                        "Port phải nằm trong khoảng 1 đến 65535.");
            }

            worker = new ServerWorker(port, this::log);

            worker.start();

            btn_start.setEnabled(false);
            btn_stop.setEnabled(true);

            txt_port.setEditable(false);

            lbl_status.setText(
                    "Đang chạy ở cổng " + port + ". "
                    + HistoryDao.tryInsert(
                            "Server",
                            "START " + port,
                            "SUCCESS"));

        } catch (Exception ex) {

            worker = null;

            JOptionPane.showMessageDialog(
                    this,
                    "Không mở được cổng: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Dừng Server
    private void stopServer() {

        if (worker != null) {

            worker.stop();
            worker = null;
        }

        btn_start.setEnabled(true);
        btn_stop.setEnabled(false);

        txt_port.setEditable(true);

        lbl_status.setText(
                "Đã dừng server. "
                + HistoryDao.tryInsert(
                        "Server",
                        "STOP",
                        "SUCCESS"));
    }

    // Chạy trực tiếp giao diện
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_socket_Server().setVisible(true);
        });
    }
}
