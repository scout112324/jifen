package com.lion.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Date;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 综合服务
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_module_intserv")
public class AppModuleIntserv implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 头像
     */
    private String photo;

    /**
     * 名字
     */
    private String name;

    /**
     * 经营范围
     */
    private String content;

    /**
     * 联系方式
     */
    private String phone;

    /**
     * 联系地址
     */
    private String detailsPlace;

    /**
     * 综合服务的id
     */
    private Integer intservId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 模块名称
     */
    @TableField(exist = false)
    private String moduleName;

}
