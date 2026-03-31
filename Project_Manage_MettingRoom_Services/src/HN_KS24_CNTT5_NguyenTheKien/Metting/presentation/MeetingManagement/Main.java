package HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.MeetingManagement;

import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Role;
import HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.User;
import HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.AuthMenu;
import HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Admin.AdminMenu;
import HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.Employee.EmployeeMenu;
import HN_KS24_CNTT5_NguyenTheKien.Metting.presentation.View.SupportMenu;


public class Main {

    public static void main(String[] args) {
        AuthMenu authMenu = new AuthMenu();

        while (true) {
            // Hiển thị menu hệ thống (đăng nhập / đăng ký / thoát)
            User currentUser = authMenu.showMenu();

            // Nếu user chọn 0. Thoát ở AuthMenu → kết thúc chương trình
            if (currentUser == null) {
                break;
            }

            Role role = currentUser.getRole();

            switch (role) {
                case ADMIN:
                    // Menu Admin: khi chọn 0. Đăng xuất → return về đây, vòng while lặp lại → quay về AuthMenu
                    AdminMenu adminMenu = new AdminMenu();
                    adminMenu.showMenu(currentUser);
                    break;
                case EMPLOYEE:
                    new EmployeeMenu().showMenu(currentUser);
                    break;
                case SUPPORT:
                    new SupportMenu().showMenu(currentUser);
                    break;
                default:
                    System.out.println("Role không hợp lệ.");
            }
        }
    }
}
