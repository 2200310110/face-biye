package com.youlai.boot.moudle.syn.jsd.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.moudle.syn.jsd.model.entity.JsdPersonHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface JsdPersonHistoryMapper extends BaseMapper<JsdPersonHistory> {

    @Select("<script>" +
            "SELECT h1.* FROM tb_jsd_person_history h1 " +
            "WHERE h1.jsd_person_id IN " +
            "<foreach collection='personIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND h1.create_time = (" +
            "  SELECT MAX(h2.create_time) " +
            "  FROM tb_jsd_person_history h2 " +
            "  WHERE h2.jsd_person_id = h1.jsd_person_id " +
            "  AND h2.jsd_person_id IN " +
            "  <foreach collection='personIds' item='id' open='(' separator=',' close=')'>" +
            "  #{id}" +
            "  </foreach>" +
            ")" +
            "</script>")
    List<JsdPersonHistory> getLatestHistoryByPersonIds(@Param("personIds") List<Long> personIds);

}
