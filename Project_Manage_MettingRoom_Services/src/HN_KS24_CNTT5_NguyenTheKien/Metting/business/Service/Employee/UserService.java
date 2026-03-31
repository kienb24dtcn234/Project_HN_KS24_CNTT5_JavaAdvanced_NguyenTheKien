package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Employee;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee.UserDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util.InputValidator;

public class UserService {

    private UserDAO userDAO = new UserDAO();

    public User getById(int id) {
        return userDAO.findById(id);
    }

    public boolean updateProfile(User user, String fullName, String email, String phone, String department) {
        if (user == null) {
            System.out.println("Người dùng không tồn tại.");
            return false;
        }

        fullName = fullName == null ? "" : fullName.trim();
        email = email == null ? "" : email.trim();
        phone = phone == null ? "" : phone.trim();
        department = department == null ? "" : department.trim();

        // để chắc chắn, vẫn validate lần cuối (nên giữ giống InputValidator)
        if (!InputValidator.isValidFullName(fullName)) {
            System.out.println("Họ tên không hợp lệ.");
            return false;
        }
        if (!InputValidator.isValidEmail(email)) {
            System.out.println("Email không hợp lệ.");
            return false;
        }
        if (!InputValidator.isValidPhone(phone)) {
            System.out.println("Số điện thoại không hợp lệ.");
            return false;
        }
        if (!InputValidator.isValidDepartment(department)) {
            System.out.println("Phòng ban không hợp lệ.");
            return false;
        }

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);

        return userDAO.updateProfile(user);
    }
}
