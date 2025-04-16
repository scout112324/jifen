package com.lion.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppOrder;
import com.lion.system.domain.query.AppOrderListQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-31
 */
public interface AppOrderMapper extends BaseMapper<AppOrder> {

    List<AppOrder> list(AppOrderListQuery appOrderListQuery);

    List<AppModuleUnused> orderList(@Param("search") String search, @Param("type") Integer type, @Param("userId") Integer userId);

    List<AppModuleUnused> saleOrderList(@Param("search") String search, @Param("userId") Integer userId);
}
