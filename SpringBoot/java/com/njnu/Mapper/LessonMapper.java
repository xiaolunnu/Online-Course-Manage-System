package com.njnu.Mapper;

import com.njnu.Pojo.Chapter;
import com.njnu.Pojo.Course;
import com.njnu.Pojo.InsertCourse;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LessonMapper {
    //查询推荐课程
    @Select("select course_id ,course_name ,credit ,class_hour,real_name,dept_name,teacher_id from course_info,sys_user,sys_department where user_id=teacher_id and sys_department.dept_id=course_info.dept_id")
    public List<Course> selectRecommendCourse();

    @Select("select course_id ,course_name ,credit ,class_hour,real_name,dept_name from course_info,sys_user,sys_department where user_id=teacher_id and sys_department.dept_id=course_info.dept_id and course_name=#{name}")
    public List<Course> selectRecommendCourseByName(String name);

    @Select("select chapter_id,course_id,parent_id,chapter_name from course_chapter where course_id=#{courseId}")
    public List<Chapter> selectChapterByCourseId(Integer courseId);

    @Insert("insert into course_info(course_id, course_name, credit, class_hour, teacher_id, dept_id, course_status, is_template, create_time, update_time) values(#{courseId},#{courseName},#{credit},#{classHour},#{userId},#{deptId},#{courseStatus},#{isTemplate},#{createTime},#{updateTime})")
    public void insertCourse(InsertCourse insertCourse);

    @Update("update course_info set course_name=#{courseName}, credit=#{credit}, class_hour=#{classHour}, update_time=#{updateTime} where course_id=#{courseId}")
    public void updateCourse(InsertCourse insertCourse);

    @Delete("delete from course_info where course_id=#{courseId}")
    public void deleteCourse(Integer courseId);

    @Select("select course_name from course_info where course_id=#{courseId}")
    public String selectCourseNameByCourseId(Integer courseId);
}
