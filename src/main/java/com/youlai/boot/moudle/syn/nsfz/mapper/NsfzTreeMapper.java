package com.youlai.boot.moudle.syn.nsfz.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.moudle.syn.nsfz.model.entity.NsfzTree;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NsfzTreeMapper extends BaseMapper<NsfzTree> {

    @Delete("delete from tb_nsfz_tree where 1=1")
    int deleteAll();
}
