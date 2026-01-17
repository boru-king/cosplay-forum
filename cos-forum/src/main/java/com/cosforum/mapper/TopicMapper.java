package com.cosforum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosforum.entity.Topic;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TopicMapper extends BaseMapper<Topic> {
}
