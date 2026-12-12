package ui;

import dao.SaleDAO;
import model.Sale;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SalePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtCustomerName, txtPhone, txtMedicineId, txtQty, txtPayment;
    private JLabel lblTotal;
    private SaleDAO dao = new SaleDAO();

    public SalePanel() {
        setLayout(new BorderLayout(10, 10));

        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("New Sale"));

        txtCustomerName = new JTextField();
        txtPhone        = new JTextField();
        txtMedicineId   = new JTextField();
        txtQty          = new JTextField();
        txtPayment      = new JTextField("cash");
        lblTotal        = new JLabel("₹ 0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));

        formPanel.add(new JLabel("Customer Name:")); formPanel.add(txtCustomerName);
        formPanel.add(new JLabel("Phone:"));         formPanel.add(txtPhone);
        formPanel.add(new JLabel("Medicine ID:"));   formPanel.add(txtMedicineId);
        formPanel.add(new JLabel("Quantity:"));      formPanel.add(txtQty);
        formPanel.add(new JLabel("Payment Method (cash/card/upi):")); formPanel.add(txtPayment);

        // --- Buttons ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCalc  = new JButton("Calculate Total");
        JButton btnSave  = new JButton("Save Sale");
        JButton btnClear = new JButton("Clear");

        btnPanel.add(btnCalc);
        btnPanel.add(btnSave);
        btnPanel.add(new JLabel("  Total:"));
        btnPanel.add(lblTotal);
        btnPanel.add(btnClear);

        // --- Table ---
        String[] cols = {"Sale ID", "Customer", "Date", "Total (₹)", "Payment"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(table);

        // --- Layout ---
        JPanel top = new JPanel(new BorderLayout());
        top.add(formPanel, BorderLayout.CENTER);
        top.add(btnPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // --- Load existing sales ---
        loadTable();

        // --- Button Actions ---
        btnCalc.addActionListener(e -> calculateTotal());
        btnSave.addActionListener(e -> saveSale());
        btnClear.addActionListener(e -> clearFields());
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        List<Sale> list = dao.getAllSales();
        for (Sale s : list) {
            tableModel.addRow(new Object[]{
                s.getSaleId(),
                s.getCustomerName(),
                s.getSaleDate(),
                String.format("%.2f", s.getTotalAmount()),
                s.getPaymentMethod()
            });
        }
    }

    private void calculateTotal() {
        try {
            int medicineId = Integer.parseInt(txtMedicineId.getText().trim());
            int qty        = Integer.parseInt(txtQty.getText().trim());
            double price   = dao.getMedicinePrice(medicineId);
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Medicine ID not found.");
                return;
            }
            double total = price * qty;
            lblTotal.setText(String.format("₹ %.2f", total));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid Medicine ID and Quantity.");
        }
    }

    private void saveSale() {
        try {
            String customerName = txtCustomerName.getText().trim();
            String phone        = txtPhone.getText().trim();
            int    medicineId   = Integer.parseInt(txtMedicineId.getText().trim());
            int    qty          = Integer.parseInt(txtQty.getText().trim());
            String payment      = txtPayment.getText().trim();

            if (customerName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Customer name is required.");
                return;
            }

            double price = dao.getMedicinePrice(medicineId);
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Medicine ID not found.");
                return;
            }

            double total = price * qty;

            boolean success = dao.saveSale(customerName, phone, medicineId, qty, total, payment);
            if (success) {
                JOptionPane.showMessageDialog(this, "Sale saved successfully!");
                loadTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save sale.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid Medicine ID and Quantity.");
        }
    }

    private void clearFields() {
        txtCustomerName.setText("");
        txtPhone.setText("");
        txtMedicineId.setText("");
        txtQty.setText("");
        txtPayment.setText("cash");
        lblTotal.setText("₹ 0.00");
        table.clearSelection();
    }
}