package com.jihyun.workissueboard.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TaskForm {

    @NotBlank(message = "제목은 필수 입력입니다.")
    @Size(max = 100, message = "제목은 100자 이내로 입력해 주세요.")
    private String title;

    @Size(max = 1000, message = "내용은 1000자 이내로 입력해 주세요.")
    private String content;

    @NotNull(message = "요청자를 선택해 주세요.")
    private Long requesterId;

    private String requesterName;

    @NotNull(message = "담당자를 선택해 주세요.")
    private Long assigneeId;

    private String assigneeName;

    private String priority = "보통";

    private String taskStatus;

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

    /** 요청자 식별자 반환 */
    public Long getRequesterId() {
        return requesterId;
    }

    /** 요청자 식별자 설정 */
    public void setRequesterId(Long requesterId) {
        this.requesterId = requesterId;
    }

    /** 요청자 이름 반환 */
    public String getRequesterName() {
        return requesterName;
    }

    /** 요청자 이름 설정 */
    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    /** 담당자 식별자 반환 */
    public Long getAssigneeId() {
        return assigneeId;
    }

    /** 담당자 식별자 설정 */
    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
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
}
