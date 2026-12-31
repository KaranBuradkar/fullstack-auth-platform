package com.authplatform.backend.phone.util;

public final class PhoneNumberUtil {

    private PhoneNumberUtil() {}

    public static String normalizeIndianNumber(String phoneNumber) {

        if (phoneNumber == null) {
            throw new IllegalArgumentException("Phone number is required");
        }

        String number = phoneNumber.replaceAll("[\\s()-]", "");

        if (number.startsWith("+91")) {
            number = number.substring(3);
        } else if (number.startsWith("91") && number.length() == 12) {
            number = number.substring(2);
        }

        if (!number.matches("[6-9]\\d{9}")) {
            throw new IllegalArgumentException("Invalid Indian phone number");
        }

        return "+91" + number;
    }
}