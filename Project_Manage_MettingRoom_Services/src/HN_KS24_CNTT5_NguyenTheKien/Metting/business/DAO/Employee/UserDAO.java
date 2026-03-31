package HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Role;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User findByUsername(String username) {
        User user = null;
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user = mapRowToUser(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findByUsername: " + e.getMessage());
        }

        return user;
    }

    public User findByEmail(String email) {
        User user = null;
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user = mapRowToUser(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findByEmail: " + e.getMessage());
        }

        return user;
    }

    public boolean insert(User user) {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, phone, department, role, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getDepartment());
            ps.setString(7, user.getRole().name());
            ps.setString(8, user.getStatus());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi insert User: " + e.getMessage());
        }

        return false;
    }

    public boolean updateProfile(User user) {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, department = ?, status = ? " +
                "WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getDepartment());
            ps.setString(5, user.getStatus());
            ps.setInt(6, user.getId());

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi updateProfile: " + e.getMessage());
        }

        return false;
    }

    public User findById(int id) {
        User user = null;
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user = mapRowToUser(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findById User: " + e.getMessage());
        }

        return user;
    }

    public List<User> getAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToUser(rs));
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getAll users: " + e.getMessage());
        }

        return list;
    }

    // Xóa cứng theo ID
    public boolean deleteById(int id) {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi deleteById User: " + e.getMessage());
        }

        return false;
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setDepartment(rs.getString("department"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setStatus(rs.getString("status"));
        return u;
    }

    public List<User> getSupportStaffs() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'SUPPORT' AND status = 'ACTIVE' ORDER BY user_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToUser(rs));
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getSupportStaffs: " + e.getMessage());
        }

        return list;
    }

    public static class BookingServiceDetailDAO {
    }
}
