package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.ButtontatusEnum;
import com.lion.common.enums.OrderStatusEnum;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppOrder;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.res.ActivityRes;
import com.lion.system.service.IAppModuleUnusedService;
import com.lion.system.service.IAppOrderService;
import com.lion.system.service.IAppUserService;
import com.lion.system.service.IMyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/app/my")
public class MyController extends APPController {

    @Resource
    private IMyService myService;

    @Resource
    private IAppOrderService appOrderService;

    @Resource
    private WechatController wechatController;

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    @Resource
    private IAppUserService appUserService;

    /**
     * 我的
     * type 0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运，6、咨询，100就是所有
     */
    @GetMapping("/starList")
    public AjaxResult starList(@RequestParam(name = "type", required = false) Integer type,
                               @RequestParam(name = "pageNum", required = false) Integer pageNum,
                               @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        Object startList = myService.getStartList(type, pageNum, pageSize, getOpenId());
        return success(startList);
    }

    /**
     * 我的获取点赞列表
     * type 0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运，6、咨询
     */
    @GetMapping("/supportList")
    public AjaxResult supportList(@RequestParam(name = "type", required = false) Integer type,
                                  @RequestParam(name = "pageNum", required = false) Integer pageNum,
                                  @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        Object startList = myService.getSupportList(type, pageNum, pageSize, getOpenId());
        return success(startList);
    }

    /**
     * 我的活动
     * isStart 0已开始、1未开始
     */
    @GetMapping("/activityList")
    public AjaxResult activityList(@RequestParam(name = "search", required = false) String search,
                                   @RequestParam(name = "isStart") Integer isStart,
                                   @RequestParam(name = "pageNum", required = false) Integer pageNum,
                                   @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        List<ActivityRes> res = myService.activityList(search, isStart, pageNum, pageSize, getOpenId());
        return success(res);
    }

    /**
     * 我的发布
     * type 0、兼职，1、房屋转让，2、寻人寻物，3、闲置交易，4、同城活动，5、大件清运
     */
    @GetMapping("/myPublic")
    public AjaxResult myPublic(@RequestParam(name = "search", required = false) String search,
                               @RequestParam(name = "type", required = false) Integer type,
                               @RequestParam(name = "pageNum", required = false) Integer pageNum,
                               @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        Object res = myService.myPublic(search, type, pageNum, pageSize, getOpenId());
        return success(res);
    }

    /**
     * 交易记录
     * type 0、全部；1、待付款；2已付款；4待收货；5已收货；6已退款；3、已卖出
     */
    @GetMapping("/order")
    public AjaxResult order(@RequestParam(name = "search", required = false) String search,
                            @RequestParam(name = "type") Integer type,
                            @RequestParam(name = "pageNum", required = false) Integer pageNum,
                            @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        if (pageNum == null || pageSize == null) {
            pageNum = 1;
            pageSize = 1000;
        }
        Object res = myService.order(search, type, pageNum, pageSize, getOpenId());
        return success(res);
    }

    /**
     * 交易记录是否展示new
     */
    @GetMapping("/orderShowMsg")
    public AjaxResult orderShowMsg() {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        // 查询所有的已卖出的是否有红点
        QueryWrapper<AppModuleUnused> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userByOpenId.getId());
        List<AppModuleUnused> list = appModuleUnusedService.list(queryWrapper);
        if (list.size() > 0) {
            List<Integer> collect = list.stream().map(AppModuleUnused::getId).collect(Collectors.toList());
            QueryWrapper<AppOrder> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.in("unused_id", collect);
            queryWrapper1.eq("sale_show", 0);
            long count = appOrderService.count(queryWrapper1);
            if (count > 0) {
                return success(true);
            }
        }
        // 查看买
        QueryWrapper<AppOrder> queryWrapper3 = new QueryWrapper<>();
        queryWrapper3.eq("user_id", userByOpenId.getId());
        queryWrapper3.eq("buy_show", 0);
        long count = appOrderService.count(queryWrapper3);
        if (count > 0) {
            return success(true);
        }
        return success(false);
    }

    /**
     * 消除小红点
     * type 0、全部；1、待付款；2已付款；4待收货；5已收货；6已退款；3、已卖出
     */
    @GetMapping("/removeRed")
    public AjaxResult removeRed(@RequestParam(name = "orderId") String orderId, @RequestParam(name = "type") Integer type) {
        QueryWrapper<AppOrder> queryWrapper3 = new QueryWrapper<>();
        queryWrapper3.eq("order_id", orderId);
        AppOrder one = appOrderService.getOne(queryWrapper3);
        if (one == null) {
            return error("该笔订单不存在");
        }
        if (type == 3) {
            one.setSaleShow(1);
        } else {
            one.setBuyShow(1);
        }
        appOrderService.updateById(one);
        return success();
    }

    /**
     * 点击发货（已卖出的商品里面——针对卖家）
     */
    @GetMapping("/delivery")
    public AjaxResult delivery(@RequestParam(name = "orderId") String orderId) {
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        AppOrder one = appOrderService.getOne(queryWrapper);
        if (!one.getPayStatus().equals(OrderStatusEnum.payD.getCode())) {
            return error("订单状态为已支付时才可以发货");
        }
        one.setPayStatus(OrderStatusEnum.waitDelivery.getCode());
        one.setBuyShow(0);
        one.setSaleShow(1);
        appOrderService.updateById(one);
        return success();
    }

    /**
     * 点击收货（待收货订单列表里面——针对买家）
     */
    @GetMapping("/takeDelivery")
    public AjaxResult takeDelivery(@RequestParam(name = "orderId") String orderId) {
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        AppOrder one = appOrderService.getOne(queryWrapper);
        if (!one.getPayStatus().equals(OrderStatusEnum.waitDelivery.getCode())) {
            return error("订单状态为待收货时才可以收货");
        }
        one.setPayStatus(OrderStatusEnum.Deliveried.getCode());
        one.setBuyShow(1);
        one.setSaleShow(0);
        appOrderService.updateById(one);
        // 收货后需要增加卖家可用金额
        Integer unusedId = one.getUnusedId();
        AppModuleUnused byId = appModuleUnusedService.getById(unusedId);
        AppUser appUser = appUserService.getById(byId.getUserId());
        if (appUser.getUseMoney() == null) {
            appUser.setUseMoney(byId.getPrice());
        } else {
            appUser.setUseMoney(appUser.getUseMoney() + byId.getPrice());
        }
        appUserService.updateById(appUser);
        return success();
    }

    /**
     * 点击退款（针对买家）
     */
    @GetMapping("/refund")
    public AjaxResult refund(@RequestParam(name = "orderId") String orderId) {
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        AppOrder one = appOrderService.getOne(queryWrapper);
        if (!one.getPayStatus().equals(OrderStatusEnum.waitDelivery.getCode()) && !one.getPayStatus().equals(OrderStatusEnum.payD.getCode())) {
            return error("只有已支付跟待收货的订单可以申请退款");
        }
        one.setBuyShow(1);
        one.setSaleShow(0);
        one.setButtonStatus(ButtontatusEnum.refunding.getCode());
        appOrderService.updateById(one);
        return success();
    }

    /**
     * 同意退款（针对卖家）
     */
    @GetMapping("/agreeRefund")
    public AjaxResult agreeRefund(@RequestParam(name = "orderId") String orderId) {
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        AppOrder one = appOrderService.getOne(queryWrapper);
        if (!one.getPayStatus().equals(OrderStatusEnum.waitDelivery.getCode()) && !one.getPayStatus().equals(OrderStatusEnum.payD.getCode())) {
            return error("只有已支付跟待收货的订单可以同意退款");
        }
        if (!one.getButtonStatus().equals(ButtontatusEnum.refunding.getCode())) {
            return error("只有退款中的商品可以同意退款");
        }
        AjaxResult refund = wechatController.refund(orderId);
        if (refund.isError()) {
            return error();
        }
        // 更新订单状态
        one.setButtonStatus(ButtontatusEnum.unUsed.getCode());
        one.setPayStatus(OrderStatusEnum.refund.getCode());
        one.setBuyShow(0);
        one.setSaleShow(1);
        appOrderService.updateById(one);
        return success();
    }

    /**
     * 拒绝退款（针对卖家）
     */
    @GetMapping("/refuseRefund")
    public AjaxResult refuseRefund(@RequestParam(name = "orderId") String orderId) {
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        AppOrder one = appOrderService.getOne(queryWrapper);
        if (!one.getPayStatus().equals(OrderStatusEnum.waitDelivery.getCode()) && !one.getPayStatus().equals(OrderStatusEnum.payD.getCode())) {
            return error("只有已支付跟待收货的订单可以拒绝退款");
        }
        if (!one.getButtonStatus().equals(ButtontatusEnum.refunding.getCode())) {
            return error("只有退款中的商品可以拒绝退款");
        }
        // 更新订单状态
        one.setButtonStatus(ButtontatusEnum.refused.getCode());
        one.setBuyShow(0);
        one.setSaleShow(1);
        appOrderService.updateById(one);
        return success();
    }

}
