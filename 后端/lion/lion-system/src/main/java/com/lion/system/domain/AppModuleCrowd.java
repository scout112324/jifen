package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.util.Date;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 附近社群
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_module_crowd")
public class AppModuleCrowd implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 图片
     */
    private String url;

    /**
     * 标题
     */
    private String title;

    /**
     * 介绍
     */
    private String introduce;

    /**
     * 人数
     */
    private Integer total;

    /**
     * 二维码地址
     */
    private String qrCode;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 是否首页展示 0展示 1不展示
     */
    private Integer isShow;

    /**
     * 社区地点
     */
    private String place;


}
