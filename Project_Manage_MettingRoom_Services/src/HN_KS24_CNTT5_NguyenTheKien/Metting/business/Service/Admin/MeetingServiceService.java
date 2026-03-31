package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Admin.MeetingServiceDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Admin.MeetingService;

import java.util.List;

public class MeetingServiceService {

    private MeetingServiceDAO serviceDAO = new MeetingServiceDAO();

    public List<MeetingService> getAll() {
        return serviceDAO.getAll();
    }

    public MeetingService getById(int id) {
        return serviceDAO.findById(id);
    }

    public boolean createService(String name, double unitPrice) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Tên dịch vụ không được để trống.");
            return false;
        }
        if (unitPrice < 0) {
            System.out.println("Đơn giá phải >= 0.");
            return false;
        }

        String newName = name.trim();
        // Nếu DAO có hàm findByName thì nên check trùng tên
        MeetingService existed = serviceDAO.findByName(newName);
        if (existed != null) {
            System.out.println("Tên dịch vụ đã tồn tại.");
            return false;
        }

        MeetingService s = new MeetingService();
        s.setName(newName);
        s.setUnitPrice(unitPrice);
        s.setStatus("ACTIVE");
        return serviceDAO.insert(s);
    }

    public boolean updateService(int id, String name, double unitPrice, String status) {
        MeetingService s = serviceDAO.findById(id);
        if (s == null) {
            System.out.println("Không tìm thấy dịch vụ với id = " + id);
            return false;
        }

        if (name == null || name.trim().isEmpty()) {
            System.out.println("Tên dịch vụ không được để trống.");
            return false;
        }
        if (unitPrice < 0) {
            System.out.println("Đơn giá phải >= 0.");
            return false;
        }

        String newName = name.trim();
        MeetingService other = serviceDAO.findByName(newName);
        if (other != null && other.getId() != id) {
            System.out.println("Tên dịch vụ đã tồn tại cho dịch vụ khác.");
            return false;
        }

        s.setName(newName);
        s.setUnitPrice(unitPrice);

        if (status == null || status.trim().isEmpty()) {
            status = s.getStatus();
        } else {
            status = status.trim().toUpperCase();
            if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
                System.out.println("Trạng thái phải là ACTIVE hoặc INACTIVE.");
                return false;
            }
        }
        s.setStatus(status);

        return serviceDAO.update(s);
    }

    public List<MeetingService> searchByName(String keyword) {
        if (keyword == null) keyword = "";
        return serviceDAO.searchByName(keyword.trim());
    }

    public List<MeetingService> filterByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return serviceDAO.getAll();
        }
        status = status.trim().toUpperCase();
        if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
            System.out.println("Trạng thái phải là ACTIVE hoặc INACTIVE.");
            return serviceDAO.getAll();
        }
        return serviceDAO.filterByStatus(status);
    }


    public boolean deleteService(int id) {
        return serviceDAO.delete(id);
    }
}
