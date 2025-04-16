package com.lion.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyResult;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.enums.GoodsStatusEnum;
import com.lion.common.enums.OrderStatusEnum;
import com.lion.system.domain.AppModuleUnused;
import com.lion.system.domain.AppOrder;
import com.lion.system.domain.AppUser;
import com.lion.system.service.IAppModuleUnusedService;
import com.lion.system.service.IAppOrderService;
import com.lion.system.service.IAppUserService;
import com.lion.system.service.impl.BizWechatPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;

import static com.lion.common.utils.RandomUtils.getRandom;

@Slf4j
@RestController
@RequestMapping("/app/wx")
public class WechatController extends APPController {

    @Resource
    private BizWechatPayService wechatPayService;

    public static String title = "闲置物品交易";

    @Resource
    private IAppModuleUnusedService appModuleUnusedService;

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppOrderService appOrderService;

    /**
     * 结算提交
     */
    @GetMapping("/submit")
    public AjaxResult submit(@RequestParam("id") Integer id,
                             @RequestParam("placeName") String placeName,
                             @RequestParam("placePhone") String placePhone,
                             @RequestParam("placeArea") String placeArea,
                             @RequestParam("placeDetails") String placeDetails) {
        // 查询商品的金额
        AppModuleUnused byId = appModuleUnusedService.getById(id);
        if (byId == null || !byId.getStatus().equals(GoodsStatusEnum.NORMAL.getCode())) {
            return error("订单创建失败");
        }
        // out_trade_no商户号
        String out_trade_no = getRandom();
        AppOrder build = AppOrder.builder()
                .createTime(new Date())
                .orderId(out_trade_no)
                .payStatus(OrderStatusEnum.unPay.getCode())
                .unusedId(byId.getId())
                .userId(appUserService.getUserByOpenId(getOpenId()).getId())
                .placeName(placeName)
                .placePhone(placePhone)
                .placeArea(placeArea)
                .placeDetails(placeDetails)
                .build();
        appOrderService.save(build);
        // 修改商品的状态
//        byId.setStatus(GoodsStatusEnum.SALED.getCode());
//        appModuleUnusedService.updateById(byId);
        return success(build);
    }

    /**
     * 查询地址
     */
    @GetMapping("/selectPlace")
    public AjaxResult submit(@RequestParam("orderId") String orderId) {
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        AppOrder one = appOrderService.getOne(queryWrapper);
        return success(one);
    }

    /**
     * 创建微信订单
     */
    @GetMapping("toPay")
    public AjaxResult appPayUnifiedRequest(@RequestParam("orderId") String orderId) {
        // totalFee 必须要以分为单位
        // 查询订单信息
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        AppOrder one = appOrderService.getOne(queryWrapper);
        if (one == null) {
            return error("订单不存在");
        }
        // 查询商品信息
        Integer unusedId = one.getUnusedId();
        AppModuleUnused byId = appModuleUnusedService.getById(unusedId);
        if (!byId.getStatus().equals(GoodsStatusEnum.NORMAL.getCode())) {
            return error("该商品已下架或已售");
        }
        Object createOrderResult = wechatPayService.createOrder(title, one.getOrderId(), byId.getPrice(), getOpenId());
        log.info("统一下单的生成的参数:{}", createOrderResult);
        return success(createOrderResult);
    }

    /**
     * 回调地址
     */
    @PostMapping("notify")
    public String notify(@RequestBody String xmlData) {
        try {
            WxPayOrderNotifyResult result = wechatPayService.wxPayService().parseOrderNotifyResult(xmlData);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                // 可以实现自己的业务逻辑
                log.info("来自微信支付的回调:{}", result);
                String outTradeNo = result.getOutTradeNo();
                Integer totalFee = result.getTotalFee();
                // 查询订单信息
                QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("order_id", outTradeNo);
                AppOrder one = appOrderService.getOne(queryWrapper);
                if (one != null) {
                    // 查询订单金额
                    Integer unusedId = one.getUnusedId();
                    AppModuleUnused byId = appModuleUnusedService.getById(unusedId);
                    // 支付金额与订单金额匹配时证明支付成功
                    if (totalFee != null && totalFee.equals(byId.getPrice())) {
                        // 修改订单支付状态同时设置支付时间
                        one.setPayStatus(OrderStatusEnum.payD.getCode());
                        one.setPayTime(new Date());
                        one.setBuyShow(0);
                        one.setSaleShow(0);
                        appOrderService.updateById(one);
                        // 修改商品状态为已售
                        byId.setStatus(GoodsStatusEnum.SALED.getCode());
                        // 增加用户的钱包
                        Integer userId = byId.getUserId();
                        AppUser byId1 = appUserService.getById(userId);
                        Integer money = byId1.getMoney();
                        if (money == null) {
                            byId1.setMoney(byId.getPrice());
                        } else {
                            byId1.setMoney(money + byId.getPrice());
                        }
                        appUserService.updateById(byId1);
                    } else {
                        // 说明未支付，则修改商品的状态为在售
                        byId.setStatus(GoodsStatusEnum.NORMAL.getCode());
                    }
                    appModuleUnusedService.updateById(byId);
                }
            }
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage());
            return WxPayNotifyResponse.fail("失败");
        }
    }

    /**
     * 退款
     */
    @GetMapping("refund")
    public AjaxResult refund(String orderId) {
        // 根据transaction_id查询订单信息
        QueryWrapper<AppOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", orderId);
        // 查询退款金额
        AppOrder one = appOrderService.getOne(queryWrapper);
        if (!one.getPayStatus().equals(OrderStatusEnum.waitDelivery.getCode()) && !one.getPayStatus().equals(OrderStatusEnum.payD.getCode())) {
            return error("只有已支付跟待收货的订单可以同意退款");
        }
        QueryWrapper<AppModuleUnused> unusedQueryWrapper = new QueryWrapper<>();
        unusedQueryWrapper.eq("id", one.getUnusedId());
        AppModuleUnused moduleUnused = appModuleUnusedService.getOne(unusedQueryWrapper);
        // totalFee 必须要以分为单位,退款的价格可以这里只做的全部退款
        WxPayRefundResult refund = wechatPayService.refund(orderId, moduleUnused.getPrice());
        // 实现自己的逻辑
        log.info("退款本地回调:{}", refund);
        // 如果refund不为null，则表示退款成功
        if (refund != null) {
            // 订单状态为已退款
            one.setPayStatus(OrderStatusEnum.refund.getCode());
            one.setPayTime(null);
            one.setSaleShow(1);
            one.setBuyShow(0);
            appOrderService.updateById(one);
            // 商品为在售
            moduleUnused.setStatus(GoodsStatusEnum.NORMAL.getCode());
            appModuleUnusedService.updateById(moduleUnused);
            // 减去钱包余额
            String openId = getOpenId();
            AppUser userByOpenId = appUserService.getUserByOpenId(openId);
            userByOpenId.setMoney(userByOpenId.getMoney() - moduleUnused.getPrice());
            appUserService.updateById(userByOpenId);
            return success();
        }
        return error();
    }

    /**
     * 退款回调
     */
    @PostMapping("refund_notify")
    public String refundNotify(@RequestBody String xmlData) {
        // 实现自己的逻辑
        log.info("退款远程回调:{}", xmlData);
        // 必须要返回 SUCCESS 不过有 WxPayNotifyResponse 给整合成了 xml了
        return WxPayNotifyResponse.success("成功");
    }

}