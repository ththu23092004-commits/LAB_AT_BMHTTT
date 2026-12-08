
package week_05;

/**
 * Bài 5.1 - MD5:
 * Giá trị băm 128 bit = 32 ký tự HEX.
 * MD5 chỉ sử dụng trong bài thực hành.
 */
public final class MD5Util {

    private MD5Util() {
    }

    public static String md5(String text) throws Exception {
        return HashUtil.hashText(text, "MD5");
    }
}
