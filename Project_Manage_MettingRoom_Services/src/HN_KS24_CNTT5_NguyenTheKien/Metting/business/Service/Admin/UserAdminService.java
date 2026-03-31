package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service.Admin;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee.UserDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Role;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util.InputValidator;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util.PasswordUtil;

import java.util.ArrayList;
import java.util.List;

public class UserAdminService {

    private UserDAO userDAO = new UserDAO();

    public List<User> getAllUsers() {
        return userDAO.getAll();
    }

    public boolean isUsernameExists(String username) {
        return userDAO.findByUsername(username) != null;
    }

    public boolean isEmailExists(String email) {
        return userDAO.findByEmail(email) != null;
    }

    public User getById(int id) {
        return userDAO.findById(id);
    }

    public List<User> searchUsers(String keyword) {
        keyword = keyword == null ? "" : keyword.trim().toLowerCase();
        if (keyword.isEmpty()) {
            return userDAO.getAll();
        }
        List<User> all = userDAO.getAll();
        List<User> result = new ArrayList<>();
        for (User u : all) {
            String uname = u.getUsername() == null ? "" : u.getUsername().toLowerCase();
            String fname = u.getFullName() == null ? "" : u.getFullName().toLowerCase();
            if (uname.contains(keyword) || fname.contains(keyword)) {
                result.add(u);
            }
        }
        return result;
    }

    public boolean deleteUser(int id, int currentAdminId) {
        if (id == currentAdminId) {
            System.out.println("Không được xóa tài khoản đang đăng nhập.");
            return false;
        }
        User u = userDAO.findById(id);
        if (u == null) {
            System.out.println("Không tìm thấy người dùng.");
            return false;
        }
        return userDAO.deleteById(id);
    }

    public boolean createUser(String username, String passwordPlain,
                              String fullName, String email,
                              String phone, String department,
                              Role role) {

        if (InputValidator.isEmpty(username)) {
            System.out.println("Username không được để trống.");
            return false;
        }
        if (userDAO.findByUsername(username) != null) {
            System.out.println("Username đã tồn tại.");
            return false;
        }

        if (!InputValidator.isValidPassword(passwordPlain)) {
            System.out.println("Mật khẩu phải từ 6 ký tự trở lên.");
            return false;
        }

        if (!InputValidator.isValidFullName(fullName)) {
            System.out.println("Họ tên không được để trống và không được chứa số.");
            return false;
        }

        if (!InputValidator.isValidEmail(email)) {
            System.out.println("Email không hợp lệ.");
            return false;
        }
        if (userDAO.findByEmail(email) != null) {
            System.out.println("Email đã tồn tại.");
            return false;
        }

        if (!InputValidator.isValidPhone(phone)) {
            System.out.println("Số điện thoại không hợp lệ (chỉ chứa số, 9-11 ký tự).");
            return false;
        }

        if (!InputValidator.isValidDepartment(department)) {
            System.out.println("Phòng ban/Chức vụ không được để trống và không được chứa số.");
            return false;
        }

        String hash = PasswordUtil.hashPassword(passwordPlain);

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(hash);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole(role);
        user.setStatus("ACTIVE");

        boolean ok = userDAO.insert(user);
        if (!ok) {
            System.out.println("Có lỗi khi lưu tài khoản, thử lại sau.");
        }
        return ok;
    }

    public boolean updateUser(User u) {
        // Validation lại trước khi update
        if (!InputValidator.isValidFullName(u.getFullName())) {
            System.out.println("Họ tên không hợp lệ.");
            return false;
        }
        if (!InputValidator.isValidEmail(u.getEmail())) {
            System.out.println("Email không hợp lệ.");
            return false;
        }
        if (!InputValidator.isValidPhone(u.getPhone())) {
            System.out.println("SĐT không hợp lệ.");
            return false;
        }
        if (!InputValidator.isValidDepartment(u.getDepartment())) {
            System.out.println("Phòng ban/Chức vụ không hợp lệ.");
            return false;
        }
        if (!"ACTIVE".equalsIgnoreCase(u.getStatus()) && !"INACTIVE".equalsIgnoreCase(u.getStatus())) {
            System.out.println("Status phải là ACTIVE hoặc INACTIVE.");
            return false;
        }
        return userDAO.updateProfile(u);
    }
}
