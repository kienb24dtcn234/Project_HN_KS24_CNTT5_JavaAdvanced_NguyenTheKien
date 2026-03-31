package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.BookingService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Employee.UserService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.Booking;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util.InputValidator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class SupportMenu {

    private BookingService bookingService = new BookingService();
    private UserService userService = new UserService();
    private Scanner scanner = new Scanner(System.in);
    private DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void showMenu(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("+--------------------------------------+");
            System.out.println("|         MENU NHÂN VIÊN HỖ TRỢ       |");
            System.out.println("+--------------------------------------+");
            System.out.printf("| %-36s |\n", "Xin chào, " + currentUser.getFullName());
            System.out.println("+--------------------------------------+");
            System.out.println("| 1. Xem booking được phân công       |");
            System.out.println("| 2. Tìm kiếm booking được phân công  |");
            System.out.println("| 3. Cập nhật trạng thái chuẩn bị     |");
            System.out.println("| 4. Hồ sơ cá nhân                    |");
            System.out.println("| 0. Đăng xuất                        |");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleListAssignedBookings(currentUser);
                    break;
                case "2":
                    handleSearchAssignedBookings(currentUser);
                    break;
                case "3":
                    handleUpdatePrepareStatus(currentUser);
                    break;
                case "4":
                    handleProfile(currentUser);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
            }
        }
    }

    private void handleListAssignedBookings(User currentUser) {
        clearScreen();
        System.out.println("===== BOOKING ĐƯỢC PHÂN CÔNG =====");
        List<Booking> list = bookingService.getBookingsAssignedToSupport(currentUser.getId());
        printBookingList(list);
        pause();
    }

    // Tìm kiếm booking theo ngày hoặc theo chuỗi trong ghi chú
    private void handleSearchAssignedBookings(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("===== TÌM KIẾM BOOKING ĐƯỢC PHÂN CÔNG =====");
            System.out.println("1. Lọc theo ngày (yyyy-MM-dd)");
            System.out.println("2. Tìm theo ghi chú (note)");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");
            String choice = scanner.nextLine().trim();

            List<Booking> all = bookingService.getBookingsAssignedToSupport(currentUser.getId());
            if (all.isEmpty()) {
                System.out.println("Hiện bạn chưa được phân công booking nào.");
                pause();
                return;
            }

            switch (choice) {
                case "1":
                    System.out.print("Nhập ngày (yyyy-MM-dd): ");
                    String dateStr = scanner.nextLine().trim();
                    try {
                        LocalDate day = LocalDate.parse(dateStr, dateFormatter);
                        List<Booking> filtered = all.stream()
                                .filter(b -> b.getStartTime() != null &&
                                        b.getStartTime().toLocalDate().equals(day))
                                .toList();
                        System.out.println("Kết quả booking trong ngày " + day + ":");
                        printBookingList(filtered);
                    } catch (DateTimeParseException e) {
                        System.out.println("Định dạng ngày không đúng.");
                    }
                    pause();
                    break;
                case "2":
                    System.out.print("Nhập từ khóa trong ghi chú: ");
                    String keyword = scanner.nextLine().trim().toLowerCase();
                    List<Booking> filtered2 = all.stream()
                            .filter(b -> (b.getNote() != null &&
                                    b.getNote().toLowerCase().contains(keyword)))
                            .toList();
                    System.out.println("Kết quả theo từ khóa: " + keyword);
                    printBookingList(filtered2);
                    pause();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
            }
        }
    }

    private void handleUpdatePrepareStatus(User currentUser) {
        clearScreen();
        System.out.println("===== CẬP NHẬT TRẠNG THÁI CHUẨN BỊ =====");
        List<Booking> list = bookingService.getBookingsAssignedToSupport(currentUser.getId());
        if (list.isEmpty()) {
            System.out.println("Hiện bạn chưa có booking nào để cập nhật.");
            pause();
            return;
        }
        printBookingList(list);

        int bookingId;
        while (true) {
            System.out.print("Nhập ID booking muốn cập nhật (0 để quay lại): ");
            String idStr = scanner.nextLine().trim();
            try {
                bookingId = Integer.parseInt(idStr);
                if (bookingId == 0) {
                    return;
                }
                if (bookingId <= 0) {
                    System.out.println("ID phải > 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("ID phải là số nguyên.");
            }
        }

        String newStatus;
        while (true) {
            System.out.println("Chọn trạng thái chuẩn bị mới:");
            System.out.println("- PREPARING");
            System.out.println("- READY");
            System.out.println("- LACK_OF_EQUIPMENT");
            System.out.print("Nhập trạng thái: ");
            newStatus = scanner.nextLine().trim().toUpperCase();
            if (!newStatus.equals("PREPARING")
                    && !newStatus.equals("READY")
                    && !newStatus.equals("LACK_OF_EQUIPMENT")) {
                System.out.println("Trạng thái phải là PREPARING / READY / LACK_OF_EQUIPMENT.");
            } else {
                break;
            }
        }

        boolean ok = bookingService.updatePrepareStatus(bookingId, currentUser.getId(), newStatus);
        if (ok) {
            System.out.println("Cập nhật trạng thái chuẩn bị thành công.");
        } else {
            System.out.println("Cập nhật trạng thái chuẩn bị thất bại.");
        }
        pause();
    }

    private void handleProfile(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("===== HỒ SƠ CÁ NHÂN (SUPPORT) =====");
            System.out.println("ID:          " + currentUser.getId());
            System.out.println("Username:    " + currentUser.getUsername());
            System.out.println("Họ tên:      " + currentUser.getFullName());
            System.out.println("Email:       " + currentUser.getEmail());
            System.out.println("Số điện thoại: " + currentUser.getPhone());
            System.out.println("Phòng ban/Chức vụ: " + currentUser.getDepartment());
            System.out.println("Role:        " + currentUser.getRole().name());
            System.out.println("Status:      " + currentUser.getStatus());
            System.out.println("----------------------------------------");
            System.out.println("1. Cập nhật hồ sơ");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleUpdateProfile(currentUser);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
            }
        }
    }

    private void handleUpdateProfile(User currentUser) {
        clearScreen();
        System.out.println("===== CẬP NHẬT HỒ SƠ CÁ NHÂN =====");
        System.out.println("Nhấn Enter nếu muốn giữ nguyên giá trị cũ.");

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

        // Phone
        String phone;
        while (true) {
            System.out.println("Số điện thoại hiện tại: " + currentUser.getPhone());
            System.out.print("Số điện thoại mới: ");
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

        // Department/chức vụ
        String department;
        while (true) {
            System.out.println("Phòng ban/Chức vụ hiện tại: " + currentUser.getDepartment());
            System.out.print("Phòng ban/Chức vụ mới: ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                department = currentUser.getDepartment();
                break;
            }
            if (!InputValidator.isValidDepartment(input)) {
                System.out.println("Phòng ban/Chức vụ không được để trống và không được chứa số.");
            } else {
                department = input;
                break;
            }
        }

        boolean ok = userService.updateProfile(currentUser, fullName, email, phone, department);
        if (ok) {
            System.out.println("Cập nhật hồ sơ thành công.");
        } else {
            System.out.println("Cập nhật hồ sơ thất bại.");
        }
        pause();
    }

    // In danh sách booking dạng bảng
    private void printBookingList(List<Booking> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("Không có booking nào.");
            return;
        }

        System.out.println("+----------------------------------------------------------------------------------------------------------------------+");
        System.out.printf("| %-4s | %-6s | %-10s | %-16s | %-16s | %-10s | %-18s |\n",
                "ID", "Phòng", "Nhân viên", "Bắt đầu", "Kết thúc", "Status", "Prepare Status");
        System.out.println("+----------------------------------------------------------------------------------------------------------------------+");
        for (Booking b : list) {
            System.out.printf("| %-4d | %-6d | %-10d | %-16s | %-16s | %-10s | %-18s |\n",
                    b.getId(),
                    b.getRoomId(),
                    b.getEmployeeId(),
                    b.getStartTime() == null ? "" : b.getStartTime().format(dateTimeFormatter),
                    b.getEndTime() == null ? "" : b.getEndTime().format(dateTimeFormatter),
                    b.getStatus(),
                    b.getPrepareStatus());
        }
        System.out.println("+----------------------------------------------------------------------------------------------------------------------+");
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
