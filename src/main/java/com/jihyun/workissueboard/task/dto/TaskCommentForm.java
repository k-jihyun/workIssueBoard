package com.jihyun.workissueboard.task.dto;

public class TaskCommentForm {

    private Long authorId;
    private String content;

    /** 작성자 식별자 반환 */
    public Long getAuthorId() {
        return authorId;
    }

    /** 작성자 식별자 설정 */
    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    /** 코멘트 내용 반환 */
    public String getContent() {
        return content;
    }

    /** 코멘트 내용 설정 */
    public void setContent(String content) {
        this.content = content;
    }
}
