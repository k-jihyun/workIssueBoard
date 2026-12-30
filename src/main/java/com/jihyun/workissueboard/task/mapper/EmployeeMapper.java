package com.jihyun.workissueboard.task.mapper;

import com.jihyun.workissueboard.task.dto.Employee;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EmployeeMapper {

    /** 재직 사원 목록 조회 */
    List<Employee> findActiveEmployees();

    /** 사원 식별자별 재직 여부 확인 */
    int countActiveById(@Param("employeeId") Long employeeId);
}
