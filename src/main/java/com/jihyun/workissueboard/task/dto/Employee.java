package com.jihyun.workissueboard.task.dto;

public class Employee {

    private Long employeeId;
    private String employeeName;
    private String teamName;

    /** 사원 식별자 반환 */
    public Long getEmployeeId() {
        return employeeId;
    }

    /** 사원 식별자 설정 */
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    /** 사원 이름 반환 */
    public String getEmployeeName() {
        return employeeName;
    }

    /** 사원 이름 설정 */
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    /** 사원 팀 이름 반환 */
    public String getTeamName() {
        return teamName;
    }

    /** 사원 팀 이름 설정 */
    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }
}
