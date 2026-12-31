package com.jihyun.workissueboard.task.service;

import com.jihyun.workissueboard.task.dto.Task;
import com.jihyun.workissueboard.task.dto.Employee;
import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.mapper.EmployeeMapper;
import com.jihyun.workissueboard.task.mapper.TaskMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private static final int PAGE_SIZE = 9;
    private static final Set<String> PRIORITIES = Set.of("긴급", "보통", "낮음");
    private static final Set<Integer> PROGRESS_VALUES = Set.of(0, 25, 50, 75, 100);

    private final TaskMapper taskMapper;
    private final EmployeeMapper employeeMapper;

    /** 업무·사원 매퍼 주입 */
    public TaskService(TaskMapper taskMapper, EmployeeMapper employeeMapper) {
        this.taskMapper = taskMapper;
        this.employeeMapper = employeeMapper;
    }

    /** 요청 페이지의 업무 목록 조회 */
    public TaskPage getTaskPage(
            int requestedPage,
            String requestedStatus,
            String requestedPriority,
            String requestedKeyword) {
        String status = normalizeFilter(requestedStatus);
        String priority = normalizeFilter(requestedPriority);
        String keyword = normalizeFilter(requestedKeyword);
        String keywordPattern = keyword == null ? null : "%" + keyword + "%";

        int totalCount = taskMapper.countTasks(status, priority, keywordPattern);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / PAGE_SIZE));
        int page = Math.max(1, Math.min(requestedPage, totalPages));
        int offset = (page - 1) * PAGE_SIZE;

        List<Task> tasks = taskMapper.findTasks(status, priority, keywordPattern, offset, PAGE_SIZE);
        return new TaskPage(
                tasks,
                page,
                totalPages,
                totalCount,
                status == null ? "" : status,
                priority == null ? "" : priority,
                keyword == null ? "" : keyword);
    }

    /** 검색 조건 공백 정리 */
    private String normalizeFilter(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /** 선택 가능한 재직 사원 목록 조회 */
    public List<Employee> getSelectableEmployees() {
        return employeeMapper.findActiveEmployees();
    }

    /** 업무 번호별 상세 정보 조회 */
    public Optional<Task> getTaskById(Long taskId) {
        return Optional.ofNullable(taskMapper.findTaskById(taskId));
    }

    /** 업무 수정용 입력값 조회 */
    public Optional<TaskForm> getTaskFormById(Long taskId) {
        return Optional.ofNullable(taskMapper.findTaskFormById(taskId));
    }

    /** 업무 등록 정보 검증 및 저장 */
    public void createTask(TaskForm taskForm) {
        validateTaskForm(taskForm);

        taskMapper.insertTask(taskForm);
    }

    /** 업무 입력 항목 검증 */
    private void validateTaskForm(TaskForm taskForm) {
        validateTaskTextAndPriority(taskForm);
        validateActiveEmployee(taskForm.getRequesterId(), "requesterId", "요청자를 선택해 주세요.");
        validateActiveEmployee(taskForm.getAssigneeId(), "assigneeId", "담당자를 선택해 주세요.");
    }

    /** 업무 수정 입력 항목 검증 */
    private void validateTaskUpdateForm(TaskForm taskForm) {
        validateTaskTextAndPriority(taskForm);
        validateActiveEmployee(taskForm.getAssigneeId(), "assigneeId", "담당자를 선택해 주세요.");
    }

    /** 제목·내용·우선순위 검증 */
    private void validateTaskTextAndPriority(TaskForm taskForm) {
        validateText(taskForm.getTitle(), 100, "title", "제목은 필수이며 100자 이내로 입력해 주세요.");
        validateText(taskForm.getContent(), 1000, "content", "내용은 1000자 이내로 입력해 주세요.");

        if (taskForm.getPriority() == null || taskForm.getPriority().isBlank()) {
            taskForm.setPriority("보통");
        } else if (!PRIORITIES.contains(taskForm.getPriority())) {
            throw new TaskRegistrationException("priority", "우선순위를 다시 선택해 주세요.");
        }
    }

    /** 업무 정보를 수정하고 수정 결과 반환 */
    public boolean updateTask(Long taskId, TaskForm taskForm) {
        validateTaskUpdateForm(taskForm);
        return taskMapper.updateTask(taskId, taskForm) == 1;
    }

    /** 진행 중 업무 진행률 수정 */
    public boolean updateProgress(Long taskId, Integer progress) {
        if (progress == null || !PROGRESS_VALUES.contains(progress)) {
            throw new TaskRegistrationException("progress", "진행률을 선택해 주세요.");
        }
        return taskMapper.updateProgress(taskId, progress) == 1;
    }

    /** 진행 중 업무 완료 처리 */
    public boolean completeTask(Long taskId) {
        return taskMapper.completeTask(taskId) == 1;
    }

    /** 입력 문자열 필수 여부 및 최대 길이 검증 */
    private void validateText(String value, int maxLength, String field, String message) {
        if ("title".equals(field) && (value == null || value.isBlank())) {
            throw new TaskRegistrationException(field, message);
        }
        if (value != null && value.length() > maxLength) {
            throw new TaskRegistrationException(field, message);
        }
    }

    /** 사원 재직 여부 확인 */
    private void validateActiveEmployee(Long employeeId, String field, String message) {
        if (employeeId == null || employeeMapper.countActiveById(employeeId) == 0) {
            throw new TaskRegistrationException(field, message);
        }
    }

    public static class TaskRegistrationException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final String field;

        /** 입력 오류 필드 및 안내 메시지 보관 */
        public TaskRegistrationException(String field, String message) {
            super(message);
            this.field = field;
        }

        /** 오류 입력 필드명 반환 */
        public String getField() {
            return field;
        }
    }

    public record TaskPage(
            List<Task> tasks,
            int page,
            int totalPages,
            int totalCount,
            String status,
            String priority,
            String keyword) {
    }
}
