package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.system.domain.AppUser;
import com.lion.system.domain.AppWithdrawal;
import com.lion.system.service.IAppUserService;
import com.lion.system.service.IAppWithdrawalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;

@RestController
@RequestMapping("/app/withdrawal")
public class WithdrawalController extends APPController {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private IAppWithdrawalService appWithdrawalService;

    /**
     * 增加提现申请
     */
    @GetMapping("/add")
    public AjaxResult place(@RequestParam(name = "money", required = false) Double money,
                            @RequestParam(name = "name", required = false) String name,
                            @RequestParam(name = "phone", required = false) String phone) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        if (userByOpenId.getUseMoney() == null) {
            return error("余额不足");
        }
        if (money > userByOpenId.getUseMoney() / 100.0) {
            return error("余额不足");
        }
        // 更新钱包余额
        userByOpenId.setMoney(userByOpenId.getMoney() - (int) (money * 100));
        // 更新钱包使用余额
        userByOpenId.setUseMoney(userByOpenId.getUseMoney() - (int) (money * 100));
        appUserService.updateById(userByOpenId);
        // 增加提现申请
        AppWithdrawal appWithdrawal = new AppWithdrawal();
        appWithdrawal.setCreateTime(new Date());
        appWithdrawal.setMoney((int) (money * 100));
        appWithdrawal.setUserId(userByOpenId.getId());
        appWithdrawal.setStatus(0);
        appWithdrawal.setName(name);
        appWithdrawal.setPhone(phone);
        appWithdrawalService.save(appWithdrawal);
        return success();
    }

}
