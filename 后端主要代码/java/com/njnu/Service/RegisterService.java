package com.njnu.Service;

import com.njnu.Mapper.UserMapper;
import com.njnu.Pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

@Service
public class RegisterService {
    @Autowired
    private UserMapper userMapper;

    public void insertUser(User user){
        String encryptedPassword = DigestUtils.md5DigestAsHex(user.getPassword().getBytes());
        user.setPassword(encryptedPassword);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setStatus(1);
        userMapper.insertUser(user);
    }
}
