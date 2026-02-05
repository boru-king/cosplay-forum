package com.cosforum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cosforum.entity.PostTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PostTagMapper extends BaseMapper<PostTag> {
    
    @Select("SELECT pt.tag_id, t.name, t.type, COUNT(pt.post_id) as usage_count, COALESCE(SUM(p.hot_score), 0) as total_hot_score " +
            "FROM post_tag pt " +
            "LEFT JOIN post p ON pt.post_id = p.id " +
            "LEFT JOIN tag t ON pt.tag_id = t.id " +
            "WHERE p.status = 0 " +
            "GROUP BY pt.tag_id, t.name, t.type " +
            "ORDER BY total_hot_score DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectTagStatistics(@Param("limit") int limit);
}

