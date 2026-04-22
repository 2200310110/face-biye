package com.youlai.boot.moudle.syn.nsfz.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.NsfzPersonHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NsfzPersonHistoryMapper extends BaseMapper<NsfzPersonHistory> {

    @Select("<script>" +
            "SELECT h1.* FROM tb_nsfz_person_history h1 " +
            "INNER JOIN (" +
            "  SELECT nsfz_person_id, MAX(create_time) as max_time " +
            "  FROM tb_nsfz_person_history " +
            "  WHERE nsfz_person_id IN " +
            "  <foreach collection='personIds' item='id' open='(' separator=',' close=')'>" +
            "    #{id}" +
            "  </foreach>" +
            "  GROUP BY nsfz_person_id" +
            ") h2 ON h1.nsfz_person_id = h2.nsfz_person_id AND h1.create_time = h2.max_time" +
            "</script>")
    List<NsfzPersonHistory> getLatestHistoryByPersonIds(@Param("personIds") List<Long> personIds);

}
