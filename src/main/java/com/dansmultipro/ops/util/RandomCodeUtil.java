package com.dansmultipro.ops.util;

import java.util.Random;

public class RandomCodeUtil {
    private static final String alphaNumeric = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public static String generate(int length){
        Random random = new Random();
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < length; i++) {
            stringBuilder.append(alphaNumeric.charAt(random.nextInt(alphaNumeric.length())));
        }
        return stringBuilder.toString();
    }
}
