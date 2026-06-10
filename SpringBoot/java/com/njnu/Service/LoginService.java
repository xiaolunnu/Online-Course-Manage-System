package com.njnu.Service;

import com.njnu.Mapper.UserMapper;
import com.njnu.Pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class LoginService {

    @Autowired
    private UserMapper userMapper;

    private Map<String, User> tokenCache = new HashMap<>();

    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();
        
        User user = userMapper.selectUserByUsername(username);
        
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户名不存在");
            return result;
        }

        if (user.getStatus() != null && user.getStatus() != 1) {
            result.put("success", false);
            result.put("message", "账号已被禁用");
            return result;
        }

        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!encryptedPassword.equals(user.getPassword())) {
            result.put("success", false);
            result.put("message", "密码错误");
            return result;
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        tokenCache.put(token, user);

        result.put("success", true);
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    public User getUserByToken(String token) {
        return tokenCache.get(token);
    }

    public void logout(String token) {
        tokenCache.remove(token);
    }
}
