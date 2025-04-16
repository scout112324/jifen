package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum MsgTypeEnum {

    /**
     * 文本
     */
    text(0, "文本"),

    /**
     * 图片
     */
    picture(1, "图片"),


    ;
    private final Integer code;
    private final String msg;

    MsgTypeEnum(Integer code, String text) {
        this.code = code;
        this.msg = text;
    }

    public static MsgTypeEnum codeOf(Integer code) {
        MsgTypeEnum[] enumConstants = MsgTypeEnum.class.getEnumConstants();
        for (MsgTypeEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static MsgTypeEnum textOf(String text) {
        MsgTypeEnum[] enumConstants = MsgTypeEnum.class.getEnumConstants();
        for (MsgTypeEnum t : enumConstants) {
            if (t.getMsg().equals(text)) {
                return t;
            }
        }
        return null;
    }

}