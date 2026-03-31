package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Room;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin.RoomService;

import java.util.List;
import java.util.Scanner;

public class RoomMenu {

    private RoomService roomService = new RoomService();
    private Scanner scanner = new Scanner(System.in);

    public void showMenu() {
        while (true) {
            clearScreen();

            System.out.println("+--------------------------------------+");
            System.out.println("|          QUẢN LÝ PHÒNG HỌP           |");
            System.out.println("+--------------------------------------+");
            System.out.println("| 1. Xem danh sách phòng               |");
            System.out.println("| 2. Thêm phòng mới                    |");
            System.out.println("| 3. Sửa thông tin phòng               |");
            System.out.println("| 4. Xóa phòng                         |");
            System.out.println("| 5. Tìm kiếm / Lọc phòng              |");
            System.out.println("| 0. Quay lại                          |");
            System.out.println("+--------------------------------------+");
            System.out.print("Chọn chức năng: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleListRooms();
                    break;
                case "2":
                    handleCreateRoom();
                    break;
                case "3":
                    handleUpdateRoom();
                    break;
                case "4":
                    handleDeleteRoom();
                    break;
                case "5":
                    handleSearchRooms();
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
        List<Room> rooms = roomService.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("Chưa có phòng nào.");
            pause();
            return;
        }
        System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
        System.out.printf("| %-6s | %-20s | %-13s | %-15s | %-13s | %-10s | %-10s | %-20s |\n",
                "ID", "Tên phòng", "Sức chứa", "Vị trí", "Giá", "Loại", "Trạng thái", "Ghi chú");
        System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
        for (Room r : rooms) {
            System.out.printf("| %-6d | %-20s | %-13d | %-15s | %-13.2f | %-10s | %-10s | %-20s |\n",
                    r.getId(),
                    cut(r.getName(), 20),
                    r.getCapacity(),
                    cut(r.getLocation(), 15),
                    r.getPrice(),
                    cut(r.getType(), 10),
                    cut(r.getStatus(), 10),
                    cut(r.getNote(), 20));
        }
        System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
        pause();
    }

    private void handleCreateRoom() {
        clearScreen();
        System.out.println("===== THÊM PHÒNG MỚI =====");

        String name;
        while (true) {
            System.out.print("Tên phòng: ");
            name = scanner.nextLine().trim();
            if (!isValidRoomName(name)) {
                System.out.println("Tên phòng không hợp lệ (không được trống và phải chứa chữ cái).");
            } else {
                break;
            }
        }

        int capacity;
        while (true) {
            System.out.print("Sức chứa: ");
            String capStr = scanner.nextLine().trim();
            try {
                capacity = Integer.parseInt(capStr);
                if (capacity <= 0) {
                    System.out.println("Sức chứa phải > 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Sức chứa phải là số nguyên.");
            }
        }

        String location;
        while (true) {
            System.out.print("Vị trí: ");
            location = scanner.nextLine().trim();
            if (location.isEmpty()) {
                System.out.println("Vị trí không được để trống.");
            } else {
                break;
            }
        }

        System.out.print("Ghi chú: ");
        String note = scanner.nextLine().trim();

        double price;
        while (true) {
            System.out.print("Giá phòng: ");
            String priceStr = scanner.nextLine().trim();
            try {
                price = Double.parseDouble(priceStr);
                if (price < 0) {
                    System.out.println("Giá phòng phải >= 0.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Giá phòng phải là số.");
            }
        }

        System.out.print("Loại phòng (NORMAL/VIP/TRAINING): ");
        String type = scanner.nextLine().trim();

        boolean ok = roomService.createRoom(name, capacity, location, note, price, type);
        if (ok) {
            System.out.println("Thêm phòng thành công.");
        } else {
            System.out.println("Thêm phòng thất bại.");
        }
        pause();
    }

    private void handleUpdateRoom() {
        clearScreen();
        System.out.print("Nhập ID phòng cần sửa: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
            if (id <= 0) {
                System.out.println("ID phải > 0.");
                pause();
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số nguyên.");
            pause();
            return;
        }

        Room room = roomService.getRoomById(id);
        if (room == null) {
            System.out.println("Không tìm thấy phòng.");
            pause();
            return;
        }

        System.out.println("Tên phòng hiện tại: " + room.getName());
        System.out.print("Tên phòng mới (Enter để giữ nguyên): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = room.getName();
        } else if (!isValidRoomName(name)) {
            System.out.println("Tên phòng mới không hợp lệ, giữ nguyên tên cũ.");
            name = room.getName();
        }

        System.out.println("Sức chứa hiện tại: " + room.getCapacity());
        System.out.print("Sức chứa mới (Enter để giữ nguyên): ");
        String capacityStr = scanner.nextLine().trim();
        int capacity = room.getCapacity();
        if (!capacityStr.isEmpty()) {
            try {
                capacity = Integer.parseInt(capacityStr);
                if (capacity <= 0) {
                    System.out.println("Sức chứa phải > 0, giữ nguyên giá trị cũ.");
                    capacity = room.getCapacity();
                }
            } catch (NumberFormatException ex) {
                System.out.println("Sức chứa phải là số nguyên, giữ nguyên giá trị cũ.");
                capacity = room.getCapacity();
            }
        }

        System.out.println("Vị trí hiện tại: " + room.getLocation());
        System.out.print("Vị trí mới (Enter để giữ nguyên): ");
        String location = scanner.nextLine().trim();
        if (location.isEmpty()) {
            location = room.getLocation();
        }

        System.out.println("Ghi chú hiện tại: " + room.getNote());
        System.out.print("Ghi chú mới (Enter để giữ nguyên): ");
        String note = scanner.nextLine().trim();
        if (note.isEmpty()) {
            note = room.getNote();
        }

        System.out.println("Giá phòng hiện tại: " + room.getPrice());
        System.out.print("Giá phòng mới (Enter để giữ nguyên): ");
        String priceStr = scanner.nextLine().trim();
        double price = room.getPrice();
        if (!priceStr.isEmpty()) {
            try {
                double tmp = Double.parseDouble(priceStr);
                if (tmp < 0) {
                    System.out.println("Giá phòng phải >= 0, giữ nguyên giá cũ.");
                } else {
                    price = tmp;
                }
            } catch (NumberFormatException ex) {
                System.out.println("Giá phòng phải là số, giữ nguyên giá cũ.");
            }
        }

        System.out.println("Loại phòng hiện tại: " + room.getType());
        System.out.print("Loại phòng mới (NORMAL/VIP/TRAINING, Enter để giữ nguyên): ");
        String type = scanner.nextLine().trim();
        if (type.isEmpty()) {
            type = room.getType();
        }

        System.out.println("Trạng thái hiện tại: " + room.getStatus());
        System.out.print("Trạng thái mới (ACTIVE/INACTIVE, Enter để giữ nguyên): ");
        String status = scanner.nextLine().trim();
        if (status.isEmpty()) {
            status = room.getStatus();
        }

        boolean ok = roomService.updateRoom(id, name, capacity, location, note, status, price, type);
        if (ok) {
            System.out.println("Cập nhật phòng thành công.");
        } else {
            System.out.println("Cập nhật phòng thất bại.");
        }
        pause();
    }

    private void handleDeleteRoom() {
        clearScreen();
        System.out.print("Nhập ID phòng cần xóa: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine().trim());
            if (id <= 0) {
                System.out.println("ID phải > 0.");
                pause();
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số nguyên.");
            pause();
            return;
        }

        Room room = roomService.getRoomById(id);
        if (room == null) {
            System.out.println("Không tìm thấy phòng.");
            pause();
            return;
        }

        System.out.println("Bạn chắc chắn muốn xóa phòng: " + room.getName() + " ? (Y/N)");
        String confirm = scanner.nextLine().trim();
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Hủy thao tác xóa phòng.");
            pause();
            return;
        }

        boolean ok = roomService.deleteRoom(id);
        if (ok) {
            System.out.println("Xóa phòng thành công.");
        } else {
            System.out.println("Xóa phòng thất bại (có thể phòng đang được dùng trong booking).");
        }
        pause();
    }

    private void handleSearchRooms() {
        while (true) {
            clearScreen();
            System.out.println("===== TÌM KIẾM / LỌC PHÒNG HỌP =====");
            System.out.println("1. Tìm theo tên phòng");
            System.out.println("2. Lọc theo sức chứa tối thiểu");
            System.out.println("3. Lọc theo trạng thái (ACTIVE/INACTIVE)");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");

            String choice = scanner.nextLine().trim();
            List<Room> rooms = null;

            switch (choice) {
                case "1":
                    System.out.print("Nhập từ khóa tên phòng: ");
                    String keyword = scanner.nextLine().trim();
                    rooms = roomService.searchRoomsByName(keyword);
                    break;
                case "2":
                    int minCap;
                    while (true) {
                        System.out.print("Nhập sức chứa tối thiểu: ");
                        String capStr = scanner.nextLine().trim();
                        try {
                            minCap = Integer.parseInt(capStr);
                            if (minCap <= 0) {
                                System.out.println("Sức chứa tối thiểu phải > 0.");
                                continue;
                            }
                            break;
                        } catch (NumberFormatException e) {
                            System.out.println("Sức chứa phải là số nguyên.");
                        }
                    }
                    rooms = roomService.filterRoomsByCapacity(minCap);
                    break;
                case "3":
                    System.out.print("Nhập trạng thái (ACTIVE/INACTIVE): ");
                    String status = scanner.nextLine().trim();
                    rooms = roomService.filterRoomsByStatus(status);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
                    pause();
                    continue;
            }

            clearScreen();
            if (rooms == null || rooms.isEmpty()) {
                System.out.println("Không tìm thấy phòng nào phù hợp.");
            } else {
                System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
                System.out.printf("| %-6s | %-20s | %-13s | %-15s | %-13s | %-10s | %-10s | %-20s |\n",
                        "ID", "Tên phòng", "Sức chứa", "Vị trí", "Giá", "Loại", "Trạng thái", "Ghi chú");
                System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
                for (Room r : rooms) {
                    System.out.printf("| %-6d | %-20s | %-13d | %-15s | %-13.2f | %-10s | %-10s | %-20s |\n",
                            r.getId(),
                            cut(r.getName(), 20),
                            r.getCapacity(),
                            cut(r.getLocation(), 15),
                            r.getPrice(),
                            cut(r.getType(), 10),
                            cut(r.getStatus(), 10),
                            cut(r.getNote(), 20));
                }
                System.out.println("+---------------------------------------------------------------------------------------------------------------------------+");
            }
            pause();
        }
    }

    // ===== Helpers =====

    private boolean isValidRoomName(String name) {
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
        if (max <= 3) return s.substring(0, max);
        return s.substring(0, max - 3) + "...";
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
