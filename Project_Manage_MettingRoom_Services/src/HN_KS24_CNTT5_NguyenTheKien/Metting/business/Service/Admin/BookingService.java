package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Admin.BookingDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.RoomDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.Booking;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Room;

import java.time.LocalDateTime;
import java.util.List;

public class BookingService {

    private BookingDAO bookingDAO = new BookingDAO();
    private RoomDAO roomDAO = new RoomDAO();

    public boolean createBooking(int employeeId, int roomId,
                                 LocalDateTime start, LocalDateTime end,
                                 int participants, String note) {

        if (start == null || end == null) {
            System.out.println("Thời gian bắt đầu/kết thúc không hợp lệ.");
            return false;
        }
        if (!end.isAfter(start)) {
            System.out.println("Thời gian kết thúc phải sau thời gian bắt đầu.");
            return false;
        }
        if (start.isBefore(LocalDateTime.now())) {
            System.out.println("Không được đặt phòng trong quá khứ.");
            return false;
        }
        if (participants <= 0) {
            System.out.println("Số người tham gia phải lớn hơn 0.");
            return false;
        }

        Room room = roomDAO.findById(roomId);
        if (room == null || !"ACTIVE".equalsIgnoreCase(room.getStatus())) {
            System.out.println("Phòng không tồn tại hoặc đang không hoạt động.");
            return false;
        }
        if (participants > room.getCapacity()) {
            System.out.println("Số người tham gia vượt quá sức chứa của phòng (" + room.getCapacity() + ").");
            return false;
        }

        // Kiểm tra trùng lịch với các booking APPROVED của cùng phòng
        boolean overlap = bookingDAO.existsOverlap(roomId, start, end);
        if (overlap) {
            System.out.println("Phòng này đã có lịch APPROVED trong khoảng thời gian đó.");
            // Để đơn giản: không cho đặt luôn
            return false;
        }

        Booking booking = new Booking();
        booking.setEmployeeId(employeeId);
        booking.setRoomId(roomId);
        booking.setSupportStaffId(null);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setStatus("PENDING");
        booking.setPrepareStatus("NOT_STARTED");
        booking.setNumberOfParticipants(participants);
        booking.setNote(note == null ? "" : note.trim());

        return bookingDAO.insert(booking);
    }
    // ================== PHẦN SUPPORT STAFF ==================

    public List<Booking> getBookingsAssignedToSupport(int supportId) {
        return bookingDAO.getBySupportStaff(supportId);
    }

    public boolean updatePrepareStatus(int bookingId, int supportId, String newStatus) {
        Booking b = bookingDAO.findById(bookingId);
        if (b == null) {
            System.out.println("Không tìm thấy booking.");
            return false;
        }
        if (b.getSupportStaffId() == null || b.getSupportStaffId() != supportId) {
            System.out.println("Bạn không được phân công cho booking này.");
            return false;
        }
        if (!"APPROVED".equalsIgnoreCase(b.getStatus())) {
            System.out.println("Chỉ cập nhật chuẩn bị cho booking đã APPROVED.");
            return false;
        }

        String up = newStatus.toUpperCase();
        if (!up.equals("PREPARING") &&
                !up.equals("READY") &&
                !up.equals("LACK_OF_EQUIPMENT")) {
            System.out.println("Trạng thái chuẩn bị chỉ được là PREPARING / READY / LACK_OF_EQUIPMENT.");
            return false;
        }

        return bookingDAO.updatePrepareStatus(bookingId, up);
    }


    public List<Booking> getBookingsOfEmployee(int employeeId) {
        return bookingDAO.getByEmployee(employeeId);
    }

    public boolean cancelPendingBooking(int employeeId, int bookingId) {
        Booking b = bookingDAO.findByIdAndEmployee(bookingId, employeeId);
        if (b == null) {
            System.out.println("Không tìm thấy booking này của bạn.");
            return false;
        }
        if (!"PENDING".equalsIgnoreCase(b.getStatus())) {
            System.out.println("Chỉ được hủy booking khi đang ở trạng thái PENDING.");
            return false;
        }
        return bookingDAO.updateStatus(bookingId, "CANCELLED");
    }

    // ================== PHẦN ADMIN ==================

    public List<Booking> getPendingBookings() {
        return bookingDAO.getPendingBookings();
    }

    public boolean approveBooking(int bookingId) {
        Booking b = bookingDAO.findById(bookingId);
        if (b == null) {
            System.out.println("Không tìm thấy booking.");
            return false;
        }
        if (!"PENDING".equalsIgnoreCase(b.getStatus())) {
            System.out.println("Chỉ phê duyệt được booking PENDING.");
            return false;
        }

        boolean overlap = bookingDAO.existsOverlap(b.getRoomId(), b.getStartTime(), b.getEndTime());
        if (overlap) {
            System.out.println("Không thể phê duyệt: phòng đã có lịch APPROVED trong khoảng thời gian này.");
            return false;
        }

        return bookingDAO.updateStatus(bookingId, "APPROVED");
    }

    public boolean rejectBooking(int bookingId) {
        Booking b = bookingDAO.findById(bookingId);
        if (b == null) {
            System.out.println("Không tìm thấy booking.");
            return false;
        }
        if (!"PENDING".equalsIgnoreCase(b.getStatus())) {
            System.out.println("Chỉ từ chối được booking PENDING.");
            return false;
        }
        return bookingDAO.updateStatus(bookingId, "REJECTED");
    }

    public boolean assignSupportStaff(int bookingId, int supportId) {
        Booking b = bookingDAO.findById(bookingId);
        if (b == null) {
            System.out.println("Không tìm thấy booking.");
            return false;
        }
        if (!"APPROVED".equalsIgnoreCase(b.getStatus())) {
            System.out.println("Chỉ phân công nhân viên hỗ trợ cho booking đã APPROVED.");
            return false;
        }
        return bookingDAO.assignSupportStaff(bookingId, supportId);
    }

    public Booking getLastBookingOfEmployee(int employeeId) {
        return bookingDAO.getLastByEmployee(employeeId);
    }



}
