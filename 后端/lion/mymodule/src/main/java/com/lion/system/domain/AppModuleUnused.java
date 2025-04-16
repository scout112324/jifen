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
 * 闲置物品
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_module_unused")
public class AppModuleUnused implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户的id
     */
    private Integer userId;

    /**
     * 价格，单位是分
     */
    private Integer price;

    /**
     * 地点
     */
    private String place;

    /**
     * 内容
     */
    private String content;

    /**
     * 图片组，中间用逗号隔开
     */
    private String picture;

    /**
     * 是否首页展示，0展示，1不展示
     */
    private Integer isShow;

    /**
     * 状态，0在售，1已售，2下架，3删除
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;


}
