package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Employee;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.BookingService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.RoomService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Employee.UserService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.EquipmentService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.MeetingServiceService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee.BookingServiceDetailDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.Booking;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.BookingServiceDetail;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Room;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Admin.MeetingService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util.InputValidator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class EmployeeMenu {

    private RoomService roomService = new RoomService();
    private BookingService bookingService = new BookingService();
    private UserService userService = new UserService();
    private EquipmentService equipmentService = new EquipmentService();
    private MeetingServiceService meetingServiceService = new MeetingServiceService();
    private BookingServiceDetailDAO bookingServiceDetailDAO = new BookingServiceDetailDAO();
    private Scanner scanner = new Scanner(System.in);

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void showMenu(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("+--------------------------------------+");
            System.out.println("|           MENU NHÂN VIÊN             |");
            System.out.println("+--------------------------------------+");
            System.out.printf("| %-36s |\n", "Xin chào, " + currentUser.getFullName());
            System.out.println("+--------------------------------------+");
            System.out.println("| 1. Xem danh sách phòng họp          |");
            System.out.println("| 2. Đặt phòng họp                    |");
            System.out.println("| 3. Xem lịch họp của tôi             |");
            System.out.println("| 4. Hủy booking (PENDING)            |");
            System.out.println("| 5. Hồ sơ cá nhân                    |");
            System.out.println("| 6. Quản lý dịch vụ đã đặt           |");
            System.out.println("| 0. Đăng xuất                        |");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleListRooms();
                    break;
                case "2":
                    handleCreateBooking(currentUser);
                    break;
                case "3":
                    handleMyBookings(currentUser);
                    break;
                case "4":
                    handleCancelBooking(currentUser);
                    break;
                case "5":
                    handleProfile(currentUser);
                    break;
                case "6":
                    handleViewServicesOfBooking(currentUser);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
            }
        }
    }

    private void handleListRooms() {
        clearScreen();
        List<Room> rooms = roomService.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("Chưa có phòng nào.");
        } else {
            System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
            System.out.printf("| %-6s | %-25s | %-13s | %-20s | %-13s | %-10s | %-10s |\n",
                    "ID", "Tên phòng", "Sức chứa", "Vị trí", "Giá", "Loại", "Trạng thái");
            System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
            for (Room r : rooms) {
                System.out.printf("| %-6d | %-25s | %-13d | %-20s | %-13.2f | %-10s | %-10s |\n",
                        r.getId(),
                        cut(r.getName(), 25),
                        r.getCapacity(),
                        cut(r.getLocation(), 20),
                        r.getPrice(),
                        cut(r.getType(), 10),
                        cut(r.getStatus(), 10));
            }
            System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
        }
        pause();
    }

    private void handleCreateBooking(User currentUser) {
        clearScreen();
        System.out.println("===== ĐẶT PHÒNG HỌP =====");

        // 1. Nhập thời gian
        LocalDateTime start;
        LocalDateTime end;
        while (true) {
            try {
                System.out.print("Thời gian bắt đầu (yyyy-MM-dd HH:mm): ");
                String startStr = scanner.nextLine().trim();
                start = LocalDateTime.parse(startStr, formatter);

                System.out.print("Thời gian kết thúc (yyyy-MM-dd HH:mm): ");
                String endStr = scanner.nextLine().trim();
                end = LocalDateTime.parse(endStr, formatter);

                if (!end.isAfter(start)) {
                    System.out.println("Thời gian kết thúc phải sau thời gian bắt đầu.");
                    continue;
                }
                if (start.isBefore(LocalDateTime.now())) {
                    System.out.println("Không được đặt phòng trong quá khứ.");
                    continue;
                }
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Định dạng thời gian không đúng, vui lòng nhập lại.");
            }
        }

        // 2. Lấy phòng trống theo khung giờ
        List<Room> availableRooms = roomService.getAvailableRooms(start, end);
        if (availableRooms.isEmpty()) {
            System.out.println("Không có phòng trống trong khoảng thời gian này.");
            pause();
            return;
        }

        System.out.println("Danh sách phòng TRỐNG:");
        for (Room r : availableRooms) {
            System.out.printf("ID: %d - %s (Sức chứa: %d, Giá: %.2f, Trạng thái: %s)\n",
                    r.getId(), r.getName(), r.getCapacity(), r.getPrice(), r.getStatus());
        }

        // 3. Chọn phòng từ danh sách TRỐNG
        Room selectedRoom = null;
        while (true) {
            System.out.print("Nhập ID phòng muốn đặt: ");
            String roomStr = scanner.nextLine().trim();
            int roomId;
            try {
                roomId = Integer.parseInt(roomStr);
                if (roomId <= 0) {
                    System.out.println("ID phòng phải > 0.");
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("ID phòng phải là số nguyên.");
                continue;
            }

            for (Room r : availableRooms) {
                if (r.getId() == roomId) {
                    selectedRoom = r;
                    break;
                }
            }
            if (selectedRoom == null) {
                System.out.println("Phòng không nằm trong danh sách phòng trống, vui lòng nhập lại.");
            } else {
                break;
            }
        }

        System.out.println("Bạn đã chọn phòng: " + selectedRoom.getName() +
                " (Sức chứa: " + selectedRoom.getCapacity() + ", Giá: " + selectedRoom.getPrice() + ")");

        // 4. Nhập số người
        int participants;
        while (true) {
            System.out.print("Số người tham gia: ");
            String pStr = scanner.nextLine().trim();
            try {
                participants = Integer.parseInt(pStr);
                if (participants <= 0) {
                    System.out.println("Số người tham gia phải > 0.");
                    continue;
                }
                if (participants > selectedRoom.getCapacity()) {
                    System.out.println("Số người tham gia vượt quá sức chứa của phòng (" +
                            selectedRoom.getCapacity() + "). Vui lòng nhập lại.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Số người tham gia phải là số nguyên.");
            }
        }

        System.out.print("Ghi chú (Enter nếu không có): ");
        String note = scanner.nextLine().trim();

        boolean ok = bookingService.createBooking(currentUser.getId(), selectedRoom.getId(),
                start, end, participants, note);
        if (!ok) {
            System.out.println("Đặt phòng thất bại. Vui lòng kiểm tra lại thông tin (thời gian, sức chứa, trạng thái phòng...).");
            pause();
            return;
        }

        System.out.println("Đặt phòng thành công (trạng thái: PENDING).");

        // 5. Hỏi chọn dịch vụ kèm theo
        System.out.print("Bạn có muốn chọn dịch vụ kèm theo không? (Y/N): ");
        String choose = scanner.nextLine().trim();
        if (choose.equalsIgnoreCase("Y")) {
            handleAddServicesForLastBooking(currentUser);
        }

        pause();
    }

    private void handleAddServicesForLastBooking(User currentUser) {
        // Lấy booking mới nhất của nhân viên
        Booking lastBooking = bookingService.getLastBookingOfEmployee(currentUser.getId());
        if (lastBooking == null) {
            System.out.println("Không tìm thấy booking vừa tạo để gắn dịch vụ.");
            return;
        }

        while (true) {
            clearScreen();
            System.out.println("===== CHỌN DỊCH VỤ CHO BOOKING ID = " + lastBooking.getId() + " =====");
            showAllServices();

            System.out.print("Nhập ID dịch vụ muốn thêm (0 để quay lại): ");
            String idStr = scanner.nextLine().trim();
            int serviceId;
            try {
                serviceId = Integer.parseInt(idStr);
                if (serviceId == 0) {
                    return;
                }
                if (serviceId <= 0) {
                    System.out.println("ID dịch vụ phải > 0.");
                    pause();
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("ID dịch vụ phải là số nguyên.");
                pause();
                continue;
            }

            MeetingService service = meetingServiceService.getById(serviceId);
            if (service == null || !"ACTIVE".equalsIgnoreCase(service.getStatus())) {
                System.out.println("Dịch vụ không tồn tại hoặc không ở trạng thái ACTIVE.");
                pause();
                continue;
            }

            int quantity;
            while (true) {
                System.out.print("Số lượng dịch vụ '" + service.getName() + "': ");
                String qStr = scanner.nextLine().trim();
                try {
                    quantity = Integer.parseInt(qStr);
                    if (quantity <= 0) {
                        System.out.println("Số lượng phải > 0.");
                        continue;
                    }
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Số lượng phải là số nguyên.");
                }
            }

            BookingServiceDetail bs = new BookingServiceDetail(lastBooking.getId(), serviceId, quantity);
            boolean ok = bookingServiceDetailDAO.insert(bs);
            if (ok) {
                System.out.println("Thêm dịch vụ vào booking thành công.");
            } else {
                System.out.println("Thêm dịch vụ thất bại.");
            }

            System.out.print("Bạn có muốn thêm dịch vụ khác không? (Y/N): ");
            String more = scanner.nextLine().trim();
            if (!more.equalsIgnoreCase("Y")) {
                break;
            }
        }
    }

    private void showAllServices() {
        List<MeetingService> services = meetingServiceService.getAll();
        if (services.isEmpty()) {
            System.out.println("Hiện chưa có dịch vụ kèm theo nào.");
            return;
        }
        System.out.println("+------------------------------------------------------------+");
        System.out.printf("| %-4s | %-25s | %-15s | %-10s |\n",
                "ID", "Tên dịch vụ", "Đơn giá", "Trạng thái");
        System.out.println("+------------------------------------------------------------+");
        for (MeetingService s : services) {
            System.out.printf("| %-4d | %-25s | %-15.2f | %-10s |\n",
                    s.getId(),
                    cut(s.getName(), 25),
                    s.getUnitPrice(),
                    s.getStatus());
        }
        System.out.println("+------------------------------------------------------------+");
    }

    private void handleMyBookings(User currentUser) {
        clearScreen();
        System.out.println("===== LỊCH HỌP CỦA TÔI =====");
        List<Booking> list = bookingService.getBookingsOfEmployee(currentUser.getId());
        if (list.isEmpty()) {
            System.out.println("Bạn chưa có booking nào.");
            pause();
            return;
        }

        System.out.println("+------------------------------------------------------------------------------------------------------+");
        System.out.printf("| %-4s | %-20s | %-13s | %-16s | %-16s | %-10s | %-15s |\n",
                "ID", "Tên phòng", "Giá phòng", "Bắt đầu", "Kết thúc", "Trạng thái", "Chuẩn bị");
        System.out.println("+------------------------------------------------------------------------------------------------------+");
        for (Booking b : list) {
            Room room = roomService.getRoomById(b.getRoomId());
            String roomName = room != null ? room.getName() : "";
            double roomPrice = room != null ? room.getPrice() : 0.0;
            String startStr = b.getStartTime() == null ? "" : b.getStartTime().format(formatter);
            String endStr = b.getEndTime() == null ? "" : b.getEndTime().format(formatter);
            System.out.printf("| %-4d | %-20s | %-13.2f | %-16s | %-16s | %-10s | %-15s |\n",
                    b.getId(),
                    cut(roomName, 20),
                    roomPrice,
                    startStr,
                    endStr,
                    cut(b.getStatus(), 10),
                    cut(b.getPrepareStatus(), 15));
        }
        System.out.println("+------------------------------------------------------------------------------------------------------+");
        pause();
    }

    private void handleCancelBooking(User currentUser) {
        clearScreen();
        System.out.println("===== HỦY BOOKING (PENDING) =====");
        List<Booking> list = bookingService.getBookingsOfEmployee(currentUser.getId());
        if (list.isEmpty()) {
            System.out.println("Bạn chưa có booking nào.");
            pause();
            return;
        }

        handleMyBookings(currentUser); // hiển thị lại danh sách

        int id;
        while (true) {
            System.out.print("Nhập ID booking muốn hủy (0 để quay lại): ");
            String idStr = scanner.nextLine().trim();
            try {
                id = Integer.parseInt(idStr);
                if (id == 0) {
                    return;
                }
                if (id <= 0) {
                    System.out.println("ID phải > 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("ID phải là số nguyên.");
            }
        }

        System.out.print("Bạn chắc chắn muốn hủy booking này? (Y/N): ");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Đã hủy thao tác hủy booking.");
            pause();
            return;
        }

        boolean ok = bookingService.cancelPendingBooking(currentUser.getId(), id);
        if (ok) {
            System.out.println("Hủy booking thành công.");
        } else {
            System.out.println("Hủy booking thất bại (chỉ hủy được PENDING của chính bạn).");
        }
        pause();
    }

    private void handleProfile(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("===== HỒ SƠ CÁ NHÂN =====");
            System.out.println("ID:          " + currentUser.getId());
            System.out.println("Username:    " + currentUser.getUsername());
            System.out.println("Họ tên:      " + currentUser.getFullName());
            System.out.println("Email:       " + currentUser.getEmail());
            System.out.println("Số ĐT:       " + currentUser.getPhone());
            System.out.println("Phòng ban:   " + currentUser.getDepartment());
            System.out.println("Role:        " + currentUser.getRole().name());
            System.out.println("----------------------------------------");
            System.out.println("1. Cập nhật hồ sơ");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");
            String choice = scanner.nextLine().trim();
            if ("1".equals(choice)) {
                handleUpdateProfile(currentUser);
            } else if ("0".equals(choice)) {
                return;
            } else {
                System.out.println("Lựa chọn không hợp lệ.");
                pause();
            }
        }
    }

    private void handleUpdateProfile(User currentUser) {
        clearScreen();
        System.out.println("===== CẬP NHẬT HỒ SƠ =====");
        System.out.println("Nhấn Enter để giữ nguyên giá trị cũ.");

        // Họ tên
        String fullName;
        while (true) {
            System.out.println("Họ tên hiện tại: " + currentUser.getFullName());
            System.out.print("Họ tên mới: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                fullName = currentUser.getFullName();
                break;
            }
            if (!InputValidator.isValidFullName(input)) {
                System.out.println("Họ tên không được để trống và không được chứa số.");
            } else {
                fullName = input;
                break;
            }
        }

        // Email
        String email;
        while (true) {
            System.out.println("Email hiện tại: " + currentUser.getEmail());
            System.out.print("Email mới: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                email = currentUser.getEmail();
                break;
            }
            if (!InputValidator.isValidEmail(input)) {
                System.out.println("Email không hợp lệ.");
            } else {
                email = input;
                break;
            }
        }

        // Số ĐT
        String phone;
        while (true) {
            System.out.println("Số ĐT hiện tại: " + currentUser.getPhone());
            System.out.print("Số ĐT mới: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                phone = currentUser.getPhone();
                break;
            }
            if (!InputValidator.isValidPhone(input)) {
                System.out.println("Số điện thoại không hợp lệ (chỉ chứa số, 9-11 ký tự).");
            } else {
                phone = input;
                break;
            }
        }

        // Phòng ban
        String department;
        while (true) {
            System.out.println("Phòng ban hiện tại: " + currentUser.getDepartment());
            System.out.print("Phòng ban mới: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                department = currentUser.getDepartment();
                break;
            }
            if (!InputValidator.isValidDepartment(input)) {
                System.out.println("Phòng ban không được để trống và không được chứa số.");
            } else {
                department = input;
                break;
            }
        }

        currentUser.setFullName(fullName);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);
        currentUser.setDepartment(department);

        boolean ok = userService.updateProfile(currentUser, fullName, email, phone, department);
        if (ok) {
            System.out.println("Cập nhật hồ sơ thành công.");
        } else {
            System.out.println("Cập nhật hồ sơ thất bại.");
        }
        pause();
    }

    private void handleViewServicesOfBooking(User currentUser) {
        clearScreen();
        List<Booking> bookings = bookingService.getBookingsOfEmployee(currentUser.getId());
        if (bookings.isEmpty()) {
            System.out.println("Bạn chưa có booking nào.");
            pause();
            return;
        }

        System.out.println("===== DANH SÁCH BOOKING CỦA BẠN =====");
        System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
        System.out.printf("| %-4s | %-20s | %-19s | %-19s | %-10s |\n",
                "ID", "Tên phòng", "Bắt đầu", "Kết thúc", "Trạng thái");
        System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
        for (Booking b : bookings) {
            Room r = roomService.getRoomById(b.getRoomId());
            String roomName = r == null ? "N/A" : r.getName();
            System.out.printf("| %-4d | %-20s | %-19s | %-19s | %-10s |\n",
                    b.getId(),
                    cut(roomName, 20),
                    b.getStartTime() == null ? "" : b.getStartTime().format(formatter),
                    b.getEndTime() == null ? "" : b.getEndTime().format(formatter),
                    b.getStatus());
        }
        System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");

        int bookingId;
        while (true) {
            System.out.print("Nhập ID booking muốn xem dịch vụ (0 để quay lại): ");
            String idStr = scanner.nextLine().trim();
            try {
                bookingId = Integer.parseInt(idStr);
                if (bookingId == 0) {
                    return;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("ID phải là số nguyên.");
            }
        }

        // kiểm tra booking thuộc về user
        Booking chosen = null;
        for (Booking b : bookings) {
            if (b.getId() == bookingId) {
                chosen = b;
                break;
            }
        }
        if (chosen == null) {
            System.out.println("Booking này không thuộc về bạn.");
            pause();
            return;
        }

        Room r = roomService.getRoomById(chosen.getRoomId());
        String roomName = r == null ? "N/A" : r.getName();
        double roomPrice = r == null ? 0 : r.getPrice();

        List<BookingServiceDetail> details = bookingServiceDetailDAO.getByBookingWithServiceInfo(bookingId);
        clearScreen();
        System.out.println("===== DỊCH VỤ CỦA BOOKING ID " + bookingId + " =====");
        System.out.println("Phòng: " + roomName + " | Giá phòng: " + roomPrice);
        if (details.isEmpty()) {
            System.out.println("Booking này chưa có dịch vụ kèm theo.");
            pause();
            return;
        }

        double totalServicePrice = 0;
        System.out.println("+----------------------------------------------------------------------------+");
        System.out.printf("| %-4s | %-25s | %-13s | %-13s |\n",
                "ID", "Tên dịch vụ", "Đơn giá", "Số lượng");
        System.out.println("+----------------------------------------------------------------------------+");
        for (BookingServiceDetail d : details) {
            double line = d.getUnitPrice() * d.getQuantity();
            totalServicePrice += line;
            System.out.printf("| %-4d | %-25s | %-13.2f | %-13d |\n",
                    d.getServiceId(),
                    cut(d.getServiceName(), 25),
                    d.getUnitPrice(),
                    d.getQuantity());
        }
        System.out.println("+----------------------------------------------------------------------------+");
        System.out.printf("Tổng tiền dịch vụ: %.2f\n", totalServicePrice);
        System.out.printf("Tổng tiền (phòng + dịch vụ): %.2f\n", roomPrice + totalServicePrice);
        pause();
    }


    private String cut(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        return s.substring(0, max - 3) + "...";
    }

    private void clearScreen() {
        try {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } catch (Exception e) {
            for (int i = 0; i < 20; i++) {
                System.out.println();
            }
        }
    }

    private void pause() {
        System.out.println("Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
}
