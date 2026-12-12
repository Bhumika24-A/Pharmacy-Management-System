package ui;

import dao.BatchDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ExpiryPanel extends JPanel {

    private DefaultTableModel tableModel;
    private BatchDAO dao = new BatchDAO();

    public ExpiryPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lbl = new JLabel("Show batches expiring within:");
        JComboBox<String> combo = new JComboBox<>(new String[]{"30 days","60 days","90 days","180 days"});
        JButton btnLoad = new JButton("Load");
        top.add(lbl); top.add(combo); top.add(btnLoad);

        String[] cols = {"Medicine","Batch No","Expiry Date","Qty Left"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(table);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnLoad.addActionListener(e -> {
            int days = switch (combo.getSelectedIndex()) {
                case 0 -> 30; case 1 -> 60; case 2 -> 90; default -> 180;
            };
            tableModel.setRowCount(0);
            List<String[]> list = dao.getExpiringBatches(days);
            for (String[] row : list) tableModel.addRow(row);
            if (list.isEmpty())
                JOptionPane.showMessageDialog(this, "No batches expiring in this period.");
        });
    }
}