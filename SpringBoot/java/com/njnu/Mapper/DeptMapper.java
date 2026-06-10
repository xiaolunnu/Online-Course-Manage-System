package com.njnu.Mapper;

import com.njnu.Pojo.Dept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DeptMapper {
    @Select("select dept_name,dept_id from sys_department")
    public List<Dept> selectAllDept();
}
