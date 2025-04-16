package com.lion.system.service.impl;

import com.lion.common.enums.ExamineStatusEnum;
import com.lion.common.utils.BaiDuUtils;
import com.lion.system.domain.*;
import com.lion.system.service.IAppCommonService;
import com.lion.system.service.ISysConfigService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 工具类
 */
@Service
public class AppCommonServiceImpl implements IAppCommonService {

    @Resource
    private ISysConfigService sysConfigService;

    /**
     * 活动审核
     */
    @Override
    public void activityExamine(AppModuleActivity appModuleActivity) {
        if (isAi()) {
            if (BaiDuUtils.getChe(appModuleActivity.getTitle()) && BaiDuUtils.getChe(appModuleActivity.getContent())) {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.passed.getCode());
            } else {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.unPass.getCode());
            }
        } else {
            appModuleActivity.setExamineStatus(ExamineStatusEnum.wait.getCode());
        }
    }

    /**
     * 大件清运审核
     */
    @Override
    public void bigExamine(AppModuleBig appModuleActivity) {
        if (isAi()) {
            if (BaiDuUtils.getChe(appModuleActivity.getContent())) {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.passed.getCode());
            } else {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.unPass.getCode());
            }
        } else {
            appModuleActivity.setExamineStatus(ExamineStatusEnum.wait.getCode());
        }
    }

    /**
     * 寻人寻物审核
     */
    @Override
    public void findExamine(AppModuleFind appModuleActivity) {
        if (isAi()) {
            if (BaiDuUtils.getChe(appModuleActivity.getContent())) {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.passed.getCode());
            } else {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.unPass.getCode());
            }
        } else {
            appModuleActivity.setExamineStatus(ExamineStatusEnum.wait.getCode());
        }
    }

    /**
     * 房屋转让审核
     */
    @Override
    public void houseExamine(AppModuleHouse appModuleActivity) {
        if (isAi()) {
            if (BaiDuUtils.getChe(appModuleActivity.getContent())) {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.passed.getCode());
            } else {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.unPass.getCode());
            }
        } else {
            appModuleActivity.setExamineStatus(ExamineStatusEnum.wait.getCode());
        }
    }

    /**
     * 闲置
     */
    @Override
    public void unusedExamine(AppModuleUnused appModuleActivity) {
        if (isAi()) {
            if (BaiDuUtils.getChe(appModuleActivity.getContent())) {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.passed.getCode());
            } else {
                appModuleActivity.setExamineStatus(ExamineStatusEnum.unPass.getCode());
            }
        } else {
            appModuleActivity.setExamineStatus(ExamineStatusEnum.wait.getCode());
        }
    }

    /**
     * 是否是机审
     */
    public boolean isAi() {
        String s = sysConfigService.selectConfigByKey("admin.examine");
        return s.equals("true");
    }

}
