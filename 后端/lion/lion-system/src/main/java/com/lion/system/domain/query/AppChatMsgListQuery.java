package com.lion.system.domain.query;


import com.lion.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AppChatMsgListQuery extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 发送方用户的id
     */
    private Integer sendId;

    /**
     * 接收方用户的id
     */
    private String acceptId;

    /**
     * 聊天内容
     */
    private String content;


}
