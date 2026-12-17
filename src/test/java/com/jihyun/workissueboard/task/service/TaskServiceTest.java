package com.jihyun.workissueboard.task.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.mapper.EmployeeMapper;
import com.jihyun.workissueboard.task.mapper.TaskMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskMapper taskMapper;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTaskDefaultsPriorityAndInsertsWhenEmployeesAreActive() {
        TaskForm taskForm = validTaskForm();
        taskForm.setPriority(null);
        when(employeeMapper.countActiveById(1L)).thenReturn(1);
        when(employeeMapper.countActiveById(2L)).thenReturn(1);

        taskService.createTask(taskForm);

        assertEquals("보통", taskForm.getPriority());
        verify(taskMapper).insertTask(taskForm);
    }

    @Test
    void createTaskRejectsResignedEmployee() {
        TaskForm taskForm = validTaskForm();
        when(employeeMapper.countActiveById(1L)).thenReturn(0);

        assertThrows(TaskService.TaskRegistrationException.class, () -> taskService.createTask(taskForm));
        verify(taskMapper, never()).insertTask(taskForm);
    }

    @Test
    void createTaskRejectsTitleOverLimit() {
        TaskForm taskForm = validTaskForm();
        taskForm.setTitle("a".repeat(101));

        assertThrows(TaskService.TaskRegistrationException.class, () -> taskService.createTask(taskForm));
        verify(taskMapper, never()).insertTask(taskForm);
    }

    @Test
    void createTaskRejectsContentOverLimit() {
        TaskForm taskForm = validTaskForm();
        taskForm.setContent("a".repeat(1001));

        assertThrows(TaskService.TaskRegistrationException.class, () -> taskService.createTask(taskForm));
        verify(taskMapper, never()).insertTask(taskForm);
    }

    private TaskForm validTaskForm() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTitle("업무 등록 테스트");
        taskForm.setRequesterId(1L);
        taskForm.setAssigneeId(2L);
        taskForm.setPriority("긴급");
        return taskForm;
    }
}
