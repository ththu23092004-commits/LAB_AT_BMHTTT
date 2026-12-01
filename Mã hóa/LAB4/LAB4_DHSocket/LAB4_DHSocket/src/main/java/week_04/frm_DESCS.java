
package week_04;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

public class frm_DESCS extends JFrame {

    private JTextField txt_key;
    private JTextArea txt_plaintext;
    private JTextArea txt_ciphertext;

    private JButton btn_alicekey;
    private JButton btn_bobkey;
    private JButton btn_encrypt;
    private JButton btn_decrypt;
    private JButton btn_save;
    private JButton btn_open;

    private JLabel lbl_status;

    public frm_DESCS() {

        setTitle("DESCS - DES với khóa Diffie-Hellman");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 650);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {

        JPanel main = new JPanel(new BorderLayout(12, 12));

        main.setBorder(BorderFactory.createEmptyBorder(
                20, 25, 20, 25));

        JLabel title = new JLabel(
                "MÃ HÓA DES BẰNG KHÓA CHUNG DIFFIE-HELLMAN",
                SwingConstants.CENTER);

        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        main.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.gridx = 0;

        int y = 0;

        // Khóa DES
        addLabel(content, gbc, y++, "Key (HEX):");

        txt_key = new JTextField();
        addComponent(content, gbc, y++, txt_key);

        // Nạp khóa Alice và Bob
        btn_alicekey = new JButton("Open Alice's Key");
        btn_bobkey = new JButton("Open Bob's Key");

        JPanel keyButtons = new JPanel();

        keyButtons.add(btn_alicekey);
        keyButtons.add(btn_bobkey);

        addComponent(content, gbc, y++, keyButtons);

        // Plaintext
        addLabel(content, gbc, y++, "Plaintext:");

        txt_plaintext = new JTextArea(3, 50);
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);

        addComponent(content, gbc, y++,
                new JScrollPane(txt_plaintext));

        // Ciphertext
        addLabel(content, gbc, y++, "Ciphertext:");

        txt_ciphertext = new JTextArea(3, 50);
        txt_ciphertext.setLineWrap(true);
        txt_ciphertext.setWrapStyleWord(true);

        addComponent(content, gbc, y++,
                new JScrollPane(txt_ciphertext));

        // Các nút xử lý
        btn_encrypt = new JButton("Encrypt");
        btn_decrypt = new JButton("Decrypt");
        btn_save = new JButton("Save to File");
        btn_open = new JButton("Open File");

        JPanel actionButtons = new JPanel();

        actionButtons.add(btn_encrypt);
        actionButtons.add(btn_decrypt);
        actionButtons.add(btn_save);
        actionButtons.add(btn_open);

        addComponent(content, gbc, y++, actionButtons);

        lbl_status = new JLabel(
                "Bấm Open Alice's Key hoặc Open Bob's Key.");

        lbl_status.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        addComponent(content, gbc, y++, lbl_status);

        main.add(content, BorderLayout.CENTER);

        add(main);

        // Sự kiện các nút
        btn_alicekey.addActionListener(e -> openAliceKey());

        btn_bobkey.addActionListener(e -> openBobKey());

        btn_encrypt.addActionListener(e -> encrypt());

        btn_decrypt.addActionListener(e -> decrypt());

        btn_save.addActionListener(e -> saveFile());

        btn_open.addActionListener(e -> openFile());
    }

    private void addLabel(
            JPanel panel,
            GridBagConstraints gbc,
            int y,
            String text) {

        gbc.gridy = y;
        gbc.weighty = 0;

        panel.add(new JLabel(text), gbc);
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

    // Đọc khóa DES của Alice
    private void openAliceKey() {

        try {

            txt_key.setText(
                    LocalExchange.loadText("A.txt"));

            lbl_status.setText(
                    "Đã nạp khóa DES của Alice từ A.txt.");

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // Đọc khóa DES của Bob
    private void openBobKey() {

        try {

            txt_key.setText(
                    LocalExchange.loadText("B.txt"));

            lbl_status.setText(
                    "Đã nạp khóa DES của Bob từ B.txt.");

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // Mã hóa DES
    private void encrypt() {

        String plaintext = txt_plaintext.getText();

        try {

            txt_ciphertext.setText(
                    CryptoUtil.encryptDes(
                            plaintext, txt_key.getText()));

            lbl_status.setText(
                    "Đã mã hóa DES. "
                    + HistoryDao.tryInsert(
                            "DESCS", "ENCRYPT", "SUCCESS"));

        } catch (Exception ex) {

            HistoryDao.tryInsert(
                    "DESCS", "ENCRYPT", "FAIL");

            showError(ex);
        }
    }

    // Giải mã DES
    private void decrypt() {

        try {

            txt_plaintext.setText(
                    CryptoUtil.decryptDes(
                            txt_ciphertext.getText(),
                            txt_key.getText()));

            lbl_status.setText(
                    "Đã giải mã DES. "
                    + HistoryDao.tryInsert(
                            "DESCS", "DECRYPT", "SUCCESS"));

        } catch (Exception ex) {

            HistoryDao.tryInsert(
                    "DESCS", "DECRYPT", "FAIL");

            JOptionPane.showMessageDialog(
                    this,
                    "Giải mã thất bại (sai khóa hoặc bản mã hỏng): "
                    + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Lưu bản mã ra file
    private void saveFile() {

        String path = FileTextIO.saveText(
                this,
                txt_ciphertext,
                "descs_ciphertext.txt");

        if (path != null) {

            lbl_status.setText("Đã lưu: " + path);
        }
    }

    // Mở bản mã từ file
    private void openFile() {

        String path = FileTextIO.openText(
                this,
                txt_ciphertext);

        if (path != null) {

            lbl_status.setText("Đã mở: " + path);
        }
    }

    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    // Chạy trực tiếp giao diện DESCS
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_DESCS().setVisible(true);
        });
    }
}
