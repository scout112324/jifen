package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum LevelEnum {

    /**
     * 兼职
     */
    zero(0, "一级"),

    /**
     * 房屋转让
     */
    one(1, "二级"),

    ;
    private final Integer code;
    private final String text;

    LevelEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static LevelEnum codeOf(Integer code) {
        LevelEnum[] enumConstants = LevelEnum.class.getEnumConstants();
        for (LevelEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static LevelEnum textOf(String text) {
        LevelEnum[] enumConstants = LevelEnum.class.getEnumConstants();
        for (LevelEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}