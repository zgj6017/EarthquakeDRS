package com.zhilian.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhilian.backend.entity.User;
import com.zhilian.backend.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.List;

/**
     * @Author: zgj
     * @Date: 2026/12/3 09:00
     * @Description: 用户服务类，负责用户登录、注册和查询操作
     **/
@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    /**
     * @Author: zgj
     * @Date: 2026/12/3 09:15
     * @Param: username - 用户名, password - 密码
     * @Return: User - 用户实体
     * @Description: 用户登录验证，密码使用MD5加密比对
     **/
    public User login(String username, String password) {
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username)
               .eq(User::getPassword, encryptedPassword)
               .eq(User::getStatus, 1);
        return this.getOne(wrapper);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 09:30
     * @Param: user - 用户实体
     * @Return: boolean - 注册是否成功
     * @Description: 用户注册，密码自动MD5加密
     **/
    public boolean register(User user) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (this.count(wrapper) > 0) {
            return false;
        }
        user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes()));
        user.setStatus(1);
        return this.save(user);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 09:45
     * @Param: role - 用户角色
     * @Return: List<User> - 指定角色的用户列表
     * @Description: 根据角色获取活跃用户列表
     **/
    public List<User> getUsersByRole(String role) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, role)
               .eq(User::getStatus, 1);
        return this.list(wrapper);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:00
     * @Param: 无
     * @Return: List<User> - 所有用户列表（包含禁用状态）
     * @Description: 获取所有用户，包括活跃和禁用状态的用户
     **/
    public List<User> getAllUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        return this.list(wrapper);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:00
     * @Param: 无
     * @Return: List<User> - 所有活跃用户列表
     * @Description: 获取所有活跃用户（状态为1）
     **/
    public List<User> getAllActiveUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStatus, 1);
        return this.list(wrapper);
    }
}
