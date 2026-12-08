
package week_05;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class frm_FileHash extends JFrame {

    private JTextField txt_path;
    private JButton btn_choose;
    private JButton btn_hash;
    private JButton btn_save;
    private JButton btn_verify;

    private JTextField txt_hash;

    private JLabel lbl_result;
    private JLabel lbl_status;

    public frm_FileHash() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {

        setTitle("File Hash - SHA-256");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 380);
        setMinimumSize(new Dimension(760, 330));

        // Tiêu đề
        JLabel lbl_title = new JLabel(
                "KIỂM TRA TÍNH TOÀN VẸN TỆP (SHA-256)",
                SwingConstants.CENTER);

        lbl_title.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        lbl_title.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 5));

        // Đường dẫn tệp
        txt_path = new JTextField();
        txt_path.setEditable(false);

        btn_choose = new JButton("Choose File");

        JPanel pnl_file = new JPanel(new BorderLayout(8, 5));
        pnl_file.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20));

        pnl_file.add(new JLabel("Tệp:"), BorderLayout.WEST);
        pnl_file.add(txt_path, BorderLayout.CENTER);
        pnl_file.add(btn_choose, BorderLayout.EAST);

        // Các nút chức năng
        btn_hash = new JButton("File Hash");
        btn_save = new JButton("Save Hash");
        btn_verify = new JButton("Verify Hash");

        JPanel pnl_buttons = new JPanel(new FlowLayout());
        pnl_buttons.add(btn_hash);
        pnl_buttons.add(btn_save);
        pnl_buttons.add(btn_verify);

        // Kết quả SHA-256
        txt_hash = new JTextField();
        txt_hash.setEditable(false);
        txt_hash.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        JPanel pnl_hash = new JPanel(new BorderLayout(8, 5));
        pnl_hash.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 10, 20));

        pnl_hash.add(new JLabel("SHA-256:"), BorderLayout.WEST);
        pnl_hash.add(txt_hash, BorderLayout.CENTER);

        // Kết quả kiểm tra
        lbl_result = new JLabel("", SwingConstants.CENTER);
        lbl_result.setFont(
                new Font("Segoe UI", Font.BOLD, 22));

        JPanel pnl_result = new JPanel(new BorderLayout(5, 5));
        pnl_result.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 5, 20));

        pnl_result.add(new JLabel("Kết quả:"), BorderLayout.WEST);
        pnl_result.add(lbl_result, BorderLayout.CENTER);

        // Trạng thái
        lbl_status = new JLabel(
                "Bấm Choose File để chọn tệp.");

        lbl_status.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 10));

        // Bố cục
        JPanel pnl_center = new JPanel(new BorderLayout());

        JPanel pnl_top = new JPanel(new BorderLayout());
        pnl_top.add(pnl_file, BorderLayout.NORTH);
        pnl_top.add(pnl_buttons, BorderLayout.SOUTH);

        JPanel pnl_bottom = new JPanel(new BorderLayout(5, 5));
        pnl_bottom.add(pnl_hash, BorderLayout.NORTH);
        pnl_bottom.add(pnl_result, BorderLayout.CENTER);

        pnl_center.add(pnl_top, BorderLayout.NORTH);
        pnl_center.add(pnl_bottom, BorderLayout.CENTER);

        add(lbl_title, BorderLayout.NORTH);
        add(pnl_center, BorderLayout.CENTER);
        add(lbl_status, BorderLayout.SOUTH);

        // Sự kiện
        btn_choose.addActionListener(
                e -> btn_chooseActionPerformed());

        btn_hash.addActionListener(
                e -> btn_hashActionPerformed());

        btn_save.addActionListener(
                e -> btn_saveActionPerformed());

        btn_verify.addActionListener(
                e -> btn_verifyActionPerformed());
    }

    /** Lấy tệp đang chọn. */
    private Path selectedFile() {

        if (txt_path.getText().isBlank()) {
            throw new IllegalStateException(
                    "Hãy bấm Choose File để chọn tệp.");
        }

        return Path.of(txt_path.getText().trim());
    }

    /** Chọn tệp. */
    private void btn_chooseActionPerformed() {

        JFileChooser chooser = new JFileChooser();

        if (chooser.showOpenDialog(this)
                == JFileChooser.APPROVE_OPTION) {

            txt_path.setText(
                    chooser.getSelectedFile().getAbsolutePath());

            txt_hash.setText("");
            lbl_result.setText("");
            lbl_status.setText("Đã chọn tệp.");
        }
    }

    /** Tính SHA-256 của tệp. */
    private void btn_hashActionPerformed() {

        try {

            Path file = selectedFile();

            String hash = FileHashUtil.sha256(file);

            txt_hash.setText(hash);

            lbl_status.setText(
                    "<html>Đã băm tệp " + file.getFileName()
                    + ". "
                    + HistoryDao.tryInsertDigest(
                            "SHA-256",
                            "FILE",
                            file.getFileName().toString(),
                            hash)
                    + "</html>");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Lưu giá trị băm vào tệp .sha256. */
    private void btn_saveActionPerformed() {

        try {

            Path side =
                    FileHashUtil.saveHash(selectedFile());

            lbl_status.setText(
                    "<html>Đã lưu " + side + "</html>");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Kiểm tra tính toàn vẹn của tệp. */
    private void btn_verifyActionPerformed() {

        try {

            boolean ok =
                    FileHashUtil.verify(selectedFile());

            lbl_result.setText(
                    ok ? "MATCH" : "MISMATCH");

            lbl_result.setForeground(
                    ok ? new Color(0, 128, 0) : Color.RED);

            lbl_status.setText(
                    ok
                    ? "Tệp KHÔNG bị thay đổi so với lúc Save Hash."
                    : "Tệp ĐÃ BỊ THAY ĐỔI so với lúc Save Hash!");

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
            new frm_FileHash().setVisible(true);
        });
    }
}
