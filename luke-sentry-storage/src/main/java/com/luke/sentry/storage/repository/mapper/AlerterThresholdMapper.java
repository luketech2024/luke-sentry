package com.luke.sentry.storage.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.luke.sentry.storage.entity.AlerterRule;
import com.luke.sentry.storage.entity.AlerterThreshold;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AlerterThresholdMapper extends BaseMapper<AlerterThreshold> {

}
