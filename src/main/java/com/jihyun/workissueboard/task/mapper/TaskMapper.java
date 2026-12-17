package com.jihyun.workissueboard.task.mapper;

import com.jihyun.workissueboard.task.dto.Task;
import com.jihyun.workissueboard.task.dto.TaskForm;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TaskMapper {

    int countTasks();

    List<Task> findTasks(@Param("offset") int offset, @Param("pageSize") int pageSize);

    int insertTask(TaskForm taskForm);
}
