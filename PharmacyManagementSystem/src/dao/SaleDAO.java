package dao;

import db.DBConnection;
import model.Sale;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    // Get price of a medicine by ID
    public double getMedicinePrice(int medicineId) {
        String sql = "SELECT unit_price FROM medicine WHERE medicine_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("unit_price");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // not found
    }

    // Save a complete sale (creates customer if new, inserts sale + sale_item)
    public boolean saveSale(String customerName, String phone,
                            int medicineId, int qty,
                            double total, String payment) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false); // start transaction

            // 1. Insert or get customer
            int customerId = getOrCreateCustomer(con, customerName, phone);

            // 2. Insert sale
            String saleSql = "INSERT INTO sale (customer_id, total_amount, payment_method) VALUES (?,?,?)";
            PreparedStatement salePs = con.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS);
            salePs.setInt(1, customerId);
            salePs.setDouble(2, total);
            salePs.setString(3, payment);
            salePs.executeUpdate();

            ResultSet keys = salePs.getGeneratedKeys();
            int saleId = 0;
            if (keys.next()) saleId = keys.getInt(1);

            // 3. Get batch_id for this medicine (first available batch)
            int batchId = getFirstBatchId(con, medicineId);
            if (batchId == -1) {
                con.rollback();
                return false;
            }

            // 4. Insert sale_item
            String itemSql = "INSERT INTO sale_item (sale_id, batch_id, quantity, unit_price) VALUES (?,?,?,?)";
            PreparedStatement itemPs = con.prepareStatement(itemSql);
            itemPs.setInt(1, saleId);
            itemPs.setInt(2, batchId);
            itemPs.setInt(3, qty);
            itemPs.setDouble(4, total / qty);
            itemPs.executeUpdate();

            // 5. Reduce stock
            String stockSql = "UPDATE medicine SET current_stock = current_stock - ? WHERE medicine_id = ?";
            PreparedStatement stockPs = con.prepareStatement(stockSql);
            stockPs.setInt(1, qty);
            stockPs.setInt(2, medicineId);
            stockPs.executeUpdate();

            con.commit(); // all good — save everything
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try { if (con != null) con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // Get all sales for display in table
    public List<Sale> getAllSales() {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT s.sale_id, s.sale_date, s.total_amount, s.payment_method, " +
                     "COALESCE(c.name, 'Walk-in') AS customer_name " +
                     "FROM sale s LEFT JOIN customer c ON s.customer_id = c.customer_id " +
                     "ORDER BY s.sale_date DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("sale_date");
                LocalDateTime dt = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                list.add(new Sale(
                    rs.getInt("sale_id"),
                    0,
                    rs.getString("customer_name"),
                    dt,
                    rs.getDouble("total_amount"),
                    rs.getString("payment_method")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Helper — insert customer if not exists, return their ID
    private int getOrCreateCustomer(Connection con, String name, String phone) throws SQLException {
        String check = "SELECT customer_id FROM customer WHERE phone = ?";
        PreparedStatement ps = con.prepareStatement(check);
        ps.setString(1, phone);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt("customer_id");

        String insert = "INSERT INTO customer (name, phone) VALUES (?,?)";
        PreparedStatement ins = con.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS);
        ins.setString(1, name);
        ins.setString(2, phone);
        ins.executeUpdate();
        ResultSet keys = ins.getGeneratedKeys();
        if (keys.next()) return keys.getInt(1);
        return 0;
    }

    // Helper — get first available batch for a medicine
    private int getFirstBatchId(Connection con, int medicineId) throws SQLException {
        String sql = "SELECT batch_id FROM batch WHERE medicine_id = ? AND quantity > 0 " +
                     "AND expiry_date > CURDATE() ORDER BY expiry_date ASC LIMIT 1";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, medicineId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt("batch_id");
        return -1; // no valid batch found
    }
}