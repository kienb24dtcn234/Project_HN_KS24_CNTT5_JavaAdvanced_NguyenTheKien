package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Employee;


import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee.BookingEquipmentDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.BookingEquipment;

public class BookingEquipmentService {

    private BookingEquipmentDAO bookingEquipmentDAO = new BookingEquipmentDAO();

    public boolean addEquipmentToBooking(int bookingId, int equipmentId, int quantity) {
        if (quantity <= 0) {
            System.out.println("Số lượng thiết bị phải > 0.");
            return false;
        }
        BookingEquipment be = new BookingEquipment(bookingId, equipmentId, quantity);
        return bookingEquipmentDAO.insert(be);
    }
}
