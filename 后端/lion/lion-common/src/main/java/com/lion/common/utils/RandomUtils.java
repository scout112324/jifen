package com.lion.common.utils;

import java.util.Random;

public class RandomUtils {

    public static String getRandom() {
        Random random = new Random();
        int i = random.nextInt(9000) + 1000;
        return System.currentTimeMillis() + "" + i;
    }

    public static void main(String[] args) {
        System.out.println(getRandom());
    }

}
