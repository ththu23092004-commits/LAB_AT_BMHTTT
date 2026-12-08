
package week_05;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Bài 5.5 - Băm mật khẩu bằng BCrypt.
 * Mỗi lần băm sinh salt ngẫu nhiên mới.
 * Cost 12 = 2^12 vòng lặp.
 * Chuỗi băm dài 60 ký tự.
 */
public final class BCryptUtil {

    public static final int COST = 12;

    private BCryptUtil() {
    }

    /** Băm mật khẩu bằng BCrypt. */
    public static String hash(String password) {

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Mật khẩu phải có ít nhất 8 ký tự.");
        }

        return BCrypt.hashpw(
                password,
                BCrypt.gensalt(COST));
    }

    /** Kiểm tra mật khẩu với chuỗi BCrypt đã lưu. */
    public static boolean verify(
            String password, String hash) {

        if (hash == null || !hash.startsWith("$2")) {
            throw new IllegalArgumentException(
                    "Chuỗi BCrypt không hợp lệ (phải bắt đầu bằng $2).");
        }

        return BCrypt.checkpw(password, hash);
    }
}
