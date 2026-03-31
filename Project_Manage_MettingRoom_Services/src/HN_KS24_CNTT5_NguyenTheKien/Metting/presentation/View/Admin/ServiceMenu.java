package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.MeetingServiceService;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Admin.MeetingService;

import java.util.List;
import java.util.Scanner;

public class ServiceMenu {

    private MeetingServiceService serviceService = new MeetingServiceService();
    private Scanner scanner = new Scanner(System.in);

    public void showMenu() {
        while (true) {
            clearScreen();
            System.out.println("+--------------------------------------+");
            System.out.println("|         QUẢN LÝ DỊCH VỤ KÈM THEO     |");
            System.out.println("+--------------------------------------+");
            System.out.println("| 1. Xem danh sách dịch vụ             |");
            System.out.println("| 2. Thêm dịch vụ mới                  |");
            System.out.println("| 3. Sửa thông tin dịch vụ             |");
            System.out.println("| 4. Xóa dịch vụ                       |");
            System.out.println("| 5. Tìm kiếm / Lọc dịch vụ            |");
            System.out.println("| 0. Quay lại                          |");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleListServices();
                    break;
                case "2":
                    handleCreateService();
                    break;
                case "3":
                    handleUpdateService();
                    break;
                case "4":
                    handleDeleteService();
                    break;
                case "5":
                    handleSearchServices();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
            }
        }
    }

    private void handleListServices() {
        clearScreen();
        List<MeetingService> list = serviceService.getAll();
        if (list.isEmpty()) {
            System.out.println("Chưa có dịch vụ nào.");
        } else {
            System.out.println("+--------------------------------------------------------------------------------------+");
            System.out.printf("| %-6s | %-25s | %-15s | %-12s |\n",
                    "ID", "Tên dịch vụ", "Đơn giá", "Trạng thái");
            System.out.println("+--------------------------------------------------------------------------------------+");
            for (MeetingService s : list) {
                System.out.printf("| %-6d | %-25s | %-15.2f | %-12s |\n",
                        s.getId(),
                        cut(s.getName(), 25),
                        s.getUnitPrice(),
                        s.getStatus());
            }
            System.out.println("+--------------------------------------------------------------------------------------+");
        }
        pause();
    }

    private void handleCreateService() {
        clearScreen();
        System.out.println("===== THÊM DỊCH VỤ MỚI =====");

        String name;
        while (true) {
            System.out.print("Tên dịch vụ: ");
            name = scanner.nextLine().trim();
            if (!isValidServiceName(name)) {
                System.out.println("Tên dịch vụ không hợp lệ (không được trống và phải chứa chữ cái).");
            } else {
                break;
            }
        }

        double price;
        while (true) {
            System.out.print("Đơn giá: ");
            String priceStr = scanner.nextLine().trim();
            try {
                price = Double.parseDouble(priceStr);
                if (price < 0) {
                    System.out.println("Đơn giá phải >= 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Đơn giá phải là số.");
            }
        }

        boolean ok = serviceService.createService(name, price);
        if (ok) {
            System.out.println("Thêm dịch vụ thành công.");
        } else {
            System.out.println("Thêm dịch vụ thất bại.");
        }
        pause();
    }

    private void handleUpdateService() {
        clearScreen();
        System.out.println("===== SỬA DỊCH VỤ =====");
        int id;
        while (true) {
            System.out.print("Nhập ID dịch vụ cần sửa: ");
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

        MeetingService s = serviceService.getById(id);
        if (s == null) {
            System.out.println("Không tìm thấy dịch vụ.");
            pause();
            return;
        }

        System.out.println("Tên hiện tại: " + s.getName());
        System.out.print("Tên mới (Enter để giữ nguyên): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = s.getName();
        } else if (!isValidServiceName(name)) {
            System.out.println("Tên mới không hợp lệ, giữ nguyên tên cũ.");
            name = s.getName();
        }

        System.out.println("Đơn giá hiện tại: " + s.getUnitPrice());
        System.out.print("Đơn giá mới (Enter để giữ nguyên): ");
        String priceStr = scanner.nextLine().trim();
        double price = s.getUnitPrice();
        if (!priceStr.isEmpty()) {
            try {
                double newPrice = Double.parseDouble(priceStr);
                if (newPrice < 0) {
                    System.out.println("Đơn giá phải >= 0, giữ nguyên giá cũ.");
                } else {
                    price = newPrice;
                }
            } catch (NumberFormatException e) {
                System.out.println("Đơn giá phải là số, giữ nguyên giá cũ.");
            }
        }

        System.out.println("Trạng thái hiện tại: " + s.getStatus());
        System.out.print("Trạng thái mới (ACTIVE/INACTIVE, Enter để giữ nguyên): ");
        String status = scanner.nextLine().trim();
        if (status.isEmpty()) {
            status = s.getStatus();
        }

        boolean ok = serviceService.updateService(id, name, price, status);
        if (ok) {
            System.out.println("Cập nhật dịch vụ thành công.");
        } else {
            System.out.println("Cập nhật dịch vụ thất bại.");
        }
        pause();
    }

    private void handleDeleteService() {
        clearScreen();
        System.out.println("===== XÓA DỊCH VỤ =====");

        int id;
        while (true) {
            System.out.print("Nhập ID dịch vụ cần xóa: ");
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

        MeetingService s = serviceService.getById(id);
        if (s == null) {
            System.out.println("Không tìm thấy dịch vụ.");
            pause();
            return;
        }

        System.out.println("Bạn chắc chắn muốn xóa dịch vụ: " + s.getName() + " ? (Y/N)");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Hủy thao tác xóa dịch vụ.");
            pause();
            return;
        }

        boolean ok = serviceService.deleteService(id);
        if (ok) {
            System.out.println("Xóa dịch vụ thành công.");
        } else {
            System.out.println("Xóa dịch vụ thất bại (có thể đang được dùng trong booking).");
        }
        pause();
    }

    private void handleSearchServices() {
        while (true) {
            clearScreen();
            System.out.println("===== TÌM KIẾM / LỌC DỊCH VỤ =====");
            System.out.println("1. Tìm theo tên dịch vụ");
            System.out.println("2. Lọc theo trạng thái (ACTIVE/INACTIVE)");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");

            String choice = scanner.nextLine().trim();
            List<MeetingService> list = null;

            switch (choice) {
                case "1":
                    System.out.print("Nhập từ khóa tên dịch vụ: ");
                    String keyword = scanner.nextLine().trim();
                    list = serviceService.searchByName(keyword);
                    break;
                case "2":
                    System.out.print("Nhập trạng thái (ACTIVE/INACTIVE): ");
                    String status = scanner.nextLine().trim();
                    list = serviceService.filterByStatus(status);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
                    continue;
            }

            clearScreen();
            if (list == null || list.isEmpty()) {
                System.out.println("Không tìm thấy dịch vụ nào phù hợp.");
            } else {
                System.out.println("+--------------------------------------------------------------------------------------+");
                System.out.printf("| %-6s | %-25s | %-15s | %-12s |\n",
                        "ID", "Tên dịch vụ", "Đơn giá", "Trạng thái");
                System.out.println("+--------------------------------------------------------------------------------------+");
                for (MeetingService s : list) {
                    System.out.printf("| %-6d | %-25s | %-15.2f | %-12s |\n",
                            s.getId(),
                            cut(s.getName(), 25),
                            s.getUnitPrice(),
                            s.getStatus());
                }
                System.out.println("+--------------------------------------------------------------------------------------+");
            }
            pause();
        }
    }

    private boolean isValidServiceName(String name) {
        if (name == null) return false;
        String s = name.trim();
        if (s.isEmpty()) return false;
        boolean hasLetter = false;
        for (char c : s.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
                break;
            }
        }
        return hasLetter;
    }

    private String cut(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        return s.substring(0, max - 3) + "...";
    }

    private void clearScreen() {
        for (int i = 0; i < 20; i++) {
            System.out.println();
        }
    }

    private void pause() {
        System.out.println("Nhấn Enter để tiếp tục...");
        scanner.nextLine();
    }
}
