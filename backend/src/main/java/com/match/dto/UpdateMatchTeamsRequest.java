package com.match.dto;

import lombok.Data;

@Data
public class UpdateMatchTeamsRequest {
    private Long homeTeamId;
    private Long awayTeamId;
    private Long byeTeamId;
}

