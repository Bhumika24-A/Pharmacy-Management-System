package ui;

import dao.MedicineDAO;
import model.Medicine;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MedicinePanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtName, txtGeneric, txtForm, txtStrength, txtPrice, txtStock, txtReorder;
    private MedicineDAO dao = new MedicineDAO();

    public MedicinePanel() {
        setLayout(new BorderLayout(10, 10));

        // --- Form Panel (top) ---
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add / Update Medicine"));

        txtName     = new JTextField(); txtGeneric = new JTextField();
        txtForm     = new JTextField(); txtStrength = new JTextField();
        txtPrice    = new JTextField(); txtStock    = new JTextField();
        txtReorder  = new JTextField();

        formPanel.add(new JLabel("Name:"));         formPanel.add(txtName);
        formPanel.add(new JLabel("Generic Name:")); formPanel.add(txtGeneric);
        formPanel.add(new JLabel("Dosage Form:"));  formPanel.add(txtForm);
        formPanel.add(new JLabel("Strength:"));     formPanel.add(txtStrength);
        formPanel.add(new JLabel("Unit Price:"));   formPanel.add(txtPrice);
        formPanel.add(new JLabel("Stock:"));        formPanel.add(txtStock);
        formPanel.add(new JLabel("Reorder Level:")); formPanel.add(txtReorder);

        // --- Buttons ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd    = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnLow    = new JButton("Low Stock Alert");
        JButton btnClear  = new JButton("Clear");
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnLow); btnPanel.add(btnClear);

        // --- Table (bottom) ---
        String[] cols = {"ID","Name","Generic","Form","Strength","Price","Stock","Reorder"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(table);

        // Layout
        JPanel top = new JPanel(new BorderLayout());
        top.add(formPanel, BorderLayout.CENTER);
        top.add(btnPanel, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // Load data
        loadTable();

        // Button actions
        btnAdd.addActionListener(e -> addMedicine());
        btnDelete.addActionListener(e -> deleteMedicine());
        btnLow.addActionListener(e -> showLowStock());
        btnClear.addActionListener(e -> clearFields());

        // Click row to fill form
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        List<Medicine> list = dao.getAllMedicines();
        for (Medicine m : list) {
            tableModel.addRow(new Object[]{
                m.getMedicineId(), m.getName(), m.getGenericName(),
                m.getDosageForm(), m.getStrength(), m.getUnitPrice(),
                m.getCurrentStock(), m.getReorderLevel()
            });
        }
    }

    private void addMedicine() {
        try {
            Medicine m = new Medicine(0,
                txtName.getText(), txtGeneric.getText(),
                txtForm.getText(), txtStrength.getText(),
                Double.parseDouble(txtPrice.getText()),
                Integer.parseInt(txtReorder.getText()),
                Integer.parseInt(txtStock.getText()));
            if (dao.addMedicine(m)) {
                JOptionPane.showMessageDialog(this, "Medicine added!");
                loadTable(); clearFields();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numbers for price/stock/reorder.");
        }
    }

    private void deleteMedicine() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        if (dao.deleteMedicine(id)) {
            JOptionPane.showMessageDialog(this, "Deleted!");
            loadTable();
        }
    }

    private void showLowStock() {
        tableModel.setRowCount(0);
        List<Medicine> list = dao.getLowStockMedicines();
        for (Medicine m : list) {
            tableModel.addRow(new Object[]{
                m.getMedicineId(), m.getName(), m.getGenericName(),
                m.getDosageForm(), m.getStrength(), m.getUnitPrice(),
                m.getCurrentStock(), m.getReorderLevel()
            });
        }
        JOptionPane.showMessageDialog(this, list.size() + " medicine(s) below reorder level.");
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        txtName.setText(tableModel.getValueAt(row, 1).toString());
        txtGeneric.setText(tableModel.getValueAt(row, 2).toString());
        txtForm.setText(tableModel.getValueAt(row, 3).toString());
        txtStrength.setText(tableModel.getValueAt(row, 4).toString());
        txtPrice.setText(tableModel.getValueAt(row, 5).toString());
        txtStock.setText(tableModel.getValueAt(row, 6).toString());
        txtReorder.setText(tableModel.getValueAt(row, 7).toString());
    }

    private void clearFields() {
        txtName.setText(""); txtGeneric.setText(""); txtForm.setText("");
        txtStrength.setText(""); txtPrice.setText(""); txtStock.setText("");
        txtReorder.setText("");
    }
}