package com.njnu.Mapper;

import com.njnu.Pojo.Grade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface GradeMapper {
    @Select("select real_name,school_number,class_name,sign_score,homework_score,exam_score,activity_score,total_score from student_score,sys_user,course_class where course_class.class_id=student_score.class_id and user_id=student_id")
    public List<Grade> selectGrade();

    @Select("select real_name,school_number,class_name,sign_score,homework_score,exam_score,activity_score,total_score from student_score,sys_user,course_class where course_class.class_id=student_score.class_id and user_id=student_id and real_name=#{name}")
    public List<Grade> selectGradeByName(String name);

    @Select("select real_name,school_number,class_name,sign_score,homework_score,exam_score,activity_score,total_score from student_score,sys_user,course_class where course_class.class_id=student_score.class_id and user_id=student_id and school_number=#{schoolNumber}")
    public List<Grade> selectGradeBySchoolNumber(String schoolNumber);

    @Select("select real_name,school_number,class_name,sign_score,homework_score,exam_score,activity_score,total_score,score_id,user_id from student_score,sys_user,course_class where course_class.class_id=student_score.class_id and user_id=student_id and student_score.class_id=#{classId}")
    public List<Grade> selectGradeByClassId(String classId);

    @Update("update student_score set sign_score=#{signScore},homework_score=#{homeworkScore},activity_score=#{activityScore},exam_score=#{examScore},total_score=#{totalScore} where score_id=#{scoreId}")
    public void updateGrade(Grade grade);
}
