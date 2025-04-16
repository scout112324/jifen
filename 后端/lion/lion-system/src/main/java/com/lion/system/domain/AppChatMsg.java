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
 * 聊天记录
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-30
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_chat_msg")
public class AppChatMsg implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 发送方用户的id
     */
    private Integer sendUserId;

    /**
     * 接收方用户的id
     */
    private Integer acceptUserId;

    /**
     * 消息的类型
     */
    private Integer type;

    /**
     * 发送的消息
     */
    private String msg;

    /**
     * 消息是否已读状态
     * 0：已读
     * 1：未签收
     */
    private Integer signFlag;

    /**
     * 发送请求的时间
     */
    private Date createTime;

    /**
     * 发送方与接收放都关联的消息
     */
    private String sendAndAcceptOpenId;

    /**
     * 发送方用户昵称
     */
    @TableField(exist = false)
    private String sendNickname;

    /**
     * 发送方用户头像
     */
    @TableField(exist = false)
    private String sendPhoto;

    /**
     * 发送方用户昵称
     */
    @TableField(exist = false)
    private String acceptNickname;

    /**
     * 接收方用户头像
     */
    @TableField(exist = false)
    private String acceptPhoto;

}
