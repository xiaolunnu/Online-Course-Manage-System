package com.njnu.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeleteCourse {
    private Integer courseId;
    private List<Integer> deletedChapterIds=new ArrayList<>();

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public List<Integer> getDeletedChapterIds() {
        return deletedChapterIds;
    }

    public void setDeletedChapterIds(List<Integer> deletedChapterIds) {
        this.deletedChapterIds = deletedChapterIds;
    }
}
