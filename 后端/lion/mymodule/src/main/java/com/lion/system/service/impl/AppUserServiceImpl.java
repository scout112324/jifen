package com.lion.system.service.impl;

import com.lion.system.domain.AppUser;
import com.lion.system.mapper.AppUserMapper;
import com.lion.system.service.IAppUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-18
 */
@Service
public class AppUserServiceImpl extends ServiceImpl<AppUserMapper, AppUser> implements IAppUserService {

}
