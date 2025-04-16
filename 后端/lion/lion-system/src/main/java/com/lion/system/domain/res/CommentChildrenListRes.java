package com.lion.system.domain.res;

import lombok.Data;

@Data
public class CommentChildrenListRes {

    private String nickname;

    private String photo;

    private String content;

    private String toUsername;

    private Integer id;

    private boolean seller = false;

}
