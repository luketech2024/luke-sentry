package com.luke.sentry.server.service.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.luke.sentry.storage.entity.User;
import com.luke.sentry.storage.repository.mapper.UserMapper;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserService extends ServiceImpl<UserMapper, User> {

    /**
     * 查找用户
     * @param userAccount
     * @return
     */
    public User findUser(String userAccount) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().eq(User::getUserAccount, userAccount);
        User user = getOne(queryWrapper);
        return user;
    }

    /**
     * 批量查询用户手机号
     * @param ids
     * @return
     */
    public List<String> getUserPhone(String ids) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().select(User::getPhoneNumber).in(User::getId, Arrays.stream(ids.split(",")).collect(Collectors.toList()));
        List<String> list = listObjs(queryWrapper, String::valueOf);
        return list;
    }

    /**
     * 批量查询用户真实姓名
     * @param ids
     * @return
     */
    public List<String> getRealName(String ids) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>().select(User::getRealName).in(User::getId, Arrays.stream(ids.split(",")).collect(Collectors.toList()));
        List<String> list = listObjs(queryWrapper, String::valueOf);
        return list;
    }
}
