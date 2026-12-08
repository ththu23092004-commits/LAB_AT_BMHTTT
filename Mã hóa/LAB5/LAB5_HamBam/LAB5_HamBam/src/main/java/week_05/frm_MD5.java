
package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class frm_MD5 extends JFrame {

    private JTextArea txt_plaintext;
    private JButton btn_md5;
    private JTextField txt_hash;
    private JLabel lbl_status;

    public frm_MD5() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {

        setTitle("MD5 Hash");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(720, 350);
        setMinimumSize(new Dimension(650, 300));

        // Tiêu đề
        JLabel lbl_title = new JLabel(
                "HÀM BĂM MD5",
                SwingConstants.CENTER);

        lbl_title.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        lbl_title.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 5));

        // Nhập văn bản
        txt_plaintext = new JTextArea(3, 40);
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);

        JScrollPane scroll_plaintext =
                new JScrollPane(txt_plaintext);

        // Nút MD5
        btn_md5 = new JButton("MD5 Hash");
        btn_md5.setPreferredSize(new Dimension(130, 32));

        // Ghi chú
        JLabel lbl_note = new JLabel(
                "(Kết quả: 128 bit = 32 ký tự HEX)");

        // Kết quả
        txt_hash = new JTextField();
        txt_hash.setEditable(false);
        txt_hash.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        // Trạng thái
        lbl_status = new JLabel(
                "Nhập văn bản rồi bấm MD5 Hash.");

        lbl_status.setBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 10));

        // Panel nhập liệu
        JPanel pnl_input = new JPanel(new BorderLayout(5, 5));
        pnl_input.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 5, 20));

        pnl_input.add(new JLabel("Plaintext:"), BorderLayout.NORTH);
        pnl_input.add(scroll_plaintext, BorderLayout.CENTER);

        // Panel nút và ghi chú
        JPanel pnl_action = new JPanel(new BorderLayout(10, 5));
        pnl_action.add(btn_md5, BorderLayout.WEST);
        pnl_action.add(lbl_note, BorderLayout.CENTER);

        // Panel kết quả
        JPanel pnl_result = new JPanel(new BorderLayout(5, 5));
        pnl_result.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 5, 20));

        pnl_result.add(new JLabel("MD5:"), BorderLayout.NORTH);
        pnl_result.add(txt_hash, BorderLayout.CENTER);

        // Bố cục tổng thể
        JPanel pnl_center = new JPanel(new GridLayout(3, 1, 5, 5));
        pnl_center.add(pnl_input);
        pnl_center.add(pnl_action);
        pnl_center.add(pnl_result);

        add(lbl_title, BorderLayout.NORTH);
        add(pnl_center, BorderLayout.CENTER);
        add(lbl_status, BorderLayout.SOUTH);

        // Sự kiện nút MD5 Hash
        btn_md5.addActionListener(e -> btn_md5ActionPerformed());
    }

    private void btn_md5ActionPerformed() {

        String text = txt_plaintext.getText();

        try {
            String hash = MD5Util.md5(text);

            txt_hash.setText(hash);

            lbl_status.setText(
                    "<html>Độ dài " + hash.length()
                    + " ký tự HEX. "
                    + HistoryDao.tryInsertDigest(
                            "MD5", "TEXT", null, hash)
                    + "</html>");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new frm_MD5().setVisible(true);
        });
    }
}
