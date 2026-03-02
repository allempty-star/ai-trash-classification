package com.example.demo.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.demo.service.AiService;
import com.example.demo.utils.AiUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/quiz")
@CrossOrigin(origins = "*") // 允许前端跨域调用
public class QuizController {
    @Autowired
    private AiService aiService;
    // --- 内存缓存：用来存正确答案 ---
    // Key: quizId (题目的身份证号)
    // Value: 题目信息的完整对象 (包含答案和解析)
    private static final Map<String, JSONObject> quizCache = new ConcurrentHashMap<>();

    /**
     * 1. 生成题目接口
     */
    @GetMapping("/generate")
    public Map<String, Object> generate(@RequestParam(defaultValue = "local") String engine) {

        System.out.println("1. 前端请求进来了！用户选择的引擎是：" + engine);
        // 1. 调用 AI
        String[] topics = {"可回收物", "有害垃圾", "厨余垃圾", "其他垃圾"};
        String randomTopic = topics[(int)(Math.random() * topics.length)];
        String rawAiResponse = aiService.generateQuiz(randomTopic, engine);//随机选个主题
        if (rawAiResponse == null) {
            return Map.of("code", 500, "msg", "AI 引擎调用失败，请检查本地 Ollama 是否启动或模型名称是否正确");
        }
        System.out.println("2. AI 返回的原始数据: " + rawAiResponse);
        // 2. 清洗 JSON
        String cleanJson = AiUtils.cleanJson(rawAiResponse);
        System.out.println("3. 清洗后的数据: " + cleanJson);
        // 3. 转成对象
        JSONObject quizObj = JSON.parseObject(cleanJson);

        // 4. 生成一个唯一 ID (身份证)
        String quizId = UUID.randomUUID().toString();

        // 5.把完整答案存进服务器内存
        quizCache.put(quizId, quizObj);

        // 6. 构造返回给前端的数据 (把答案抠掉)
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("data", Map.of(
                "quizId", quizId,
                "question", quizObj.getString("question")
                // 注意：这里绝对不返回 isCorrect 和 explanation
        ));

        return response;
    }

    /**
     * 2. 提交答案接口
     */
    @PostMapping("/submit")
    public Map<String, Object> submit(@RequestBody Map<String, Object> params) {
        String quizId = (String) params.get("quizId");
        Boolean userChoice = (Boolean) params.get("choice"); // true 或 false

        // 1. 去内存里找这道题

        JSONObject correctQuiz = quizCache.get(quizId);

        if (correctQuiz == null) {
            return Map.of("code", 400, "msg", "题目已过期或不存在");
        }

        // 2. 比对答案
        boolean isCorrectAnswer = correctQuiz.getBoolean("isCorrect");
        boolean userWin = (userChoice == isCorrectAnswer);

        // 3. 构造返回结果 (这时候才把解析发给前端)
        Map<String, Object> result = new HashMap<>();
        result.put("isCorrect", userWin); // 告诉前端对错
        result.put("correctAnswer", isCorrectAnswer); // 告诉正确答案是啥
        result.put("explanation", correctQuiz.getString("explanation")); // 发送解析
        result.put("points", userWin ? 10 : 0); // 如果对了，前端展示+10

        // 5. 清理缓存 (答完就删，防止内存爆炸)
        quizCache.remove(quizId);

        return Map.of("code", 200, "data", result);
    }
}