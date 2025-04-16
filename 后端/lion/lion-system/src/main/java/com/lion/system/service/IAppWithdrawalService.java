package com.lion.system.service;

import com.lion.system.domain.AppWithdrawal;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.query.AppWithdrawalListQuery;

import java.util.List;

/**
 * <p>
 * 提现表 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-11-02
 */
public interface IAppWithdrawalService extends IService<AppWithdrawal> {

    List<AppWithdrawal> list(AppWithdrawalListQuery appWithdrawalListQuery);
}
