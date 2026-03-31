package HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Admin.MeetingService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MeetingServiceDAO {

    public List<MeetingService> getAll() {
        List<MeetingService> list = new ArrayList<>();
        String sql = "SELECT * FROM services ORDER BY service_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToService(rs));
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getAll services: " + e.getMessage());
        }

        return list;
    }

    public MeetingService findById(int id) {
        MeetingService s = null;
        String sql = "SELECT * FROM services WHERE service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    s = mapRowToService(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findById service: " + e.getMessage());
        }

        return s;
    }

    // Dùng cho validate trùng tên trong MeetingServiceService
    public MeetingService findByName(String name) {
        MeetingService s = null;
        String sql = "SELECT * FROM services WHERE service_name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    s = mapRowToService(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findByName service: " + e.getMessage());
        }

        return s;
    }

    public boolean insert(MeetingService service) {
        String sql = "INSERT INTO services (service_name, unit_price, status) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, service.getName());
            ps.setDouble(2, service.getUnitPrice());
            ps.setString(3, service.getStatus());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        service.setId(rs.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi insert service: " + e.getMessage());
        }

        return false;
    }

    public boolean update(MeetingService service) {
        String sql = "UPDATE services SET service_name = ?, unit_price = ?, status = ? WHERE service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, service.getName());
            ps.setDouble(2, service.getUnitPrice());
            ps.setString(3, service.getStatus());
            ps.setInt(4, service.getId());

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi update service: " + e.getMessage());
        }

        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM services WHERE service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi delete service: " + e.getMessage());
        }

        return false;
    }

    public List<MeetingService> searchByName(String keyword) {
        List<MeetingService> list = new ArrayList<>();
        String sql = "SELECT * FROM services WHERE service_name LIKE ? ORDER BY service_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToService(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi searchByName service: " + e.getMessage());
        }

        return list;
    }

    public List<MeetingService> filterByStatus(String status) {
        List<MeetingService> list = new ArrayList<>();
        String sql = "SELECT * FROM services WHERE status = ? ORDER BY service_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToService(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi filterByStatus service: " + e.getMessage());
        }

        return list;
    }


    private MeetingService mapRowToService(ResultSet rs) throws SQLException {
        MeetingService s = new MeetingService();
        s.setId(rs.getInt("service_id"));
        s.setName(rs.getString("service_name"));
        s.setUnitPrice(rs.getDouble("unit_price"));
        s.setStatus(rs.getString("status"));
        return s;
    }

}
