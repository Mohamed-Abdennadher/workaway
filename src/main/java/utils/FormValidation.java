package utils;

import java.util.regex.Pattern;

public class FormValidation {

    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    private static final String PHONE_REGEX = "^[0-9]{8}$";

    //email
    public static boolean isValidEmail(String email) {
        return email != null && Pattern.matches(EMAIL_REGEX, email);
    }
    //password
    public static int PasswordStrength(String password) {
        int strength = 0;
        // Define regex patterns
        boolean lengthRequirement = password.length() >= 8;
        boolean hasLowercase = Pattern.compile("[a-z]").matcher(password).find();
        boolean hasUppercase = Pattern.compile("[A-Z]").matcher(password).find();
        boolean hasNumber = Pattern.compile("\\d").matcher(password).find();
        boolean hasSpecialChar = Pattern.compile("[@$!%*?&]").matcher(password).find();

        // Assign strength points
        if (lengthRequirement) strength++;
        if (hasLowercase) strength++;
        if (hasUppercase) strength++;
        if (hasNumber) strength++;
        if (hasSpecialChar) strength++;

        return strength ;
    }
    //required
    public static boolean isRequired(String input) {
        return input != null && !input.trim().isEmpty();
    }

    //age
    public static boolean isValidAge(int age) {
        return age >= 18;
    }

    //phone
    public static boolean isValidPhoneNumber(String phone) {
        return phone != null && Pattern.matches(PHONE_REGEX, phone);
    }
}
