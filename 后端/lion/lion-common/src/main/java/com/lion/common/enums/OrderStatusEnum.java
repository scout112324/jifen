package com.lion.common.enums;

import lombok.Getter;

@Getter
public enum OrderStatusEnum {
    /**
     * 未支付
     */
    unPay(0, "未支付"),

    /**
     * 已支付
     */
    payD(1, "已支付"),

    /**
     * 待收货
     */
    waitDelivery (2, "待收货"),

    /**
     * 已收货
     */
    Deliveried (3, "已收货"),

    /**
     * 已退款
     */
    refund(4, "已退款"),


    ;
    private final Integer code;
    private final String text;

    OrderStatusEnum(Integer code, String text) {
        this.code = code;
        this.text = text;
    }

    public static OrderStatusEnum codeOf(Integer code) {
        OrderStatusEnum[] enumConstants = OrderStatusEnum.class.getEnumConstants();
        for (OrderStatusEnum t : enumConstants) {
            if (t.getCode().equals(code)) {
                return t;
            }
        }
        return null;
    }

    public static OrderStatusEnum textOf(String text) {
        OrderStatusEnum[] enumConstants = OrderStatusEnum.class.getEnumConstants();
        for (OrderStatusEnum t : enumConstants) {
            if (t.getText().equals(text)) {
                return t;
            }
        }
        return null;
    }

}