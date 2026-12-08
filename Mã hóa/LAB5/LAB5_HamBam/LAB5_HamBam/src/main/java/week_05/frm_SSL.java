
package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.security.cert.X509Certificate;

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

public class frm_SSL extends JFrame {

    private JTextField txt_cn;
    private JTextField txt_o;
    private JTextField txt_ou;
    private JTextField txt_l;
    private JTextField txt_st;
    private JTextField txt_c;

    private JButton btn_generate;
    private JButton btn_save;

    private JTextArea txt_info;
    private JTextArea txt_certificate;

    private JLabel lbl_status;

    // Chứng chỉ vừa tạo
    private X509Certificate certificate;

    public frm_SSL() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {

        setTitle("X.509 Certificate");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 850);
        setMinimumSize(new Dimension(800, 700));

        // Tiêu đề
        JLabel lbl_title = new JLabel(
                "CHỨNG CHỈ X.509 TỰ KÝ (RSA 2048 + SHA256withRSA)",
                SwingConstants.CENTER);

        lbl_title.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        lbl_title.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 15));

        // Các trường thông tin chứng chỉ
        txt_cn = new JTextField("lab5.local");
        txt_o = new JTextField("Truong Dai hoc");
        txt_ou = new JTextField("Khoa CNTT");
        txt_l = new JTextField("Ho Chi Minh");
        txt_st = new JTextField("Ho Chi Minh");
        txt_c = new JTextField("VN");

        JPanel pnl_form = new JPanel(
                new GridLayout(6, 2, 12, 10));

        pnl_form.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 20));

        pnl_form.add(new JLabel("CN (tên miền):"));
        pnl_form.add(txt_cn);

        pnl_form.add(new JLabel("O (tổ chức):"));
        pnl_form.add(txt_o);

        pnl_form.add(new JLabel("OU (đơn vị):"));
        pnl_form.add(txt_ou);

        pnl_form.add(new JLabel("L (thành phố):"));
        pnl_form.add(txt_l);

        pnl_form.add(new JLabel("ST (tỉnh):"));
        pnl_form.add(txt_st);

        pnl_form.add(new JLabel("C (quốc gia):"));
        pnl_form.add(txt_c);

        // Các nút chức năng
        btn_generate = new JButton("Generate Certificate");
        btn_save = new JButton("Save Certificate");

        JPanel pnl_buttons = new JPanel();
        pnl_buttons.add(btn_generate);
        pnl_buttons.add(btn_save);

        // Thông tin chứng chỉ
        txt_info = new JTextArea(6, 60);
        txt_info.setLineWrap(true);
        txt_info.setWrapStyleWord(true);
        txt_info.setEditable(false);
        txt_info.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        JPanel pnl_info = new JPanel(new BorderLayout(5, 5));
        pnl_info.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 10, 20));

        pnl_info.add(
                new JLabel("Thông tin:"),
                BorderLayout.NORTH);

        pnl_info.add(
                new JScrollPane(txt_info),
                BorderLayout.CENTER);

        // Nội dung PEM
        txt_certificate = new JTextArea(8, 60);
        txt_certificate.setLineWrap(false);
        txt_certificate.setEditable(false);

        txt_certificate.setFont(
                new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scroll_pem = new JScrollPane(
                txt_certificate);

        JPanel pnl_pem = new JPanel(new BorderLayout(5, 5));
        pnl_pem.setBorder(
                BorderFactory.createEmptyBorder(5, 20, 10, 20));

        pnl_pem.add(
                new JLabel("PEM:"),
                BorderLayout.NORTH);

        pnl_pem.add(
                scroll_pem,
                BorderLayout.CENTER);

        // Trạng thái
        lbl_status = new JLabel(
                "Nhập thông tin rồi bấm Generate Certificate.");

        lbl_status.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 10, 10));

        // Khu vực phía trên
        JPanel pnl_top = new JPanel(new BorderLayout());

        pnl_top.add(pnl_form, BorderLayout.NORTH);
        pnl_top.add(pnl_buttons, BorderLayout.SOUTH);

        // Khu vực kết quả
        JPanel pnl_result = new JPanel(new GridLayout(2, 1, 5, 5));

        pnl_result.add(pnl_info);
        pnl_result.add(pnl_pem);

        // Bố cục tổng thể
        JPanel pnl_center = new JPanel(new BorderLayout());

        pnl_center.add(pnl_top, BorderLayout.NORTH);
        pnl_center.add(pnl_result, BorderLayout.CENTER);

        add(lbl_title, BorderLayout.NORTH);
        add(pnl_center, BorderLayout.CENTER);
        add(lbl_status, BorderLayout.SOUTH);

        // Sự kiện
        btn_generate.addActionListener(
                e -> btn_generateActionPerformed());

        btn_save.addActionListener(
                e -> btn_saveActionPerformed());
    }

    /** Tạo chứng chỉ X.509. */
    private void btn_generateActionPerformed() {

        try {

            certificate = SSLUtil.generate(
                    txt_cn.getText(),
                    txt_o.getText(),
                    txt_ou.getText(),
                    txt_l.getText(),
                    txt_st.getText(),
                    txt_c.getText()
            );

            txt_info.setText(
                    SSLUtil.describe(certificate));

            txt_info.setCaretPosition(0);

            txt_certificate.setText(
                    SSLUtil.toPem(certificate));

            txt_certificate.setCaretPosition(0);

            lbl_status.setText(
                    "<html>Đã tạo chứng chỉ. "
                    + HistoryDao.tryInsertCertificate(certificate)
                    + "</html>");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Không tạo được chứng chỉ: "
                    + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Lưu chứng chỉ theo định dạng PEM. */
    private void btn_saveActionPerformed() {

        if (certificate == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Hãy Generate Certificate trước.");

            return;
        }

        String path = FileTextIO.saveString(
                this,
                txt_certificate.getText(),
                "lab5_certificate.pem.txt");

        if (path != null) {

            lbl_status.setText(
                    "<html>Đã lưu chứng chỉ PEM: "
                    + path + "</html>");
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_SSL().setVisible(true);
        });
    }
}
