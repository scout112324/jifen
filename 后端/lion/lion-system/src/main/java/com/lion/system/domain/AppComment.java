package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import java.util.Date;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 评论
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_comment")
public class AppComment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 类型：0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运
     */
    private Integer type;

    /**
     * 模块的id
     */
    private Integer moduleId;

    /**
     * 评论的用户的id
     */
    private Integer userId;

    /**
     * 评论的内容
     */
    private String content;

    /**
     * 评论的等级，0代表一级评论，1代表二级评论
     */
    private Integer level;

    /**
     * 评论的用户的评论的用户id，当level为1时，有效。但是也可能为空
     */
    private Integer toUserId;

    /**
     * 评论的用户的评论的评论id，当level为1时，有效。但是也可能为空
     */
    private Integer toCommentId;

    /**
     * 评论的用户的评论的父id，当level为1时，父id的level为0
     */
    private Integer parentId;

    /**
     * 评论的时间
     */
    private Date createTime;


}
