package HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.Booking;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Config.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public boolean insert(Booking booking) {
        String sql = "INSERT INTO bookings (employee_id, room_id, support_staff_id, start_time, end_time, " +
                "status, prepare_status, number_of_participants, note) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, booking.getEmployeeId());
            ps.setInt(2, booking.getRoomId());
            if (booking.getSupportStaffId() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, booking.getSupportStaffId());
            }
            ps.setTimestamp(4, Timestamp.valueOf(booking.getStartTime()));
            ps.setTimestamp(5, Timestamp.valueOf(booking.getEndTime()));
            ps.setString(6, booking.getStatus());
            ps.setString(7, booking.getPrepareStatus());
            ps.setInt(8, booking.getNumberOfParticipants());
            ps.setString(9, booking.getNote());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        booking.setId(rs.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi insert booking: " + e.getMessage());
        }

        return false;
    }

    public List<Booking> getByEmployee(int employeeId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE employee_id = ? ORDER BY start_time DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToBooking(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getByEmployee: " + e.getMessage());
        }

        return list;
    }

    public Booking findByIdAndEmployee(int bookingId, int employeeId) {
        Booking b = null;
        String sql = "SELECT * FROM bookings WHERE booking_id = ? AND employee_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setInt(2, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    b = mapRowToBooking(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findByIdAndEmployee: " + e.getMessage());
        }

        return b;
    }

    public boolean updateStatus(int bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, bookingId);

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi updateStatus booking: " + e.getMessage());
        }

        return false;
    }

    public boolean existsOverlap(int roomId, LocalDateTime start, LocalDateTime end) {
        // Kiểm tra trùng lịch với các booking APPROVED trong cùng phòng
        String sql = "SELECT COUNT(*) FROM bookings " +
                "WHERE room_id = ? AND status = 'APPROVED' " +
                "AND NOT (end_time <= ? OR start_time >= ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, roomId);
            ps.setTimestamp(2, Timestamp.valueOf(start));
            ps.setTimestamp(3, Timestamp.valueOf(end));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi existsOverlap: " + e.getMessage());
        }

        return false;
    }

    private Booking mapRowToBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("booking_id"));
        b.setEmployeeId(rs.getInt("employee_id"));
        b.setRoomId(rs.getInt("room_id"));

        int supportId = rs.getInt("support_staff_id");
        if (rs.wasNull()) {
            b.setSupportStaffId(null);
        } else {
            b.setSupportStaffId(supportId);
        }

        Timestamp startTs = rs.getTimestamp("start_time");
        Timestamp endTs = rs.getTimestamp("end_time");
        if (startTs != null) {
            b.setStartTime(startTs.toLocalDateTime());
        }
        if (endTs != null) {
            b.setEndTime(endTs.toLocalDateTime());
        }

        b.setStatus(rs.getString("status"));
        b.setPrepareStatus(rs.getString("prepare_status"));
        b.setNumberOfParticipants(rs.getInt("number_of_participants"));
        b.setNote(rs.getString("note"));

        return b;
    }

    // Lấy danh sách booking PENDING cho Admin duyệt
    public List<Booking> getPendingBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE status = 'PENDING' ORDER BY start_time";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToBooking(rs));
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getPendingBookings: " + e.getMessage());
        }

        return list;
    }

    // Lấy booking theo id (không hạn chế employee)
    public Booking findById(int bookingId) {
        Booking b = null;
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    b = mapRowToBooking(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi findById booking: " + e.getMessage());
        }

        return b;
    }

    // Gán support_staff_id
    public boolean assignSupportStaff(int bookingId, int supportId) {
        String sql = "UPDATE bookings SET support_staff_id = ? WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, supportId);
            ps.setInt(2, bookingId);

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi assignSupportStaff: " + e.getMessage());
        }

        return false;
    }
    // Lấy danh sách booking đã được phân công cho 1 Support Staff (chưa hoàn tất)
    public List<Booking> getBySupportStaff(int supportId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings " +
                "WHERE support_staff_id = ? " +
                "AND status = 'APPROVED' " +
                "AND prepare_status <> 'READY' " +
                "ORDER BY start_time";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, supportId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToBooking(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getBySupportStaff: " + e.getMessage());
        }

        return list;
    }

    public Booking getLastByEmployee(int employeeId) {
        Booking b = null;
        String sql = "SELECT * FROM bookings WHERE employee_id = ? ORDER BY booking_id DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    b = mapRowToBooking(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getLastByEmployee: " + e.getMessage());
        }

        return b;
    }

    public Booking getLastBookingOfEmployee(int employeeId) {
        Booking b = null;
        String sql = "SELECT * FROM bookings WHERE employee_id = ? ORDER BY booking_id DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    b = mapRowToBooking(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getLastBookingOfEmployee: " + e.getMessage());
        }

        return b;
    }

    // Cập nhật trạng thái chuẩn bị
    public boolean updatePrepareStatus(int bookingId, String prepareStatus) {
        String sql = "UPDATE bookings SET prepare_status = ? WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, prepareStatus);
            ps.setInt(2, bookingId);

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi updatePrepareStatus: " + e.getMessage());
        }

        return false;
    }

}
