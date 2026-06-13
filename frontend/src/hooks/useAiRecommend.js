import { useState } from "react";

const useAiRecommend = () => {
  const [result, setResult] = useState(() => {
    const saved = sessionStorage.getItem("aiResult");
    return saved ? JSON.parse(saved) : null;
  });
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);

  // 🔥 변경점: userPrompt라는 문자열 대신 requestData라는 '객체'를 받습니다.
  const getRecommendation = async (requestData) => {
    setIsLoading(true);
    setError(null);
    try {
      const response = await fetch("http://localhost:8080/api/ai/recommend", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        // 🔥 변경점: 프론트에서 넘어온 requestData 객체를 그대로 body에 실어서 보냅니다.
        body: JSON.stringify(requestData),
      });

      if (!response.ok) {
        throw new Error("AI 추천을 불러오는 중 문제가 발생했습니다.");
      }

      const data = await response.json();
      setResult(data);
      sessionStorage.setItem("aiResult", JSON.stringify(data));

    } catch (err) {
      setError(err.message);
    } finally {
      setIsLoading(false);
    }
  };

  return { result, isLoading, error, getRecommendation };
};

export default useAiRecommend;