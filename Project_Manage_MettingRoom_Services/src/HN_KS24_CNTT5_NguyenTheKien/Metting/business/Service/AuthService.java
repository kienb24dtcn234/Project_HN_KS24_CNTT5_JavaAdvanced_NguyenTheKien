package HN_KS24_CNTT5_NguyenTheKien.Metting.business.Service;

import HN_KS24_CNTT5_NguyenTheKien.Metting.business.DAO.Employee.UserDAO;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Role;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util.PasswordUtil;

public class AuthService {

    private UserDAO userDAO = new UserDAO();

    public User login(String username, String passwordPlain) {
        User user = userDAO.findByUsername(username);
        if (user == null) {
            System.out.println("Sai username hoặc mật khẩu.");
            return null;
        }

        String hash = PasswordUtil.hashPassword(passwordPlain);
        if (!hash.equals(user.getPasswordHash())) {
            System.out.println("Sai username hoặc mật khẩu.");
            return null;
        }

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            System.out.println("Tài khoản đang bị khóa / không hoạt động.");
            return null;
        }

        return user;
    }

    public boolean isUsernameExists(String username) {
        return userDAO.findByUsername(username) != null;
    }

    public boolean isEmailExists(String email) {
        return userDAO.findByEmail(email) != null;
    }

    public boolean registerEmployee(String username, String passwordPlain,
                                    String fullName, String email,
                                    String phone, String department) {

        String hash = PasswordUtil.hashPassword(passwordPlain);

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(hash);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole(Role.EMPLOYEE); // đăng ký mặc định là EMPLOYEE
        user.setStatus("ACTIVE");

        boolean ok = userDAO.insert(user);
        if (!ok) {
            System.out.println("Có lỗi khi lưu tài khoản, thử lại sau.");
        }
        return ok;
    }
}