package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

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
     * 发送的消息
     */
    private String msg;

    /**
     * 消息是否已读状态
0：已读
1：未签收

     */
    private Integer signFlag;

    /**
     * 发送请求的时间
     */
    private LocalDateTime createTime;


}
