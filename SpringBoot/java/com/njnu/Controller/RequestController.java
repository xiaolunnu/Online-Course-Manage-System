package com.njnu.Controller;

import com.njnu.Pojo.*;
import com.njnu.Service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;

import java.util.List;

@CrossOrigin(origins = "http://localhost:8081")  // 允许前端地址访问

@RestController
public class RequestController {

    @Autowired
    private LessonService lessonService;
    @Autowired
    private GradeService gradeService;

    @Autowired
    private DeptService deptService;

    @Autowired
    private UserService userService;
    @Autowired
    private StandardServletMultipartResolver standardServletMultipartResolver;

    @RequestMapping("/recommendCourse")
    public Result recommendCourse(){
        return Result.success(lessonService.getRecommendCourse());
    }

    @Autowired
    private ClassService classService;

    @RequestMapping("/class")
    public Result selectClass(){
        return Result.success(classService.selectClass());
    }

    @RequestMapping("/searchCourse")
    public Result searchCourse(String courseName){
        return Result.success(lessonService.getRecommendCourseByName(courseName));
    }

    @RequestMapping("/searchClass")
    public Result searchClass(Integer classId){
        return Result.success(classService.selectClassByTeacherId(classId));
    }

    @RequestMapping("/grade")
    public Result selectGrade(){
        return Result.success(gradeService.selectGrade());
    }

    @RequestMapping("/searchGrade")
    public Result searchGrade(@RequestParam("dataContent") String dataContent,@RequestParam("style") String style){
        return Result.success(gradeService.selectGradeByValue(style,dataContent));
    }

    @RequestMapping("/releaseLesson")
    public Result releaseLesson(){
        return Result.success(lessonService.getCourseShow());
    }

    @PostMapping("/releaseLessonInsert")
    public Result insertCourse(@RequestBody GetPostCourse getPostCourse){
        lessonService.insertCourse(getPostCourse);
        return Result.success();
    }

    @PostMapping("/editcourse")
    public Result editCourse(@RequestBody GetPostCourse getPostCourse){
        System.out.println(getPostCourse);
        lessonService.editCourse(getPostCourse);
        return Result.success();
    }

    @PostMapping("/deleteCourse")
    public Result deleteCourse(@RequestBody DeleteCourse deleteCourse){
        System.out.println(deleteCourse);
        lessonService.deleteCourse(deleteCourse);
        return Result.success();
    }

    @PostMapping("/createClass")
    public Result createClass(@RequestBody GetPostClass getPostClass){
        classService.insertGetPostClass(getPostClass);
        return Result.success();
    }

    @RequestMapping("/deleteClass")
    public Result deleteClass(@RequestParam("classId") Integer classId){
        classService.deleteClassById(classId);
        return Result.success();
    }

    @RequestMapping("/department")
    public Result selectDepartment(){
        return Result.success(deptService.selectAllDept());
    }

    @PostMapping("/userUpdate")
    public Result updateUser(@RequestBody User user){
        userService.updateUser(user);
        return Result.success();
    }

    @RequestMapping("/homework")
    public Result selectHomework(){
        return Result.success(classService.selectHomeWork());
    }

    @PostMapping("/homeworkCreate")
    public Result createHomework(@RequestBody HomeWork homeWork){
        classService.insertHomeWork(homeWork);
        return Result.success();
    }

    @PostMapping("/homeworkUpdate")
    public Result updateHomework(@RequestBody HomeWork homeWork){
        classService.updateHomeWork(homeWork);
        return Result.success();
    }

    @RequestMapping("/homeworkDelete")
    public Result deleteHomework(@RequestParam("homeworkId") Integer homeworkId){
        classService.deleteHomeWork(homeworkId);
        return Result.success();
    }

    @PostMapping("/scoreUpdate")
    public Result updateScore(@RequestBody Grade grade) {
        gradeService.updateGrade(grade);
        System.out.println(grade);
        return Result.success();
    }

    @RequestMapping ("/studentClass")
    public Result selectStudentClass(@RequestParam("userId") Integer userId){
        return Result.success(classService.selectStudentClass(userId));
    }

    @RequestMapping("/studentSelectClass")
    public Result studentSelectClass(@RequestParam("userId") Integer userId,@RequestParam("classId") Integer classId){
        classService.studentSelectClasses(userId,classId);
        return Result.success();
    }

    @RequestMapping("/studentDropClass")
    public Result studentDropClass(@RequestParam("userId") Integer userId,@RequestParam("classId") Integer classId){
        classService.studentDropClasses(userId,classId);
        return Result.success();
    }

    @RequestMapping("/homeworkByClassId")
    public Result selectHomeworkByClassId(@RequestParam("classId") Integer classId){
        return Result.success(classService.selectHomeWorkByClassId(classId));
    }

    @PostMapping("/homeworkSubmit")
    public Result submitHomework(@RequestBody HomeworkSubmit homeworkSubmit){
        classService.insertHomeworkSubmit(homeworkSubmit);
        return Result.success();
    }

    @PostMapping("/upload")
    public Result uploadFile() {
        return  Result.success();
    }
}
