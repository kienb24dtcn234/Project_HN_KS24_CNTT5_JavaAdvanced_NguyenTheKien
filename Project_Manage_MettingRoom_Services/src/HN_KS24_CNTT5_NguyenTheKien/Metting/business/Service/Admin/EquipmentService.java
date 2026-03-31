package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Admin.EquipmentDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Admin.Equipment;

import java.util.List;

public class EquipmentService {

    private EquipmentDAO equipmentDAO = new EquipmentDAO();

    public List<Equipment> getAll() {
        return equipmentDAO.getAll();
    }

    public Equipment getById(int id) {
        return equipmentDAO.findById(id);
    }

    public boolean createEquipment(String name, int totalQuantity, int availableQuantity) {
        if (availableQuantity > totalQuantity) {
            System.out.println("Số lượng khả dụng không được lớn hơn tổng số lượng.");
            return false;
        }

        Equipment e = new Equipment();
        e.setName(name);
        e.setTotalQuantity(totalQuantity);
        e.setAvailableQuantity(availableQuantity);
        e.setStatus("WORKING"); // mặc định

        return equipmentDAO.insert(e);
    }

    public boolean updateEquipment(int id, String name, int totalQuantity, int availableQuantity, String status) {
        Equipment e = equipmentDAO.findById(id);
        if (e == null) {
            System.out.println("Không tìm thấy thiết bị với id = " + id);
            return false;
        }

        if (availableQuantity > totalQuantity) {
            System.out.println("Số lượng khả dụng không được lớn hơn tổng số lượng.");
            return false;
        }

        e.setName(name);
        e.setTotalQuantity(totalQuantity);
        e.setAvailableQuantity(availableQuantity);
        e.setStatus(status);

        return equipmentDAO.update(e);
    }

    public boolean deleteEquipment(int id) {
        return equipmentDAO.delete(id);
    }

    public List<Equipment> searchEquipmentByName(String keyword) {
        if (keyword == null) {
            keyword = "";
        }
        return equipmentDAO.searchByName(keyword.trim());
    }

    public List<Equipment> filterEquipmentByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return equipmentDAO.getAll();
        }
        status = status.trim().toUpperCase();
        if (!status.equals("WORKING") && !status.equals("BROKEN") && !status.equals("MAINTENANCE")) {
            System.out.println("Trạng thái phải là WORKING/BROKEN/MAINTENANCE.");
            return equipmentDAO.getAll();
        }
        return equipmentDAO.filterByStatus(status);
    }

    public List<Equipment> filterEquipmentByAvailable(int minAvailable) {
        if (minAvailable < 0) {
            System.out.println("Số lượng khả dụng tối thiểu phải >= 0.");
            return equipmentDAO.getAll();
        }
        return equipmentDAO.filterAvailableMoreThan(minAvailable);
    }

}

