package com.jihyun.workissueboard.task.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jihyun.workissueboard.task.dto.Task;
import com.jihyun.workissueboard.task.dto.TaskCommentForm;
import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.service.TaskCommentService;
import com.jihyun.workissueboard.task.service.TaskCommentService.TaskCommentException;
import com.jihyun.workissueboard.task.service.TaskService;
import com.jihyun.workissueboard.task.service.TaskService.TaskPage;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @Mock
    private TaskCommentService taskCommentService;

    @InjectMocks
    private TaskController taskController;

    /** 목록 검색 조건과 페이지 정보를 모델에 전달 */
    @Test
    void getTasksPassesSearchFiltersAndPaginationToModel() {
        TaskPage taskPage = new TaskPage(List.of(), 2, 3, 21, "진행중", "긴급", "오류");
        when(taskService.getTaskPage(2, "진행중", "긴급", "오류")).thenReturn(taskPage);
        Model model = new ExtendedModelMap();

        String viewName = taskController.getTasks(2, "진행중", "긴급", "오류", model);

        assertEquals("task/task_list", viewName);
        assertEquals(2, model.getAttribute("currentPage"));
        assertEquals("진행중", model.getAttribute("status"));
        assertEquals("긴급", model.getAttribute("priority"));
        assertEquals("오류", model.getAttribute("keyword"));
        assertEquals(21, model.getAttribute("totalCount"));
    }

    /** 존재하는 업무의 상세 화면과 모델 조회 */
    @Test
    void getTaskReturnsDetailViewWhenTaskExists() {
        Task task = new Task();
        Model model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(taskService.getTaskById(7L)).thenReturn(Optional.of(task));
        when(taskService.getSelectableEmployees()).thenReturn(List.of());
        when(taskCommentService.getCommentsByTaskId(7L)).thenReturn(List.of());

        String viewName = taskController.getTask(7L, model, response);

        assertEquals("task/task_detail", viewName);
        assertSame(task, model.getAttribute("task"));
    }

    /** 존재하지 않는 업무의 안내 화면과 404 상태 조회 */
    @Test
    void getTaskReturnsNotFoundViewWhenTaskDoesNotExist() {
        Model model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(taskService.getTaskById(404L)).thenReturn(Optional.empty());

        String viewName = taskController.getTask(404L, model, response);

        assertEquals("task/task_not_found", viewName);
        assertEquals(404, response.getStatus());
    }

    /** 기존 업무 정보가 채워진 수정 화면 표시 */
    @Test
    void showEditFormReturnsPopulatedForm() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTitle("기존 제목");
        Model model = new ExtendedModelMap();
        when(taskService.getTaskFormById(7L)).thenReturn(Optional.of(taskForm));
        when(taskService.getSelectableEmployees()).thenReturn(List.of());

        String viewName = taskController.showEditForm(7L, model, new MockHttpServletResponse());

        assertEquals("task/task_form", viewName);
        assertSame(taskForm, model.getAttribute("taskForm"));
        assertEquals(true, model.getAttribute("editMode"));
    }

    /** 존재하지 않는 업무 수정 화면의 예외 처리 */
    @Test
    void showEditFormReturnsNotFoundViewWhenTaskDoesNotExist() {
        when(taskService.getTaskFormById(404L)).thenReturn(Optional.empty());
        MockHttpServletResponse response = new MockHttpServletResponse();

        String viewName = taskController.showEditForm(404L, new ExtendedModelMap(), response);

        assertEquals("task/task_not_found", viewName);
        assertEquals(404, response.getStatus());
    }

    /** 업무 수정 성공 후 상세 화면으로 이동 */
    @Test
    void updateTaskRedirectsToDetailAfterSuccessfulUpdate() {
        TaskForm taskForm = new TaskForm();
        when(taskService.getTaskFormById(7L)).thenReturn(Optional.of(taskForm));
        when(taskService.updateTask(7L, taskForm)).thenReturn(true);

        String viewName = taskController.updateTask(
                7L, taskForm, new BeanPropertyBindingResult(taskForm, "taskForm"),
                new ExtendedModelMap(), new MockHttpServletResponse());

        assertEquals("redirect:/tasks/7", viewName);
    }

    /** 완료된 업무의 수정 화면 접근 차단 */
    @Test
    void showEditFormBlocksCompletedTask() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTaskStatus("완료");
        Task task = new Task();
        when(taskService.getTaskFormById(7L)).thenReturn(Optional.of(taskForm));
        when(taskService.getTaskById(7L)).thenReturn(Optional.of(task));
        when(taskService.getSelectableEmployees()).thenReturn(List.of());
        when(taskCommentService.getCommentsByTaskId(7L)).thenReturn(List.of());
        Model model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();

        String viewName = taskController.showEditForm(7L, model, response);

        assertEquals("task/task_detail", viewName);
        assertEquals(409, response.getStatus());
        assertEquals("완료된 업무는 수정할 수 없습니다.", model.getAttribute("message"));
    }

    /** 완료된 업무의 저장 요청 차단 */
    @Test
    void updateTaskBlocksCompletedTask() {
        TaskForm existingTaskForm = new TaskForm();
        existingTaskForm.setTaskStatus("완료");
        Task task = new Task();
        when(taskService.getTaskFormById(7L)).thenReturn(Optional.of(existingTaskForm));
        when(taskService.getTaskById(7L)).thenReturn(Optional.of(task));
        when(taskService.getSelectableEmployees()).thenReturn(List.of());
        when(taskCommentService.getCommentsByTaskId(7L)).thenReturn(List.of());
        MockHttpServletResponse response = new MockHttpServletResponse();
        TaskForm submittedTaskForm = new TaskForm();

        String viewName = taskController.updateTask(
                7L, submittedTaskForm, new BeanPropertyBindingResult(submittedTaskForm, "taskForm"),
                new ExtendedModelMap(), response);

        assertEquals("task/task_detail", viewName);
        assertEquals(409, response.getStatus());
        verify(taskService, never()).updateTask(7L, submittedTaskForm);
    }

    /** 업무 완료 요청 성공 후 상세 화면으로 이동 */
    @Test
    void completeTaskRedirectsAfterSuccessfulCompletion() {
        when(taskService.completeTask(7L)).thenReturn(true);

        assertEquals("redirect:/tasks/7", taskController.completeTask(
                7L, new ExtendedModelMap(), new MockHttpServletResponse()));
    }

    /** 이미 완료된 업무의 재완료 요청 안내 */
    @Test
    void completeTaskDisplaysNoticeWhenAlreadyCompleted() {
        Task task = new Task();
        when(taskService.completeTask(7L)).thenReturn(false);
        when(taskService.getTaskById(7L)).thenReturn(Optional.of(task));
        when(taskService.getSelectableEmployees()).thenReturn(List.of());
        when(taskCommentService.getCommentsByTaskId(7L)).thenReturn(List.of());
        Model model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();

        String viewName = taskController.completeTask(7L, model, response);

        assertEquals("task/task_detail", viewName);
        assertEquals(409, response.getStatus());
        assertEquals("이미 완료된 업무입니다.", model.getAttribute("message"));
    }

    /** 진행률 저장 성공 후 상세 화면으로 이동 */
    @Test
    void updateTaskProgressRedirectsAfterSaving() {
        when(taskService.updateProgress(7L, 75)).thenReturn(true);

        assertEquals("redirect:/tasks/7", taskController.updateTaskProgress(
                7L, 75, new ExtendedModelMap(), new MockHttpServletResponse()));
    }

    /** 완료 업무 진행률 변경 요청 차단 */
    @Test
    void updateTaskProgressBlocksCompletedTask() {
        Task task = new Task();
        task.setTaskStatus("완료");
        when(taskService.updateProgress(7L, 50)).thenReturn(false);
        when(taskService.getTaskById(7L)).thenReturn(Optional.of(task));
        when(taskService.getSelectableEmployees()).thenReturn(List.of());
        when(taskCommentService.getCommentsByTaskId(7L)).thenReturn(List.of());
        MockHttpServletResponse response = new MockHttpServletResponse();
        Model model = new ExtendedModelMap();

        String viewName = taskController.updateTaskProgress(7L, 50, model, response);

        assertEquals("task/task_detail", viewName);
        assertEquals(409, response.getStatus());
        assertEquals("완료된 업무는 진행률을 수정할 수 없습니다.", model.getAttribute("message"));
    }

    /** 완료된 업무 코멘트 등록 요청 차단 */
    @Test
    void createTaskCommentBlocksCompletedTask() {
        Task task = new Task();
        TaskCommentForm commentForm = new TaskCommentForm();
        doThrow(new TaskCommentException("content", "완료된 업무입니다.", true))
                .when(taskCommentService).createComment(7L, commentForm);
        when(taskService.getTaskById(7L)).thenReturn(Optional.of(task));
        when(taskService.getSelectableEmployees()).thenReturn(List.of());
        when(taskCommentService.getCommentsByTaskId(7L)).thenReturn(List.of());
        Model model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();

        String viewName = taskController.createTaskComment(7L, commentForm, model, response);

        assertEquals("task/task_detail", viewName);
        assertEquals(409, response.getStatus());
        assertEquals("완료된 업무입니다.", model.getAttribute("message"));
        verify(taskCommentService).createComment(7L, commentForm);
    }
}
