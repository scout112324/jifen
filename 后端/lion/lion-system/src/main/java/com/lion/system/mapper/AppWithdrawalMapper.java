package com.lion.system.mapper;

import com.lion.system.domain.AppWithdrawal;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lion.system.domain.query.AppWithdrawalListQuery;

import java.util.List;

/**
 * <p>
 * 提现表 Mapper 接口
 * </p>
 *
 * @author qinjinjin
 * @since 2023-11-02
 */
public interface AppWithdrawalMapper extends BaseMapper<AppWithdrawal> {

    List<AppWithdrawal> list(AppWithdrawalListQuery appWithdrawalListQuery);
}
