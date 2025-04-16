package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 意见反馈表
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_advice")
public class AppAdvice implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 问题分类
     */
    private String type;

    /**
     * 详细描述
     */
    private String content;

    /**
     * 图片视频组、中间用逗号隔开
     */
    private String picture;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 用户的id
     */
    private Integer userId;


}
