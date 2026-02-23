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

    /**
     * 获取热门标签（支持时间窗口、版块筛选、权重计算）
     * @param days 时间窗口（天），null表示全部
     * @param section 版块筛选，null表示全部
     * @param limit 返回数量
     * @return
     */
    @Select("<script>" +
            "SELECT pt.tag_id, t.name, t.type, COUNT(pt.post_id) as usage_count, COALESCE(SUM(p.hot_score), 0) as total_hot_score, " +
            "(COUNT(pt.post_id) * 1 + COALESCE(SUM(p.hot_score), 0) * 0.1) as weighted_score " +
            "FROM post_tag pt " +
            "LEFT JOIN post p ON pt.post_id = p.id " +
            "LEFT JOIN tag t ON pt.tag_id = t.id " +
            "WHERE p.status = 0 " +
            "<if test='days != null'>" +
            "  AND p.created_at >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "</if>" +
            "<if test='section != null and section != \"\"'>" +
            "  AND p.section = #{section} " +
            "</if>" +
            "GROUP BY pt.tag_id, t.name, t.type " +
            "ORDER BY weighted_score DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<Map<String, Object>> selectWeightedHotTags(
            @Param("days") Integer days,
            @Param("section") String section,
            @Param("limit") int limit);
}
