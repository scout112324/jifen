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
public class BigRes implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String photo;

    private String nickname;

    private String place;

    private String content;

    private String picture;

    private String phone;

    private String detailsPlace;

    private String goTime;

    private String price;

    /**
     * 是否点赞
     */
    private boolean isSupport;

    /**
     * 是否收藏
     */
    private boolean isStar;

    /**
     * 点赞的数量
     */
    private Integer supportCount;

    /**
     * 收藏的数量
     */
    private Integer starCount;

    /**
     * 评论的数量
     */
    private Integer commentCount;

    /**
     * 分享的数量
     */
    private Integer giveCount;

}
