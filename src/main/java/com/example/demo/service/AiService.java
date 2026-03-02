package com.example.demo.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class AiService {

    //Ollama 好像完美兼容 OpenAI 的接口格式

    private static final String API_URL = "http://192.168.1.102:11434/v1/chat/completions";
    private static final String API_KEY = "ollama";//这个没用，写着防止不加出bug
    private final RestTemplate restTemplate = new RestTemplate();

    public String generateQuiz(String topic, String engine) {

        if ("api".equals(engine)) {
                // 调用外部大模型 API 的逻辑 (比如阿里云百炼、DeepSeek 官方 API 等)
                return callCloudApi(topic);
        } else {
            // 否则默认使用你原来的本地 Ollama 逻辑
            return callLocalOllama(topic);
        }
    }
    private String callLocalOllama(String topic) {
        // 1. 构造 Prompt
        String prompt = String.format(
                "你是一个垃圾分类考官。请根据'%s'生成一道判断题。\n" +
                        "要求：\n" +
                        "1. 题目要有一定趣味性。\n" +
                        "2. 必须严格按照以下 JSON 格式返回，不要包含 markdown 标记，不要包含其他文字：\n" +
                        "{\"question\": \"题目内容\", \"isCorrect\": true, \"explanation\": \"解析...\"}\n" +
                        "注意：isCorrect 为 true 代表题目描述正确，false 代表错误。",
                topic
        );

        // 2. 构造请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + API_KEY);
        // 3. 构造请求体 (标准的 OpenAI 格式)
        Map<String, Object> body = new HashMap<>();
        body.put("model", "qwen3:8b");
        body.put("messages", new Object[]{
                Map.of("role", "user", "content", prompt)
        });
        body.put("temperature", 0.2);
        // 4. 发送请求
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        try {
            String response = restTemplate.postForObject(API_URL, request, String.class);

            // 5. 解析 AI 返回的复杂 JSON，只提取 content 部分
            JSONObject jsonRes = JSON.parseObject(response);
            String content = jsonRes.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");
            return content;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    private String callCloudApi(String topic) {

        System.out.println("调用了云端方法");
        // 1. 云端 API 的配置 (以 DeepSeek 官方 API 为例)
        String CLOUD_API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

        // ⚠️ 记得去官网申请你的 API Key 并替换这里
        String CLOUD_API_KEY = "sk-5bbc6c9322e042a19be9a732b6a8d579";

        // 使用的模型名称 (DeepSeek 是 deepseek-chat，阿里云百炼是 qwen-plus 等)
        String CLOUD_MODEL = "qwen3.5-flash";

        // 2. 构造 Prompt (和本地模型共用一套词)
        String prompt = String.format(
                "你是一个垃圾分类考官。请根据'%s'生成一道判断题。\n" +
                        "要求：\n" +
                        "1. 题目要有一定趣味性。\n" +
                        "2. 必须严格按照以下 JSON 格式返回，不要包含 markdown 标记，不要包含其他文字：\n" +
                        "{\"question\": \"题目内容\", \"isCorrect\": true, \"explanation\": \"解析...\"}\n" +
                        "注意：isCorrect 为 true 代表题目描述正确，false 代表错误。",
                topic
        );

        // 3. 构造请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + CLOUD_API_KEY);

        // 4. 构造请求体
        Map<String, Object> body = new HashMap<>();
        body.put("model", CLOUD_MODEL);
        body.put("messages", new Object[]{
                Map.of("role", "user", "content", prompt)
        });
        body.put("temperature", 0.4); // 0.4 比较适合出题，保证一定的稳定性和创意

        // 5. 发送请求
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        try {
            String response = restTemplate.postForObject(CLOUD_API_URL, request, String.class);

            // 6. 解析云端返回的 JSON
            JSONObject jsonRes = JSON.parseObject(response);
            return jsonRes.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");
        } catch (Exception e) {
            System.err.println("云端 API 调用失败: " + e.getMessage());
            return null; // 这里返回 null，交由 QuizController 去拦截并抛出 500 错误
        }
    }
}