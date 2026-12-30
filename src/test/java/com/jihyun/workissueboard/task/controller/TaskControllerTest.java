package com.jihyun.workissueboard.task.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import com.jihyun.workissueboard.task.dto.Task;
import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.service.TaskService;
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

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    /** 존재하는 업무의 상세 화면과 모델 조회 */
    @Test
    void getTaskReturnsDetailViewWhenTaskExists() {
        Task task = new Task();
        Model model = new ExtendedModelMap();
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(taskService.getTaskById(7L)).thenReturn(Optional.of(task));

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
                7L, taskForm, new org.springframework.validation.BeanPropertyBindingResult(taskForm, "taskForm"),
                new ExtendedModelMap(), new MockHttpServletResponse());

        assertEquals("redirect:/tasks/7", viewName);
    }
}
