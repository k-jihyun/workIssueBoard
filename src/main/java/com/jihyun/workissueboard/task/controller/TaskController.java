package com.jihyun.workissueboard.task.controller;

import com.jihyun.workissueboard.task.dto.Employee;
import com.jihyun.workissueboard.task.dto.TaskForm;
import com.jihyun.workissueboard.task.service.TaskService;
import com.jihyun.workissueboard.task.service.TaskService.TaskPage;
import com.jihyun.workissueboard.task.service.TaskService.TaskRegistrationException;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    public String getTasks(@RequestParam(defaultValue = "1") int page, Model model) {
        TaskPage taskPage = taskService.getTaskPage(page);
        model.addAttribute("tasks", taskPage.tasks());
        model.addAttribute("currentPage", taskPage.page());
        model.addAttribute("totalPages", taskPage.totalPages());
        model.addAttribute("totalCount", taskPage.totalCount());
        return "task/task_list";
    }

    @GetMapping("/tasks/new")
    public String showCreateForm(Model model) {
        model.addAttribute("taskForm", new TaskForm());
        addSelectableEmployees(model);
        return "task/task_form";
    }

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

    private void addSelectableEmployees(Model model) {
        Map<String, List<Employee>> employeeGroups = taskService.getSelectableEmployees().stream()
                .collect(Collectors.groupingBy(
                        Employee::getTeamName,
                        TreeMap::new,
                        Collectors.toList()));
        model.addAttribute("employeeGroups", employeeGroups);
    }
}
