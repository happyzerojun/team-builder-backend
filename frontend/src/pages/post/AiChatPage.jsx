import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import useAiRecommend from "../../hooks/useAiRecommend";
import PostCard from "../../components/post/PostCard";
import styles from "./AiChatPage.module.css";

const TECH_MAP_WITH_ID = {
  "프론트엔드": [
    { id: 1, name: "React" }, { id: 2, name: "Vue" }, { id: 3, name: "Angular" },
    { id: 4, name: "Next.js" }, { id: 5, name: "Svelte" }, { id: 6, name: "TypeScript" },
    { id: 7, name: "JavaScript" }, { id: 8, name: "HTML/CSS" }, { id: 9, name: "Tailwind" }
  ],
  "백엔드": [
    { id: 10, name: "Spring Boot" }, { id: 11, name: "Node.js" }, { id: 12, name: "Django" },
    { id: 13, name: "FastAPI" }, { id: 14, name: "Flask" }, { id: 15, name: "Express" },
    { id: 16, name: "NestJS" }, { id: 17, name: "Java" }, { id: 18, name: "Python" },
    { id: 19, name: "Go" }, { id: 20, name: "Kotlin" }, { id: 21, name: "MySQL" },
    { id: 22, name: "PostgreSQL" }, { id: 23, name: "MongoDB" }, { id: 24, name: "Redis" },
    { id: 25, name: "Oracle" }, { id: 26, name: "SQLite" }
  ],
  "인프라/기타": [
    { id: 27, name: "Firebase" }, { id: 28, name: "AWS" }, { id: 29, name: "Docker" },
    { id: 30, name: "Kubernetes" }, { id: 31, name: "CI/CD" }, { id: 32, name: "GCP" },
    { id: 33, name: "Azure" }, { id: 34, name: "Nginx" }, { id: 35, name: "Linux" },
    { id: 36, name: "Git" }, { id: 37, name: "Figma" }, { id: 38, name: "Unity" },
    { id: 39, name: "Flutter" }, { id: 40, name: "React Native" }, { id: 41, name: "Swift" },
    { id: 42, name: "Kotlin(Android)" }, { id: 43, name: "Kotlin(iOS)" }
  ]
};

const DURATION_OPTIONS = [
  { label: "1개월 내", value: "1개월 이내" },
  { label: "1~2개월", value: "1~2개월" },
  { label: "2~3개월", value: "2~3개월" },
  { label: "3~6개월", value: "3~6개월" },
  { label: "6개월 이상", value: "6개월 이상" },
];

// 🔥 로딩 중에 보여줄 텍스트 배열 (시간이 지날수록 바뀜)
const LOADING_MESSAGES = [
  "🔍 사용자님의 조건을 분석 중입니다...",
  "🗂️ 데이터베이스에서 기술 스택을 필터링하고 있어요.",
  "⏳ 선택하신 기간에 맞는 프로젝트를 찾는 중입니다...",
  "🤖 AI가 프로젝트와 사용자님의 목표를 매칭 중입니다!",
  "💡 거의 다 왔어요! 추천 이유를 작성하는 중입니다..."
];

export default function AiChatPage() {
  const navigate = useNavigate();

  const [selectedTechIds, setSelectedTechIds] = useState(() => JSON.parse(sessionStorage.getItem("aiTechs")) || []);
  const [duration, setDuration] = useState(() => sessionStorage.getItem("aiDuration") || "");
  const [freeText, setFreeText] = useState(() => sessionStorage.getItem("aiFreeText") || "");
  const [activeTab, setActiveTab] = useState(() => sessionStorage.getItem("aiActiveTab") || "프론트엔드");

  // 🔥 동적 로딩 텍스트를 위한 상태
  const [loadingTextIndex, setLoadingTextIndex] = useState(0);

  const { result, isLoading, error, getRecommendation } = useAiRecommend();

  useEffect(() => {
    sessionStorage.setItem("aiTechs", JSON.stringify(selectedTechIds));
    sessionStorage.setItem("aiDuration", duration);
    sessionStorage.setItem("aiFreeText", freeText);
    sessionStorage.setItem("aiActiveTab", activeTab);
  }, [selectedTechIds, duration, freeText, activeTab]);

  // 🔥 로딩 중일 때 3.5초마다 텍스트를 변경하는 로직
  useEffect(() => {
    let interval;
    if (isLoading) {
      setLoadingTextIndex(0); // 처음 시작할 땐 첫 번째 메시지로 초기화
      interval = setInterval(() => {
        setLoadingTextIndex((prevIndex) => {
          // 마지막 메시지에 도달하면 더 이상 넘어가지 않고 유지
          if (prevIndex >= LOADING_MESSAGES.length - 1) return prevIndex;
          return prevIndex + 1;
        });
      }, 3500); // 3.5초마다 메시지 전환 (총 16초 정도 걸리므로 4~5번 바뀜)
    }
    return () => clearInterval(interval);
  }, [isLoading]);

  const toggleTech = (techId) => {
    setSelectedTechIds((prev) =>
      prev.includes(techId) ? prev.filter((id) => id !== techId) : [...prev, techId]
    );
  };

  const handleSubmit = () => {
    if (selectedTechIds.length === 0 && !duration && !freeText.trim()) {
      alert("기술스택, 기간 중 하나 이상 선택하거나 내용을 입력해주세요.");
      return;
    }

    const requestData = {
      userId: 2,
      userPrompt: freeText.trim() || "",
      techStackIds: selectedTechIds,
      duration: duration
    };

    getRecommendation(requestData);
  };

  const recommendedPosts = result?.recommendations?.map((item) => ({
    id: item.project_id,
    title: item.title,
    description: item.reason,
    tags: [`매칭 ${item.matching_score}%`],
    level: "AI 추천",
    createdAt: new Date().toLocaleDateString(),
    author: "AI 멘토"
  })) || [];

  return (
    <div className={styles.page}>
      <h1 className={styles.title}>🤖 맞춤형 프로젝트 AI 추천</h1>
      <p className={styles.subtitle}>스택, 기간, 그리고 나의 목표(예: 대기업 취업, 쇼핑몰 개발)를 알려주세요.</p>

      <section className={styles.section}>
        <span className={styles.label}>관심 기술스택</span>
        <div className={styles.tabs}>
          {Object.keys(TECH_MAP_WITH_ID).map((cat) => (
            <button key={cat} className={`${styles.tab} ${activeTab === cat ? styles.tabOn : ""}`} onClick={() => setActiveTab(cat)}>
              {cat}
            </button>
          ))}
        </div>
        <div className={styles.chips}>
          {TECH_MAP_WITH_ID[activeTab].map((tech) => (
            <button
              key={tech.id}
              className={`${styles.chip} ${selectedTechIds.includes(tech.id) ? styles.chipOn : ""}`}
              onClick={() => toggleTech(tech.id)}
            >
              {tech.name}
            </button>
          ))}
        </div>
      </section>

      <section className={styles.section}>
        <span className={styles.label}>선호 프로젝트 기간</span>
        <div className={styles.chips}>
          {DURATION_OPTIONS.map((opt) => (
            <button key={opt.value} className={`${styles.chip} ${duration === opt.value ? styles.chipOn : ""}`} onClick={() => setDuration(duration === opt.value ? "" : opt.value)}>
              {opt.label}
            </button>
          ))}
        </div>
      </section>

      <section className={styles.section}>
        <span className={styles.label}>나의 상황 및 목적 (중요도 ⭐️⭐️⭐️)</span>
        <textarea
          className={styles.textarea}
          value={freeText}
          onChange={(e) => setFreeText(e.target.value)}
          rows={3}
          placeholder="예: 나는 쇼핑몰 쪽 개발을 하고 싶어. 혹은 대기업에 지원하기 위해 트래픽을 다루는 경험이 필요해."
        />
      </section>

      <button className={styles.submitBtn} onClick={handleSubmit} disabled={isLoading}>
        {isLoading ? "로딩 중..." : "AI에게 추천받기"}
      </button>

      <div className={styles.resultArea}>
        {/* 🔥 로딩 중일 때 동적 메시지를 보여주는 UI 추가 */}
        {isLoading && (
          <div className={styles.loadingContainer}>
            <div className={styles.spinner}></div>
            <p className={styles.loadingText}>{LOADING_MESSAGES[loadingTextIndex]}</p>
          </div>
        )}

        {!isLoading && error && <p className={styles.errorText}>{error}</p>}

        {!isLoading && result?.recommendations?.length === 0 && !error && (
            <p className={styles.errorText}>현재 조건에 맞는 프로젝트가 없습니다. 조건을 조금 완화해 보세요!</p>
        )}

        {!isLoading && (
          <div className={styles.cardGrid}>
            {recommendedPosts.map((post) => (
              <PostCard key={post.id} post={post} onClick={() => navigate(`/post/${post.id}`)} isAiResult={true} />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}