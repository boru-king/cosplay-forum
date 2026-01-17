package com.cosforum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosforum.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
