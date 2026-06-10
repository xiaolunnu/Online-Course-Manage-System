package com.njnu.Service;

import com.njnu.Mapper.ClassMapper;
import com.njnu.Mapper.LessonMapper;
import com.njnu.Pojo.Class;
import com.njnu.Pojo.GetPostClass;
import com.njnu.Pojo.HomeWork;
import com.njnu.Pojo.HomeworkSubmit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassService {
    @Autowired
    private ClassMapper classMapper;

    @Autowired
    private LessonMapper  lessonMapper;

    public List<Class> selectClass(){

        return classMapper.selectClasses();
    }

    public List<Class> selectClassByTeacherId(Integer teacherId){
        return classMapper.selectClassById(teacherId);
    }
    public void insertGetPostClass(GetPostClass getPostClass){
            getPostClass.setSignNumber(0);
            classMapper.insertCourseClass(getPostClass);

    }

    public void deleteClassById(Integer classId){
        classMapper.deleteCourseClass(classId);
    }
    public List<HomeWork> selectHomeWork(){
        return classMapper.selectHomework();
    }

    public void insertHomeWork(HomeWork homeWork){
        classMapper.insertHomework(homeWork);
    }

    public void updateHomeWork(HomeWork homeWork){
        classMapper.updateHomework(homeWork);
    }

    public void deleteHomeWork(Integer homeWorkId){
        classMapper.deleteHomework(homeWorkId);
    }

    public List<Class> selectStudentClass(Integer userId){return classMapper.selectStudentClasses(userId);}

    public void studentSelectClasses(Integer userId,Integer classId){
        classMapper.updateSignNumberAdd(classId);
        classMapper.insertStudentClass(userId,classId);
    }

    public void studentDropClasses(Integer userId,Integer classId){
        classMapper.updateSignNumberSub(classId);
        classMapper.deleteStudentClass(userId,classId);
    }

    public List<HomeWork> selectHomeWorkByClassId(Integer classId){
        return classMapper.selectHomeworkByClassId(classId);
    }

    public void insertHomeworkSubmit(HomeworkSubmit homeworkSubmit){
        classMapper.insertHomeworkSubmit(homeworkSubmit);
    }
}
