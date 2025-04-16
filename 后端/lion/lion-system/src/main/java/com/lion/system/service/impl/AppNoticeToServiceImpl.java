package com.lion.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lion.system.domain.AppNotice;
import com.lion.system.domain.AppNoticeTo;
import com.lion.system.mapper.AppNoticeMapper;
import com.lion.system.mapper.AppNoticeToMapper;
import com.lion.system.service.IAppNoticeService;
import com.lion.system.service.IAppNoticeToService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 公告 服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-16
 */
@Service
public class AppNoticeToServiceImpl extends ServiceImpl<AppNoticeToMapper, AppNoticeTo> implements IAppNoticeToService {

}
