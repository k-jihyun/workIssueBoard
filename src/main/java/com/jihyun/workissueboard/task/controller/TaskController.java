package com.jihyun.workissueboard.task.controller;

import com.jihyun.workissueboard.task.service.TaskService;
import com.jihyun.workissueboard.task.service.TaskService.TaskPage;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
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
}
