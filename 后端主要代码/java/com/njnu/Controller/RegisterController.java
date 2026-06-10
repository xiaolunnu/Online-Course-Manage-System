package com.njnu.Controller;

import com.njnu.Pojo.Result;
import com.njnu.Pojo.User;
import com.njnu.Service.RegisterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@CrossOrigin(origins = "http://localhost:8081")
@RestController
public class RegisterController {
    @Autowired
    private RegisterService registerService;

    @PostMapping("/register")
    public Result insertUser(@RequestBody User user) {
        registerService.insertUser(user);
        return Result.success();
    }
}
