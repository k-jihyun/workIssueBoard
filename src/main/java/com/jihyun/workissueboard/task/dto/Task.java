package com.jihyun.workissueboard.task.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy.MM.dd");

    private Long taskId;
    private String title;
    private String content;
    private String requesterName;
    private String assigneeName;
    private String priority;
    private String taskStatus;
    private Integer progress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 업무 식별자 반환 */
    public Long getTaskId() {
        return taskId;
    }

    /** 업무 식별자 설정 */
    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    /** 업무 제목 반환 */
    public String getTitle() {
        return title;
    }

    /** 업무 제목 설정 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** 업무 내용 반환 */
    public String getContent() {
        return content;
    }

    /** 업무 내용 설정 */
    public void setContent(String content) {
        this.content = content;
    }

    /** 요청자 이름 반환 */
    public String getRequesterName() {
        return requesterName;
    }

    /** 요청자 이름 설정 */
    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    /** 담당자 이름 반환 */
    public String getAssigneeName() {
        return assigneeName;
    }

    /** 담당자 이름 설정 */
    public void setAssigneeName(String assigneeName) {
        this.assigneeName = assigneeName;
    }

    /** 업무 우선순위 반환 */
    public String getPriority() {
        return priority;
    }

    /** 업무 우선순위 설정 */
    public void setPriority(String priority) {
        this.priority = priority;
    }

    /** 업무 상태 반환 */
    public String getTaskStatus() {
        return taskStatus;
    }

    /** 업무 상태 설정 */
    public void setTaskStatus(String taskStatus) {
        this.taskStatus = taskStatus;
    }

    /** 업무 진행률 반환 */
    public Integer getProgress() {
        return progress;
    }

    /** 업무 진행률 설정 */
    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    /** 업무 등록 시각 반환 */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** 업무 등록 시각 설정 */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** 업무 등록일 표시 형식 변환 */
    public String getCreatedAtDisplay() {
        return createdAt == null ? "" : createdAt.format(DATE_FORMATTER);
    }

    /** 업무 수정 시각 반환 */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** 업무 수정 시각 설정 */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** 수정된 업무의 수정일 표시 형식 변환 */
    public String getUpdatedAtDisplay() {
        if (createdAt == null || updatedAt == null || createdAt.equals(updatedAt)) {
            return "";
        }
        return updatedAt.format(DATE_FORMATTER);
    }
}
