package com.clientnest.crm.model;

import java.time.LocalDateTime;

/**
 * Feedback, as defined by the instructor's data structure:
 * feedbackId, submitter, feedbackTime, content, productId, status.
 */
public class Feedback {
    private int feedbackId;
    private String submitter;
    private LocalDateTime feedbackTime;
    private String content;
    private Integer productId;
    private FeedbackStatus status = FeedbackStatus.PENDING;

    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }
    public String getSubmitter() { return submitter; }
    public void setSubmitter(String submitter) { this.submitter = submitter; }
    public LocalDateTime getFeedbackTime() { return feedbackTime; }
    public void setFeedbackTime(LocalDateTime feedbackTime) { this.feedbackTime = feedbackTime; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public FeedbackStatus getStatus() { return status; }
    public void setStatus(FeedbackStatus status) { this.status = status; }
}
