package ca.uregina.library.model;

/** Small input-validation helpers shared by the model classes. */
final class Validation {

    private Validation() {
    }

    /**
     * Checks that a text field is present, not blank and safe to save.
     * Tabs and line breaks are rejected because they are used as separators in the data files.
     */
    static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        if (value.contains("\t") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException(fieldName + " must not contain tabs or line breaks");
        }
        return value.trim();
    }
}
