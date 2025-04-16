package com.lion.system.domain.res;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeUnusedRes implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String photo;

    private String nickname;

    private Double price;

    private String place;

    private String content;

    private String createTime;

    private Integer payStatus;

    private Integer userId;

    /**
     * 图片组，中间用逗号隔开
     */
    private String picture;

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
     * 交易方式、0线上、1线下
     */
    private Integer saleType;

    /**
     * 手机号
     */
    private String phone;

    private Double realPrice;

    private String orderId;

    private Integer buttonStatus = 1;

    /**
     * 是否展示小红点
     */
    private boolean showMsg;
}
