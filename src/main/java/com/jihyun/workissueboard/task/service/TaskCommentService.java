package com.jihyun.workissueboard.task.service;

import com.jihyun.workissueboard.task.dto.TaskComment;
import com.jihyun.workissueboard.task.dto.TaskCommentForm;
import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.mapper.EmployeeMapper;
import com.jihyun.workissueboard.task.mapper.TaskCommentMapper;
import com.jihyun.workissueboard.task.mapper.TaskMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TaskCommentService {

    private static final int MAX_CONTENT_LENGTH = 500;

    private final TaskCommentMapper taskCommentMapper;
    private final TaskMapper taskMapper;
    private final EmployeeMapper employeeMapper;

    /** 코멘트·업무·사원 매퍼 주입 */
    public TaskCommentService(
            TaskCommentMapper taskCommentMapper,
            TaskMapper taskMapper,
            EmployeeMapper employeeMapper) {
        this.taskCommentMapper = taskCommentMapper;
        this.taskMapper = taskMapper;
        this.employeeMapper = employeeMapper;
    }

    /** 업무 코멘트 오래된순 조회 */
    public List<TaskComment> getCommentsByTaskId(Long taskId) {
        return taskCommentMapper.findCommentsByTaskId(taskId);
    }

    /** 진행 중 업무 코멘트 등록 */
    public void createComment(Long taskId, TaskCommentForm commentForm) {
        validateTaskInProgress(taskId);
        validateContent(commentForm.getContent());
        if (commentForm.getAuthorId() == null
                || employeeMapper.countActiveById(commentForm.getAuthorId()) == 0) {
            throw new TaskCommentException("authorId", "작성자를 선택해 주세요.", false);
        }

        if (taskCommentMapper.insertComment(
                taskId, commentForm.getAuthorId(), commentForm.getContent()) != 1) {
            throw unavailableCommentTask(taskId);
        }
    }

    /** 진행 중 업무 코멘트 수정 */
    public void updateComment(Long taskId, Long commentId, TaskCommentForm commentForm) {
        validateTaskInProgress(taskId);
        validateContent(commentForm.getContent());

        if (taskCommentMapper.updateComment(taskId, commentId, commentForm.getContent()) != 1) {
            throw unavailableCommentTask(taskId);
        }
    }

    /** 업무 진행 상태 확인 */
    private void validateTaskInProgress(Long taskId) {
        TaskForm taskForm = taskMapper.findTaskFormById(taskId);
        if (taskForm == null) {
            throw new TaskCommentException("content", "존재하지 않는 업무입니다.", true);
        }
        if (!"진행중".equals(taskForm.getTaskStatus())) {
            throw new TaskCommentException("content", "완료된 업무의 코멘트는 등록·수정할 수 없습니다.", true);
        }
    }

    /** 코멘트 내용 확인 */
    private void validateContent(String content) {
        if (content == null || content.isBlank() || content.length() > MAX_CONTENT_LENGTH) {
            throw new TaskCommentException("content", "코멘트는 필수이며 500자 이내로 입력해 주세요.", false);
        }
    }

    /** 저장 시 업무 상태 변경 여부 확인 */
    private TaskCommentException unavailableCommentTask(Long taskId) {
        TaskForm taskForm = taskMapper.findTaskFormById(taskId);
        if (taskForm == null) {
            return new TaskCommentException("content", "존재하지 않는 업무입니다.", true);
        }
        if (!"진행중".equals(taskForm.getTaskStatus())) {
            return new TaskCommentException("content", "완료된 업무의 코멘트는 등록·수정할 수 없습니다.", true);
        }
        return new TaskCommentException("content", "수정할 코멘트를 찾을 수 없습니다.", true);
    }

    public static class TaskCommentException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final String field;
        private final boolean conflict;

        /** 입력 오류 항목과 상태 저장 */
        public TaskCommentException(String field, String message, boolean conflict) {
            super(message);
            this.field = field;
            this.conflict = conflict;
        }

        /** 오류 입력 항목 반환 */
        public String getField() {
            return field;
        }

        /** 충돌 오류 여부 반환 */
        public boolean isConflict() {
            return conflict;
        }
    }
}
