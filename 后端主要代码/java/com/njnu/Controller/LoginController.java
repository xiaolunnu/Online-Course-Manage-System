package com.njnu.Controller;

import com.njnu.Pojo.Result;
import com.njnu.Pojo.User;
import com.njnu.Service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:8081")
@RestController
public class LoginController {

    @Autowired
    private LoginService loginService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        if (username == null || username.trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }

        Map<String, Object> result = loginService.login(username, password);
        
        if ((Boolean) result.get("success")) {
            Map<String, Object> data = new HashMap<>();
            data.put("token", result.get("token"));
            data.put("user", result.get("user"));
            return Result.success(data);
        } else {
            return Result.error(401, (String) result.get("message"));
        }
    }
}
