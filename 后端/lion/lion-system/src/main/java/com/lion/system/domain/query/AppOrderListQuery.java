package com.lion.system.domain.query;


import com.lion.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AppOrderListQuery extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 购买方用户的id
     */
    private Integer buyId;

    /**
     * 卖家用户的id
     */
    private String saleId;

    /**
     * 闲置物品名字
     */
    private String name;

    /**
     * 支付状态 0未支付、1已支付
     */
    private String payStatus;


}
