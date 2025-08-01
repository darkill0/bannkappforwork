package com.example.bankcards.util;

public  class MaskCardNumber {

    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            throw new IllegalArgumentException("Номер карты слишком короткий");
        }
        String lastDigits = cardNumber.substring(cardNumber.length()-4);
        String firstDigits = cardNumber.substring(0, cardNumber.length()-4);
        firstDigits = firstDigits.replaceAll(".","*");
        String maskedCardNumber = firstDigits + lastDigits;
        return maskedCardNumber;
    };
}
