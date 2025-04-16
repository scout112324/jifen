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
public class MsgListRes implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 对方的用户的id
     */
    private Integer userId;

    /**
     * 头像
     */
    private String photo;

    /**
     * 昵称
     */
    private String nickname;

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
     * 未读详细的数量
     */
    private Integer unReadCount;

}
