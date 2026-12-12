package dao;

import db.DBConnection;
import model.Medicine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    // Add a new medicine
    public boolean addMedicine(Medicine m) {
        String sql = "INSERT INTO medicine (name, generic_name, dosage_form, strength, unit_price, reorder_level, current_stock) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getGenericName());
            ps.setString(3, m.getDosageForm());
            ps.setString(4, m.getStrength());
            ps.setDouble(5, m.getUnitPrice());
            ps.setInt(6, m.getReorderLevel());
            ps.setInt(7, m.getCurrentStock());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all medicines
    public List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicine";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Medicine(
                    rs.getInt("medicine_id"),
                    rs.getString("name"),
                    rs.getString("generic_name"),
                    rs.getString("dosage_form"),
                    rs.getString("strength"),
                    rs.getDouble("unit_price"),
                    rs.getInt("reorder_level"),
                    rs.getInt("current_stock")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Get low stock medicines (below reorder level)
    public List<Medicine> getLowStockMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicine WHERE current_stock < reorder_level";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Medicine(
                    rs.getInt("medicine_id"),
                    rs.getString("name"),
                    rs.getString("generic_name"),
                    rs.getString("dosage_form"),
                    rs.getString("strength"),
                    rs.getDouble("unit_price"),
                    rs.getInt("reorder_level"),
                    rs.getInt("current_stock")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Update medicine
    public boolean updateMedicine(Medicine m) {
        String sql = "UPDATE medicine SET name=?, unit_price=?, current_stock=? WHERE medicine_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setDouble(2, m.getUnitPrice());
            ps.setInt(3, m.getCurrentStock());
            ps.setInt(4, m.getMedicineId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // Delete medicine
    public boolean deleteMedicine(int medicineId) {
        String sql = "DELETE FROM medicine WHERE medicine_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}