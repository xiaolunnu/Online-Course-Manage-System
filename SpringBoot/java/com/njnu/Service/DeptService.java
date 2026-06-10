package com.njnu.Service;

import com.njnu.Mapper.DeptMapper;
import com.njnu.Pojo.Dept;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeptService {
    @Autowired
    private DeptMapper deptMapper;

    public List<Dept> selectAllDept(){
        return deptMapper.selectAllDept();
    }
}
