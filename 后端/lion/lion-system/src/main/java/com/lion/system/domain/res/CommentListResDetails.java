package com.lion.system.domain.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentListResDetails {

    private Integer count;

    private String nickname;

    private String photo;

    private String content;

    private String place;

    private Integer id;

    private boolean seller = false;

}
