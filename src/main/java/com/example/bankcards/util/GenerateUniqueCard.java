package com.example.bankcards.util;

import java.security.SecureRandom;

public class GenerateUniqueCard {
    private static final SecureRandom random = new SecureRandom();

    public static String generateUniqueCard() {
        int length = 16;
        int[] digits = new int[length];

        digits[0] = random.nextInt(9)+1;

        for(int i = 1; i < length-1; i++){
            digits[i] = random.nextInt(10);
        }

        digits[length-1] = calculateLuhnCheckDigit(digits);

        StringBuilder cardNumber = new StringBuilder();
        for(int digit : digits){
            cardNumber.append(digit);
        }
        return cardNumber.toString();
    }

    private static int calculateLuhnCheckDigit(int[] digits) {
        int sum = 0;
        int length = digits.length;

        for (int i = length - 2; i >= 0; i--) {
            int digit = digits[i];
            if ((length - 2 - i) % 2 == 0) {
                digit *= 2;
                if (digit > 9) digit -= 9;
            }
            sum += digit;
        }

        int mod = sum % 10;
        return mod == 0 ? 0 : 10 - mod;
    }
}
