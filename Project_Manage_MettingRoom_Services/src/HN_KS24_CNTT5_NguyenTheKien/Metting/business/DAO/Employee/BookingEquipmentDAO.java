package HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.BookingEquipment;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingEquipmentDAO {

    public boolean insert(BookingEquipment be) {
        String sql = "INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, be.getBookingId());
            ps.setInt(2, be.getEquipmentId());
            ps.setInt(3, be.getQuantity());

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi insert booking_equipment: " + e.getMessage());
        }

        return false;
    }

    public List<BookingEquipment> getByBooking(int bookingId) {
        List<BookingEquipment> list = new ArrayList<>();
        String sql = "SELECT * FROM booking_equipment WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingEquipment be = new BookingEquipment();
                    be.setBookingId(rs.getInt("booking_id"));
                    be.setEquipmentId(rs.getInt("equipment_id"));
                    be.setQuantity(rs.getInt("quantity"));
                    list.add(be);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getByBooking booking_equipment: " + e.getMessage());
        }

        return list;
    }
}
