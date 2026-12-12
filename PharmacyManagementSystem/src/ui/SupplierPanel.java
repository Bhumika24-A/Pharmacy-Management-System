package ui;

import dao.SupplierDAO;
import model.Supplier;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SupplierPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtName, txtContact, txtPhone, txtEmail, txtAddress;
    private SupplierDAO dao = new SupplierDAO();

    public SupplierPanel() {
        setLayout(new BorderLayout(10, 10));

        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add / Update Supplier"));

        txtName    = new JTextField();
        txtContact = new JTextField();
        txtPhone   = new JTextField();
        txtEmail   = new JTextField();
        txtAddress = new JTextField();

        formPanel.add(new JLabel("Supplier Name:"));   formPanel.add(txtName);
        formPanel.add(new JLabel("Contact Person:"));  formPanel.add(txtContact);
        formPanel.add(new JLabel("Phone:"));           formPanel.add(txtPhone);
        formPanel.add(new JLabel("Email:"));           formPanel.add(txtEmail);
        formPanel.add(new JLabel("Address:"));         formPanel.add(txtAddress);

        // --- Buttons ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd    = new JButton("Add Supplier");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear  = new JButton("Clear");

        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        // --- Table ---
        String[] cols = {"ID", "Name", "Contact Person", "Phone", "Email", "Address"};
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

        // --- Load data ---
        loadTable();

        // --- Button Actions ---
        btnAdd.addActionListener(e -> addSupplier());
        btnDelete.addActionListener(e -> deleteSupplier());
        btnClear.addActionListener(e -> clearFields());

        // --- Click row to fill form ---
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        List<Supplier> list = dao.getAllSuppliers();
        for (Supplier s : list) {
            tableModel.addRow(new Object[]{
                s.getSupplierId(),
                s.getName(),
                s.getContactPerson(),
                s.getPhone(),
                s.getEmail(),
                s.getAddress()
            });
        }
    }

    private void addSupplier() {
        String name = txtName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier name is required.");
            return;
        }
        Supplier s = new Supplier(0,
            name,
            txtContact.getText().trim(),
            txtPhone.getText().trim(),
            txtEmail.getText().trim(),
            txtAddress.getText().trim()
        );
        if (dao.addSupplier(s)) {
            JOptionPane.showMessageDialog(this, "Supplier added successfully!");
            loadTable();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add supplier.");
        }
    }

    private void deleteSupplier() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supplier to delete.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this supplier?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteSupplier(id)) {
                JOptionPane.showMessageDialog(this, "Supplier deleted.");
                loadTable();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete. Supplier may be linked to batches.");
            }
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        txtName.setText(tableModel.getValueAt(row, 1).toString());
        txtContact.setText(tableModel.getValueAt(row, 2).toString());
        txtPhone.setText(tableModel.getValueAt(row, 3).toString());
        txtEmail.setText(tableModel.getValueAt(row, 4).toString());
        txtAddress.setText(tableModel.getValueAt(row, 5).toString());
    }

    private void clearFields() {
        txtName.setText("");
        txtContact.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        table.clearSelection();
    }
}