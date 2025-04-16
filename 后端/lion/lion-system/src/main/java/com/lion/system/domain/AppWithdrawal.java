package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Date;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 提现表
 * </p>
 *
 * @author qinjinjin
 * @since 2023-11-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_withdrawal")
public class AppWithdrawal implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户的id
     */
    private Integer userId;

    /**
     * 提现金额
     */
    private Integer money;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 状态，0待提现、1已提现
     */
    private Integer status;

    /**
     * 支付宝名字
     */
    private String name;

    /**
     * 支付宝账号
     */
    private String phone;

    @TableField(exist = false)
    private String nickname;

    @TableField(exist = false)
    private String photo;

    @TableField(exist = false)
    private Double realMoney;

}
