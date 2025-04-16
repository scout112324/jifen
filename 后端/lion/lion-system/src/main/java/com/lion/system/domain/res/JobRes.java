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
public class JobRes implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String photo;

    private String nickname;

    private String price;

    private String place;

    private String title;

    private String label;

    private String wx;

    private String phone;

    private String jobContent;

    private String priceContent;

    private String timeContent;

    private String needContent;

    private String detailsPlace;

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
