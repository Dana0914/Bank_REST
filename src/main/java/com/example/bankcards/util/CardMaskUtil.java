package com.example.bankcards.util;


import com.example.bankcards.exception.BadRequestException;



public class CardMaskUtil {
    private CardMaskUtil() {

    }

    public static String mask(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            throw new BadRequestException("Invalid card number");
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

}

