const commentEmployeeDialog = document.getElementById("commentEmployeeDialog");
const commentAuthorName = document.getElementById("commentAuthorName");
const commentAuthorId = document.getElementById("commentAuthorId");

if (commentEmployeeDialog && commentAuthorName && commentAuthorId) {
    // 작성자 입력란 클릭 시 사원 선택 대화상자 열기
    commentAuthorName.addEventListener("click", () => commentEmployeeDialog.showModal());

    // 작성자 입력란 키보드 입력 시 사원 선택 대화상자 열기
    commentAuthorName.addEventListener("keydown", (event) => {
        if (event.key === "Enter" || event.key === " ") {
            event.preventDefault();
            commentEmployeeDialog.showModal();
        }
    });

    // 작성자 선택 항목 반영
    document.querySelectorAll(".comment_employee_option").forEach((option) => {
        option.addEventListener("click", () => {
            commentAuthorId.value = option.dataset.employeeId;
            commentAuthorName.value = option.dataset.employeeName;
            commentEmployeeDialog.close();
        });
    });
}

// 코멘트 수정 입력란 열기
document.querySelectorAll(".comment_edit_button").forEach((button) => {
    button.addEventListener("click", () => {
        const editForm = document.getElementById(button.getAttribute("aria-controls"));
        editForm.hidden = !editForm.hidden;
    });
});
