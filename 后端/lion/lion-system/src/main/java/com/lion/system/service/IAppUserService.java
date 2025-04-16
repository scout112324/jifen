package com.lion.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lion.system.domain.AppUser;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author qinjinjin
 * @since 2023-10-18
 */
public interface IAppUserService extends IService<AppUser> {

    AppUser getUserByOpenId(String openId);

    AppUser getUserByUserId(Integer userId);

    String login(String code);

    void update(String nickname, String photo, String openId);

    void sendMessage(String openId, String content);
}
