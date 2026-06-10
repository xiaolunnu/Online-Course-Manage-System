package com.njnu.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetPostCourse {
    private Integer courseId;
    private String courseName;
    private Integer credit;
    private Integer classHour;
    private Integer userId;
    private Integer deptId;
    private List<ChapterShow> chapters = new ArrayList<>();
    private List<Integer> deleteChapters;

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public Integer getCredit() {
        return credit;
    }

    public void setCredit(Integer credit) {
        this.credit = credit;
    }

    public Integer getClassHour() {
        return classHour;
    }

    public void setClassHour(Integer classHour) {
        this.classHour = classHour;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public List<ChapterShow> getChapters() {
        return chapters;
    }

    public void setChapters(List<ChapterShow> chapters) {
        this.chapters = chapters;
    }

    public List<Integer> getDeleteChapters() {
        return deleteChapters;
    }

    public void setDeleteChapters(List<Integer> deleteChapters) {
        this.deleteChapters = deleteChapters;
    }
}
