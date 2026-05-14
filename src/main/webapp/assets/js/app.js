document.addEventListener("DOMContentLoaded", () => {
    const expenseDate = document.getElementById("expenseDate");
    const amount = document.getElementById("amount");
    const deleteForms = document.querySelectorAll(".delete-form");
    const form = document.getElementById("expenseForm");
    const loginForm = document.getElementById("loginForm");

    if (expenseDate && !expenseDate.value) {
        expenseDate.value = new Date().toISOString().slice(0, 10);
    }

    if (amount) {
        amount.addEventListener("blur", () => {
            if (amount.value) {
                amount.value = Number(amount.value).toFixed(2);
            }
        });
    }

    deleteForms.forEach((deleteForm) => {
        deleteForm.addEventListener("submit", (event) => {
            const confirmed = window.confirm("Delete this expense?");
            if (!confirmed) {
                event.preventDefault();
            }
        });
    });

    if (form) {
        form.addEventListener("submit", (event) => {
            if (!form.checkValidity()) {
                event.preventDefault();
                form.reportValidity();
            }
        });
    }

    if (loginForm) {
        loginForm.addEventListener("submit", (event) => {
            if (!loginForm.checkValidity()) {
                event.preventDefault();
                loginForm.reportValidity();
            }
        });
    }
});
