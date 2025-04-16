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
 * 寻人寻物
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_module_find")
public class AppModuleFind implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户的id
     */
    private Integer userId;

    /**
     * 地点
     */
    private String place;

    /**
     * 描述
     */
    private String content;

    /**
     * 图片视频组，中间用逗号隔开
     */
    private String picture;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 审核状态
     */
    private Integer examineStatus;

    @TableField(exist = false)
    private String nickname;

    @TableField(exist = false)
    private String photo;


}
