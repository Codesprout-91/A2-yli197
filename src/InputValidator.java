/**
 * Provides reusable validation for values shared by the park model.
 */
public final class InputValidator {

    private InputValidator() {
        // Utility class.
    }

    /**
     * Ensures that an identifier contains digits only.
     *
     * @param value the identifier to validate
     * @param fieldName the field name used in an error message
     * @return the valid identifier
     */
    public static String requireNumericId(String value, String fieldName) {
        if (value == null || value.length() == 0) {
            throw new IllegalArgumentException(fieldName + " must contain digits only.");
        }
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character < '0' || character > '9') {
                throw new IllegalArgumentException(fieldName + " must contain digits only.");
            }
        }
        return value;
    }

    /**
     * Ensures that text is present and can be stored in the backup format.
     *
     * @param value the text to validate
     * @param fieldName the field name used in an error message
     * @return the valid text
     */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().length() == 0) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        if (value.contains("|") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(
                    fieldName + " cannot contain a pipe or line break.");
        }
        return value;
    }

    /**
     * Ensures that a count is zero or greater.
     *
     * @param value the value to validate
     * @param fieldName the field name used in an error message
     * @return the valid value
     */
    public static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }
        return value;
    }

    /**
     * Ensures that a value is greater than zero.
     *
     * @param value the value to validate
     * @param fieldName the field name used in an error message
     * @return the valid value
     */
    public static int requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");
        }
        return value;
    }
}
