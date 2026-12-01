
package week_04;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.security.KeyPair;
import java.security.PublicKey;
import javax.swing.*;

public class frm_Alice extends JFrame {

    private KeyPair myKeys;
    private PublicKey peerKey;
    private byte[] secret;

    private JTextArea txt_mykey;
    private JTextArea txt_peerkey;
    private JTextArea txt_secret;

    private JTextField txt_fingerprint;
    private JTextField txt_deskey;

    private JButton btn_generate;
    private JButton btn_display;
    private JButton btn_secret;
    private JButton btn_encryptkey;

    private JLabel lbl_status;

    public frm_Alice() {

        setTitle("Alice - Diffie-Hellman");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(760, 730);
        setMinimumSize(new Dimension(700, 650));
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(
                18, 22, 18, 22));

        JLabel title = new JLabel(
                "ALICE - TRAO ĐỔI KHÓA DIFFIE-HELLMAN",
                SwingConstants.CENTER);

        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        main.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;

        int y = 0;

        // Tạo khóa Alice
        btn_generate = new JButton("Alice's Key Generate");
        btn_generate.setPreferredSize(new Dimension(200, 30));

        addComponent(content, gbc, y++, btn_generate);

        addLabel(content, gbc, y++,
                "→ lưu data_lab4\\A.pub");

        // Khóa công khai Alice
        addLabel(content, gbc, y++, "Alice public key:");

        txt_mykey = createTextArea(2);
        txt_mykey.setEditable(false);

        addComponent(content, gbc, y++, new JScrollPane(txt_mykey));

        // Đọc khóa Bob
        btn_display = new JButton("Bob's Key Display");

        addComponent(content, gbc, y++, btn_display);

        addLabel(content, gbc, y++,
                "← đọc data_lab4\\B.pub");

        addLabel(content, gbc, y++, "Bob public key:");

        txt_peerkey = createTextArea(2);
        txt_peerkey.setEditable(false);

        addComponent(content, gbc, y++, new JScrollPane(txt_peerkey));

        // Tạo bí mật chung
        btn_secret = new JButton("Make Secret Key");

        addComponent(content, gbc, y++, btn_secret);

        addLabel(content, gbc, y++, "Shared secret:");

        txt_secret = createTextArea(2);
        txt_secret.setEditable(false);

        addComponent(content, gbc, y++, new JScrollPane(txt_secret));

        // Fingerprint
        addLabel(content, gbc, y++, "Vân tay SHA-256:");

        txt_fingerprint = new JTextField();
        txt_fingerprint.setEditable(false);

        addComponent(content, gbc, y++, txt_fingerprint);

        addLabel(content, gbc, y++,
                "(so sánh với form bên kia: phải giống nhau)");

        // Tạo khóa DES
        btn_encryptkey = new JButton("Encrypt Secret Key");

        addComponent(content, gbc, y++, btn_encryptkey);

        addLabel(content, gbc, y++,
                "→ tạo khóa DES, lưu data_lab4\\A.txt");

        addLabel(content, gbc, y++, "Khóa DES (HEX):");

        txt_deskey = new JTextField();
        txt_deskey.setEditable(false);

        addComponent(content, gbc, y++, txt_deskey);

        lbl_status = new JLabel("Sẵn sàng.");
        lbl_status.setPreferredSize(new Dimension(650, 40));

        gbc.gridy = y;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.NORTH;
        content.add(lbl_status, gbc);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);

        main.add(scroll, BorderLayout.CENTER);

        add(main);

        // Sự kiện các nút
        btn_generate.addActionListener(e -> generateKey());

        btn_display.addActionListener(e -> displayBobKey());

        btn_secret.addActionListener(e -> makeSecretKey());

        btn_encryptkey.addActionListener(e -> encryptSecretKey());
    }

    private JTextArea createTextArea(int rows) {

        JTextArea area = new JTextArea(rows, 50);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));

        return area;
    }

    private void addLabel(
            JPanel panel,
            GridBagConstraints gbc,
            int y,
            String text) {

        JLabel label = new JLabel(text);

        gbc.gridy = y;
        gbc.weighty = 0;

        panel.add(label, gbc);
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

    // 1. Alice tạo cặp khóa DH
    private void generateKey() {

        try {

            myKeys = CryptoUtil.generateDhKeyPair();

            LocalExchange.savePublicKey(
                    "A.pub", myKeys.getPublic());

            txt_mykey.setText(
                    CryptoUtil.toBase64(
                            myKeys.getPublic().getEncoded()));

            txt_mykey.setCaretPosition(0);

            secret = null;
            peerKey = null;

            txt_peerkey.setText("");
            txt_secret.setText("");
            txt_fingerprint.setText("");
            txt_deskey.setText("");

            lbl_status.setText(
                    "<html>Đã tạo khóa Alice, lưu "
                    + LocalExchange.path("A.pub")
                    + " "
                    + HistoryDao.tryInsert(
                            "Alice", "GENERATE_KEY", "SUCCESS")
                    + "</html>");

        } catch (Exception ex) {

            HistoryDao.tryInsert(
                    "Alice", "GENERATE_KEY", "FAIL");

            showError(ex);
        }
    }

    // 2. Alice đọc khóa công khai Bob
    private void displayBobKey() {

        try {

            peerKey = LocalExchange.loadPublicKey("B.pub");

            txt_peerkey.setText(
                    CryptoUtil.toBase64(peerKey.getEncoded()));

            txt_peerkey.setCaretPosition(0);

            lbl_status.setText(
                    "Đã đọc khóa công khai của Bob. "
                    + HistoryDao.tryInsert(
                            "Alice", "READ_B.PUB", "SUCCESS"));

        } catch (Exception ex) {

            HistoryDao.tryInsert(
                    "Alice", "READ_B.PUB", "FAIL");

            showError(ex);
        }
    }

    // 3. Alice tính bí mật chung
    private void makeSecretKey() {

        if (myKeys == null || peerKey == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cần bấm Alice's Key Generate "
                    + "và Bob's Key Display trước.");

            return;
        }

        try {

            secret = CryptoUtil.sharedSecret(
                    myKeys.getPrivate(), peerKey);

            txt_secret.setText(CryptoUtil.toHex(secret));
            txt_secret.setCaretPosition(0);

            txt_fingerprint.setText(
                    CryptoUtil.fingerprint(secret));

            lbl_status.setText(
                    "Bí mật chung " + secret.length
                    + " byte. "
                    + HistoryDao.tryInsert(
                            "Alice", "MAKE_SECRET", "SUCCESS"));

        } catch (Exception ex) {

            HistoryDao.tryInsert(
                    "Alice", "MAKE_SECRET", "FAIL");

            showError(ex);
        }
    }

    // 4. Dẫn xuất khóa DES và lưu A.txt
    private void encryptSecretKey() {

        if (secret == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Hãy bấm Make Secret Key trước.");

            return;
        }

        try {

            String desKey = CryptoUtil.toHex(
                    CryptoUtil.deriveDesKey(secret));

            LocalExchange.saveText("A.txt", desKey);

            txt_deskey.setText(desKey);

            lbl_status.setText(
                    "<html>Đã lưu khóa DES vào "
                    + LocalExchange.path("A.txt")
                    + " "
                    + HistoryDao.tryInsert(
                            "Alice", "SAVE_A.TXT", "SUCCESS")
                    + "</html>");

        } catch (Exception ex) {

            HistoryDao.tryInsert(
                    "Alice", "SAVE_A.TXT", "FAIL");

            showError(ex);
        }
    }

    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    // Chạy trực tiếp form Alice
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_Alice().setVisible(true);
        });
    }
}
