package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.UserAdminService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Role;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util.InputValidator;

import java.util.List;
import java.util.Scanner;

public class UserAdminMenu {

    private UserAdminService userAdminService = new UserAdminService();
    private Scanner scanner = new Scanner(System.in);

    public void showMenu(User currentUser) {
        while (true) {
            clearScreen();
            System.out.println("+--------------------------------------+");
            System.out.println("|        QUẢN LÝ TÀI KHOẢN NGƯỜI DÙNG  |");
            System.out.println("+--------------------------------------+");
            System.out.println("| 1. Xem danh sách người dùng          |");
            System.out.println("| 2. Tạo tài khoản Support Staff       |");
            System.out.println("| 3. Tạo tài khoản Admin               |");
            System.out.println("| 4. Cập nhật người dùng               |");
            System.out.println("| 5. Xóa người dùng                    |");
            System.out.println("| 6. Tìm kiếm người dùng               |");
            System.out.println("| 0. Quay lại                          |");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleListUsers();
                    break;
                case "2":
                    handleCreateUser(Role.SUPPORT);
                    break;
                case "3":
                    handleCreateUser(Role.ADMIN);
                    break;
                case "4":
                    handleUpdateUser();
                    break;
                case "5":
                    handleDeleteUser(currentUser);
                    break;
                case "6":
                    handleSearchUsers();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
            }
        }
    }

    private void handleListUsers() {
        clearScreen();
        List<User> list = userAdminService.getAllUsers();
        if (list.isEmpty()) {
            System.out.println("Chưa có người dùng nào.");
        } else {
            System.out.println("+--------------------------------------------------------------------------------------+");
            System.out.printf("| %-4s | %-15s | %-20s | %-10s | %-20s | %-8s |\n",
                    "ID", "Username", "Họ tên", "Role", "Phòng ban/Chức vụ", "Status");
            System.out.println("+--------------------------------------------------------------------------------------+");
            for (User u : list) {
                System.out.printf("| %-4d | %-15s | %-20s | %-10s | %-20s | %-8s |\n",
                        u.getId(),
                        u.getUsername(),
                        u.getFullName(),
                        u.getRole().name(),
                        u.getDepartment(),
                        u.getStatus());
            }
            System.out.println("+--------------------------------------------------------------------------------------+");
        }
        pause();
    }

    private void handleCreateUser(Role role) {
        clearScreen();
        System.out.println("===== TẠO TÀI KHOẢN " + role.name() + " =====");

        String username;
        while (true) {
            System.out.print("Username: ");
            username = scanner.nextLine().trim();
            if (InputValidator.isEmpty(username)) {
                System.out.println("Username không được để trống.");
                continue;
            }
            if (userAdminService.isUsernameExists(username)) {
                System.out.println("Username đã tồn tại, vui lòng chọn username khác.");
                continue;
            }
            break;
        }

        String password;
        while (true) {
            System.out.print("Password: ");
            password = scanner.nextLine().trim();
            if (!InputValidator.isValidPassword(password)) {
                System.out.println("Mật khẩu phải từ 6 ký tự trở lên.");
            } else {
                break;
            }
        }

        String fullName;
        while (true) {
            System.out.print("Họ tên: ");
            fullName = scanner.nextLine().trim();
            if (!InputValidator.isValidFullName(fullName)) {
                System.out.println("Họ tên không được để trống và không được chứa số.");
            } else {
                break;
            }
        }

        String email;
        while (true) {
            System.out.print("Email: ");
            email = scanner.nextLine().trim();
            if (!InputValidator.isValidEmail(email)) {
                System.out.println("Email không hợp lệ.");
                continue;
            }
            if (userAdminService.isEmailExists(email)) {
                System.out.println("Email đã tồn tại, vui lòng nhập email khác.");
                continue;
            }
            break;
        }

        String phone;
        while (true) {
            System.out.print("Số điện thoại: ");
            phone = scanner.nextLine().trim();
            if (!InputValidator.isValidPhone(phone)) {
                System.out.println("Số điện thoại không hợp lệ (chỉ chứa số, 9-11 ký tự).");
            } else {
                break;
            }
        }

        String department;
        if (role == Role.SUPPORT) {
            department = "Support Staff";
        } else {
            while (true) {
                System.out.print("Chức vụ (ví dụ: Trưởng phòng, Quản lý hệ thống): ");
                department = scanner.nextLine().trim();
                if (!isValidTextField(department)) {
                    System.out.println("Chức vụ không được để trống và không được chứa toàn số.");
                } else {
                    break;
                }
            }
        }

        boolean ok = userAdminService.createUser(username, password, fullName, email, phone, department, role);
        if (ok) {
            System.out.println("Tạo tài khoản " + role.name() + " thành công.");
        } else {
            System.out.println("Tạo tài khoản không thành công.");
        }
        pause();
    }

    private void handleUpdateUser() {
        clearScreen();
        System.out.println("===== CẬP NHẬT NGƯỜI DÙNG =====");

        int id;
        while (true) {
            System.out.print("Nhập ID người dùng cần sửa: ");
            String idStr = scanner.nextLine().trim();
            try {
                id = Integer.parseInt(idStr);
                if (id <= 0) {
                    System.out.println("ID phải > 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("ID phải là số nguyên.");
            }
        }

        User u = userAdminService.getById(id);
        if (u == null) {
            System.out.println("Không tìm thấy người dùng.");
            pause();
            return;
        }

        // Họ tên
        String fullName;
        while (true) {
            System.out.println("Họ tên hiện tại: " + u.getFullName());
            System.out.print("Họ tên mới (Enter để giữ nguyên): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                fullName = u.getFullName();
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
            System.out.println("Email hiện tại: " + u.getEmail());
            System.out.print("Email mới (Enter để giữ nguyên): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                email = u.getEmail();
                break;
            }
            if (!InputValidator.isValidEmail(input)) {
                System.out.println("Email không hợp lệ.");
                continue;
            }
            if (!input.equalsIgnoreCase(u.getEmail()) && userAdminService.isEmailExists(input)) {
                System.out.println("Email đã tồn tại, vui lòng nhập email khác.");
                continue;
            }
            email = input;
            break;
        }

        // Số điện thoại
        String phone;
        while (true) {
            System.out.println("Số điện thoại hiện tại: " + u.getPhone());
            System.out.print("Số điện thoại mới (Enter để giữ nguyên): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                phone = u.getPhone();
                break;
            }
            if (!InputValidator.isValidPhone(input)) {
                System.out.println("Số điện thoại không hợp lệ (chỉ chứa số, 9-11 ký tự).");
            } else {
                phone = input;
                break;
            }
        }

        // Phòng ban/Chức vụ
        String department;
        while (true) {
            System.out.println("Phòng ban/Chức vụ hiện tại: " + u.getDepartment());
            System.out.print("Phòng ban/Chức vụ mới (Enter để giữ nguyên): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                department = u.getDepartment();
                break;
            }
            if (!isValidTextField(input)) {
                System.out.println("Phòng ban/Chức vụ không được để trống và không được chứa toàn số.");
            } else {
                department = input;
                break;
            }
        }

        // Status
        String status;
        while (true) {
            System.out.println("Status hiện tại: " + u.getStatus());
            System.out.print("Status mới (ACTIVE/INACTIVE, Enter để giữ nguyên): ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                status = u.getStatus();
                break;
            }
            String up = input.toUpperCase();
            if (!up.equals("ACTIVE") && !up.equals("INACTIVE")) {
                System.out.println("Status chỉ được là ACTIVE hoặc INACTIVE.");
            } else {
                status = up;
                break;
            }
        }

        u.setFullName(fullName);
        u.setEmail(email);
        u.setPhone(phone);
        u.setDepartment(department);
        u.setStatus(status);

        boolean ok = userAdminService.updateUser(u);
        if (ok) {
            System.out.println("Cập nhật người dùng thành công.");
        } else {
            System.out.println("Cập nhật người dùng thất bại.");
        }
        pause();
    }

    private void handleDeleteUser(User currentUser) {
        clearScreen();
        System.out.println("===== XÓA NGƯỜI DÙNG =====");

        int id;
        while (true) {
            System.out.print("Nhập ID người dùng cần xóa: ");
            String idStr = scanner.nextLine().trim();
            try {
                id = Integer.parseInt(idStr);
                if (id <= 0) {
                    System.out.println("ID phải > 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("ID phải là số nguyên.");
            }
        }

        User u = userAdminService.getById(id);
        if (u == null) {
            System.out.println("Không tìm thấy người dùng.");
            pause();
            return;
        }

        System.out.println("Bạn chắc chắn muốn xóa tài khoản: " + u.getUsername() + " - " + u.getFullName() + " ? (Y/N)");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Hủy thao tác xóa.");
            pause();
            return;
        }

        boolean ok = userAdminService.deleteUser(id, currentUser.getId());
        if (ok) {
            System.out.println("Xóa người dùng thành công.");
        } else {
            System.out.println("Xóa người dùng thất bại.");
        }
        pause();
    }

    private void handleSearchUsers() {
        clearScreen();
        System.out.println("===== TÌM KIẾM NGƯỜI DÙNG =====");
        System.out.print("Nhập từ khóa (username hoặc họ tên, Enter để xem tất cả): ");
        String keyword = scanner.nextLine().trim();

        List<User> list = userAdminService.searchUsers(keyword);
        if (list.isEmpty()) {
            System.out.println("Không tìm thấy người dùng nào phù hợp.");
        } else {
            System.out.println("+--------------------------------------------------------------------------------------+");
            System.out.printf("| %-4s | %-15s | %-20s | %-10s | %-20s | %-8s |\n",
                    "ID", "Username", "Họ tên", "Role", "Phòng ban/Chức vụ", "Status");
            System.out.println("+--------------------------------------------------------------------------------------+");
            for (User u : list) {
                System.out.printf("| %-4d | %-15s | %-20s | %-10s | %-20s | %-8s |\n",
                        u.getId(),
                        u.getUsername(),
                        u.getFullName(),
                        u.getRole().name(),
                        u.getDepartment(),
                        u.getStatus());
            }
            System.out.println("+--------------------------------------------------------------------------------------+");
        }
        pause();
    }

    private boolean isValidTextField(String s) {
        if (s == null) return false;
        String trimmed = s.trim();
        if (trimmed.isEmpty()) return false;
        boolean hasLetter = false;
        for (char c : trimmed.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
                break;
            }
        }
        return hasLetter;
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
