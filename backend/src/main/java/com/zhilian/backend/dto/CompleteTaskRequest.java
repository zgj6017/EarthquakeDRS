package com.zhilian.backend.dto;

import lombok.Data;

/**
     * @Author: zgj
     * @Date: 2026/12/3 16:30
     * @Description: 完成任务请求DTO，用于应急响应人员完成任务
     **/
@Data
public class CompleteTaskRequest {
    /** 任务结果描述 */
    private String taskResult;
    /** 响应时间（秒） */
    private Integer responseTimeSec;
}
