package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum ModuleTypeEnum {

    /**
     * 兼职
     */
    job(0, "兼职"),

    /**
     * 房屋转让
     */
    house(1, "房屋转让"),

    /**
     * 寻人寻物
     */
    find(2, "寻人寻物"),

    /**
     * 闲置交易
     */
    unused(3, "闲置交易"),

    /**
     * 同城活动
     */
    activity(4, "同城活动"),

    /**
     * 大件清运
     */
    big(5, "大件清运"),

    /**
     * 咨询
     */
    article(6, "咨询"),

    ;
    private final Integer code;
    private final String text;

    ModuleTypeEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static ModuleTypeEnum codeOf(Integer code) {
        ModuleTypeEnum[] enumConstants = ModuleTypeEnum.class.getEnumConstants();
        for (ModuleTypeEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static ModuleTypeEnum textOf(String text) {
        ModuleTypeEnum[] enumConstants = ModuleTypeEnum.class.getEnumConstants();
        for (ModuleTypeEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}