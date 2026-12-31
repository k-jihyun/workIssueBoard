package com.jihyun.workissueboard.task.mapper;

import com.jihyun.workissueboard.task.dto.TaskComment;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TaskCommentMapper {

    /** 업무 코멘트 오래된순 조회 */
    List<TaskComment> findCommentsByTaskId(@Param("taskId") Long taskId);

    /** 진행 중 업무 코멘트 등록 */
    int insertComment(
            @Param("taskId") Long taskId,
            @Param("authorId") Long authorId,
            @Param("content") String content);

    /** 진행 중 업무 코멘트 수정 */
    int updateComment(
            @Param("taskId") Long taskId,
            @Param("commentId") Long commentId,
            @Param("content") String content);
}
