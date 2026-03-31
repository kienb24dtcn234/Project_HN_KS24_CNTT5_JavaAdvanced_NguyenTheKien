package HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.BookingServiceDetail;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingServiceDetailDAO {

    public boolean insert(BookingServiceDetail bs) {
        String sql = "INSERT INTO booking_services (booking_id, service_id, quantity) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bs.getBookingId());
            ps.setInt(2, bs.getServiceId());
            ps.setInt(3, bs.getQuantity());

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi insert booking_services: " + e.getMessage());
        }

        return false;
    }

    public boolean updateQuantity(int bookingId, int serviceId, int quantity) {
        String sql = "UPDATE booking_services SET quantity = ? WHERE booking_id = ? AND service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, bookingId);
            ps.setInt(3, serviceId);

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi updateQuantity booking_services: " + e.getMessage());
        }

        return false;
    }

    public boolean delete(int bookingId, int serviceId) {
        String sql = "DELETE FROM booking_services WHERE booking_id = ? AND service_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setInt(2, serviceId);

            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Lỗi delete booking_services: " + e.getMessage());
        }

        return false;
    }

    // Lấy danh sách dịch vụ đã đặt cho 1 booking (join với services để có tên + giá)
    public List<BookingServiceDetail> getByBookingWithServiceInfo(int bookingId) {
        List<BookingServiceDetail> list = new ArrayList<>();
        String sql = "SELECT bs.booking_id, bs.service_id, bs.quantity, " +
                "s.service_name, s.unit_price " +
                "FROM booking_services bs " +
                "JOIN services s ON bs.service_id = s.service_id " +
                "WHERE bs.booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingServiceDetail bs = new BookingServiceDetail();
                    bs.setBookingId(rs.getInt("booking_id"));
                    bs.setServiceId(rs.getInt("service_id"));
                    bs.setQuantity(rs.getInt("quantity"));
                    bs.setServiceName(rs.getString("service_name"));
                    bs.setUnitPrice(rs.getDouble("unit_price"));
                    list.add(bs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Lỗi getByBookingWithServiceInfo: " + e.getMessage());
        }

        return list;
    }
}
