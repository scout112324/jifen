package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum SelectTypeEnum {

    /**
     * 全部
     */
    all(0, "全部"),

    /**
     * 收藏的
     */
    star(1, "收藏的"),

    /**
     * 点赞的
     */
    support(2, "点赞的"),

    /**
     * 我的发布
     */
    myPublic(3, "我的发布"),

    /**
     * 活动
     */
    activity(4, "活动"),

    ;
    private final Integer code;
    private final String text;

    SelectTypeEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static SelectTypeEnum codeOf(Integer code) {
        SelectTypeEnum[] enumConstants = SelectTypeEnum.class.getEnumConstants();
        for (SelectTypeEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static SelectTypeEnum textOf(String text) {
        SelectTypeEnum[] enumConstants = SelectTypeEnum.class.getEnumConstants();
        for (SelectTypeEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}