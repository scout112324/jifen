package com.lion.web.controller.web;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.BaseController;
import com.lion.common.core.page.TableDataInfo;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.query.AppUserListQuery;
import com.lion.system.service.IAppUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 图标控制
 */
@RestController
@RequestMapping("/web/user")
public class AppUserController extends BaseController {

    @Resource
    private IAppUserService appUserService;

    /**
     * 获取用户表
     */
    @GetMapping("/list")
    public TableDataInfo list(AppUserListQuery appUserListQuery) {
        startPage();
        QueryWrapper<AppUser> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(appUserListQuery.getNickname())) {
            queryWrapper.like("nickname", appUserListQuery.getNickname());
        }
        if (!StringUtils.isEmpty(appUserListQuery.getOpenId())) {
            queryWrapper.like("openId", appUserListQuery.getOpenId());
        }
        if (appUserListQuery.getId() != null) {
            queryWrapper.eq("id", appUserListQuery.getId());
        }
        if (StringUtils.isNotEmpty(appUserListQuery.getPlace())) {
            queryWrapper.like("place", appUserListQuery.getPlace());
        }
        queryWrapper.orderByDesc("create_time");
        List<AppUser> list = appUserService.list(queryWrapper);
        return getDataTable(list);
    }

}
