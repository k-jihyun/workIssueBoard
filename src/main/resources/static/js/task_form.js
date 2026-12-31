const employeeDialog = document.getElementById("employeeDialog");
const taskForm = document.getElementById("taskForm");
let activeEmployeeField = "";

// 사원 선택 대화상자 열기
function openEmployeeDialog(fieldName) {
    activeEmployeeField = fieldName;
    // 팀 펼침 상태 초기화
    employeeDialog.querySelectorAll("details").forEach((team) => {
        team.open = false;
    });
    employeeDialog.showModal();
}

// 입력 필드 오류 메시지 설정
function setFieldError(fieldName, message) {
    document.getElementById(`${fieldName}Error`).textContent = message;
}

if (taskForm.dataset.editMode !== "true") {
    // 요청자 입력란 클릭 시 사원 선택 대화상자 열기
    document.getElementById("requesterName").addEventListener("click", () => {
        openEmployeeDialog("requester");
    });
}

// 담당자 입력란 클릭 시 사원 선택 대화상자 열기
document.getElementById("assigneeName").addEventListener("click", () => {
    openEmployeeDialog("assignee");
});

// 수정 모드에 따른 사원 입력란 키보드 선택 동작 연결
(taskForm.dataset.editMode === "true" ? ["assigneeName"] : ["requesterName", "assigneeName"])
    .forEach((inputId) => {
    // 키보드 입력 시 사원 선택 대화상자 열기
    document.getElementById(inputId).addEventListener("keydown", (event) => {
        if (event.key === "Enter" || event.key === " ") {
            event.preventDefault();
            openEmployeeDialog(inputId === "requesterName" ? "requester" : "assignee");
        }
    });
});

// 사원 선택 항목 선택 동작 연결
document.querySelectorAll(".employee_option").forEach((option) => {
    // 선택 사원 정보 입력란 반영
    option.addEventListener("click", () => {
        document.getElementById(`${activeEmployeeField}Id`).value = option.dataset.employeeId;
        document.getElementById(`${activeEmployeeField}Name`).value = option.dataset.employeeName;
        setFieldError(activeEmployeeField, "");
        employeeDialog.close();
    });
});

// 업무 입력값 검사 및 오류 표시
taskForm.addEventListener("submit", (event) => {
    const title = document.getElementById("title");
    const content = document.getElementById("content");
    const requesterId = document.getElementById("requesterId");
    const assigneeId = document.getElementById("assigneeId");
    let isValid = true;

    setFieldError("title", "");
    setFieldError("content", "");
    setFieldError("requester", "");
    setFieldError("assignee", "");

    if (!title.value.trim()) {
        setFieldError("title", "제목은 필수 입력입니다.");
        title.focus();
        isValid = false;
    } else if (title.value.length > 100) {
        setFieldError("title", "제목은 100자 이내로 입력해 주세요.");
        title.focus();
        isValid = false;
    }

    if (content.value.length > 1000) {
        setFieldError("content", "내용은 1000자 이내로 입력해 주세요.");
        if (isValid) {
            content.focus();
        }
        isValid = false;
    }

    if (taskForm.dataset.editMode !== "true" && !requesterId.value) {
        setFieldError("requester", "요청자를 선택해 주세요.");
        if (isValid) {
            document.getElementById("requesterName").focus();
        }
        isValid = false;
    }

    if (!assigneeId.value) {
        setFieldError("assignee", "담당자를 선택해 주세요.");
        if (isValid) {
            document.getElementById("assigneeName").focus();
        }
        isValid = false;
    }

    if (!isValid) {
        event.preventDefault();
    }
});
