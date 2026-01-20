package com.example.bankcards.util;


import java.security.SecureRandom;



public class CardNumberGenerator {
    private static final SecureRandom random = new SecureRandom();
    private static final String VISA_PREFIX = "4";
    private static final int length = 16;

    private CardNumberGenerator() {
    }

    public static String generateCardNumber() {
        StringBuilder sb = new StringBuilder(VISA_PREFIX);

        for (int i = 1; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }


}
