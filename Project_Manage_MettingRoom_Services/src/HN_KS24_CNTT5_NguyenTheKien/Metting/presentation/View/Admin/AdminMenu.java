package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;

import java.util.Scanner;

public class AdminMenu {

    private RoomMenu roomMenu = new RoomMenu();
    private EquipmentMenu equipmentMenu = new EquipmentMenu();
    private ServiceMenu serviceMenu = new ServiceMenu();
    private UserAdminMenu userAdminMenu = new UserAdminMenu();
    private AdminBookingMenu adminBookingMenu = new AdminBookingMenu();

    private Scanner scanner = new Scanner(System.in);

    public void showMenu(User currentUser) {
        while (true) {
            clearScreen();

            printHeaderBox("MENU QUẢN TRỊ HỆ THỐNG");

            System.out.printf("| %-36s |\n", "Xin chào, " + currentUser.getFullName());
            System.out.println("+--------------------------------------+");
            System.out.printf("| %-36s |\n", "1. Quản lý phòng họp");
            System.out.printf("| %-36s |\n", "2. Quản lý thiết bị di động");
            System.out.printf("| %-36s |\n", "3. Quản lý dịch vụ đi kèm");
            System.out.printf("| %-36s |\n", "4. Quản lý tài khoản người dùng");
            System.out.printf("| %-36s |\n", "5. Quản lý booking");
            System.out.println("+--------------------------------------+");
            System.out.printf("| %-36s |\n", "0. Đăng xuất");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    roomMenu.showMenu();
                    break;
                case "2":
                    equipmentMenu.showMenu();
                    break;
                case "3":
                    serviceMenu.showMenu();
                    break;
                case "4":
                    userAdminMenu.showMenu(currentUser);
                    break;
                case "5":
                    adminBookingMenu.showMenu();
                    break;
                case "0":
                    // Không in thêm gì, trả về Main để quay lại AuthMenu
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ, vui lòng chọn lại.");
                    pause();
            }
        }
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
        // Đẩy nội dung cũ lên trên, giúp khung menu luôn nằm cao trên màn hình
        for (int i = 0; i < 30; i++) {
            System.out.println();
        }
    }

    private void pause() {
        System.out.println("Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
}
