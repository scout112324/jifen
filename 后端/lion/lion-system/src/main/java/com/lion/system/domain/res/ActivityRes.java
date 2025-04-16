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
public class ActivityRes implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String photo;

    private String nickname;

    private String place;

    private String content;

    private String title;

    private String picture;

    private String detailsPlace;

    private String startTime;

    private String endTime;

    private Integer limitPeople;

    private Integer hasPeople;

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

    /**
     * 是否报名
     */
    private Boolean entry;

}
