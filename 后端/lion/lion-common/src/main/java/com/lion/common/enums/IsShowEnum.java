package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum IsShowEnum {
    /**
     * 展示
     */
    SHOW(0, "展示"),

    /**
     * 不展示
     */
    NOSHOW(1, "不展示"),

    ;
    private final Integer code;
    private final String text;

    IsShowEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static IsShowEnum codeOf(Integer code) {
        IsShowEnum[] enumConstants = IsShowEnum.class.getEnumConstants();
        for (IsShowEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static IsShowEnum textOf(String text) {
        IsShowEnum[] enumConstants = IsShowEnum.class.getEnumConstants();
        for (IsShowEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}