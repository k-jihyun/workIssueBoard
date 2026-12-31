package com.jihyun.workissueboard.task.mapper;

import com.jihyun.workissueboard.task.dto.Task;
import com.jihyun.workissueboard.task.dto.TaskForm;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TaskMapper {

    /** 전체 업무 건수 조회 */
    int countTasks(
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("keywordPattern") String keywordPattern);

    /** 지정 범위 업무 목록 조회 */
    List<Task> findTasks(
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("keywordPattern") String keywordPattern,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize);

    /** 업무 번호별 상세 정보 조회 */
    Task findTaskById(@Param("taskId") Long taskId);

    /** 업무 수정용 입력값 조회 */
    TaskForm findTaskFormById(@Param("taskId") Long taskId);

    /** 업무 신규 등록 */
    int insertTask(TaskForm taskForm);

    /** 업무 정보 수정 */
    int updateTask(@Param("taskId") Long taskId, @Param("taskForm") TaskForm taskForm);

    /** 진행률 수정 */
    int updateProgress(@Param("taskId") Long taskId, @Param("progress") Integer progress);

    /** 진행 중 업무 완료 처리 */
    int completeTask(@Param("taskId") Long taskId);
}
