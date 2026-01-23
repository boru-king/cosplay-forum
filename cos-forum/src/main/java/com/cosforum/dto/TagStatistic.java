package com.cosforum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TagStatistic {
    private String name;
    private String type;
    private Long hotScore;
    private Long usageCount; // 使用次数
}
