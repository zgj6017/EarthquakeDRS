package com.zhilian.backend.service;

import com.zhilian.backend.config.DeepSeekConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
     * @Author: zgj
     * @Date: 2026/12/6 09:00
     * @Description: DeepSeek AI服务类，用于调用DeepSeek API进行应急响应人员能力评价
     **/
@Service
public class DeepSeekService {

    private static final Logger logger = LoggerFactory.getLogger(DeepSeekService.class);

    private final DeepSeekConfig deepSeekConfig;
    private final RestTemplate restTemplate;

    /**
     * @Author: zgj
     * @Date: 2026/12/6 09:15
     * @Param: deepSeekConfig - DeepSeek配置类
     * @Return: 无
     * @Description: 构造函数，注入配置依赖
     **/
    public DeepSeekService(DeepSeekConfig deepSeekConfig) {
        this.deepSeekConfig = deepSeekConfig;
        this.restTemplate = new RestTemplate();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/6 09:30
     * @Param: userName - 用户姓名, role - 角色, drillHistory - 演练历史记录, taskHistory - 任务完成历史, capabilityScore - 能力评分数据
     * @Return: String - AI评价结果和建议
     * @Description: 调用DeepSeek API评价应急响应人员能力
     **/
    public String evaluateResponder(String userName, String role, String drillHistory,
                                   String taskHistory, String capabilityScore) {
        try {
            logger.info("开始调用 DeepSeek API，用户: {}, 角色: {}", userName, role);
            
            String prompt = buildEvaluationPrompt(userName, role, drillHistory, taskHistory, capabilityScore);
            String result = callDeepSeekApi(prompt);
            
            logger.info("DeepSeek API 调用成功，用户: {}", userName);
            return result;
        } catch (Exception e) {
            logger.error("调用 DeepSeek API 失败，用户: {}", userName, e);
            return "评价服务暂时不可用，请稍后重试。错误信息: " + e.getMessage();
        }
    }

    /**
     * 构建评价提示词
     */
    private String buildEvaluationPrompt(String userName, String role, String drillHistory,
                                       String taskHistory, String capabilityScore) {
        // 根据角色判断是管理员还是应急响应人员
        boolean isAdmin = role != null && (role.contains("管理员") || role.equals("admin"));
        
        if (isAdmin) {
            // 管理员评价：评价任务发布及改进建议
            return String.format("""
                你是一位专业的灾备演练管理专家。请根据以下数据对管理员发布的演练任务进行评估：

                管理员信息：
                - 姓名：%s
                - 角色：系统管理员

                演练历史记录：
                %s

                任务完成历史：
                %s

                能力评分数据：
                %s

                请从以下几个方面进行评价：
                1. 任务设计质量：演练场景设置是否合理、任务难度是否适中
                2. 资源配置合理性：人员分配、设备调度是否优化
                3. 时间把控能力：RTO/RPO 目标设定是否科学
                4. 应急响应评估：对演练中出现的问题处理是否及时有效
                5. 改进建议：针对演练中发现的问题，提出优化任务设计和应急流程的具体建议

                请用专业、客观的语言给出评价，重点关注如何改进演练任务设计和应急流程。用中文回复。
                """,
                userName, drillHistory, taskHistory, capabilityScore);
        } else {
            // 应急响应人员评价：个人能力提升建议
            return String.format("""
                你是一位专业的灾备演练教练。请根据以下数据对应急响应人员进行个人能力评估，并给出针对性的提升建议：

                人员信息：
                - 姓名：%s
                - 角色：应急响应人员

                演练历史记录：
                %s

                任务完成历史：
                %s

                能力评分数据：
                %s

                请从以下几个方面进行评价：
                1. 技术能力：灾备切换、数据检查、故障处理等技能水平
                2. 响应速度：任务响应时间、RTO/RPO 达标情况
                3. 协作能力：与其他人员的配合、沟通效率
                4. 应急意识：对突发事件的判断和处理能力
                5. 改进建议：针对本次演练中发现的技术不足，给出具体的学习和提升建议

                请用鼓励性、专业的语言给出评价，重点关注如何帮助该人员提升技术能力。用中文回复。
                """,
                userName, drillHistory, taskHistory, capabilityScore);
        }
    }

    /**
     * 调用 DeepSeek API
     */
    private String callDeepSeekApi(String prompt) {
        // 检查 API Key 是否配置
        if (deepSeekConfig.getApiKey() == null || deepSeekConfig.getApiKey().trim().isEmpty()) {
            logger.warn("DeepSeek API Key 未配置");
            return "请先设置环境变量 DEEPSEEK_API_KEY 后再试。\n" +
                   "设置方式：\n" +
                   "- Windows: set DEEPSEEK_API_KEY=sk-your-api-key\n" +
                   "- Linux/Mac: export DEEPSEEK_API_KEY=sk-your-api-key\n" +
                   "- 或在 IDE 运行配置中添加环境变量";
        }

        try {
            String url = deepSeekConfig.getBaseUrl() + "/chat/completions";

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + deepSeekConfig.getApiKey());

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", deepSeekConfig.getModel());
            
            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            
            requestBody.put("messages", new Object[]{message});

            // 创建请求
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            logger.debug("发送请求到 DeepSeek API: {}", url);
            
            // 发送请求
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null) {
                    return parseResponse(responseBody);
                } else {
                    return "DeepSeek API 返回空响应";
                }
            } else {
                logger.error("DeepSeek API 返回错误状态码: {}", response.getStatusCode());
                return "DeepSeek API 请求失败，状态码：" + response.getStatusCode();
            }
        } catch (Exception e) {
            logger.error("调用 DeepSeek API 异常", e);
            return "调用 DeepSeek API 时发生异常: " + e.getMessage();
        }
    }

    /**
     * 解析响应
     */
    @SuppressWarnings("unchecked")
    private String parseResponse(Map<String, Object> response) {
        try {
            logger.debug("DeepSeek 响应内容: {}", response.toString());
            
            Object choicesObj = response.get("choices");
            if (choicesObj instanceof java.util.List) {
                java.util.List<?> choices = (java.util.List<?>) choicesObj;
                if (!choices.isEmpty()) {
                    Object firstChoice = choices.get(0);
                    if (firstChoice instanceof Map) {
                        Map<String, Object> choiceMap = (Map<String, Object>) firstChoice;
                        Object messageObj = choiceMap.get("message");
                        if (messageObj instanceof Map) {
                            Map<String, Object> messageMap = (Map<String, Object>) messageObj;
                            Object content = messageMap.get("content");
                            if (content instanceof String) {
                                String result = (String) content;
                                logger.debug("解析到评价内容，长度: {} 字符", result.length());
                                return result;
                            }
                        }
                    }
                }
            }
            return "无法解析 DeepSeek 响应: " + response.toString();
        } catch (Exception e) {
            logger.error("解析 DeepSeek 响应失败", e);
            return "解析响应失败: " + e.getMessage();
        }
    }
}
