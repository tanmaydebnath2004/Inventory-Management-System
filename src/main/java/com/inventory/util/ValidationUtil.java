package com.inventory.util;

/**
 * ValidationUtil – centralised input validation for forms.
 * All methods return null on success, or a user-readable error message.
 */
public class ValidationUtil {

    /** Validates the product ID field. */
    public static String validateId(String id) {
        if (id == null || id.isBlank())       return "Product ID cannot be empty.";
        if (id.length() > 20)                 return "Product ID must be ≤ 20 characters.";
        if (!id.matches("[A-Za-z0-9_\\-]+")) return "Product ID may only contain letters, digits, _ or -.";
        return null;
    }

    /** Validates the product name field. */
    public static String validateName(String name) {
        if (name == null || name.isBlank()) return "Product name cannot be empty.";
        if (name.length() > 100)            return "Product name must be ≤ 100 characters.";
        return null;
    }

    /** Validates the category field. */
    public static String validateCategory(String category) {
        if (category == null || category.isBlank()) return "Category cannot be empty.";
        return null;
    }

    /** Validates the quantity string – must be a non-negative integer. */
    public static String validateQuantity(String quantityStr) {
        if (quantityStr == null || quantityStr.isBlank()) return "Quantity cannot be empty.";
        try {
            int qty = Integer.parseInt(quantityStr.trim());
            if (qty < 0) return "Quantity cannot be negative.";
        } catch (NumberFormatException e) {
            return "Quantity must be a whole number.";
        }
        return null;
    }

    /** Validates the price string – must be a non-negative decimal. */
    public static String validatePrice(String priceStr) {
        if (priceStr == null || priceStr.isBlank()) return "Price cannot be empty.";
        try {
            double price = Double.parseDouble(priceStr.trim());
            if (price < 0) return "Price cannot be negative.";
        } catch (NumberFormatException e) {
            return "Price must be a valid number (e.g. 9.99).";
        }
        return null;
    }

    /** Aggregates all field validations – returns first error found, or null. */
    public static String validateAll(String id, String name, String category,
                                     String quantity, String price) {
        String err;
        if ((err = validateId(id))           != null) return err;
        if ((err = validateName(name))       != null) return err;
        if ((err = validateCategory(category))!= null) return err;
        if ((err = validateQuantity(quantity))!= null) return err;
        if ((err = validatePrice(price))     != null) return err;
        return null;
    }
}
