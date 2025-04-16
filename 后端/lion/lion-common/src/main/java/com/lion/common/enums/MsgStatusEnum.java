package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum MsgStatusEnum {

    /**
     * 已读
     */
    read(0, "已读"),

    /**
     * 未读
     */
    unRead(1, "未读"),



    ;
    private final Integer code;
    private final String text;

    MsgStatusEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static MsgStatusEnum codeOf(Integer code) {
        MsgStatusEnum[] enumConstants = MsgStatusEnum.class.getEnumConstants();
        for (MsgStatusEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static MsgStatusEnum textOf(String text) {
        MsgStatusEnum[] enumConstants = MsgStatusEnum.class.getEnumConstants();
        for (MsgStatusEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}