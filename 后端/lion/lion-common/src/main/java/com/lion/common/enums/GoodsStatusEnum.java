package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum GoodsStatusEnum {
    /**
     * 正常
     */
    NORMAL(0, "在售"),

    /**
     * 已售
     */
    SALED(1, "已售"),

    /**
     * 下架
     */
    UNSALE(2, "下架"),

    /**
     * 删除
     */
    DELETE(3, "删除"),

    ;
    private final Integer code;
    private final String text;

    GoodsStatusEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static GoodsStatusEnum codeOf(Integer code) {
        GoodsStatusEnum[] enumConstants = GoodsStatusEnum.class.getEnumConstants();
        for (GoodsStatusEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static GoodsStatusEnum textOf(String text) {
        GoodsStatusEnum[] enumConstants = GoodsStatusEnum.class.getEnumConstants();
        for (GoodsStatusEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}