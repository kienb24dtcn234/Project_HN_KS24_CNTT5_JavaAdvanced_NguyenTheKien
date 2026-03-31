package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Employee;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee.BookingServiceDetailDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.BookingServiceDetail;

public class BookingServiceDetailService {

    private BookingServiceDetailDAO bookingServiceDetailDAO = new BookingServiceDetailDAO();

    public boolean addServiceToBooking(int bookingId, int serviceId, int quantity) {
        if (quantity <= 0) {
            System.out.println("Số lượng dịch vụ phải > 0.");
            return false;
        }
        BookingServiceDetail bs = new BookingServiceDetail(bookingId, serviceId, quantity);
        return bookingServiceDetailDAO.insert(bs);
    }
}

