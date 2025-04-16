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
 * 大件清运
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_module_big")
public class AppModuleBig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户的id
     */
    private Integer userId;

    /**
     * 内容
     */
    private String content;

    /**
     * 图片视频组
     */
    private String picture;

    /**
     * 地点
     */
    private String place;

    /**
     * 详细地址
     */
    private String detailsPlace;

    /**
     * 上门时间
     */
    private String goTime;

    /**
     * 价格
     */
    private String price;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 审核状态
     */
    private Integer examineStatus;

    @TableField(exist = false)
    private String nickname;

    @TableField(exist = false)
    private String photo;

}
