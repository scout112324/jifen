package com.lion.system.websocket;

import lombok.Data;

@Data
public class AcceptMessageContent {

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
     * 接收方用户的id
     */
    private Integer acceptUserId;

}
