package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.EquipmentService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Admin.Equipment;

import java.util.List;
import java.util.Scanner;

public class EquipmentMenu {

    private EquipmentService equipmentService = new EquipmentService();
    private Scanner scanner = new Scanner(System.in);

    public void showMenu() {
        while (true) {
            clearScreen();
            System.out.println("+--------------------------------------+");
            System.out.println("|        QUẢN LÝ THIẾT BỊ DI ĐỘNG      |");
            System.out.println("+--------------------------------------+");
            System.out.println("| 1. Xem danh sách thiết bị            |");
            System.out.println("| 2. Thêm thiết bị mới                 |");
            System.out.println("| 3. Sửa thông tin thiết bị            |");
            System.out.println("| 4. Xóa thiết bị                      |");
            System.out.println("| 5. Tìm kiếm / Lọc thiết bị           |");
            System.out.println("| 0. Quay lại                          |");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleListEquipment();
                    break;
                case "2":
                    handleCreateEquipment();
                    break;
                case "3":
                    handleUpdateEquipment();
                    break;
                case "4":
                    handleDeleteEquipment();
                    break;
                case "5":
                    handleSearchEquipment();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
            }
        }
    }

    private void handleListEquipment() {
        clearScreen();
        List<Equipment> list = equipmentService.getAll();
        if (list.isEmpty()) {
            System.out.println("Chưa có thiết bị nào.");
        } else {
            System.out.println("+------------------------------------------------------------+");
            System.out.printf("| %-4s | %-15s | %-8s | %-8s | %-12s |\n",
                    "ID", "Tên TB", "Tổng", "Còn", "Trạng thái");
            System.out.println("+------------------------------------------------------------+");
            for (Equipment e : list) {
                System.out.printf("| %-4d | %-15s | %-8d | %-8d | %-12s |\n",
                        e.getId(),
                        e.getName(),
                        e.getTotalQuantity(),
                        e.getAvailableQuantity(),
                        e.getStatus());
            }
            System.out.println("+------------------------------------------------------------+");
        }
        pause();
    }

    private void handleCreateEquipment() {
        clearScreen();
        System.out.println("===== THÊM THIẾT BỊ MỚI =====");

        String name;
        while (true) {
            System.out.print("Tên thiết bị: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Tên thiết bị không được để trống.");
            } else {
                break;
            }
        }

        int total;
        while (true) {
            System.out.print("Tổng số lượng: ");
            String totalStr = scanner.nextLine().trim();
            try {
                total = Integer.parseInt(totalStr);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Tổng số lượng phải là số nguyên.");
            }
        }

        int available;
        while (true) {
            System.out.print("Số lượng khả dụng ban đầu: ");
            String availStr = scanner.nextLine().trim();
            try {
                available = Integer.parseInt(availStr);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Số lượng khả dụng phải là số nguyên.");
            }
        }

        boolean ok = equipmentService.createEquipment(name, total, available);
        if (ok) {
            System.out.println("Thêm thiết bị thành công.");
        } else {
            System.out.println("Thêm thiết bị thất bại.");
        }
        pause();
    }

    private void handleUpdateEquipment() {
        clearScreen();
        System.out.print("Nhập ID thiết bị cần sửa: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số nguyên.");
            pause();
            return;
        }

        Equipment e = equipmentService.getById(id);
        if (e == null) {
            System.out.println("Không tìm thấy thiết bị.");
            pause();
            return;
        }

        System.out.println("Tên hiện tại: " + e.getName());
        System.out.print("Tên mới (Enter để giữ nguyên): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = e.getName();
        }

        System.out.println("Tổng số lượng hiện tại: " + e.getTotalQuantity());
        System.out.print("Tổng số lượng mới (Enter để giữ nguyên): ");
        String totalStr = scanner.nextLine().trim();
        int total = e.getTotalQuantity();
        if (!totalStr.isEmpty()) {
            try {
                total = Integer.parseInt(totalStr);
            } catch (NumberFormatException ex) {
                System.out.println("Tổng số lượng phải là số nguyên.");
                pause();
                return;
            }
        }

        System.out.println("Số lượng khả dụng hiện tại: " + e.getAvailableQuantity());
        System.out.print("Số lượng khả dụng mới (Enter để giữ nguyên): ");
        String availStr = scanner.nextLine().trim();
        int available = e.getAvailableQuantity();
        if (!availStr.isEmpty()) {
            try {
                available = Integer.parseInt(availStr);
            } catch (NumberFormatException ex) {
                System.out.println("Số lượng khả dụng phải là số nguyên.");
                pause();
                return;
            }
        }

        System.out.println("Trạng thái hiện tại: " + e.getStatus());
        System.out.print("Trạng thái mới (WORKING/BROKEN/MAINTENANCE, Enter để giữ nguyên): ");
        String status = scanner.nextLine().trim();
        if (status.isEmpty()) {
            status = e.getStatus();
        }

        boolean ok = equipmentService.updateEquipment(id, name, total, available, status);
        if (ok) {
            System.out.println("Cập nhật thiết bị thành công.");
        } else {
            System.out.println("Cập nhật thiết bị thất bại.");
        }
        pause();
    }

    private void handleDeleteEquipment() {
        clearScreen();
        System.out.print("Nhập ID thiết bị cần xóa: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số nguyên.");
            pause();
            return;
        }

        Equipment e = equipmentService.getById(id);
        if (e == null) {
            System.out.println("Không tìm thấy thiết bị.");
            pause();
            return;
        }

        System.out.println("Bạn chắc chắn muốn xóa thiết bị: " + e.getName() + " ? (Y/N)");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Hủy thao tác xóa thiết bị.");
            pause();
            return;
        }

        boolean ok = equipmentService.deleteEquipment(id);
        if (ok) {
            System.out.println("Xóa thiết bị thành công.");
        } else {
            System.out.println("Xóa thiết bị thất bại (có thể đang được dùng trong booking).");
        }
        pause();
    }


    private void handleSearchEquipment() {
        clearScreen();
        System.out.println("===== TÌM KIẾM / LỌC THIẾT BỊ =====");
        System.out.println("1. Tìm theo tên thiết bị");
        System.out.println("2. Lọc theo trạng thái (WORKING/BROKEN/MAINTENANCE)");
        System.out.println("3. Lọc theo số lượng khả dụng > X");
        System.out.println("0. Quay lại");
        System.out.print("Chọn: ");

        String choice = scanner.nextLine().trim();
        List<Equipment> list = null;

        switch (choice) {
            case "1":
                System.out.print("Nhập từ khóa tên thiết bị: ");
                String keyword = scanner.nextLine().trim();
                list = equipmentService.searchEquipmentByName(keyword);
                break;
            case "2":
                System.out.print("Nhập trạng thái (WORKING/BROKEN/MAINTENANCE): ");
                String status = scanner.nextLine().trim();
                list = equipmentService.filterEquipmentByStatus(status);
                break;
            case "3":
                int minAv;
                while (true) {
                    System.out.print("Nhập số lượng khả dụng tối thiểu: ");
                    String avStr = scanner.nextLine().trim();
                    try {
                        minAv = Integer.parseInt(avStr);
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("Giá trị phải là số nguyên.");
                    }
                }
                list = equipmentService.filterEquipmentByAvailable(minAv);
                break;
            case "0":
                return;
            default:
                System.out.println("Lựa chọn không hợp lệ.");
                pause();
                return;
        }

        clearScreen();
        if (list == null || list.isEmpty()) {
            System.out.println("Không tìm thấy thiết bị nào phù hợp.");
        } else {
            System.out.println("+------------------------------------------------------------+");
            System.out.printf("| %-4s | %-15s | %-8s | %-8s | %-12s |\n",
                    "ID", "Tên TB", "Tổng", "Còn", "Trạng thái");
            System.out.println("+------------------------------------------------------------+");
            for (Equipment e : list) {
                System.out.printf("| %-4d | %-15s | %-8d | %-8d | %-12s |\n",
                        e.getId(), e.getName(), e.getTotalQuantity(), e.getAvailableQuantity(), e.getStatus());
            }
            System.out.println("+------------------------------------------------------------+");
        }
        pause();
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
