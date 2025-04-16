package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 综合服务模块信息
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_intserv")
public class AppIntserv implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 模块的名
     */
    private String name;

    /**
     * 模块的地址
     */
    private String url;

    /**
     * 模块的排序
     */
    private Integer iconSort;

    /**
     * 跳转到页面
     */
    private String iconTo;


}
