package com.lion.system.websocket;

import lombok.Data;

@Data
public class SendMessageContent {

    /**
     * 消息的类型
     * 0文本1图片
     */
    private Integer type;

    /**
     * 消息的内容
     */
    private String msg;

    /**
     * 发送方用户的id
     */
    private Integer sendUserId;

    /**
     * 时间
     */
    private String time;

}
