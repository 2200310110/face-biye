package com.youlai.boot.moudle.forward.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.youlai.boot.moudle.forward.model.entity.Url;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ForwardMapper extends BaseMapper<Url> {
}
