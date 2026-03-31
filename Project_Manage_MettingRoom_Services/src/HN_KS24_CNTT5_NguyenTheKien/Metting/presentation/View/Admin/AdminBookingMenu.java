package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee.UserDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.BookingService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Booking.Booking;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class AdminBookingMenu {

    private BookingService bookingService = new BookingService();
    private UserDAO userDAO = new UserDAO();
    private Scanner scanner = new Scanner(System.in);
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void showMenu() {
        while (true) {
            clearScreen();
            System.out.println("+--------------------------------------+");
            System.out.println("|           QUẢN LÝ BOOKING            |");
            System.out.println("+--------------------------------------+");
            System.out.println("| 1. Xem danh sách booking PENDING     |");
            System.out.println("| 2. Phê duyệt booking                 |");
            System.out.println("| 3. Từ chối booking                   |");
            System.out.println("| 4. Phân công nhân viên hỗ trợ        |");
            System.out.println("| 0. Quay lại                          |");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleListPending();
                    break;
                case "2":
                    handleApprove();
                    break;
                case "3":
                    handleReject();
                    break;
                case "4":
                    handleAssignSupport();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
            }
        }
    }

    private void handleListPending() {
        clearScreen();
        System.out.println("===== DANH SÁCH BOOKING PENDING =====");
        List<Booking> list = bookingService.getPendingBookings();
        if (list.isEmpty()) {
            System.out.println("Không có booking nào đang PENDING.");
        } else {
            System.out.println("+------------------------------------------------------------------------------------------------------+");
            System.out.printf("| %-6s | %-6s | %-10s | %-19s | %-19s | %-10s |\n",
                    "ID", "Phòng", "Nhân viên", "Bắt đầu", "Kết thúc", "Số người");
            System.out.println("+------------------------------------------------------------------------------------------------------+");
            for (Booking b : list) {
                System.out.printf("| %-6d | %-6d | %-10d | %-19s | %-19s | %-10d |\n",
                        b.getId(),
                        b.getRoomId(),
                        b.getEmployeeId(),
                        b.getStartTime() == null ? "" : b.getStartTime().format(formatter),
                        b.getEndTime() == null ? "" : b.getEndTime().format(formatter),
                        b.getNumberOfParticipants());
            }
            System.out.println("+------------------------------------------------------------------------------------------------------+");
        }
        pause();
    }


    private void handleApprove() {
        clearScreen();
        System.out.println("===== PHÊ DUYỆT BOOKING =====");

        int id;
        while (true) {
            System.out.print("Nhập ID booking muốn phê duyệt (0 để quay lại): ");
            String idStr = scanner.nextLine().trim();
            try {
                id = Integer.parseInt(idStr);
                if (id == 0) {
                    return;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("ID phải là số nguyên.");
            }
        }

        boolean ok = bookingService.approveBooking(id);
        if (ok) {
            System.out.println("Phê duyệt booking thành công.");
        } else {
            System.out.println("Phê duyệt booking thất bại.");
        }
        pause();
    }

    private void handleReject() {
        clearScreen();
        System.out.println("===== TỪ CHỐI BOOKING =====");

        int id;
        while (true) {
            System.out.print("Nhập ID booking muốn từ chối (0 để quay lại): ");
            String idStr = scanner.nextLine().trim();
            try {
                id = Integer.parseInt(idStr);
                if (id == 0) {
                    return;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("ID phải là số nguyên.");
            }
        }

        boolean ok = bookingService.rejectBooking(id);
        if (ok) {
            System.out.println("Từ chối booking thành công.");
        } else {
            System.out.println("Từ chối booking thất bại.");
        }
        pause();
    }

    private void handleAssignSupport() {
        clearScreen();
        System.out.println("===== PHÂN CÔNG NHÂN VIÊN HỖ TRỢ =====");

        int bookingId;
        while (true) {
            System.out.print("Nhập ID booking đã APPROVED (0 để quay lại): ");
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

        List<User> supports = userDAO.getSupportStaffs();
        if (supports.isEmpty()) {
            System.out.println("Chưa có nhân viên hỗ trợ (SUPPORT) nào.");
            pause();
            return;
        }

        System.out.println("Danh sách nhân viên hỗ trợ:");
        System.out.println("+--------------------------------------+");
        System.out.printf("| %-4s | %-20s | %-10s |\n", "ID", "Họ tên", "Username");
        System.out.println("+--------------------------------------+");
        for (User u : supports) {
            System.out.printf("| %-4d | %-20s | %-10s |\n",
                    u.getId(), u.getFullName(), u.getUsername());
        }
        System.out.println("+--------------------------------------+");

        int supportId;
        while (true) {
            System.out.print("Nhập ID nhân viên hỗ trợ (0 để quay lại): ");
            String spStr = scanner.nextLine().trim();
            try {
                supportId = Integer.parseInt(spStr);
                if (supportId == 0) {
                    return;
                }
                // check supportId có nằm trong list không
                boolean found = false;
                for (User u : supports) {
                    if (u.getId() == supportId) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    System.out.println("Không tồn tại SUPPORT với ID này trong danh sách trên.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("ID phải là số nguyên.");
            }
        }

        boolean ok = bookingService.assignSupportStaff(bookingId, supportId);
        if (ok) {
            System.out.println("Phân công nhân viên hỗ trợ thành công.");
        } else {
            System.out.println("Phân công thất bại. Kiểm tra lại trạng thái booking hoặc ID.");
        }
        pause();
    }

    private void clearScreen() {
        try {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } catch (Exception e) {
            for (int i = 0; i < 30; i++) {
                System.out.println();
            }
        }
    }

    private void pause() {
        System.out.println("Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
}
