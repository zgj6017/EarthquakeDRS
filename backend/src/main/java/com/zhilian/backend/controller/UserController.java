package com.zhilian.backend.controller;

import com.zhilian.backend.common.Result;
import com.zhilian.backend.entity.User;
import com.zhilian.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/3 09:00
     * @Description: 用户控制器，提供用户登录、注册和管理接口
     **/
@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * @Author: zgj
     * @Date: 2026/12/3 09:15
     * @Param: loginRequest - 登录请求（包含username和password）
     * @Return: Result<Map<String, Object>> - 登录结果，包含用户信息和token
     * @Description: 用户登录接口
     **/
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        User user = userService.login(username, password);
        if (user != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("user", user);
            String token = generateToken(user);
            data.put("token", token);
            return Result.success(data);
        } else {
            return Result.error("用户名或密码错误");
        }
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 09:30
     * @Param: user - 用户实体
     * @Return: String - 生成的token
     * @Description: 生成用户认证token
     **/
    private String generateToken(User user) {
        return "mock-token-" + user.getUserId() + "-" + System.currentTimeMillis();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 09:45
     * @Param: user - 用户实体
     * @Return: Result<Void> - 注册结果
     * @Description: 用户注册接口
     **/
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        boolean success = userService.register(user);
        if (success) {
            return Result.success("注册成功", null);
        } else {
            return Result.error("注册失败");
        }
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:00
     * @Param: 无
     * @Return: Result<List<User>> - 用户列表（包含禁用状态）
     * @Description: 获取所有用户列表，包括活跃和禁用状态的用户
     **/
    @GetMapping("/list")
    public Result<List<User>> listUsers() {
        List<User> users = userService.getAllUsers();
        return Result.success(users);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:15
     * @Param: role - 用户角色
     * @Return: Result<List<User>> - 指定角色的用户列表
     * @Description: 根据角色获取用户列表
     **/
    @GetMapping("/role/{role}")
    public Result<List<User>> getUsersByRole(@PathVariable String role) {
        List<User> users = userService.getUsersByRole(role);
        return Result.success(users);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:30
     * @Param: user - 用户实体
     * @Return: Result<Void> - 添加结果
     * @Description: 添加新用户
     **/
    @PostMapping("/add")
    public Result<Void> addUser(@RequestBody User user) {
        boolean success = userService.register(user);
        if (success) {
            return Result.success("添加成功", null);
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:45
     * @Param: user - 用户实体
     * @Return: Result<Void> - 更新结果
     * @Description: 更新用户信息
     **/
    @PutMapping("/update")
    public Result<Void> updateUser(@RequestBody User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(org.springframework.util.DigestUtils.md5DigestAsHex(user.getPassword().getBytes()));
        }
        boolean success = userService.updateById(user);
        if (success) {
            return Result.success("更新成功", null);
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 11:00
     * @Param: id - 用户ID
     * @Return: Result<Void> - 删除结果
     * @Description: 删除用户（逻辑删除，设置状态为禁用）
     **/
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        User user = new User();
        user.setUserId(id);
        user.setStatus(0);
        boolean success = userService.updateById(user);
        if (success) {
            return Result.success("删除成功", null);
        } else {
            return Result.error("删除失败");
        }
    }
}
