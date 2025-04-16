package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Date;

import lombok.*;
import lombok.experimental.Accessors;

/**
 * <p>
 * 订单
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-31
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_order")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    /**
     * 闲置物品的Id
     */
    private Integer unusedId;

    /**
     * 订单状态、0未支付、1已支付、2待收货、3已收货、4已退款
     */
    private Integer payStatus;

    /**
     * 按钮状态 1退款、2退款中、3已拒绝
     */
    private Integer buttonStatus;

    /**
     * 订单的id
     */
    private String orderId;

    /**
     * 收货地址姓名
     */
    private String placeName;

    /**
     * 收货地址电话
     */
    private String placePhone;

    /**
     * 收货地址地区
     */
    private String placeArea;

    /**
     * 收货地址详细地址
     */
    private String placeDetails;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 支付时间
     */
    private Date payTime;

    /**
     * 买家是否显示小红点
     * 0显示，1不显示
     */
    private Integer buyShow;

    /**
     * 卖家是否显示小红点
     * 0显示，1不显示
     */
    private Integer saleShow;

    /**
     * 买方用户的昵称
     */
    @TableField(exist = false)
    private String nickName;

    /**
     * 买方用户的头像
     */
    @TableField(exist = false)
    private String photo;

    /**
     * 闲置内容
     */
    @TableField(exist = false)
    private String content;

    /**
     * 卖方用户的id
     */
    @TableField(exist = false)
    private String saleid;

    /**
     * 卖方用户的id
     */
    @TableField(exist = false)
    private String saleNickName;

    /**
     * 卖方用户的id
     */
    @TableField(exist = false)
    private String salePhoto;

}
