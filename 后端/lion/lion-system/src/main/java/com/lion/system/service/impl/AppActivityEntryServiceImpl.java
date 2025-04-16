package com.lion.system.service.impl;

import com.lion.system.domain.AppActivityEntry;
import com.lion.system.mapper.AppActivityEntryMapper;
import com.lion.system.service.IAppActivityEntryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 活动报名情况的 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-27
 */
@Service
public class AppActivityEntryServiceImpl extends ServiceImpl<AppActivityEntryMapper, AppActivityEntry> implements IAppActivityEntryService {

}
