package com.cosforum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PunishResponse {
    private Long id;
    private Long userId;
    private String type; // warn/mute/ban
    private String reason;
    private Long operatorId;
    private String operatorName;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private LocalDateTime createdAt;
}
