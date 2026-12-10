package com.luke.sentry.storage.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.luke.sentry.storage.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {

}
