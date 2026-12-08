
package week_05;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class frm_LichSu extends JFrame {

    private JTable tbl_history;
    private JButton btn_refresh;
    private JLabel lbl_status;

    public frm_LichSu() {
        initComponents();
        setLocationRelativeTo(null);

        tbl_history.setModel(HistoryDao.emptyModel());

        loadData();
    }

    private void initComponents() {

        setTitle("Lịch sử thao tác (SQL Server)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 430);
        setMinimumSize(new Dimension(760, 350));

        // Tiêu đề
        JLabel lbl_title = new JLabel(
                "LỊCH SỬ THAO TÁC - BẢNG DBO.HASHHISTORY",
                SwingConstants.CENTER);

        lbl_title.setFont(
                new Font("Segoe UI", Font.BOLD, 18));

        lbl_title.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 5));

        // Bảng lịch sử
        tbl_history = new JTable(HistoryDao.emptyModel());

        tbl_history.setRowHeight(26);
        tbl_history.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF);

        tbl_history.setFillsViewportHeight(true);

        int[] widths = {60, 160, 100, 80, 180, 400};

        for (int i = 0; i < widths.length; i++) {
            tbl_history.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(tbl_history);

        // Nút tải lại
        btn_refresh = new JButton("Tải lại");

        JPanel pnl_buttons = new JPanel();
        pnl_buttons.add(btn_refresh);

        // Trạng thái
        lbl_status = new JLabel("Đang tải...");

        lbl_status.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 8));

        // Bố cục
        add(lbl_title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        JPanel pnl_bottom = new JPanel(new BorderLayout());
        pnl_bottom.add(pnl_buttons, BorderLayout.NORTH);
        pnl_bottom.add(lbl_status, BorderLayout.SOUTH);

        add(pnl_bottom, BorderLayout.SOUTH);

        // Sự kiện tải lại
        btn_refresh.addActionListener(e -> loadData());
    }

    /** Đọc 50 dòng mới nhất từ SQL Server. */
    private void loadData() {

        try {
            DefaultTableModel model =
                    HistoryDao.loadLatest(50);

            tbl_history.setModel(model);

            int[] widths = {60, 160, 100, 80, 180, 400};

            for (int i = 0; i < widths.length; i++) {
                tbl_history.getColumnModel()
                        .getColumn(i)
                        .setPreferredWidth(widths[i]);
            }

            lbl_status.setText(
                    "Đã tải " + tbl_history.getRowCount()
                    + " dòng mới nhất từ dbo.HashHistory.");

        } catch (java.sql.SQLException ex) {

            lbl_status.setText(
                    "Không đọc được lịch sử: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new frm_LichSu().setVisible(true);
        });
    }
}
