package com.jihyun.workissueboard.task.mapper;

import com.jihyun.workissueboard.task.dto.Employee;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface EmployeeMapper {

    List<Employee> findActiveEmployees();

    int countActiveById(@Param("employeeId") Long employeeId);
}
