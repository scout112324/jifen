package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum ButtontatusEnum {
    /**
     * 无用
     */
    unUsed(0, "无用"),
    /**
     * 退款
     */
    refund(1, "退款"),

    /**
     * 退款中
     */
    refunding(2, "退款中"),

    /**
     * 已拒绝
     */
    refused (3, "已拒绝"),


    ;
    private final Integer code;
    private final String text;

    ButtontatusEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static ButtontatusEnum codeOf(Integer code) {
        ButtontatusEnum[] enumConstants = ButtontatusEnum.class.getEnumConstants();
        for (ButtontatusEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static ButtontatusEnum textOf(String text) {
        ButtontatusEnum[] enumConstants = ButtontatusEnum.class.getEnumConstants();
        for (ButtontatusEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}