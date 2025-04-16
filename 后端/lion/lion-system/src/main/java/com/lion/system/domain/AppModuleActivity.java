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
 * 报名活动
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_module_activity")
public class AppModuleActivity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户的id
     */
    private Integer userId;

    /**
     * 报名开始时间
     */
    private String startTime;

    /**
     * 报名结束时间
     */
    private String endTime;

    /**
     * 地点
     */
    private String place;

    /**
     * 活动地点
     */
    private String detailsPlace;

    /**
     * 限制人数
     */
    private Integer limitPeople;

    /**
     * 活动详情
     */
    private String content;

    /**
     * 标题
     */
    private String title;

    /**
     * 图片组，中间用逗号隔开
     */
    private String picture;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 0上架、1下架
     */
    private Integer status;

    /**
     * 审核状态
     */
    private Integer examineStatus;

    @TableField(exist = false)
    private String nickname;

    @TableField(exist = false)
    private String photo;

}
