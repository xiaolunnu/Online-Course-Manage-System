package com.njnu.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ChapterShow {
    private String chapterName;
    private Integer id;
    private List<ChapterShow> sections = new ArrayList<>();

    public String getChapterName() {
        return chapterName;
    }

    public void setChapterName(String chapterName) {
        this.chapterName = chapterName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public List<ChapterShow> getSections() {
        return sections;
    }

    public void setSections(List<ChapterShow> sections) {
        this.sections = sections;
    }
}
