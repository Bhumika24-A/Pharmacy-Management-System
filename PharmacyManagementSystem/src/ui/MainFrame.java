package ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Pharmacy Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top header
        JLabel header = new JLabel("  Pharmacy Management System", JLabel.LEFT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setBackground(new Color(0, 102, 153));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(getWidth(), 50));
        add(header, BorderLayout.NORTH);

        // Tabs for each module
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.addTab("Medicines",    new MedicinePanel());
        tabs.addTab("Suppliers",    new SupplierPanel());
        tabs.addTab("Sales",        new SalePanel());
        tabs.addTab("Expiry Track", new ExpiryPanel());

        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}