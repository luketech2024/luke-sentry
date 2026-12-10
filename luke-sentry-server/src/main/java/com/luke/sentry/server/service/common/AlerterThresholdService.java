package com.luke.sentry.server.service.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.luke.sentry.server.entity.ThresholdTypeEnum;
import com.luke.sentry.storage.entity.AlerterThreshold;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import com.luke.sentry.storage.repository.mapper.AlerterThresholdMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;


@Component
@Slf4j
public class AlerterThresholdService extends AbstractCacheBuilder<AlerterThresholdMapper, AlerterThreshold> {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private AppListService appListService;

    @Autowired
    private EndPointService endPointService;


    public List<AlerterThreshold> list(String appName, String targetKey) {
        Object obj = get(appName.concat(":").concat(targetKey));
        return obj == null ? null : (List<AlerterThreshold>) obj;
    }

    public List<AlerterThreshold> enableList() {
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getEnableStatus, 1);
        return list(eq);
    }

    public List<AlerterThreshold> enableSuccessList() {
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getEnableStatus, 1)
                .eq(AlerterThreshold::getThresholdType, ThresholdTypeEnum.SUCC_RATE.name());
        return list(eq);
    }

    public List<AlerterThreshold> enableJvmList() {
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getEnableStatus, 1)
                .eq(AlerterThreshold::getThresholdType, ThresholdTypeEnum.JVM_RATE.name());
        return list(eq);
    }

    public List<AlerterThreshold> enableCpuList() {
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getEnableStatus, 1)
                .eq(AlerterThreshold::getThresholdType, ThresholdTypeEnum.CPU_RATE.name());
        return list(eq);
    }

    public List<AlerterThreshold> enableGcList() {
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getEnableStatus, 1)
                .eq(AlerterThreshold::getThresholdType, ThresholdTypeEnum.GC_RATE.name());
        return list(eq);
    }
    public AlerterThreshold enableAppStatus(String appName) {
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getEnableStatus, 1)
                .eq(AlerterThreshold::getAppName,appName)
                .eq(AlerterThreshold::getThresholdType, ThresholdTypeEnum.STATUS_RATE.name());
        return getOne(eq);
    }

    public List<AlerterThreshold> getList(String appName, String targetKey) {
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getAppName, appName).eq(AlerterThreshold::getTargetKey, targetKey);
        return list(eq);
    }

    public int countByApp(String appName) {
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getAppName, appName);
        return (int) count(eq);
    }


    @Override
    public boolean updateById(AlerterThreshold entity) {
        boolean result = super.updateById(entity);
        if (result) {
            push("update", entity.getAppName().concat(":").concat(entity.getTargetKey()));
        }
        return result;
    }

    public boolean changeState(Integer id, Integer status) {
        AlerterThreshold alerterRule = getById(id);
        if (alerterRule == null) return false;
        LambdaUpdateWrapper<AlerterThreshold> updateWrapper = new UpdateWrapper<AlerterThreshold>().lambda().set(AlerterThreshold::getEnableStatus, status).eq(AlerterThreshold::getId, id);
        boolean result = update(updateWrapper);
        if (result) {
            push("update", alerterRule.getAppName().concat(":").concat(alerterRule.getTargetKey()));
        }
        return result;
    }


    @Override
    public boolean save(AlerterThreshold entity) {
        entity.setId(null);
        boolean result = super.save(entity);
        if (result) {
            push("add", entity.getAppName().concat(":").concat(entity.getTargetKey()));
        }
        return result;
    }

    @Override
    public boolean removeById(Serializable id) {
        AlerterThreshold alerterRule = getById(id);
        boolean result = super.removeById(id);
        if (result) {
            push("delete", alerterRule.getAppName().concat(":").concat(alerterRule.getTargetKey()));
        }
        return result;
    }

    @Override
    public List<AlerterThreshold> loadData(String key) {
        String[] keys = key.split(":");
        LambdaQueryWrapper<AlerterThreshold> eq = new LambdaQueryWrapper<AlerterThreshold>()
                .eq(AlerterThreshold::getAppName, keys[0]).eq(AlerterThreshold::getTargetKey, keys[1]);
        List<AlerterThreshold> dataList = list(eq);
        if (dataList == null || dataList.isEmpty()) {
            return null;
        }
        return dataList;
    }
}
