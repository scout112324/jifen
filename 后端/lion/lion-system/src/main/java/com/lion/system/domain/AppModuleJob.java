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
 * 兼职
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_module_job")
public class AppModuleJob implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 标题
     */
    private String title;

    /**
     * 标签，中间用逗号隔开
     */
    private String label;

    /**
     * 地点
     */
    private String place;

    /**
     * 用户的id
     */
    private Integer userId;

    /**
     * 薪资
     */
    private String price;

    /**
     * 微信号
     */
    private String wx;

    /**
     * 电话号
     */
    private String phone;

    /**
     * 状态0已发布、1未发布
     */
    private Integer status;

    /**
     * 工作内容
     */
    private String jobContent;

    /**
     * 薪资待遇
     */
    private String priceContent;

    /**
     * 工作时间
     */
    private String timeContent;

    /**
     * 工作要求
     */
    private String needContent;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 详细地址
     */
    private String detailsPlace;

    @TableField(exist = false)
    private String nickname;

    @TableField(exist = false)
    private String photo;

}
