package com.capstone.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Schema(description = "AI 추천 요청 객체")
public class AiRecommendRequest {
    @Schema(description = "현재 로그인한 유저의 ID", example = "2")
    private Long userId;

    @Schema(description = "사용자가 입력한 목적/상황", example = "쇼핑몰 만들고 싶어")
    private String userPrompt;

    @Schema(description = "선택한 기술 스택 ID 리스트", example = "[1, 36]")
    private List<Long> techStackIds;

    // 🔥 이 부분이 반드시 추가되어야 합니다!
    @Schema(description = "선호하는 프로젝트 기간", example = "1~2개월")
    private String duration;
}