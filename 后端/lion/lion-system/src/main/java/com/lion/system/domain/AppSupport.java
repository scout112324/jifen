package com.lion.system.domain;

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
 * 点赞表
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_support")
public class AppSupport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 点赞的id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 点赞的类型：0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运
     */
    private Integer type;

    /**
     * 点赞的模块的id
     */
    private Integer moduleId;

    /**
     * 点赞的用户的id
     */
    private Integer userId;

    /**
     * 创建时间
     */
    private Date createTime;


}
