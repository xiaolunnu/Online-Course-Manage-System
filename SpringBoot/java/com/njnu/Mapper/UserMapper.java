package com.njnu.Mapper;

import com.njnu.Pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    @Select("select user_id, username, password, real_name, school_number, role_type, dept_id, phone, email, status, create_time, update_time from sys_user where username = #{username}")
    User selectUserByUsername(String username);

    @Insert("insert into sys_user(username, password, real_name, school_number, role_type, dept_id, phone, email, status, create_time, update_time) values(#{username},#{password},#{realName},#{schoolNumber},#{roleType},#{deptId},#{phone},#{email},#{status},#{createTime},#{updateTime}) ")
    public void insertUser(User user);

    @Update("update sys_user set real_name=#{realName},dept_id=#{deptId},phone=#{phone},email=#{email} where user_id=#{userId}")
    public void updateUser(User user);
}
