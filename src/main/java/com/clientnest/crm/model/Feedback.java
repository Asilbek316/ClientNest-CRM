package com.clientnest.crm.model;

import java.time.LocalDateTime;

/** Service feedback submitted by a customer. */
public class Feedback {
    private int feedbackId;
    private Integer customerId;
    private String submitterName;
    private LocalDateTime feedbackTime;
    private String content;
    private Integer productId;
    private String productName;
    private FeedbackStatus status = FeedbackStatus.PENDING;

    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public String getSubmitterName() { return submitterName; }
    public void setSubmitterName(String submitterName) { this.submitterName = submitterName; }
    public LocalDateTime getFeedbackTime() { return feedbackTime; }
    public void setFeedbackTime(LocalDateTime feedbackTime) { this.feedbackTime = feedbackTime; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public FeedbackStatus getStatus() { return status; }
    public void setStatus(FeedbackStatus status) { this.status = status; }
}
