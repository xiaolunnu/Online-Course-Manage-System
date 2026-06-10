package com.njnu.Service;

import com.njnu.Mapper.ChapterMapper;
import com.njnu.Mapper.LessonMapper;
import com.njnu.Pojo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class LessonService {
    @Autowired
    private LessonMapper lessonMapper;
    @Autowired
    private ChapterMapper chapterMapper;

    public List<Course> getRecommendCourse(){
        return lessonMapper.selectRecommendCourse();
    }

    public List<Course> getRecommendCourseByName(String name){
        return lessonMapper.selectRecommendCourseByName(name);
    }

    public List<CourseShow> getCourseShow(){
        List<Course> getCourse;
        List<Chapter> getChapter=new ArrayList<>();
        List<CourseShow> getCourseShow=new ArrayList<>();
        getCourse=lessonMapper.selectRecommendCourse();
        for (Course course : getCourse) {
            getChapter.addAll(lessonMapper.selectChapterByCourseId(course.getCourseId()));
            CourseShow courseShow = new CourseShow();
            courseShow.setCourseId(course.getCourseId());
            courseShow.setCourseName(course.getCourseName());
            courseShow.setCredit(course.getCredit());
            courseShow.setClassHour(course.getClassHour());
            courseShow.setTeacherName(course.getRealName());
            courseShow.setTeacherId(course.getTeacherId());
            for (int j = 0; j < getChapter.size(); j++) {
                if (getChapter.get(j).getParentId() == null) {
                    ChapterShow chapterShow = new ChapterShow();
                    chapterShow.setChapterName(getChapter.get(j).getChapterName());
                    chapterShow.setId(getChapter.get(j).getChapterId());
                    courseShow.getChapters().add(chapterShow);
                    for (Chapter chapter : getChapter) {
                        if (Objects.equals(chapter.getParentId(), getChapter.get(j).getChapterId())) {
                            ChapterShow section = new ChapterShow();
                            section.setChapterName(chapter.getChapterName());
                            section.setId(chapter.getChapterId());
                            chapterShow.getSections().add(section);
                        }
                    }
                }
            }
            getCourseShow.add(courseShow);
            getChapter.clear();
        }
        return getCourseShow;
    }

    public void insertCourse(GetPostCourse getPostCourse){
            InsertCourse insertCourse=new InsertCourse();
            insertCourse.setCourseId(getPostCourse.getCourseId());
            insertCourse.setCourseName(getPostCourse.getCourseName());
            insertCourse.setCredit(getPostCourse.getCredit());
            insertCourse.setClassHour(getPostCourse.getClassHour());
            insertCourse.setUserId(getPostCourse.getUserId());
            insertCourse.setDeptId(getPostCourse.getDeptId());
            insertCourse.setIsTemplate(0);
            insertCourse.setCourseStatus(2);
            insertCourse.setCreateTime(LocalDateTime.now());
            insertCourse.setUpdateTime(LocalDateTime.now());
            lessonMapper.insertCourse(insertCourse);
            List<ChapterShow> getchapters=getPostCourse.getChapters();
        for (ChapterShow getchapter : getchapters) {
            InsertChapter insertChapter = new InsertChapter();
            insertChapter.setCourseId(getPostCourse.getCourseId());
            insertChapter.setChapterId(getchapter.getId());
            insertChapter.setChapterName(getchapter.getChapterName());
            insertChapter.setCreateTime(LocalDateTime.now());
            insertChapter.setParentId(null);
            chapterMapper.insertChapter(insertChapter);
            List<ChapterShow> getSections = getchapter.getSections();
            for (ChapterShow getSection : getSections) {
                InsertChapter insertSection = new InsertChapter();
                insertSection.setChapterId(getSection.getId());
                insertSection.setChapterName(getSection.getChapterName());
                insertSection.setCreateTime(LocalDateTime.now());
                insertSection.setCourseId(getPostCourse.getCourseId());
                insertSection.setParentId(getchapter.getId());
                chapterMapper.insertChapter(insertSection);
            }
        }
    }

    public void editCourse(GetPostCourse getPostCourse){
        InsertCourse insertCourse=new InsertCourse();
        insertCourse.setCourseId(getPostCourse.getCourseId());
        insertCourse.setCourseName(getPostCourse.getCourseName());
        insertCourse.setCredit(getPostCourse.getCredit());
        insertCourse.setClassHour(getPostCourse.getClassHour());
        insertCourse.setUserId(getPostCourse.getUserId());
        insertCourse.setDeptId(getPostCourse.getDeptId());
        insertCourse.setIsTemplate(0);
        insertCourse.setCourseStatus(2);
        insertCourse.setUpdateTime(LocalDateTime.now());
        lessonMapper.updateCourse(insertCourse);
        List<ChapterShow> getchapters=getPostCourse.getChapters();
        for (ChapterShow getchapter : getchapters) {
            InsertChapter insertChapter = new InsertChapter();
            insertChapter.setCourseId(getPostCourse.getCourseId());
            insertChapter.setChapterId(getchapter.getId());
            insertChapter.setChapterName(getchapter.getChapterName());
            insertChapter.setCreateTime(LocalDateTime.now());
            insertChapter.setParentId(null);
            chapterMapper.updateChapter(insertChapter);
        }
        for(int i=0;i<getPostCourse.getDeleteChapters().size();i++){
            chapterMapper.deleteChapter(getPostCourse.getDeleteChapters().get(i));
        }
    }

    public void deleteCourse(DeleteCourse deleteCourse){

        List<Integer> parentIds=chapterMapper.selectChapterId(deleteCourse.getCourseId());
        for (Integer parentId : parentIds) {
            deleteCourse.getDeletedChapterIds().remove(parentId);
        }
        for(int i=0;i<deleteCourse.getDeletedChapterIds().size();i++){
            chapterMapper.deleteChapter(deleteCourse.getDeletedChapterIds().get(i));
        }
        for (Integer parentId : parentIds) {
            chapterMapper.deleteChapter(parentId);
        }

        lessonMapper.deleteCourse(deleteCourse.getCourseId());
    }
}
