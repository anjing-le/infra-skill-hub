package com.anjing.model.response;

import lombok.Data;

import java.util.List;

@Data
public class SkillRegistryPageVO {

    private List<SkillRegistryVO> records;

    private Integer current;

    private Integer size;

    private Long total;

    public static SkillRegistryPageVO of(List<SkillRegistryVO> records, Integer current, Integer size, Long total) {
        SkillRegistryPageVO vo = new SkillRegistryPageVO();
        vo.setRecords(records);
        vo.setCurrent(current);
        vo.setSize(size);
        vo.setTotal(total);
        return vo;
    }
}
