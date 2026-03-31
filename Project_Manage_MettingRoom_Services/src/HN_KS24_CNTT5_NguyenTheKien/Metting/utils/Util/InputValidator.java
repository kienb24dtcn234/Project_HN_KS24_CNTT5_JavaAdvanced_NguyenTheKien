package HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util;

public class InputValidator {

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (isEmpty(email)) {
            return false;
        }
        return email.contains("@") && email.contains(".");
    }

    public static boolean isValidPhone(String phone) {
        if (isEmpty(phone)) {
            return false;
        }
        if (phone.length() < 9 || phone.length() > 11) {
            return false;
        }
        for (char c : phone.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPassword(String password) {
        if (isEmpty(password)) {
            return false;
        }
        return password.length() >= 6;
    }

    public static boolean isValidFullName(String fullName) {
        if (isEmpty(fullName)) {
            return false;
        }
        for (char c : fullName.toCharArray()) {
            if (Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidDepartment(String department) {
        if (isEmpty(department)) {
            return false;
        }
        for (char c : department.toCharArray()) {
            if (Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }
}
