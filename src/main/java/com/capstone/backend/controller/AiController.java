package com.capstone.backend.controller;

import com.capstone.backend.dto.AiRecommendRequest;
import com.capstone.backend.dto.AiRecommendResponse;
import com.capstone.backend.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*") // 프론트엔드 통신 허용
@Tag(name = "AI Recommendation", description = "AI 기반 프로젝트 추천 API")
public class AiController {

    private final AiService aiService;

    @PostMapping("/recommend")
    @Operation(summary = "맞춤형 프로젝트 추천",
            description = "사용자의 프롬프트, 선택한 기술 스택 ID 리스트, 선호 기간을 분석하여 적합한 프로젝트를 추천합니다.")
    public ResponseEntity<AiRecommendResponse> recommendProject(
            @RequestBody AiRecommendRequest request) {

        // 1. 유저 ID 추출 (로그인 세션 등이 없는 경우 안전장치로 기본값 2L 사용)
        Long userId = request.getUserId();
        if (userId == null) {
            userId = 2L;
        }

        // 2. 요청 DTO에서 데이터 추출 (🔥 duration 추가됨)
        String prompt = request.getUserPrompt();
        List<Long> techStackIds = request.getTechStackIds();
        String duration = request.getDuration();

        // 3. 요청 정보 로그 기록 (🔥 duration 추가됨)
        log.info("🔍 [AI 추천 요청] 사용자 ID: {}, 프롬프트: {}, 선택 스택: {}, 기간: {}",
                userId, prompt, techStackIds, duration);

        // 4. 서비스 계층으로 ID 리스트와 기간(duration)을 모두 포함하여 전달!
        AiRecommendResponse response = aiService.getRecommendation(userId, prompt, techStackIds, duration);

        return ResponseEntity.ok(response);
    }
}