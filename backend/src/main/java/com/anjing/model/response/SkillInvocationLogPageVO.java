package com.anjing.model.response;

import lombok.Data;

import java.util.List;

@Data
public class SkillInvocationLogPageVO {

    private List<SkillInvocationLogVO> records;

    private Integer current;

    private Integer size;

    private Long total;

    public static SkillInvocationLogPageVO of(List<SkillInvocationLogVO> records, Integer current, Integer size, Long total) {
        SkillInvocationLogPageVO vo = new SkillInvocationLogPageVO();
        vo.setRecords(records);
        vo.setCurrent(current);
        vo.setSize(size);
        vo.setTotal(total);
        return vo;
    }
}
