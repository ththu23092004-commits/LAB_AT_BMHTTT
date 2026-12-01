
package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.net.Socket;
import javax.swing.*;

public class frm_socket_Client extends JFrame {

    private SocketProtocol.Channel channel;

    private JTextField txt_host;
    private JTextField txt_port;

    private JTextArea txt_message;
    private JTextArea txt_log;

    private JButton btn_connect;
    private JButton btn_disconnect;
    private JButton btn_send;

    private JLabel lbl_status;

    public frm_socket_Client() {

        setTitle("Socket Client - DH + AES-GCM");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 680);
        setMinimumSize(new Dimension(650, 580));
        setLocationRelativeTo(null);

        initComponents();

        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnect();
            }
        });
    }

    private void initComponents() {

        JPanel main = new JPanel(new BorderLayout(12, 12));

        main.setBorder(BorderFactory.createEmptyBorder(
                20, 22, 20, 22));

        JLabel title = new JLabel(
                "TCP SOCKET CLIENT (DIFFIE-HELLMAN + AES-GCM)",
                SwingConstants.CENTER);

        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        main.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;

        int y = 0;

        // Server IP và Port
        JPanel connectionPanel = new JPanel();

        connectionPanel.add(new JLabel("Server IP:"));

        txt_host = new JTextField("127.0.0.1", 12);
        connectionPanel.add(txt_host);

        connectionPanel.add(new JLabel("Port:"));

        txt_port = new JTextField("12345", 6);
        connectionPanel.add(txt_port);

        btn_connect = new JButton("Connect");
        btn_disconnect = new JButton("Disconnect");

        connectionPanel.add(btn_connect);
        connectionPanel.add(btn_disconnect);

        addComponent(content, gbc, y++, connectionPanel);

        // Nội dung gửi
        addComponent(content, gbc, y++,
                new JLabel("Thông điệp:"));

        txt_message = new JTextArea(3, 50);
        txt_message.setLineWrap(true);
        txt_message.setWrapStyleWord(true);

        addComponent(content, gbc, y++,
                new JScrollPane(txt_message));

        // Nút gửi
        btn_send = new JButton("Send to Server");

        addComponent(content, gbc, y++, btn_send);

        // Nhật ký
        addComponent(content, gbc, y++,
                new JLabel("Nhật ký phía Client:"));

        txt_log = new JTextArea(10, 50);
        txt_log.setLineWrap(true);
        txt_log.setWrapStyleWord(true);
        txt_log.setEditable(false);

        txt_log.setFont(
                new Font("Consolas", Font.PLAIN, 12));

        addComponent(content, gbc, y++,
                new JScrollPane(txt_log));

        // Trạng thái
        lbl_status = new JLabel("Chưa kết nối.");

        addComponent(content, gbc, y++, lbl_status);

        main.add(content, BorderLayout.CENTER);

        add(main);

        // Sự kiện
        btn_connect.addActionListener(e -> connect());

        btn_send.addActionListener(e -> sendMessage());

        btn_disconnect.addActionListener(e -> disconnect());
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

    // Kết nối Server
    private void connect() {

        if (channel != null) {
            return;
        }

        btn_connect.setEnabled(false);
        lbl_status.setText("Đang kết nối Server...");

        String host = txt_host.getText().trim();
        String portText = txt_port.getText().trim();

        new SwingWorker<SocketProtocol.Channel, Void>() {

            @Override
            protected SocketProtocol.Channel doInBackground()
                    throws Exception {

                int port = Integer.parseInt(portText);

                if (port < 1 || port > 65535) {
                    throw new IllegalArgumentException(
                            "Port phải từ 1 đến 65535.");
                }

                Socket socket = new Socket(host, port);

                try {
                    socket.setSoTimeout(15000);

                    return SocketProtocol.client(socket);

                } catch (Exception ex) {
                    try {
                        socket.close();
                    } catch (Exception ignored) {
                    }
                    throw ex;
                }
            }

            @Override
            protected void done() {

                try {

                    channel = get();

                    String fingerprint =
                            channel.keyFingerprint();

                    txt_log.append(
                            "Đã kết nối " + host + ":"
                            + portText + "\n");

                    txt_log.append(
                            "Vân tay khóa AES: "
                            + fingerprint + "\n");

                    btn_send.setEnabled(true);
                    btn_disconnect.setEnabled(true);

                    txt_host.setEditable(false);
                    txt_port.setEditable(false);

                    lbl_status.setText("Đã kết nối Server.");

                    HistoryDao.tryInsert(
                            "Client",
                            "CONNECT " + host + ":" + portText,
                            "SUCCESS");

                } catch (Exception ex) {

                    btn_connect.setEnabled(true);

                    Throwable cause = ex.getCause();

                    String message = cause != null
                            ? cause.getMessage()
                            : ex.getMessage();

                    lbl_status.setText("Kết nối thất bại.");

                    HistoryDao.tryInsert(
                            "Client", "CONNECT", "FAIL");

                    JOptionPane.showMessageDialog(
                            frm_socket_Client.this,
                            message,
                            "Lỗi kết nối",
                            JOptionPane.ERROR_MESSAGE);
                }
            }

        }.execute();
    }

    // Gửi thông điệp
    private void sendMessage() {

        if (channel == null) {
            JOptionPane.showMessageDialog(
                    this, "Bạn chưa kết nối Server.");
            return;
        }

        String message = txt_message.getText();

        if (message.trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Hãy nhập thông điệp.");
            return;
        }

        btn_send.setEnabled(false);

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground()
                    throws Exception {

                return channel.send(message);
            }

            @Override
            protected void done() {

                try {

                    String ciphertext = get();

                    txt_log.append(
                            "Thông điệp: " + message + "\n");

                    txt_log.append(
                            "Ciphertext: "
                            + ciphertext + "\n");

                    txt_message.setText("");

                    lbl_status.setText(
                            "Đã gửi thông điệp thành công.");

                    HistoryDao.tryInsert(
                            "Client", "SEND", "SUCCESS");

                } catch (Exception ex) {

                    lbl_status.setText("Gửi thất bại.");

                    HistoryDao.tryInsert(
                            "Client", "SEND", "FAIL");

                    JOptionPane.showMessageDialog(
                            frm_socket_Client.this,
                            ex.getMessage(),
                            "Lỗi gửi tin",
                            JOptionPane.ERROR_MESSAGE);

                } finally {

                    btn_send.setEnabled(channel != null);
                }
            }

        }.execute();
    }

    // Ngắt kết nối
    private void disconnect() {

        if (channel != null) {

            try {
                channel.close();
            } catch (Exception ignored) {
            }

            channel = null;

            HistoryDao.tryInsert(
                    "Client", "DISCONNECT", "SUCCESS");
        }

        btn_connect.setEnabled(true);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);

        txt_host.setEditable(true);
        txt_port.setEditable(true);

        lbl_status.setText("Đã ngắt kết nối.");

        txt_log.append("Đã ngắt kết nối Server.\n");
    }

    // Main
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_socket_Client().setVisible(true);
        });
    }
}
