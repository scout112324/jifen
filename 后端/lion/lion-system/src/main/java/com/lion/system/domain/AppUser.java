package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_user")
public class AppUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户的id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 头像
     */
    private String photo;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 是否已删除、0正常1已删除
     */
    private Integer isDelete;

    private String openId;

    /**
     * 地点
     */
    private String place;

    /**
     * 钱包金额
     */
    private Integer money;

    /**
     * 可提现金额
     */
    private Integer useMoney;

    /**
     * 活跃时间
     */
    private Date activityTime;

    /**
     * 真实钱包金额
     */
    @TableField(exist = false)
    private Double realMoney;

    /**
     * 真实可提现金额
     */
    @TableField(exist = false)
    private Double realUseMoney;

    /**
     * 姓名
     */
    @TableField(exist = false)
    private String name;

    /**
     * 真实可提现金额
     */
    @TableField(exist = false)
    private String zfb;


}
