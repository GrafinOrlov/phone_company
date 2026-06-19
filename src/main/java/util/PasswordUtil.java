package util;

import org.mindrot.jbcrypt.BCrypt;

import java.util.regex.Pattern;

public class PasswordUtil {

    // минимум 8 символов, хотя бы одна цифра, одна заглавная буква, один спецсимвол
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[0-9])(?=.*[A-ZА-Я])(?=.*[!@#$%^&*(),.?\":{}|<>_\\-+=]).{8,}$"
    );

    public static boolean isStrongPassword(String password) {
        if (password == null) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}