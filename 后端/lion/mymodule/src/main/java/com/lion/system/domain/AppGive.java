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
 * 分享
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("app_give")
public class AppGive implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 类型：0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运
     */
    private Integer type;

    /**
     * 模块的id
     */
    private Integer moduleId;

    /**
     * 分享的数量
     */
    private Integer giveCount;


}
