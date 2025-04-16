package com.lion.system.service.impl;

import com.lion.system.domain.AppWithdrawal;
import com.lion.system.domain.query.AppWithdrawalListQuery;
import com.lion.system.mapper.AppWithdrawalMapper;
import com.lion.system.service.IAppWithdrawalService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 提现表 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-11-02
 */
@Service
public class AppWithdrawalServiceImpl extends ServiceImpl<AppWithdrawalMapper, AppWithdrawal> implements IAppWithdrawalService {

    @Resource
    private AppWithdrawalMapper appWithdrawalMapper;

    @Override
    public List<AppWithdrawal> list(AppWithdrawalListQuery appWithdrawalListQuery) {
        return appWithdrawalMapper.list(appWithdrawalListQuery);
    }
}
