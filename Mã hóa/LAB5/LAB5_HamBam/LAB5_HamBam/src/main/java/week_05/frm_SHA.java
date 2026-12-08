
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class frm_SHA extends JFrame {

    private JTextArea txt_plaintext;
    private JButton btn_sha;

    private JTextArea txt_sha1;
    private JTextArea txt_sha256;
    private JTextArea txt_sha512;

    private JLabel lbl_status;

    public frm_SHA() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {

        setTitle("SHA Hash");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 620);
        setMinimumSize(new Dimension(750, 520));

        // Tiêu đề
        JLabel lbl_title = new JLabel(
                "HỌ HÀM BĂM SHA (SHA-1, SHA-256, SHA-512)",
                SwingConstants.CENTER);

        lbl_title.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        lbl_title.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 5));

        // Ô nhập văn bản
        txt_plaintext = new JTextArea(2, 50);
        txt_plaintext.setLineWrap(true);
        txt_plaintext.setWrapStyleWord(true);

        JScrollPane scroll_plaintext =
                new JScrollPane(txt_plaintext);

        JPanel pnl_input = new JPanel(new BorderLayout(5, 5));
        pnl_input.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 10, 20));

        pnl_input.add(
                new JLabel("Plaintext:"),
                BorderLayout.NORTH);

        pnl_input.add(
                scroll_plaintext,
                BorderLayout.CENTER);

        // Nút SHA Hash
        btn_sha = new JButton("SHA Hash");
        btn_sha.setPreferredSize(new Dimension(130, 32));

        JPanel pnl_button = new JPanel();
        pnl_button.add(btn_sha);

        // Các ô kết quả
        txt_sha1 = createResultArea();
        txt_sha256 = createResultArea();
        txt_sha512 = createResultArea();

        JPanel pnl_sha1 = createResultPanel(
                "SHA-1:", txt_sha1, 1);

        JPanel pnl_sha256 = createResultPanel(
                "SHA-256:", txt_sha256, 1);

        JPanel pnl_sha512 = createResultPanel(
                "SHA-512:", txt_sha512, 2);

        JPanel pnl_results = new JPanel(
                new GridLayout(3, 1, 5, 8));

        pnl_results.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 5, 20));

        pnl_results.add(pnl_sha1);
        pnl_results.add(pnl_sha256);
        pnl_results.add(pnl_sha512);

        // Trạng thái
        lbl_status = new JLabel(
                "Nhập văn bản rồi bấm SHA Hash.");

        lbl_status.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 10));

        // Bố cục tổng thể
        JPanel pnl_center = new JPanel(new BorderLayout(5, 5));

        pnl_center.add(pnl_input, BorderLayout.NORTH);
        pnl_center.add(pnl_button, BorderLayout.CENTER);
        pnl_center.add(pnl_results, BorderLayout.SOUTH);

        add(lbl_title, BorderLayout.NORTH);
        add(pnl_center, BorderLayout.CENTER);
        add(lbl_status, BorderLayout.SOUTH);

        // Sự kiện nút SHA
        btn_sha.addActionListener(e -> btn_shaActionPerformed());
    }

    /** Tạo ô hiển thị kết quả không cho chỉnh sửa. */
    private JTextArea createResultArea() {

        JTextArea area = new JTextArea();
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);

        area.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        return area;
    }

    /** Tạo khu vực hiển thị từng thuật toán SHA. */
    private JPanel createResultPanel(
            String title, JTextArea area, int rows) {

        JPanel panel = new JPanel(new BorderLayout(5, 3));

        panel.add(new JLabel(title), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(
                new Dimension(700, rows == 1 ? 48 : 65));

        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void btn_shaActionPerformed() {

        String text = txt_plaintext.getText();

        try {

            txt_sha1.setText(SHAUtil.sha1(text));
            txt_sha256.setText(SHAUtil.sha256(text));
            txt_sha512.setText(SHAUtil.sha512(text));

            HistoryDao.tryInsertDigest(
                    "SHA-1", "TEXT", null, txt_sha1.getText());

            HistoryDao.tryInsertDigest(
                    "SHA-512", "TEXT", null, txt_sha512.getText());

            lbl_status.setText(
                    "<html>Độ dài: 40 / 64 / 128 ký tự HEX. "
                    + HistoryDao.tryInsertDigest(
                            "SHA-256", "TEXT", null,
                            txt_sha256.getText())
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
            new frm_SHA().setVisible(true);
        });
    }
}
