package com.njnu.Mapper;

import com.njnu.Pojo.Chapter;
import com.njnu.Pojo.InsertChapter;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ChapterMapper {
    @Insert("insert into course_chapter(chapter_id, course_id, parent_id, chapter_name, create_time) values(#{chapterId},#{courseId},#{parentId},#{chapterName},#{createTime}) ")
    public void insertChapter(InsertChapter insertChapter);

    @Update("update course_chapter set chapter_name=#{chapterName} where chapter_id=#{chapterId}")
    public void updateChapter(InsertChapter chapter);

    @Delete("delete from course_chapter where chapter_id=#{chapterId}")
    public void deleteChapter(Integer chapterId);

    @Select("select parent_id from course_chapter where chapter_id=#{chapterId}")
    public Integer selectParentId(Integer chapterId);

    @Select("select chapter_id from course_chapter where parent_id is null and course_id=#{courseId}")
    public List<Integer> selectChapterId(Integer courseId);
}
