package com.njnu.Mapper;

import com.njnu.Pojo.Class;
import com.njnu.Pojo.GetPostClass;
import com.njnu.Pojo.HomeWork;
import com.njnu.Pojo.HomeworkSubmit;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ClassMapper {
    //查询教学班
    @Select("SELECT cc.class_name, cc.class_id, cc.max_capacity, su.real_name, cc.sign_number, ci.course_id, ci.course_name, cc.teacher_id, ci.dept_id FROM course_class cc INNER JOIN sys_user su ON su.user_id = cc.teacher_id INNER JOIN course_info ci ON ci.course_id = cc.course_id")
    public List<Class> selectClasses();

    @Select("select class_name,class_id,max_capacity,real_name,sign_number from course_class,sys_user where teacher_id=user_id and class_id=#{classId}")
    public List<Class> selectClassById(Integer classId);

    @Insert("insert into course_class( course_id, class_name, teacher_id, semester, class_time, class_location,max_capacity,sign_number,status) values(#{courseId},#{className},#{teacherId},#{semester},#{classTime},#{classLocation},#{maxCapacity},#{signNumber},#{status})")
    public void insertCourseClass(GetPostClass getPostClass);

    @Delete("delete from course_class where class_id=#{classId}")
    public void deleteCourseClass(Integer classId);

    @Select("select * from course_homework")
    public List<HomeWork>  selectHomework();

    @Insert("insert into course_homework(class_id, title, content, total_score, start_time, end_time, homework_type) values(#{classId},#{title},#{content},#{totalScore},#{startTime},#{endTime},#{homeworkType}) ")
    public void insertHomework(HomeWork homework);

    @Update("update course_homework set title=#{title},content=#{content},total_score=#{totalScore},start_time=#{startTime},end_time=#{endTime},homework_type=#{homeworkType} where homework_id=#{homeworkId}")
    public void updateHomework(HomeWork homework);

    @Delete("delete from course_homework where homework_id=#{homeworkId}")
    public void deleteHomework(Integer homeworkId);

    @Select("SELECT cc.class_name, cc.class_id, cc.max_capacity, su.real_name, cc.sign_number, ci.course_id, ci.course_name, cc.teacher_id, ci.dept_id FROM course_class cc INNER JOIN course_info ci ON ci.course_id = cc.course_id INNER JOIN sys_user su ON su.user_id = cc.teacher_id INNER JOIN student_class sc ON sc.class_id = cc.class_id WHERE sc.student_id = #{userId}")
    public List<Class> selectStudentClasses(Integer userId);

    @Update("update course_class set sign_number=sign_number+1 where class_id=#{classId}")
    public void updateSignNumberAdd(Integer classId);

    @Insert("insert into student_class(student_id,class_id) values(#{userId},#{classId})")
    public void insertStudentClass(Integer userId, Integer classId);

    @Delete("delete from student_class where student_id=#{userId} and class_id=#{classId}")
    public void deleteStudentClass(Integer userId, Integer classId);

    @Update("update course_class set sign_number=sign_number-1 where class_id=#{classId}")
    public void updateSignNumberSub(Integer classId);

    @Select("select * from course_homework where class_id=#{classId}")
    public List<HomeWork>  selectHomeworkByClassId(Integer classId);

    @Insert("insert into homework_submit(homework_id, student_id, answer_content, answer_file) values(#{homeworkId},#{studentId},#{answerContent},#{answerFile})")
    public void insertHomeworkSubmit(HomeworkSubmit homeworkSubmit) ;
}
