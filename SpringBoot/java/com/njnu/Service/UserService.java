package com.njnu.Service;

import com.njnu.Mapper.UserMapper;
import com.njnu.Pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;

    public void updateUser(User user){
        userMapper.updateUser(user);
    }
}
