package com.zhilian.backend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilian.backend.common.Result;
import com.zhilian.backend.dto.EvaluationRequest;
import com.zhilian.backend.service.DeepSeekService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
     * @Author: zgj
     * @Date: 2026/12/6 10:00
     * @Description: AI评价控制器，提供应急响应人员能力评价接口
     **/
@RestController
@RequestMapping("/api/dr/evaluation")
@CrossOrigin(origins = "*")
public class EvaluationController {

    private static final Logger logger = LoggerFactory.getLogger(EvaluationController.class);

    private final DeepSeekService deepSeekService;
    private final ObjectMapper objectMapper;

    /**
     * @Author: zgj
     * @Date: 2026/12/6 10:15
     * @Param: deepSeekService - DeepSeek服务
     * @Return: 无
     * @Description: 构造函数，注入服务依赖
     **/
    public EvaluationController(DeepSeekService deepSeekService) {
        this.deepSeekService = deepSeekService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/6 10:30
     * @Param: request - 评价请求DTO
     * @Return: Result<String> - AI评价结果
     * @Description: 获取用户综合评价，调用DeepSeek API进行能力评估
     **/
    @PostMapping("/evaluate")
    public Result<String> evaluateResponder(@RequestBody EvaluationRequest request) {
        try {
            logger.info("开始评价用户: {}", request.getUserName());

            // 转换为可读文本 - 使用 JSON 序列化
            String drillHistory = convertToReadableText(request.getDrillHistory());
            String taskHistory = convertToReadableText(request.getTaskHistory());
            String capabilityScore = objectMapper.writeValueAsString(request.getCapabilityScore());

            // 调用 DeepSeek API 进行评价
            String evaluation = deepSeekService.evaluateResponder(
                    request.getUserName(),
                    request.getRole(),
                    drillHistory,
                    taskHistory,
                    capabilityScore
            );

            logger.info("用户 {} 评价完成", request.getUserName());
            return Result.success(evaluation);
        } catch (Exception e) {
            logger.error("评价用户失败", e);
            return Result.error("评价失败: " + e.getMessage());
        }
    }

    /**
     * 转换对象列表为可读文本
     */
    private String convertToReadableText(List<Object> items) {
        if (items == null || items.isEmpty()) {
            return "无记录";
        }
        try {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                String itemStr = objectMapper.writeValueAsString(items.get(i));
                sb.append(i + 1).append(". ").append(itemStr).append("\n");
            }
            return sb.toString();
        } catch (JsonProcessingException e) {
            logger.error("序列化失败", e);
            return "序列化失败";
        }
    }
}
