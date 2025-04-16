package com.lion.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import com.lion.common.enums.GoodsStatusEnum;
import com.lion.common.enums.ModuleTypeEnum;
import com.lion.common.enums.SelectTypeEnum;
import com.lion.common.utils.PageUtils;
import com.lion.common.utils.StringUtils;
import com.lion.common.utils.bean.BeanUtils;
import com.lion.system.domain.*;
import com.lion.system.domain.res.ActivityRes;
import com.lion.system.domain.res.HomeUnusedRes;
import com.lion.system.service.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MyServiceImpl implements IMyService {

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    @Resource
    private IAppModuleJobService appModuleJobService;

    @Resource
    private IAppModuleHouseService appModuleHouseService;

    @Resource
    private IAppModuleActivityService appModuleActivityService;

    @Resource
    private IAppModuleFindService appModuleFindService;

    @Resource
    private IAppModuleBigService appModuleBigService;

    @Resource
    private IAppModuleArticleService appModuleArticleService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppOrderService appOrderService;

    @Resource
    private IAppStarService appStarService;

    @Resource
    private IAppSupportService appSupportService;

    @Resource
    private IAppCommentService appCommentService;

    @Resource
    private IAppGiveService appGiveService;

    /**
     * 获取收藏列表 0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运，6、咨询
     *
     * @param type     类型
     * @param pageNum  第几页
     * @param pageSize 每页大小
     * @return 返回点赞的列表
     */
    @Override
    public Object getStartList(Integer type, Integer pageNum, Integer pageSize, String openId) {
        if (type.equals(100)) {
            return getStartAll(openId, pageNum, pageSize);
        }
        // 根据每种类型查询数据库
        Object res = null;
        switch (type) {
            case 0:
                res = appModuleJobService.list(openId, null, pageNum, pageSize, SelectTypeEnum.star.getCode());
                break;
            case 1:
                res = appModuleHouseService.list(openId, null, pageNum, pageSize, SelectTypeEnum.star.getCode());
                break;
            case 2:
                res = appModuleFindService.list(openId, null, pageNum, pageSize, SelectTypeEnum.star.getCode());
                break;
            case 3:
                res = appModuleUnusedService.homeList(openId, null, pageNum, pageSize, false, SelectTypeEnum.star.getCode(), false);
                break;
            case 4:
                res = appModuleActivityService.list(openId, null, pageNum, pageSize, SelectTypeEnum.star.getCode());
                break;
            case 5:
                res = appModuleBigService.list(openId, null, pageNum, pageSize, SelectTypeEnum.star.getCode());
                break;
            case 6:
                res = appModuleArticleService.list(openId, null, pageNum, pageSize, SelectTypeEnum.star.getCode());
                break;

        }
        return res;
    }

    public Object getStartAll(String openId, Integer pageNum, Integer pageSize) {
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 兼职的id列表加时间
        QueryWrapper<AppStar> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userByOpenId.getId());
        queryWrapper.orderByDesc("create_time");
        PageHelper.startPage(pageNum, pageSize);
        List<AppStar> list = appStarService.list(queryWrapper);
        List<Map<Integer, Object>> res = new ArrayList<>();
        for (AppStar appStar : list) {
            Object detailsByTypeAndModuleId = getDetailsByTypeAndModuleId(appStar.getType(), appStar.getModuleId());
            if (detailsByTypeAndModuleId != null) {
                Map<Integer, Object> resMap = new HashMap<>();
                resMap.put(appStar.getType(), detailsByTypeAndModuleId);
                res.add(resMap);
            }
        }
        return res;
    }

    public Object getDetailsByTypeAndModuleId(Integer type, Integer id) {
        Object result = null;
        switch (type) {
            case 0:
                AppModuleJob appModuleJob = appModuleJobService.getById(id);
                if (appModuleJob != null) {
                    Integer userId = appModuleJob.getUserId();
                    AppUser appUser = appUserService.getById(userId);
                    appModuleJob.setNickname(appUser.getNickname());
                    appModuleJob.setPhoto(appUser.getPhoto());
                }
                result = appModuleJob;
                break;
            case 1:
                AppModuleHouse appModuleHouse = appModuleHouseService.getById(id);
                if (appModuleHouse != null) {
                    Integer userId = appModuleHouse.getUserId();
                    AppUser appUser = appUserService.getById(userId);
                    appModuleHouse.setNickname(appUser.getNickname());
                    appModuleHouse.setPhoto(appUser.getPhoto());
                }
                result = appModuleHouse;
                break;
            case 2:
                AppModuleFind appModuleFind = appModuleFindService.getById(id);
                if (appModuleFind != null) {
                    Integer userId = appModuleFind.getUserId();
                    AppUser appUser = appUserService.getById(userId);
                    appModuleFind.setNickname(appUser.getNickname());
                    appModuleFind.setPhoto(appUser.getPhoto());
                }
                result = appModuleFind;
                break;
            case 3:
                AppModuleUnused appModuleUnused = appModuleUnusedService.getById(id);
                HomeUnusedRes homeUnusedRes = null;
                if (appModuleUnused != null) {
                    Integer userId = appModuleUnused.getUserId();
                    AppUser appUser = appUserService.getById(userId);
                    appModuleUnused.setNickname(appUser.getNickname());
                    appModuleUnused.setRealPrice(appModuleUnused.getPrice() / 100.0);
                    appModuleUnused.setPhoto(appUser.getPhoto());
                    homeUnusedRes = new HomeUnusedRes();
                    BeanUtils.copyProperties(appModuleUnused, homeUnusedRes);
                    homeUnusedRes.setPrice(appModuleUnused.getPrice() / 100.0);
                }
                result = homeUnusedRes;
                break;
            case 4:
                AppModuleActivity appModuleActivity = appModuleActivityService.getById(id);
                if (appModuleActivity != null) {
                    Integer userId = appModuleActivity.getUserId();
                    AppUser appUser = appUserService.getById(userId);
                    appModuleActivity.setNickname(appUser.getNickname());
                    appModuleActivity.setPhoto(appUser.getPhoto());
                }
                result = appModuleActivity;
                break;
            case 5:
                AppModuleBig appModuleBig = appModuleBigService.getById(id);
                if (appModuleBig != null) {
                    Integer userId = appModuleBig.getUserId();
                    AppUser appUser = appUserService.getById(userId);
                    appModuleBig.setNickname(appUser.getNickname());
                    appModuleBig.setPhoto(appUser.getPhoto());
                }
                result = appModuleBig;
                break;
            case 6:
                result = appModuleArticleService.getById(id);
                break;
        }
        return result;
    }

    /**
     * 获取点赞列表 0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运，6、咨询
     *
     * @param type     类型
     * @param pageNum  第几页
     * @param pageSize 每页大小
     * @return 返回点赞的列表
     */
    @Override
    public Object getSupportList(Integer type, Integer pageNum, Integer pageSize, String openId) {
        if (type.equals(100)) {
            return getSupportAll(openId, pageNum, pageSize);
        }
        // 根据每种类型查询数据库
        Object res = null;
        switch (type) {
            case 0:
                res = appModuleJobService.list(openId, null, pageNum, pageSize, SelectTypeEnum.support.getCode());
                break;
            case 1:
                res = appModuleHouseService.list(openId, null, pageNum, pageSize, SelectTypeEnum.support.getCode());
                break;
            case 2:
                res = appModuleFindService.list(openId, null, pageNum, pageSize, SelectTypeEnum.support.getCode());
                break;
            case 3:
                res = appModuleUnusedService.homeList(openId, null, pageNum, pageSize, false, SelectTypeEnum.support.getCode(), false);
                break;
            case 4:
                res = appModuleActivityService.list(openId, null, pageNum, pageSize, SelectTypeEnum.support.getCode());
                break;
            case 5:
                res = appModuleBigService.list(openId, null, pageNum, pageSize, SelectTypeEnum.support.getCode());
                break;
            case 6:
                res = appModuleArticleService.list(openId, null, pageNum, pageSize, SelectTypeEnum.support.getCode());
                break;

        }
        return res;
    }

    public Object getSupportAll(String openId, Integer pageNum, Integer pageSize) {
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 兼职的id列表加时间
        QueryWrapper<AppSupport> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userByOpenId.getId());
        queryWrapper.orderByDesc("create_time");
        PageHelper.startPage(pageNum, pageSize);
        List<AppSupport> list = appSupportService.list(queryWrapper);
        List<Map<Integer, Object>> res = new ArrayList<>();
        for (AppSupport appStar : list) {
            Object detailsByTypeAndModuleId = getDetailsByTypeAndModuleId(appStar.getType(), appStar.getModuleId());
            if (detailsByTypeAndModuleId != null) {
                Map<Integer, Object> resMap = new HashMap<>();
                resMap.put(appStar.getType(), detailsByTypeAndModuleId);
                res.add(resMap);
            }
        }
        return res;
    }

    /**
     * 活动列表
     *
     * @param search   查询条件
     * @param isStart  是否已开始 0已开始，1未开始
     * @param pageNum  第几页
     * @param pageSize 页面大小
     * @param openId   openId
     * @return 活动列表
     */
    @Override
    public List<ActivityRes> activityList(String search, Integer isStart, Integer pageNum, Integer pageSize, String openId) {
        if (StringUtils.isNotEmpty(search)) {
            search = search + "&" + isStart;
        } else {
            search = "&" + isStart;
        }
        return appModuleActivityService.list(openId, search, pageNum, pageSize, SelectTypeEnum.activity.getCode());
    }

    /**
     * 我的发布的信息
     *
     * @param search   查询条件
     * @param type     0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运，6、咨询
     * @param pageNum  第几页
     * @param pageSize 页面大小
     * @param openId   小程序的openId
     * @return 发布的信息
     */
    @Override
    public Object myPublic(String search, Integer type, Integer pageNum, Integer pageSize, String openId) {
        if (type.equals(100)) {
            return myPublicAll(search, pageNum, pageSize, openId);
        }
        // 根据每种类型查询数据库
        Object res = null;
        switch (type) {
            case 0:
                res = appModuleJobService.list(openId, search, pageNum, pageSize, SelectTypeEnum.myPublic.getCode());
                break;
            case 1:
                res = appModuleHouseService.list(openId, search, pageNum, pageSize, SelectTypeEnum.myPublic.getCode());
                break;
            case 2:
                res = appModuleFindService.list(openId, search, pageNum, pageSize, SelectTypeEnum.myPublic.getCode());
                break;
            case 3:
                res = appModuleUnusedService.homeList(openId, search, pageNum, pageSize, false, SelectTypeEnum.myPublic.getCode(), false);
                break;
            case 4:
                res = appModuleActivityService.list(openId, search, pageNum, pageSize, SelectTypeEnum.myPublic.getCode());
                break;
            case 5:
                res = appModuleBigService.list(openId, search, pageNum, pageSize, SelectTypeEnum.myPublic.getCode());
                break;
        }
        return res;
    }

    public Object myPublicAll(String search, Integer pageNum, Integer pageSize, String openId) {
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);

        QueryWrapper<AppModuleJob> jobQueryWrapper = new QueryWrapper<>();
        jobQueryWrapper.eq("user_id", userByOpenId.getId());
        if (StringUtils.isNotEmpty(search))
            jobQueryWrapper.like("title", search);
        jobQueryWrapper.orderByDesc("create_time");
        List<AppModuleJob> jobList = appModuleJobService.list(jobQueryWrapper);

        QueryWrapper<AppModuleHouse> houseQueryWrapper = new QueryWrapper<>();
        houseQueryWrapper.eq("user_id", userByOpenId.getId());
        if (StringUtils.isNotEmpty(search))

            houseQueryWrapper.like("content", search);
        houseQueryWrapper.orderByDesc("create_time");
        List<AppModuleHouse> houseList = appModuleHouseService.list(houseQueryWrapper);

        QueryWrapper<AppModuleFind> findQueryWrapper = new QueryWrapper<>();
        findQueryWrapper.eq("user_id", userByOpenId.getId());
        if (StringUtils.isNotEmpty(search))
            findQueryWrapper.like("content", search);
        findQueryWrapper.orderByDesc("create_time");
        List<AppModuleFind> findList = appModuleFindService.list(findQueryWrapper);

        QueryWrapper<AppModuleUnused> unusedQueryWrapper = new QueryWrapper<>();
        unusedQueryWrapper.eq("user_id", userByOpenId.getId());
        unusedQueryWrapper.ne("status", GoodsStatusEnum.DELETE.getCode());
        if (StringUtils.isNotEmpty(search))
            unusedQueryWrapper.like("content", search);
        unusedQueryWrapper.orderByDesc("create_time");
        List<AppModuleUnused> unusedList = appModuleUnusedService.list(unusedQueryWrapper);
        for (AppModuleUnused appModuleUnused : unusedList) {
            QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("unused_id", appModuleUnused.getId());
            queryWrapper.orderByDesc("create_time");
            queryWrapper.last("LIMIT 1");
            AppOrder one = appOrderService.getOne(queryWrapper);
            if (one == null) {
                appModuleUnused.setPayStatus(0);
            } else {
                appModuleUnused.setPayStatus(one.getPayStatus());
            }
        }

        QueryWrapper<AppModuleActivity> activityQueryWrapper = new QueryWrapper<>();
        activityQueryWrapper.eq("user_id", userByOpenId.getId());
        if (StringUtils.isNotEmpty(search))
            activityQueryWrapper.like("title", search);
        activityQueryWrapper.orderByDesc("create_time");
        List<AppModuleActivity> activityList = appModuleActivityService.list(activityQueryWrapper);

        QueryWrapper<AppModuleBig> bigQueryWrapper = new QueryWrapper<>();
        bigQueryWrapper.eq("user_id", userByOpenId.getId());
        if (StringUtils.isNotEmpty(search))
            bigQueryWrapper.like("content", search);
        bigQueryWrapper.orderByDesc("create_time");
        List<AppModuleBig> bigList = appModuleBigService.list(bigQueryWrapper);

        List<Map<Integer, Object>> res = new ArrayList<>();

        List<Map<Integer, Object>> resAll = new ArrayList<>();
        for (AppModuleJob appModuleJob : jobList) {
            Map<Integer, Object> map = new HashMap<>();
            map.put(0, appModuleJob);
            resAll.add(map);
        }
        for (AppModuleHouse appModuleJob : houseList) {
            Map<Integer, Object> map = new HashMap<>();
            map.put(1, appModuleJob);
            resAll.add(map);
        }
        for (AppModuleFind appModuleJob : findList) {
            Map<Integer, Object> map = new HashMap<>();
            map.put(2, appModuleJob);
            resAll.add(map);
        }
        for (AppModuleUnused appModuleJob : unusedList) {
            Map<Integer, Object> map = new HashMap<>();
            HomeUnusedRes homeUnusedRes = new HomeUnusedRes();
            BeanUtils.copyProperties(appModuleJob, homeUnusedRes);
            homeUnusedRes.setPrice(appModuleJob.getPrice() / 100.0);
            homeUnusedRes.setRealPrice(appModuleJob.getPrice() / 100.0);
            map.put(3, homeUnusedRes);
            resAll.add(map);
        }
        for (AppModuleActivity appModuleJob : activityList) {
            Map<Integer, Object> map = new HashMap<>();
            map.put(4, appModuleJob);
            resAll.add(map);
        }
        for (AppModuleBig appModuleJob : bigList) {
            Map<Integer, Object> map = new HashMap<>();
            map.put(5, appModuleJob);
            resAll.add(map);
        }

        // 发布的总数量
        int sum = jobList.size() + houseList.size() + findList.size() + unusedList.size() + activityList.size() + bigList.size();
        // 开始的数
        int start = (pageNum - 1) * pageSize + 1;
        if (start > sum) {
            return new ArrayList<>();
        } else {
            while (res.size() < pageSize && start <= sum) {
                Map<Integer, Object> map = resAll.get(start - 1);
                start++;
                res.add(map);
            }
            return res;
        }
    }

    /***
     * 查询交易记录
     * @param search 查询条件
     * @param type 0、全部；1、待付款；2已付款；3、已卖出
     * @param pageNum  第几页
     * @param pageSize 页面大小
     * @param openId 用户的openId
     * @return 交易记录
     */
    @Override
    public Object order(String search, Integer type, Integer pageNum, Integer pageSize, String openId) {
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        PageUtils.startPage(pageNum, pageSize);
        List<AppModuleUnused> appModuleUnused;
        if (type != 3) {
            appModuleUnused = appOrderService.orderList(search, type, userByOpenId.getId());
        } else {
            appModuleUnused = appOrderService.saleOrderList(search, userByOpenId.getId());
        }
        // 返回的数据
        List<HomeUnusedRes> res = new ArrayList<>();

        for (AppModuleUnused moduleUnused : appModuleUnused) {
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String string = df.format(moduleUnused.getCreateTime());
            // 是否展示小红点
            boolean red = false;
            // 查询订单
            String orderId = moduleUnused.getOrderId();
            QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("order_id", orderId);
            AppOrder one = appOrderService.getOne(queryWrapper);
            if (type != 3) {
                Integer buyShow = one.getBuyShow();
                if (buyShow != null && buyShow.equals(0)) {
                    red = true;
                }
            } else {
                Integer saleShow = one.getSaleShow();
                if (saleShow != null && saleShow.equals(0)) {
                    red = true;
                }
            }
            // 查询发布人的信息
            AppUser userByUserId = appUserService.getUserByUserId(moduleUnused.getUserId());
            HomeUnusedRes build = HomeUnusedRes.builder()
                    .payStatus(moduleUnused.getPayStatus())
                    .commentCount(appCommentService.commentCount(ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .content(moduleUnused.getContent())
                    .giveCount(appGiveService.giveCount(ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .isStar(appStarService.isStar(userByOpenId.getId(), ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .isSupport(appSupportService.isSupport(userByOpenId.getId(), ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .nickname(userByUserId.getNickname())
                    .photo(userByUserId.getPhoto())
                    .picture(moduleUnused.getPicture())
                    .place(moduleUnused.getPlace())
                    .price(moduleUnused.getPrice() / 100.0)
                    .starCount(appStarService.starCount(ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .supportCount(appSupportService.supportCount(ModuleTypeEnum.unused.getCode(), moduleUnused.getId()))
                    .id(moduleUnused.getId())
                    .orderId(moduleUnused.getOrderId())
                    .createTime(string)
                    .userId(userByUserId.getId())
                    .buttonStatus(moduleUnused.getButtonStatus())
                    .showMsg(red)
                    .build();
            res.add(build);
        }
        return res;
    }

}
