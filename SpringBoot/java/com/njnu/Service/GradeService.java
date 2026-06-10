package com.njnu.Service;

import com.njnu.Mapper.GradeMapper;
import com.njnu.Pojo.Grade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GradeService {
    @Autowired
    private GradeMapper gradeMapper;

    public List<Grade> selectGrade(){
        return gradeMapper.selectGrade();
    }

    public List<Grade> selectGradeByValue(String value,String content){
        if(value.equals("studentName")){
            return gradeMapper.selectGradeByName(content);
        }
        else if(value.equals("schoolNumber")){
            return gradeMapper.selectGradeBySchoolNumber(content);
        }
        else if(value.equals("classId")){
            return gradeMapper.selectGradeByClassId(content);
        }
        return null;
    }

    public void updateGrade(Grade grade) {
        gradeMapper.updateGrade(grade);
    }
}
