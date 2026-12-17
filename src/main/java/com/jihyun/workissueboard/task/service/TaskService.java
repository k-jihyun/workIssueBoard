package com.jihyun.workissueboard.task.service;

import com.jihyun.workissueboard.task.dto.Task;
import com.jihyun.workissueboard.task.mapper.TaskMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private static final int PAGE_SIZE = 9;

    private final TaskMapper taskMapper;

    public TaskService(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    public TaskPage getTaskPage(int requestedPage) {
        int totalCount = taskMapper.countTasks();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / PAGE_SIZE));
        int page = Math.max(1, Math.min(requestedPage, totalPages));
        int offset = (page - 1) * PAGE_SIZE;

        List<Task> tasks = taskMapper.findTasks(offset, PAGE_SIZE);
        return new TaskPage(tasks, page, totalPages, totalCount);
    }

    public record TaskPage(List<Task> tasks, int page, int totalPages, int totalCount) {
    }
}
