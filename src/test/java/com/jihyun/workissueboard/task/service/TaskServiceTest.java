package com.jihyun.workissueboard.task.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jihyun.workissueboard.task.dto.Task;
import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.mapper.EmployeeMapper;
import com.jihyun.workissueboard.task.mapper.TaskMapper;
import java.util.List;
import java.util.Optional;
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

    /** 재직 사원 업무 등록 및 기본 우선순위 적용 */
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

    /** 퇴사 사원 업무 등록 거부 */
    @Test
    void createTaskRejectsResignedEmployee() {
        TaskForm taskForm = validTaskForm();
        when(employeeMapper.countActiveById(1L)).thenReturn(0);

        assertThrows(TaskService.TaskRegistrationException.class, () -> taskService.createTask(taskForm));
        verify(taskMapper, never()).insertTask(taskForm);
    }

    /** 제목 최대 길이 초과 시 등록 거부 */
    @Test
    void createTaskRejectsTitleOverLimit() {
        TaskForm taskForm = validTaskForm();
        taskForm.setTitle("a".repeat(101));

        assertThrows(TaskService.TaskRegistrationException.class, () -> taskService.createTask(taskForm));
        verify(taskMapper, never()).insertTask(taskForm);
    }

    /** 내용 최대 길이 초과 시 등록 거부 */
    @Test
    void createTaskRejectsContentOverLimit() {
        TaskForm taskForm = validTaskForm();
        taskForm.setContent("a".repeat(1001));

        assertThrows(TaskService.TaskRegistrationException.class, () -> taskService.createTask(taskForm));
        verify(taskMapper, never()).insertTask(taskForm);
    }

    /** 유효한 업무 등록 정보 생성 */
    private TaskForm validTaskForm() {
        TaskForm taskForm = new TaskForm();
        taskForm.setTitle("업무 등록 테스트");
        taskForm.setRequesterId(1L);
        taskForm.setAssigneeId(2L);
        taskForm.setPriority("긴급");
        return taskForm;
    }

    /** 검색 조건 결합 및 페이지 범위 조회 */
    @Test
    void getTaskPageAppliesAllFiltersAndPreservesNormalizedConditions() {
        when(taskMapper.countTasks("진행중", "긴급", "%화면 오류%")).thenReturn(10);
        when(taskMapper.findTasks("진행중", "긴급", "%화면 오류%", 9, 9)).thenReturn(List.of());

        TaskService.TaskPage taskPage =
                taskService.getTaskPage(2, " 진행중 ", "긴급", " 화면 오류 ");

        assertEquals(2, taskPage.page());
        assertEquals(10, taskPage.totalCount());
        assertEquals("진행중", taskPage.status());
        assertEquals("긴급", taskPage.priority());
        assertEquals("화면 오류", taskPage.keyword());
        verify(taskMapper).countTasks("진행중", "긴급", "%화면 오류%");
        verify(taskMapper).findTasks("진행중", "긴급", "%화면 오류%", 9, 9);
    }

    /** 존재하는 업무 번호의 상세 정보 조회 */
    @Test
    void getTaskByIdReturnsTaskWhenItExists() {
        Task task = new Task();
        when(taskMapper.findTaskById(7L)).thenReturn(task);

        assertEquals(Optional.of(task), taskService.getTaskById(7L));
    }

    /** 존재하지 않는 업무 번호의 조회 결과 확인 */
    @Test
    void getTaskByIdReturnsEmptyWhenTaskDoesNotExist() {
        when(taskMapper.findTaskById(404L)).thenReturn(null);

        assertEquals(Optional.empty(), taskService.getTaskById(404L));
    }

    /** 유효한 입력값으로 업무 수정 */
    @Test
    void updateTaskUpdatesTaskWhenInputIsValid() {
        TaskForm taskForm = validTaskForm();
        taskForm.setRequesterId(null);
        when(employeeMapper.countActiveById(2L)).thenReturn(1);
        when(taskMapper.updateTask(7L, taskForm)).thenReturn(1);

        assertTrue(taskService.updateTask(7L, taskForm));
        verify(taskMapper).updateTask(7L, taskForm);
    }

    /** 제목 제한 초과 시 업무 수정 거부 */
    @Test
    void updateTaskRejectsTitleOverLimit() {
        TaskForm taskForm = validTaskForm();
        taskForm.setTitle("a".repeat(101));

        assertThrows(TaskService.TaskRegistrationException.class,
                () -> taskService.updateTask(7L, taskForm));
        verify(taskMapper, never()).updateTask(7L, taskForm);
    }

    /** 허용된 진행률 수정 */
    @Test
    void updateProgressUpdatesTaskWhenValueIsAllowed() {
        when(taskMapper.updateProgress(7L, 75)).thenReturn(1);

        assertTrue(taskService.updateProgress(7L, 75));
        verify(taskMapper).updateProgress(7L, 75);
    }

    /** 허용되지 않은 진행률 수정 거부 */
    @Test
    void updateProgressRejectsValueOutsideAllowedSteps() {
        assertThrows(
                TaskService.TaskRegistrationException.class,
                () -> taskService.updateProgress(7L, 60));
        verify(taskMapper, never()).updateProgress(7L, 60);
    }

    /** 완료 업무 진행률 수정 차단 결과 전달 */
    @Test
    void updateProgressReturnsFalseWhenTaskCannotBeUpdated() {
        when(taskMapper.updateProgress(7L, 50)).thenReturn(0);

        assertFalse(taskService.updateProgress(7L, 50));
    }

    /** 진행 중 업무 완료 처리 */
    @Test
    void completeTaskReturnsTrueWhenTaskIsCompleted() {
        when(taskMapper.completeTask(7L)).thenReturn(1);

        assertTrue(taskService.completeTask(7L));
        verify(taskMapper).completeTask(7L);
    }

    /** 완료된 업무의 중복 완료 요청 거부 */
    @Test
    void completeTaskReturnsFalseWhenTaskIsNotInProgress() {
        when(taskMapper.completeTask(7L)).thenReturn(0);

        assertFalse(taskService.completeTask(7L));
    }
}
