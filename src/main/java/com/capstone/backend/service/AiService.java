package com.capstone.backend.service;

import com.capstone.backend.dto.AiRecommendResponse;
import com.capstone.backend.dto.RecommendationDto;
import com.capstone.backend.entity.Project;
import com.capstone.backend.entity.TechStack;
import com.capstone.backend.entity.User;
import com.capstone.backend.repository.ProjectRepository;
import com.capstone.backend.repository.TechStackRepository;
import com.capstone.backend.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TechStackRepository techStackRepository;
    private final ObjectMapper objectMapper;

    private final RestTemplate restTemplate = new RestTemplate();
    private final Map<String, Long> dynamicTechLookupMap = new ConcurrentHashMap<>();

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Value("${gemini.api.key}")
    private String apiKey;

    @PostConstruct
    public void initTechLookupMap() {
        List<TechStack> allStacks = techStackRepository.findAll();

        for (TechStack stack : allStacks) {
            Long id = stack.getId();
            if (stack.getName() != null) {
                dynamicTechLookupMap.put(stack.getName().toLowerCase().replace(" ", ""), id);
            }
            if (stack.getKeywords() != null) {
                for (String kw : stack.getKeywords().split(",")) {
                    dynamicTechLookupMap.put(kw.trim().toLowerCase().replace(" ", ""), id);
                }
            }
        }
        log.info("🔥 [AiService] 키워드 맵 로드 완료. 총 {}개", dynamicTechLookupMap.size());
    }

    // 🔥 파라미터에 String duration 추가
    @Transactional(readOnly = true)
    public AiRecommendResponse getRecommendation(Long userId, String userPrompt, List<Long> techStackIds, String duration) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));

        List<Project> projects = new ArrayList<>();

        boolean hasTechs = techStackIds != null && !techStackIds.isEmpty();
        boolean hasDuration = duration != null && !duration.trim().isEmpty();

        // 1. [Hard Filter - 우선순위 1] 기술 스택과 기간을 '모두' 고려하여 엄격하게 필터링
        if (hasTechs || hasDuration) {
            projects = projectRepository.findByConditions(
                    hasTechs ? techStackIds : null,
                    hasDuration ? duration : null,
                    PageRequest.of(0, 50)
            ).getContent();
        }

        // 2. [Hard Filter - 완화] 위 조건으로 찾았는데 결과가 없다면? -> 기간 조건은 빼고 '기술 스택'만으로 다시 검색
        if (projects.isEmpty() && hasTechs) {
            projects = projectRepository.findByTechStackIds(techStackIds, PageRequest.of(0, 50)).getContent();
        }

        // 3. [Soft Filter] 버튼 선택이 아예 없고 자연어 프롬프트만 있을 경우 텍스트 매칭
        if (projects.isEmpty() && userPrompt != null && !userPrompt.trim().isEmpty()) {
            Long targetTechStackId = dynamicTechLookupMap.entrySet().stream()
                    .filter(entry -> userPrompt.toLowerCase().contains(entry.getKey()))
                    .map(Map.Entry::getValue)
                    .findFirst().orElse(null);

            if (targetTechStackId != null) {
                projects = projectRepository.findByTechStackId(targetTechStackId, PageRequest.of(0, 50)).getContent();
            }
        }

        // 4. [Fallback] 그래도 없으면 최신 프로젝트 50개 로딩 (AI가 판단하도록 던짐)
        if (projects.isEmpty()) {
            projects = projectRepository.findAll(PageRequest.of(0, 50)).getContent();
        }

        if (projects.isEmpty()) {
            return AiRecommendResponse.builder().recommendations(new ArrayList<>()).build();
        }

        // 5. 프로젝트 데이터 문자열 변환
        String projectData = projects.stream().map(p -> {
            String stacks = p.getProjectTechStacks().isEmpty() ? "지정안됨" :
                    p.getProjectTechStacks().stream().map(pts -> pts.getTechStack().getName()).collect(Collectors.joining(", "));
            return String.format("ID: %d | 제목: %s | 스택: %s | 기간: %s | 내용: %s",
                    p.getId(), p.getTitle(), stacks, p.getTerm(), p.getContent());
        }).collect(Collectors.joining("\n"));

        // 6. 프롬프트 생성 (🔥 기술 스택, 기간, 목적을 모두 AI에게 명시적으로 전달)
        String finalPrompt = String.format("""
            당신은 최고의 개발자 커리어 매칭 AI입니다. [사용자 조건]에 맞춰 [프로젝트 목록] 중 최적의 프로젝트를 최대 3개 추천하세요.
            
            [사용자 조건]
            - 선호 기술 스택: %s
            - 선호 프로젝트 기간: %s
            - 구체적 상황 및 목적: %s
            
            [프로젝트 목록]
            %s
            
            [미션]
            1. 사용자의 기술 스택, 기간, 목적(예: 쇼핑몰, 대기업 취업 등)에 가장 부합하는 프로젝트를 분석하세요.
            2. 매칭 점수(matching_score)는 조건 일치도에 따라 0~100 사이로 평가하세요.
            3. reason(추천 이유)에는 "왜 이 프로젝트가 사용자의 스택/기간/목적에 딱 맞는지" 구체적으로 적어주세요.
            4. 절대로 인사말이나 다른 텍스트를 출력하지 말고, 오직 아래 예시와 같은 JSON 배열(`[ ]`) 형식으로만 반환하세요.
            
            [응답 형식 예시]
            [{"project_id": 1, "matching_score": 95, "reason": "Node.js 스택과 1~2개월 기간 조건에 부합하며, 대기업 트래픽 처리 경험을 쌓기 좋습니다."}]
            """,
                (hasTechs ? techStackIds.toString() : "상관없음"),
                (hasDuration ? duration : "상관없음"),
                (userPrompt != null ? userPrompt : "없음"),
                projectData);

        return processAiResponse(finalPrompt);
    }

    private AiRecommendResponse processAiResponse(String finalPrompt) {
        try {
            String aiJsonResponse = callGeminiApi(finalPrompt);
            if (aiJsonResponse == null || aiJsonResponse.isEmpty()) {
                return AiRecommendResponse.builder().recommendations(new ArrayList<>()).build();
            }

            int startIndex = aiJsonResponse.indexOf('[');
            int endIndex = aiJsonResponse.lastIndexOf(']');
            if (startIndex != -1 && endIndex != -1) {
                aiJsonResponse = aiJsonResponse.substring(startIndex, endIndex + 1);
            } else {
                return AiRecommendResponse.builder().recommendations(new ArrayList<>()).build();
            }

            List<AiResultDto> aiResults = objectMapper.readValue(aiJsonResponse, new TypeReference<List<AiResultDto>>() {});
            List<Long> recommendedIds = aiResults.stream().map(AiResultDto::getProject_id).filter(Objects::nonNull).collect(Collectors.toList());
            List<Project> fullProjects = projectRepository.findAllById(recommendedIds);
            Map<Long, Project> projectMap = fullProjects.stream().collect(Collectors.toMap(Project::getId, p -> p));

            List<RecommendationDto> recommendations = aiResults.stream()
                    .map(ai -> {
                        Project realProject = projectMap.get(ai.getProject_id());
                        return (realProject == null) ? null : RecommendationDto.builder()
                                .project_id(realProject.getId())
                                .title(realProject.getTitle())
                                .matching_score(ai.getMatching_score())
                                .reason(ai.getReason())
                                .build();
                    })
                    .filter(Objects::nonNull).collect(Collectors.toList());

            return AiRecommendResponse.builder().recommendations(recommendations).build();
        } catch (Exception e) {
            log.error("AI 추천 에러 또는 JSON 파싱 에러: ", e);
            return AiRecommendResponse.builder().recommendations(new ArrayList<>()).build();
        }
    }

    private String callGeminiApi(String prompt) {
        String url = apiUrl + "?key=" + apiKey;
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of("responseMimeType", "application/json")
        );
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, new HttpHeaders() {{ setContentType(MediaType.APPLICATION_JSON); }});
        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
        try {
            return objectMapper.readTree(response.getBody()).path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
        } catch (Exception e) {
            return "[]";
        }
    }

    @lombok.Getter @lombok.Setter
    public static class AiResultDto {
        private Long project_id;
        private int matching_score;
        private String reason;
    }
}