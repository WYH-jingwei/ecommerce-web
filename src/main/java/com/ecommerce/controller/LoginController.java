package com.ecommerce.controller;

import com.ecommerce.dto.Result;
import com.ecommerce.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.*;

/**
 * 登录控制器 — 数据库动态验证
 * POST /api/login  { username, password }
 * 返回: code=0 成功 / code=1 用户名或密码错误
 */
@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/login")
    public Result login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session) {
        // 查数据库
        Map<String, Object> user = userMapper.findByUsername(username);

        if (user == null) {
            return Result.fail("用户名或密码错误");
        }

        String dbPassword = (String) user.get("password");
        if (!password.equals(dbPassword)) {
            return Result.fail("用户名或密码错误");
        }

        // 登录成功，写入 session（不暴露密码）
        Map<String, Object> sessionUser = new HashMap<>();
        sessionUser.put("username",    user.get("username"));
        sessionUser.put("role",        user.get("role"));
        sessionUser.put("displayName", user.get("displayName"));
        session.setAttribute("user", sessionUser);

        Map<String, Object> data = new HashMap<>();
        data.put("username",    user.get("username"));
        data.put("role",        user.get("role"));
        data.put("displayName", user.get("displayName"));
        data.put("token",       UUID.randomUUID().toString());
        return Result.ok(data);
    }

    @GetMapping("/logout")
    public Result logout(HttpSession session) {
        session.invalidate();
        return Result.ok("已退出");
    }

    @GetMapping("/currentUser")
    public Result currentUser(HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return Result.fail("未登录");
        }
        return Result.ok(user);
    }
}
