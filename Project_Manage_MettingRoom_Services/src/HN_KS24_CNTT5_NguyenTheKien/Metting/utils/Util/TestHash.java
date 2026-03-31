package HN_KS24_CNTT5_NguyenTheKien.Metting.utils.Util;

public class TestHash {
    public static void main(String[] args) {
        String hash = PasswordUtil.hashPassword("123456");
        System.out.println(hash);
    }
}
