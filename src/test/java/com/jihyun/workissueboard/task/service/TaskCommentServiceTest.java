package com.jihyun.workissueboard.task.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jihyun.workissueboard.task.dto.TaskCommentForm;
import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.mapper.EmployeeMapper;
import com.jihyun.workissueboard.task.mapper.TaskCommentMapper;
import com.jihyun.workissueboard.task.mapper.TaskMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskCommentServiceTest {

    @Mock
    private TaskCommentMapper taskCommentMapper;

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private TaskCommentService taskCommentService;

    /** 완료 업무 코멘트 등록 차단 */
    @Test
    void createCommentRejectsCompletedTask() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTaskStatus("완료");
        when(taskMapper.findTaskFormById(7L)).thenReturn(taskForm);

        assertThrows(
                TaskCommentService.TaskCommentException.class,
                () -> taskCommentService.createComment(7L, validCommentForm()));
        verify(taskCommentMapper, never()).insertComment(7L, 1L, "진행 상황");
    }

    /** 완료 업무 코멘트 수정 차단 */
    @Test
    void updateCommentRejectsCompletedTask() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTaskStatus("완료");
        when(taskMapper.findTaskFormById(7L)).thenReturn(taskForm);

        assertThrows(
                TaskCommentService.TaskCommentException.class,
                () -> taskCommentService.updateComment(7L, 3L, validCommentForm()));
        verify(taskCommentMapper, never()).updateComment(7L, 3L, "진행 상황");
    }

    /** 필수 본문이 없는 코멘트 등록 차단 */
    @Test
    void createCommentRejectsBlankContent() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTaskStatus("진행중");
        TaskCommentForm commentForm = validCommentForm();
        commentForm.setContent("  ");
        when(taskMapper.findTaskFormById(7L)).thenReturn(taskForm);

        assertThrows(
                TaskCommentService.TaskCommentException.class,
                () -> taskCommentService.createComment(7L, commentForm));
        verify(taskCommentMapper, never()).insertComment(7L, 1L, "  ");
    }

    /** 코멘트 본문 500자 초과 등록 차단 */
    @Test
    void createCommentRejectsContentOverLimit() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTaskStatus("진행중");
        TaskCommentForm commentForm = validCommentForm();
        commentForm.setContent("a".repeat(501));
        when(taskMapper.findTaskFormById(7L)).thenReturn(taskForm);

        assertThrows(
                TaskCommentService.TaskCommentException.class,
                () -> taskCommentService.createComment(7L, commentForm));
        verify(taskCommentMapper, never()).insertComment(7L, 1L, commentForm.getContent());
    }

    /** 재직하지 않는 작성자의 코멘트 등록 차단 */
    @Test
    void createCommentRejectsResignedAuthor() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTaskStatus("진행중");
        when(taskMapper.findTaskFormById(7L)).thenReturn(taskForm);
        when(employeeMapper.countActiveById(1L)).thenReturn(0);

        assertThrows(
                TaskCommentService.TaskCommentException.class,
                () -> taskCommentService.createComment(7L, validCommentForm()));
        verify(taskCommentMapper, never()).insertComment(7L, 1L, "진행 상황");
    }

    /** 500자 코멘트 등록 허용 */
    @Test
    void createCommentAcceptsContentAtLimit() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTaskStatus("진행중");
        TaskCommentForm commentForm = validCommentForm();
        commentForm.setContent("a".repeat(500));
        when(taskMapper.findTaskFormById(7L)).thenReturn(taskForm);
        when(employeeMapper.countActiveById(1L)).thenReturn(1);
        when(taskCommentMapper.insertComment(7L, 1L, commentForm.getContent())).thenReturn(1);

        taskCommentService.createComment(7L, commentForm);

        verify(taskCommentMapper).insertComment(7L, 1L, commentForm.getContent());
    }

    /** 유효한 코멘트 입력값 생성 */
    private TaskCommentForm validCommentForm() {
        TaskCommentForm commentForm = new TaskCommentForm();
        commentForm.setAuthorId(1L);
        commentForm.setContent("진행 상황");
        return commentForm;
    }
}
