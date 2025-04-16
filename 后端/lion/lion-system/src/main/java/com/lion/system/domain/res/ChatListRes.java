package com.lion.system.domain.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatListRes implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 对方头像
     */
    private String sendPhoto;

    /**
     * 对方昵称
     */
    private String sendNickname;

    /**
     * 自己头像
     */
    private String myPhoto;

    /**
     * 自己昵称
     */
    private String myNickname;

    /**
     * 时间
     */
    private String time;

    /**
     * 消息
     */
    private String msg;

    /**
     * 消息类型
     */
    private Integer type;

    /**
     * 对方用户的id
     */
    private Integer sendUserId;

    /**
     * 自己的用户的id
     */
    private Integer myUserId;

    /**
     * 消息属于
     * 0对方发的，1自己发的
     */
    private Integer sendType;

}
