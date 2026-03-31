package HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO;

import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Config.DBConnection;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public List<Room> getAll() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms ORDER BY room_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToRoom(rs));
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getAll rooms: " + e.getMessage());
        }

        return list;
    }

    public Room findById(int id) {
        Room room = null;
        String sql = "SELECT * FROM rooms WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    room = mapRowToRoom(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findById room: " + e.getMessage());
        }

        return room;
    }

    public Room findByName(String name) {
        Room room = null;
        String sql = "SELECT * FROM rooms WHERE room_name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    room = mapRowToRoom(rs);
                }
            }

        } catch (Exception e) {
            System.out.println("Lỗi findByName room: " + e.getMessage());
        }

        return room;
    }

    public boolean insert(Room room) {
        String sql = "INSERT INTO rooms (room_name, capacity, location, note, price, room_type, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, room.getName());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getLocation());
            ps.setString(4, room.getNote());
            ps.setDouble(5, room.getPrice());
            ps.setString(6, room.getType());
            ps.setString(7, room.getStatus());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        room.setId(rs.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi insert room: " + e.getMessage());
        }

        return false;
    }

    public boolean update(Room room) {
        String sql = "UPDATE rooms " +
                "SET room_name = ?, capacity = ?, location = ?, note = ?, price = ?, room_type = ?, status = ? " +
                "WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room.getName());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getLocation());
            ps.setString(4, room.getNote());
            ps.setDouble(5, room.getPrice());
            ps.setString(6, room.getType());
            ps.setString(7, room.getStatus());
            ps.setInt(8, room.getId());

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi update room: " + e.getMessage());
        }

        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM rooms WHERE room_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi delete room: " + e.getMessage());
        }

        return false;
    }

    private Room mapRowToRoom(ResultSet rs) throws SQLException {
        Room r = new Room();
        r.setId(rs.getInt("room_id"));
        r.setName(rs.getString("room_name"));
        r.setCapacity(rs.getInt("capacity"));
        r.setLocation(rs.getString("location"));
        r.setNote(rs.getString("note"));
        // 2 cột mới
        try {
            r.setPrice(rs.getDouble("price"));
        } catch (SQLException ignore) {
            r.setPrice(0);
        }
        try {
            r.setType(rs.getString("room_type"));
        } catch (SQLException ignore) {
            r.setType("NORMAL");
        }
        r.setStatus(rs.getString("status"));
        return r;
    }

    // Tìm phòng theo tên (LIKE)
    public List<Room> searchByName(String keyword) {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE room_name LIKE ? ORDER BY room_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToRoom(rs));
                }
            }

        } catch (Exception e) {
            System.out.println("Lỗi searchByName room: " + e.getMessage());
        }

        return list;
    }

    // Lọc phòng theo sức chứa tối thiểu
    public List<Room> filterByCapacity(int minCapacity) {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE capacity >= ? ORDER BY capacity DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, minCapacity);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToRoom(rs));
                }
            }

        } catch (Exception e) {
            System.out.println("Lỗi filterByCapacity room: " + e.getMessage());
        }

        return list;
    }

    // Lọc theo trạng thái (ACTIVE/INACTIVE)
    public List<Room> filterByStatus(String status) {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE status = ? ORDER BY room_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToRoom(rs));
                }
            }

        } catch (Exception e) {
            System.out.println("Lỗi filterByStatus room: " + e.getMessage());
        }

        return list;
    }
}
