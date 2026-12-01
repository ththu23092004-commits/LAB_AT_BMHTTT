
package week_04;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class frm_LichSu extends JFrame {

    private JTable tbl_history;
    private JButton btn_refresh;
    private JLabel lbl_status;

    public frm_LichSu() {

        setTitle("Lịch sử thao tác (SQL Server)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(850, 430);
        setLocationRelativeTo(null);

        initComponents();

        tbl_history.setModel(HistoryDao.emptyModel());

        loadData();
    }

    private void initComponents() {

        JPanel main = new JPanel(new BorderLayout(12, 12));

        main.setBorder(BorderFactory.createEmptyBorder(
                18, 20, 18, 20));

        JLabel title = new JLabel(
                "LỊCH SỬ THAO TÁC - BẢNG DBO.EVENTHISTORY",
                SwingConstants.CENTER);

        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        tbl_history = new JTable();
        tbl_history.setRowHeight(26);
        tbl_history.setFont(
                new Font("Segoe UI", Font.PLAIN, 12));

        tbl_history.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scroll = new JScrollPane(tbl_history);

        btn_refresh = new JButton("Tải lại");

        lbl_status = new JLabel("Đang tải...");

        JPanel bottom = new JPanel(new BorderLayout(10, 5));

        bottom.add(btn_refresh, BorderLayout.WEST);
        bottom.add(lbl_status, BorderLayout.CENTER);

        main.add(title, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);

        btn_refresh.addActionListener(e -> loadData());
    }

    // Đọc 50 dòng lịch sử mới nhất từ SQL Server
    private void loadData() {

        try {

            DefaultTableModel model =
                    HistoryDao.loadLatest(50);

            tbl_history.setModel(model);

            lbl_status.setText(
                    "Đã tải " + tbl_history.getRowCount()
                    + " dòng mới nhất từ dbo.EventHistory.");

        } catch (java.sql.SQLException ex) {

            lbl_status.setText(
                    "Không đọc được lịch sử: "
                    + ex.getMessage());
        }
    }

    // Chạy trực tiếp form bằng Run File
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new frm_LichSu().setVisible(true);
        });
    }
}
