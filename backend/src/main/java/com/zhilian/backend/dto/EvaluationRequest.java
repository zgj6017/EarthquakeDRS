package com.zhilian.backend.dto;

import java.util.List;

/**
     * @Author: zgj
     * @Date: 2026/12/6 09:30
     * @Description: 评价请求DTO，用于请求AI评价
     **/
public class EvaluationRequest {

    /** 用户ID */
    private Long userId;
    /** 用户姓名 */
    private String userName;
    /** 角色（admin/responder） */
    private String role;
    /** 演练历史记录 */
    private List<Object> drillHistory;
    /** 任务历史记录 */
    private List<Object> taskHistory;
    /** 能力评分 */
    private Object capabilityScore;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<Object> getDrillHistory() {
        return drillHistory;
    }

    public void setDrillHistory(List<Object> drillHistory) {
        this.drillHistory = drillHistory;
    }

    public List<Object> getTaskHistory() {
        return taskHistory;
    }

    public void setTaskHistory(List<Object> taskHistory) {
        this.taskHistory = taskHistory;
    }

    public Object getCapabilityScore() {
        return capabilityScore;
    }

    public void setCapabilityScore(Object capabilityScore) {
        this.capabilityScore = capabilityScore;
    }
}
