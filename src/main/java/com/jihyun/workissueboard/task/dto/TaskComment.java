package com.jihyun.workissueboard.task.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TaskComment {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");

    private Long taskCommentId;
    private Long taskId;
    private Long authorId;
    private String authorName;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 코멘트 식별자 반환 */
    public Long getTaskCommentId() {
        return taskCommentId;
    }

    /** 코멘트 식별자 설정 */
    public void setTaskCommentId(Long taskCommentId) {
        this.taskCommentId = taskCommentId;
    }

    /** 업무 식별자 반환 */
    public Long getTaskId() {
        return taskId;
    }

    /** 업무 식별자 설정 */
    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    /** 작성자 식별자 반환 */
    public Long getAuthorId() {
        return authorId;
    }

    /** 작성자 식별자 설정 */
    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    /** 작성자 이름 반환 */
    public String getAuthorName() {
        return authorName;
    }

    /** 작성자 이름 설정 */
    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    /** 코멘트 내용 반환 */
    public String getContent() {
        return content;
    }

    /** 코멘트 내용 설정 */
    public void setContent(String content) {
        this.content = content;
    }

    /** 작성 시각 설정 */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** 수정 시각 설정 */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** 작성 시각 표시 */
    public String getCreatedAtDisplay() {
        return createdAt == null ? "" : createdAt.format(DATE_TIME_FORMATTER);
    }

    /** 코멘트 수정 여부 확인 */
    public boolean isEdited() {
        return createdAt != null && updatedAt != null && !createdAt.equals(updatedAt);
    }
}
