const employeeDialog = document.getElementById("employeeDialog");
const taskForm = document.getElementById("taskForm");
let activeEmployeeField = "";

function openEmployeeDialog(fieldName) {
    activeEmployeeField = fieldName;
    employeeDialog.showModal();
}

function setFieldError(fieldName, message) {
    document.getElementById(`${fieldName}Error`).textContent = message;
}

document.getElementById("requesterName").addEventListener("click", () => {
    openEmployeeDialog("requester");
});

document.getElementById("assigneeName").addEventListener("click", () => {
    openEmployeeDialog("assignee");
});

["requesterName", "assigneeName"].forEach((inputId) => {
    document.getElementById(inputId).addEventListener("keydown", (event) => {
        if (event.key === "Enter" || event.key === " ") {
            event.preventDefault();
            openEmployeeDialog(inputId === "requesterName" ? "requester" : "assignee");
        }
    });
});

document.querySelectorAll(".employee_option").forEach((option) => {
    option.addEventListener("click", () => {
        document.getElementById(`${activeEmployeeField}Id`).value = option.dataset.employeeId;
        document.getElementById(`${activeEmployeeField}Name`).value = option.dataset.employeeName;
        setFieldError(activeEmployeeField, "");
        employeeDialog.close();
    });
});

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

    if (!requesterId.value) {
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
