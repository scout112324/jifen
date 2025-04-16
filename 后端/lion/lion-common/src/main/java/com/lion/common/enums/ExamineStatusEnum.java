package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum ExamineStatusEnum {

    /**
     * 待审核
     */
    wait(0, "待审核"),

    /**
     * 审核通过
     */
    passed(1, "审核通过"),

    /**
     * 审核不通过
     */
    unPass(2, "审核不通过"),


    ;
    private final Integer code;
    private final String text;

    ExamineStatusEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static ExamineStatusEnum codeOf(Integer code) {
        ExamineStatusEnum[] enumConstants = ExamineStatusEnum.class.getEnumConstants();
        for (ExamineStatusEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static ExamineStatusEnum textOf(String text) {
        ExamineStatusEnum[] enumConstants = ExamineStatusEnum.class.getEnumConstants();
        for (ExamineStatusEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}