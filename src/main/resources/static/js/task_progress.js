const progressSelect = document.getElementById("progress");

if (progressSelect && !progressSelect.disabled) {
    // 진행률 변경 즉시 저장
    progressSelect.addEventListener("change", () => progressSelect.form.submit());
}
