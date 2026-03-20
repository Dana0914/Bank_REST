package com.example.bankcards.util;



public class CardMaskUtil {
    public static String mask(String cardNumber) {
        String cleanNumber = cardNumber.replaceAll("[\\s-]", "");
        if (!cleanNumber.matches("\\d{8,19}")) {
            throw new IllegalArgumentException("Invalid card number format");
        }
        String maskedPart = "*".repeat(cleanNumber.length() - 4);
        return maskedPart + cleanNumber.substring(cleanNumber.length() - 4);
    }

}

