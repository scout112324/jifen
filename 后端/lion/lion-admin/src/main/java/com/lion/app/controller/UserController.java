package com.lion.app.controller;

import com.lion.common.core.controller.APPController;
import com.lion.common.core.domain.AjaxResult;
import com.lion.common.utils.StringUtils;
import com.lion.system.domain.AppUser;
import com.lion.system.service.IAppUserService;
import com.lion.system.service.ISysConfigService;
import com.lion.web.controller.common.CommonController;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/app/user")
public class UserController extends APPController {

    @Resource
    private IAppUserService appUserService;

    @Resource
    private CommonController commonController;

    @Resource
    private ISysConfigService sysConfigService;

    /**
     * 获取自己的信息
     */
    @GetMapping("/info")
    public AjaxResult info() {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        if (userByOpenId.getMoney() == null) {
            userByOpenId.setRealMoney(0.0);
        } else {
            userByOpenId.setRealMoney(userByOpenId.getMoney() / 100.0);
        }
        if (userByOpenId.getUseMoney() == null) {
            userByOpenId.setRealUseMoney(0.0);
        } else {
            userByOpenId.setRealUseMoney(userByOpenId.getUseMoney() / 100.0);
        }
        String tx_user = sysConfigService.selectConfigByKey("tx_user");
        String tx_zfb = sysConfigService.selectConfigByKey("tx_zfb");
        userByOpenId.setName(tx_user);
        userByOpenId.setZfb(tx_zfb);
        return AjaxResult.success("操作成功", userByOpenId);
    }

    /**
     * 小程序授权登录
     */
    @GetMapping("/login")
    public AjaxResult login(@RequestParam("code") String code) {
        String openId = appUserService.login(code);
        return AjaxResult.success("操作成功", openId);
    }

    /**
     * 更改昵称或者头像
     */
    @GetMapping("/update")
    public AjaxResult update(@RequestParam("nickname") String nickname, @RequestParam("photo") String photo) {
        String openId = getOpenId();
        appUserService.update(nickname, photo, openId);
        return success();
    }

    /**
     * 编辑头像
     */
    @PostMapping("/upload")
    public AjaxResult uploadFile(MultipartFile file) {
        AjaxResult ajaxResult = commonController.uploadFile(file);
        if (ajaxResult.isSuccess()) {
            //return success("https://www.chataizs.cn/prod-api" + ajaxResult.get("fileName"));
            return success(ajaxResult);
        }
        return ajaxResult;
    }

    /**
     * 编辑头像
     */
    @PostMapping("/uploadBatch")
    public AjaxResult uploadBatch(MultipartFile[] files) {
        List<AjaxResult> list = new ArrayList<>();
        for (MultipartFile file : files) {
            AjaxResult ajaxResult = commonController.uploadFile(file);
            list.add(ajaxResult);
        }
        return success(list);
    }

    /**
     * 更改地点
     */
    @GetMapping("/place")
    public AjaxResult place(@RequestParam("place") String place) {
        String openId = getOpenId();
        AppUser userByOpenId = appUserService.getUserByOpenId(openId);
        if (StringUtils.isEmpty(place) || place.equals(",")) {
            place = "上海市";
        }
        userByOpenId.setPlace(place);
        appUserService.updateById(userByOpenId);
        return success();
    }

}
