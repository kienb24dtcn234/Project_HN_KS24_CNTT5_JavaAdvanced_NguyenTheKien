package HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Admin.Equipment;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {

    public List<Equipment> getAll() {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipment ORDER BY equipment_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToEquipment(rs));
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getAll equipment: " + e.getMessage());
        }

        return list;
    }

    public Equipment findById(int id) {
        Equipment eq = null;
        String sql = "SELECT * FROM equipment WHERE equipment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    eq = mapRowToEquipment(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findById equipment: " + e.getMessage());
        }

        return eq;
    }

    public boolean insert(Equipment equipment) {
        String sql = "INSERT INTO equipment (equipment_name, total_quantity, available_quantity, status) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, equipment.getName());
            ps.setInt(2, equipment.getTotalQuantity());
            ps.setInt(3, equipment.getAvailableQuantity());
            ps.setString(4, equipment.getStatus());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        equipment.setId(rs.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi insert equipment: " + e.getMessage());
        }

        return false;
    }

    public boolean update(Equipment equipment) {
        String sql = "UPDATE equipment " +
                "SET equipment_name = ?, total_quantity = ?, available_quantity = ?, status = ? " +
                "WHERE equipment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, equipment.getName());
            ps.setInt(2, equipment.getTotalQuantity());
            ps.setInt(3, equipment.getAvailableQuantity());
            ps.setString(4, equipment.getStatus());
            ps.setInt(5, equipment.getId());

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi update equipment: " + e.getMessage());
        }

        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM equipment WHERE equipment_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi delete equipment: " + e.getMessage());
        }

        return false;
    }

    private Equipment mapRowToEquipment(ResultSet rs) throws SQLException {
        Equipment e = new Equipment();
        e.setId(rs.getInt("equipment_id"));
        e.setName(rs.getString("equipment_name"));
        e.setTotalQuantity(rs.getInt("total_quantity"));
        e.setAvailableQuantity(rs.getInt("available_quantity"));
        e.setStatus(rs.getString("status"));
        return e;
    }

    public List<Equipment> searchByName(String keyword) {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipment WHERE equipment_name LIKE ? ORDER BY equipment_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToEquipment(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi searchByName equipment: " + e.getMessage());
        }

        return list;
    }

    public List<Equipment> filterByStatus(String status) {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipment WHERE status = ? ORDER BY equipment_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToEquipment(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi filterByStatus equipment: " + e.getMessage());
        }

        return list;
    }

    public List<Equipment> filterAvailableMoreThan(int minAvailable) {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipment WHERE available_quantity > ? ORDER BY available_quantity DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, minAvailable);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToEquipment(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi filterAvailableMoreThan: " + e.getMessage());
        }

        return list;
    }

}

