package com.luke.sentry.storage.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.luke.sentry.storage.entity.AppList;
import com.luke.sentry.storage.entity.Project;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppListMapper extends BaseMapper<AppList> {

}
