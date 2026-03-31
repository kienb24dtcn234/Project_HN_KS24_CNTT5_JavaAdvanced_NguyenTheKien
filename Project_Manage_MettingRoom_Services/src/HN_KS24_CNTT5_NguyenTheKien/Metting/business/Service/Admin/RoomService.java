package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Admin.BookingDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.RoomDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Room;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RoomService {

    private RoomDAO roomDAO = new RoomDAO();
    private BookingDAO bookingDAO = new BookingDAO();

    public List<Room> getAllRooms() {
        return roomDAO.getAll();
    }

    public Room getRoomById(int id) {
        return roomDAO.findById(id);
    }

    public boolean createRoom(String name, int capacity, String location, String note,
                              double price, String type) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Tên phòng không được để trống.");
            return false;
        }
        if (capacity <= 0) {
            System.out.println("Sức chứa phải lớn hơn 0.");
            return false;
        }
        if (location == null || location.trim().isEmpty()) {
            System.out.println("Vị trí không được để trống.");
            return false;
        }
        if (price < 0) {
            System.out.println("Giá phòng phải >= 0.");
            return false;
        }

        String newName = name.trim();
        Room existed = roomDAO.findByName(newName);
        if (existed != null) {
            System.out.println("Tên phòng đã tồn tại, hãy chọn tên khác.");
            return false;
        }

        String roomType = normalizeRoomType(type);

        Room room = new Room();
        room.setName(newName);
        room.setCapacity(capacity);
        room.setLocation(location.trim());
        room.setNote(note == null ? "" : note.trim());
        room.setPrice(price);
        room.setType(roomType);
        room.setStatus("ACTIVE");

        return roomDAO.insert(room);
    }

    // Lấy danh sách phòng TRỐNG trong khoảng start-end (không trùng booking APPROVED)
    public List<Room> getAvailableRooms(LocalDateTime start, LocalDateTime end) {
        List<Room> all = roomDAO.getAll();
        List<Room> result = new ArrayList<>();
        if (start == null || end == null) {
            return all; // nếu thiếu thời gian, tạm trả tất cả
        }
        for (Room r : all) {
            if (!"ACTIVE".equalsIgnoreCase(r.getStatus())) {
                continue;
            }
            boolean overlap = bookingDAO.existsOverlap(r.getId(), start, end);
            if (!overlap) {
                result.add(r);
            }
        }
        return result;
    }

    public boolean updateRoom(int id, String name, int capacity,
                              String location, String note, String status,
                              double price, String type) {
        Room room = roomDAO.findById(id);
        if (room == null) {
            System.out.println("Không tìm thấy phòng với id = " + id);
            return false;
        }

        if (name == null || name.trim().isEmpty()) {
            System.out.println("Tên phòng không được để trống.");
            return false;
        }
        if (capacity <= 0) {
            System.out.println("Sức chứa phải lớn hơn 0.");
            return false;
        }
        if (location == null || location.trim().isEmpty()) {
            System.out.println("Vị trí không được để trống.");
            return false;
        }
        if (price < 0) {
            System.out.println("Giá phòng phải >= 0.");
            return false;
        }

        String newName = name.trim();
        Room roomByName = roomDAO.findByName(newName);
        if (roomByName != null && roomByName.getId() != id) {
            System.out.println("Tên phòng đã tồn tại cho phòng khác.");
            return false;
        }

        room.setName(newName);
        room.setCapacity(capacity);
        room.setLocation(location.trim());
        room.setNote(note == null ? "" : note.trim());
        room.setPrice(price);
        room.setType(normalizeRoomType(type));

        if (status == null || status.trim().isEmpty()) {
            status = room.getStatus();
        } else {
            status = status.trim().toUpperCase();
            if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
                System.out.println("Trạng thái phải là ACTIVE hoặc INACTIVE.");
                return false;
            }
        }
        room.setStatus(status);

        return roomDAO.update(room);
    }

    public boolean deleteRoom(int id) {
        return roomDAO.delete(id);
    }

    public List<Room> searchRoomsByName(String keyword) {
        if (keyword == null) {
            keyword = "";
        }
        return roomDAO.searchByName(keyword.trim());
    }

    public List<Room> filterRoomsByCapacity(int minCapacity) {
        if (minCapacity <= 0) {
            System.out.println("Sức chứa tối thiểu phải > 0.");
            return roomDAO.getAll();
        }
        return roomDAO.filterByCapacity(minCapacity);
    }

    public List<Room> filterRoomsByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return roomDAO.getAll();
        }
        status = status.trim().toUpperCase();
        if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            System.out.println("Trạng thái phải là ACTIVE hoặc INACTIVE.");
            return roomDAO.getAll();
        }
        return roomDAO.filterByStatus(status);
    }

    // Chuẩn hóa loại phòng: chỉ cho NORMAL / VIP / TRAINING
    private String normalizeRoomType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return "NORMAL";
        }
        String t = type.trim().toUpperCase();
        switch (t) {
            case "VIP":
            case "TRAINING":
            case "NORMAL":
                return t;
            default:
                System.out.println("Loại phòng không hợp lệ. Dùng NORMAL/VIP/TRAINING. Tạm set NORMAL.");
                return "NORMAL";
        }
    }
}
