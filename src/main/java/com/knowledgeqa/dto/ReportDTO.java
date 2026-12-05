package com.knowledgeqa.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ReportDTO {
    // MySQL 用户信息
    private Long userId;
    private String username;
    private String role;
    
    // MySQL 统计
    private Integer questionCount;
    
    // MongoDB 统计
    private Long viewCount;
    private Long commentCount;
    private Double avgRating;
    private List<Map<String, Object>> recentActions;
    
    // 订单统计
    private Integer orderCount;
    private BigDecimal totalAmount;

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }


    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getQuestionCount() { return questionCount; }
    public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }

    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }

    public Long getCommentCount() { return commentCount; }
    public void setCommentCount(Long commentCount) { this.commentCount = commentCount; }

    public Double getAvgRating() { return avgRating; }
    public void setAvgRating(Double avgRating) { this.avgRating = avgRating; }

    public List<Map<String, Object>> getRecentActions() { return recentActions; }
    public void setRecentActions(List<Map<String, Object>> recentActions) { this.recentActions = recentActions; }

    public Integer getOrderCount() { return orderCount; }
    public void setOrderCount(Integer orderCount) { this.orderCount = orderCount; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    @Override
    public String toString() {
        return "ReportDTO{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", questionCount=" + questionCount +
                ", viewCount=" + viewCount +
                ", commentCount=" + commentCount +
                ", avgRating=" + avgRating +
                ", orderCount=" + orderCount +
                ", totalAmount=" + totalAmount +
                '}';
    }
}