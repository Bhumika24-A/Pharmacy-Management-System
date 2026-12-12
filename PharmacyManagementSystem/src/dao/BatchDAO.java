package dao;

import db.DBConnection;
import java.sql.*;
import java.util.*;

public class BatchDAO {

    // Get batches expiring within N days
    public List<String[]> getExpiringBatches(int days) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT m.name, b.batch_number, b.expiry_date, b.quantity " +
                     "FROM batch b JOIN medicine m ON b.medicine_id = m.medicine_id " +
                     "WHERE b.expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY) " +
                     "ORDER BY b.expiry_date";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, days);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("name"),
                    rs.getString("batch_number"),
                    rs.getString("expiry_date"),
                    String.valueOf(rs.getInt("quantity"))
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Add a new batch
    public boolean addBatch(int medicineId, int supplierId, String batchNo,
                            String mfgDate, String expDate, int qty, double price) {
        String sql = "INSERT INTO batch (medicine_id, supplier_id, batch_number, manufacture_date, expiry_date, quantity, purchase_price) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            ps.setInt(2, supplierId);
            ps.setString(3, batchNo);
            ps.setString(4, mfgDate);
            ps.setString(5, expDate);
            ps.setInt(6, qty);
            ps.setDouble(7, price);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}