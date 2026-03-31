package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.AuthService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util.InputValidator;

import java.util.Scanner;

public class AuthMenu {

    private AuthService authService = new AuthService();
    private Scanner scanner = new Scanner(System.in);

    public User showMenu() {
        while (true) {
            clearScreen();

            System.out.println("+--------------------------------------+");
            System.out.println("|       HỆ THỐNG ĐẶT PHÒNG HỌP        |");
            System.out.println("+--------------------------------------+");
            System.out.printf("| %-36s |\n", "1. Đăng nhập");
            System.out.printf("| %-36s |\n", "2. Đăng ký (Employee)");
            System.out.println("+--------------------------------------+");
            System.out.printf("| %-36s |\n", "0. Thoát");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    return handleLogin();
                case "2":
                    handleRegister();
                    break;
                case "0":
                    clearScreen();
                    System.out.println("+--------------------------------------+");
                    System.out.println("|           KẾT THÚC CHƯƠNG TRÌNH      |");
                    System.out.println("+--------------------------------------+");
                    pause();
                    return null;
                default:
                    System.out.println("Lựa chọn không hợp lệ, vui lòng chọn lại.");
                    pause();
            }
        }
    }


    private User handleLogin() {
        while (true) {
            clearScreen();

            System.out.println("+--------------------------------------+");
            System.out.println("|          ĐĂNG NHẬP HỆ THỐNG          |");
            System.out.println("+--------------------------------------+");

            System.out.print("| Username: ");
            String username = scanner.nextLine().trim();

            String password;
            java.io.Console console = System.console();
            if (console != null) {
                char[] pwdArray = console.readPassword("| Password: ");
                password = new String(pwdArray);
            } else {
                System.out.print("| Password: ");
                password = scanner.nextLine().trim();
            }
            System.out.println("+--------------------------------------+");

            User user = authService.login(username, password);

            if (user != null) {
                System.out.printf("| %-36s |\n", "Đăng nhập thành công.");
                System.out.printf("| %-36s |\n", "Xin chào " + user.getFullName());
                System.out.println("+--------------------------------------+");
                pause();
                return user;
            } else {
                System.out.printf("| %-36s |\n", "Đăng nhập thất bại.");
                System.out.printf("| %-36s |\n", "Sai username/mật khẩu hoặc tài khoản bị khóa.");
                System.out.println("+--------------------------------------+");
                System.out.println("Nhấn Enter để thử lại...");
                scanner.nextLine();
            }
        }
    }




    private void handleRegister() {
        clearScreen();
        printHeaderBox("ĐĂNG KÝ TÀI KHOẢN EMPLOYEE");

        String username;
        while (true) {
            System.out.print("Username: ");
            username = scanner.nextLine().trim();

            if (InputValidator.isEmpty(username)) {
                System.out.println("Username không được để trống.");
                continue;
            }

            if (authService.isUsernameExists(username)) {
                System.out.println("Username đã tồn tại, vui lòng nhập username khác.");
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

            if (authService.isEmailExists(email)) {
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
        while (true) {
            System.out.print("Phòng ban: ");
            department = scanner.nextLine().trim();
            if (!InputValidator.isValidDepartment(department)) {
                System.out.println("Phòng ban không được để trống và không được chứa số.");
            } else {
                break;
            }
        }

        boolean ok = authService.registerEmployee(username, password, fullName, email, phone, department);
        if (ok) {
            System.out.println("Đăng ký thành công. Hãy đăng nhập lại.");
        } else {
            System.out.println("Đăng ký không thành công.");
        }
        pause();
    }

    private void printHeaderBox(String title) {
        System.out.println("+--------------------------------------+");
        String paddedTitle = " " + title + " ";
        if (paddedTitle.length() > 38) {
            paddedTitle = paddedTitle.substring(0, 38);
        }
        int totalWidth = 38;
        int leftPadding = (totalWidth - paddedTitle.length()) / 2;
        int rightPadding = totalWidth - paddedTitle.length() - leftPadding;

        StringBuilder line = new StringBuilder();
        line.append("|");
        for (int i = 0; i < leftPadding; i++) {
            line.append(" ");
        }
        line.append(paddedTitle);
        for (int i = 0; i < rightPadding; i++) {
            line.append(" ");
        }
        line.append("|");
        System.out.println(line.toString());
        System.out.println("+--------------------------------------+");
    }

    private void clearScreen() {
        try {
            // Lệnh ANSI: xóa màn hình và đưa con trỏ về góc trên trái
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } catch (Exception e) {
            // Nếu console không hỗ trợ ANSI, fallback: in nhiều dòng trống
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
