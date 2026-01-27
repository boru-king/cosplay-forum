package com.cosforum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosforum.entity.Post;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PostMapper extends BaseMapper<Post> {
    /**
     * 物理删除作品（绕过逻辑删除）
     */
    @Delete("DELETE FROM post WHERE id = #{postId}")
    void physicalDeleteById(@Param("postId") Long postId);
}

