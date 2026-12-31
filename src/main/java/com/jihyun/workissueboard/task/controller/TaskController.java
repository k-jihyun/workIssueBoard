package com.jihyun.workissueboard.task.controller;

import com.jihyun.workissueboard.task.dto.Employee;
import com.jihyun.workissueboard.task.dto.Task;
import com.jihyun.workissueboard.task.dto.TaskCommentForm;
import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.service.TaskCommentService;
import com.jihyun.workissueboard.task.service.TaskCommentService.TaskCommentException;
import com.jihyun.workissueboard.task.service.TaskService;
import com.jihyun.workissueboard.task.service.TaskService.TaskPage;
import com.jihyun.workissueboard.task.service.TaskService.TaskRegistrationException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TaskController {

    private final TaskService taskService;
    private final TaskCommentService taskCommentService;

    /** 업무·코멘트 서비스 주입 */
    public TaskController(TaskService taskService, TaskCommentService taskCommentService) {
        this.taskService = taskService;
        this.taskCommentService = taskCommentService;
    }

    /** 업무 목록 페이지 표시 */
    @GetMapping("/tasks")
    public String getTasks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "") String priority,
            @RequestParam(defaultValue = "") String keyword,
            Model model) {
        TaskPage taskPage = taskService.getTaskPage(page, status, priority, keyword);
        model.addAttribute("tasks", taskPage.tasks());
        model.addAttribute("currentPage", taskPage.page());
        model.addAttribute("totalPages", taskPage.totalPages());
        model.addAttribute("totalCount", taskPage.totalCount());
        model.addAttribute("status", taskPage.status());
        model.addAttribute("priority", taskPage.priority());
        model.addAttribute("keyword", taskPage.keyword());
        return "task/task_list";
    }

    /** 업무 상세 페이지 표시 */
    @GetMapping("/tasks/{taskId}")
    public String getTask(
            @PathVariable Long taskId,
            Model model,
            HttpServletResponse response) {
        return taskService.getTaskById(taskId)
                .map(task -> {
                    model.addAttribute("task", task);
                    addTaskCommentAttributes(taskId, model, new TaskCommentForm(), null);
                    return "task/task_detail";
                })
                .orElseGet(() -> {
                    response.setStatus(HttpStatus.NOT_FOUND.value());
                    return "task/task_not_found";
                });
    }

    /** 업무 코멘트 등록 */
    @PostMapping("/tasks/{taskId}/comments")
    public String createTaskComment(
            @PathVariable Long taskId,
            @ModelAttribute TaskCommentForm commentForm,
            Model model,
            HttpServletResponse response) {
        try {
            taskCommentService.createComment(taskId, commentForm);
        } catch (TaskCommentException exception) {
            response.setStatus(exception.isConflict()
                    ? HttpStatus.CONFLICT.value()
                    : HttpStatus.BAD_REQUEST.value());
            return renderTaskDetail(
                    taskId, commentForm, null, exception.getMessage(), model, response);
        }

        return "redirect:/tasks/" + taskId;
    }

    /** 업무 코멘트 수정 */
    @PostMapping("/tasks/{taskId}/comments/{commentId}")
    public String updateTaskComment(
            @PathVariable Long taskId,
            @PathVariable Long commentId,
            @ModelAttribute TaskCommentForm commentForm,
            Model model,
            HttpServletResponse response) {
        try {
            taskCommentService.updateComment(taskId, commentId, commentForm);
        } catch (TaskCommentException exception) {
            response.setStatus(exception.isConflict()
                    ? HttpStatus.CONFLICT.value()
                    : HttpStatus.BAD_REQUEST.value());
            return renderTaskDetail(
                    taskId, commentForm, commentId, exception.getMessage(), model, response);
        }

        return "redirect:/tasks/" + taskId;
    }

    /** 업무 등록 화면 표시 */
    @GetMapping("/tasks/new")
    public String showCreateForm(Model model) {
        model.addAttribute("taskForm", new TaskForm());
        model.addAttribute("editMode", false);
        addSelectableEmployees(model);
        return "task/task_form";
    }

    /** 업무 수정 화면과 기존 입력값 표시 */
    @GetMapping("/tasks/{taskId}/edit")
    public String showEditForm(
            @PathVariable Long taskId,
            Model model,
            HttpServletResponse response) {
        return taskService.getTaskFormById(taskId)
                .map(taskForm -> {
                    if ("완료".equals(taskForm.getTaskStatus())) {
                        return showReadOnlyTask(taskId, model, response, "완료된 업무는 수정할 수 없습니다.");
                    }
                    model.addAttribute("taskForm", taskForm);
                    addEditFormAttributes(model, taskId);
                    return "task/task_form";
                })
                .orElseGet(() -> showTaskNotFound(response));
    }

    /** 업무 등록 및 결과 화면 이동 */
    @PostMapping("/tasks")
    public String createTask(
            @Valid @ModelAttribute("taskForm") TaskForm taskForm,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            addSelectableEmployees(model);
            return "task/task_form";
        }

        try {
            taskService.createTask(taskForm);
        } catch (TaskRegistrationException exception) {
            bindingResult.rejectValue(exception.getField(), "task.invalid", exception.getMessage());
            addSelectableEmployees(model);
            return "task/task_form";
        }

        return "redirect:/tasks";
    }

    /** 업무 수정 정보를 검증하고 저장 */
    @PostMapping("/tasks/{taskId}")
    public String updateTask(
            @PathVariable Long taskId,
            @ModelAttribute("taskForm") TaskForm taskForm,
            BindingResult bindingResult,
            Model model,
            HttpServletResponse response) {
        Optional<TaskForm> existingTaskForm = taskService.getTaskFormById(taskId);
        if (existingTaskForm.isEmpty()) {
            return showTaskNotFound(response);
        }
        if ("완료".equals(existingTaskForm.get().getTaskStatus())) {
            return showReadOnlyTask(taskId, model, response, "완료된 업무는 수정할 수 없습니다.");
        }
        taskForm.setRequesterName(existingTaskForm.get().getRequesterName());

        if (bindingResult.hasErrors()) {
            addEditFormAttributes(model, taskId);
            return "task/task_form";
        }

        try {
            if (!taskService.updateTask(taskId, taskForm)) {
                return showReadOnlyTask(taskId, model, response, "완료된 업무는 수정할 수 없습니다.");
            }
        } catch (TaskRegistrationException exception) {
            bindingResult.rejectValue(exception.getField(), "task.invalid", exception.getMessage());
            addEditFormAttributes(model, taskId);
            return "task/task_form";
        }

        return "redirect:/tasks/" + taskId;
    }

    /** 업무 완료 요청 처리 */
    @PostMapping("/tasks/{taskId}/complete")
    public String completeTask(
            @PathVariable Long taskId,
            Model model,
            HttpServletResponse response) {
        if (taskService.completeTask(taskId)) {
            return "redirect:/tasks/" + taskId;
        }
        return showReadOnlyTask(taskId, model, response, "이미 완료된 업무입니다.");
    }

    /** 업무 진행률 저장 */
    @PostMapping("/tasks/{taskId}/progress")
    public String updateTaskProgress(
            @PathVariable Long taskId,
            @RequestParam(required = false) Integer progress,
            Model model,
            HttpServletResponse response) {
        try {
            if (taskService.updateProgress(taskId, progress)) {
                return "redirect:/tasks/" + taskId;
            }
        } catch (TaskRegistrationException exception) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return renderTaskDetail(
                    taskId, new TaskCommentForm(), null, exception.getMessage(), model, response);
        }

        return showReadOnlyTask(
                taskId, model, response, "완료된 업무는 진행률을 수정할 수 없습니다.");
    }

    /** 완료 업무 상세 화면과 안내 표시 */
    private String showReadOnlyTask(
            Long taskId,
            Model model,
            HttpServletResponse response,
            String message) {
        return taskService.getTaskById(taskId)
                .map(task -> {
                    response.setStatus(HttpStatus.CONFLICT.value());
                    model.addAttribute("task", task);
                    model.addAttribute("message", message);
                    addTaskCommentAttributes(taskId, model, new TaskCommentForm(), null);
                    return "task/task_detail";
                })
                .orElseGet(() -> showTaskNotFound(response));
    }

    /** 업무 상세 화면과 코멘트 표시 */
    private String renderTaskDetail(
            Long taskId,
            TaskCommentForm commentForm,
            Long commentEditId,
            String message,
            Model model,
            HttpServletResponse response) {
        return taskService.getTaskById(taskId)
                .map(task -> {
                    model.addAttribute("task", task);
                    model.addAttribute("message", message);
                    addTaskCommentAttributes(taskId, model, commentForm, commentEditId);
                    return "task/task_detail";
                })
                .orElseGet(() -> showTaskNotFound(response));
    }

    /** 코멘트 목록과 입력 모델 표시 */
    private void addTaskCommentAttributes(
            Long taskId,
            Model model,
            TaskCommentForm commentForm,
            Long commentEditId) {
        model.addAttribute("taskComments", taskCommentService.getCommentsByTaskId(taskId));
        model.addAttribute(
                "commentForm",
                commentEditId == null ? commentForm : new TaskCommentForm());
        model.addAttribute("commentEditId", commentEditId);
        model.addAttribute(
                "commentEditContent",
                commentEditId == null ? null : commentForm.getContent());
        List<Employee> selectableEmployees = taskService.getSelectableEmployees();
        Map<String, List<Employee>> employeeGroups = selectableEmployees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getTeamName,
                        TreeMap::new,
                        Collectors.toList()));
        model.addAttribute("employeeGroups", employeeGroups);
        model.addAttribute(
                "commentAuthorName",
                selectableEmployees.stream()
                        .filter(employee -> Objects.equals(
                                employee.getEmployeeId(), commentForm.getAuthorId()))
                        .map(Employee::getEmployeeName)
                        .findFirst()
                        .orElse(""));
    }

    /** 수정 화면 모델에 기존 화면 상태 추가 */
    private void addEditFormAttributes(Model model, Long taskId) {
        model.addAttribute("editMode", true);
        model.addAttribute("taskId", taskId);
        addSelectableEmployees(model);
    }

    /** 존재하지 않는 업무 안내 화면 반환 */
    private String showTaskNotFound(HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        return "task/task_not_found";
    }

    /** 등록 화면용 사원 그룹 조회 */
    private void addSelectableEmployees(Model model) {
        Map<String, List<Employee>> employeeGroups = taskService.getSelectableEmployees().stream()
                .collect(Collectors.groupingBy(
                        Employee::getTeamName,
                        TreeMap::new,
                        Collectors.toList()));
        model.addAttribute("employeeGroups", employeeGroups);
    }
}
