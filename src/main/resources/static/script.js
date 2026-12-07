
const API = {
    accounts: "/api/accounts",
    credit: "/api/transactions/credit",
    debit: "/api/transactions/debit",
    transfer: "/api/transactions/transfer",

    // Change this if your TransactionController uses another mapping.
    history: (accountNumber) =>
        `/api/transactions/history/${encodeURIComponent(accountNumber)}`
};

// Make API requests
async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...options.headers
        }
    });

    const text = await response.text();
    let data = null;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }

    if (!response.ok) {
        const errorMessage =
            data?.message ||
            data?.error ||
            (typeof data === "string" ? data : null) ||
            `Request failed (${response.status})`;

        throw new Error(errorMessage);
    }

    return data;
}

// Show success or error message
function showMessage(message, type = "success") {
    const box = document.getElementById("message");

    box.textContent = message;
    box.className = `message ${type}`;
    box.style.display = "block";

    setTimeout(() => {
        box.style.display = "none";
    }, 3500);
}

// Format amount as Indian currency
function formatMoney(amount) {
    return Number(amount || 0).toLocaleString("en-IN", {
        style: "currency",
        currency: "INR",
        minimumFractionDigits: 2
    });
}

// Escape text before inserting it into HTML
function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

// Load dashboard and account data
async function loadDashboard() {
    const status = document.getElementById("backendStatus");

    try {
        const accounts = await apiRequest(API.accounts);

        if (!Array.isArray(accounts)) {
            throw new Error("Accounts API did not return a list");
        }

        status.textContent = "Connected";

        document.getElementById("totalAccounts").textContent =
            accounts.length;

        const total = accounts.reduce(
            (sum, account) => sum + Number(account.balance || 0),
            0
        );

        document.getElementById("totalBalance").textContent =
            formatMoney(total);

        displayAccounts(accounts);

    } catch (error) {
        status.textContent = "Offline";

        document.getElementById("totalAccounts").textContent = "—";
        document.getElementById("totalBalance").textContent = "—";

        document.getElementById("accountTable").innerHTML = `
            <tr>
                <td colspan="5" class="empty">
                    ${escapeHTML(error.message)}
                </td>
            </tr>
        `;

        showMessage(error.message, "error");
    }
}

// Display account list
function displayAccounts(accounts) {
    const table = document.getElementById("accountTable");

    if (accounts.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="5" class="empty">
                    No accounts found. Create your first account.
                </td>
            </tr>
        `;
        return;
    }

    table.innerHTML = accounts.map(account => `
        <tr>
            <td>${escapeHTML(account.name)}</td>
            <td>${escapeHTML(account.accountNumber)}</td>
            <td>${formatMoney(account.balance)}</td>
            <td>${escapeHTML(account.createdAt || "—")}</td>
            <td>
                <button class="small-btn"
                    onclick="viewHistory('${escapeHTML(account.accountNumber)}')">
                    History
                </button>
            </td>
        </tr>
    `).join("");
}

// Create account
document.getElementById("accountForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const request = {
            name: document.getElementById("accountName").value.trim(),
            accountNumber:
                document.getElementById("accountNumber").value.trim()
        };

        try {
            await apiRequest(API.accounts, {
                method: "POST",
                body: JSON.stringify(request)
            });

            this.reset();
            closeModal("accountModal");

            showMessage("Bank account created successfully!");

            await loadDashboard();

        } catch (error) {
            showMessage(error.message, "error");
        }
    });

// Credit money
document.getElementById("creditForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const request = {
            toAccountNumber:
                document.getElementById("creditAccount").value.trim(),

            amount: Number(
                document.getElementById("creditAmount").value
            ),

            description:
                document.getElementById("creditDescription").value.trim()
        };

        try {
            await apiRequest(API.credit, {
                method: "POST",
                body: JSON.stringify(request)
            });

            this.reset();

            showMessage("Money credited successfully!");

            await loadDashboard();

        } catch (error) {
            showMessage(error.message, "error");
        }
    });

// Debit money
document.getElementById("debitForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const request = {
            fromAccountNumber:
                document.getElementById("debitAccount").value.trim(),

            amount: Number(
                document.getElementById("debitAmount").value
            ),

            description:
                document.getElementById("debitDescription").value.trim()
        };

        try {
            await apiRequest(API.debit, {
                method: "POST",
                body: JSON.stringify(request)
            });

            this.reset();

            showMessage("Money debited successfully!");

            await loadDashboard();

        } catch (error) {
            showMessage(error.message, "error");
        }
    });

// Transfer money
document.getElementById("transferForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const request = {
            fromAccountNumber:
                document.getElementById("fromAccount").value.trim(),

            toAccountNumber:
                document.getElementById("toAccount").value.trim(),

            amount: Number(
                document.getElementById("transferAmount").value
            ),

            description:
                document.getElementById("transferDescription").value.trim()
        };

        try {
            await apiRequest(API.transfer, {
                method: "POST",
                body: JSON.stringify(request)
            });

            this.reset();

            showMessage("Money transferred successfully!");

            await loadDashboard();

        } catch (error) {
            showMessage(error.message, "error");
        }
    });

// Search transaction history
document.getElementById("historyForm")
    .addEventListener("submit", async function(event) {

        event.preventDefault();

        const accountNumber =
            document.getElementById("historyAccount").value.trim();

        await viewHistory(accountNumber);
    });

// Get history from backend
async function viewHistory(accountNumber) {

    if (!accountNumber) {
        showMessage("Please enter an account number", "error");
        return;
    }

    try {
        const transactions = await apiRequest(
            API.history(accountNumber)
        );

        displayHistory(transactions);

        document.getElementById("historyAccount").value =
            accountNumber;

        document.getElementById("transactions").scrollIntoView({
            behavior: "smooth"
        });

    } catch (error) {
        document.getElementById("historyTable").innerHTML = `
            <tr>
                <td colspan="7" class="empty">
                    ${escapeHTML(error.message)}
                </td>
            </tr>
        `;

        showMessage(error.message, "error");
    }
}

// Display transaction history
function displayHistory(transactions) {

    const table = document.getElementById("historyTable");

    if (!Array.isArray(transactions) || transactions.length === 0) {
        table.innerHTML = `
            <tr>
                <td colspan="7" class="empty">
                    No transactions found.
                </td>
            </tr>
        `;
        return;
    }

    table.innerHTML = transactions.map(transaction => `
        <tr>
            <td>${escapeHTML(transaction.transactionReference)}</td>
            <td>${escapeHTML(transaction.transactionType)}</td>
            <td>${escapeHTML(transaction.fromAccountNumber || "—")}</td>
            <td>${escapeHTML(transaction.toAccountNumber || "—")}</td>
            <td>${formatMoney(transaction.amount)}</td>
            <td>${escapeHTML(transaction.status)}</td>
            <td>${escapeHTML(transaction.createdAt || "—")}</td>
        </tr>
    `).join("");
}

// Modal functions
function openModal(id) {
    document.getElementById(id).style.display = "flex";
}

function closeModal(id) {
    document.getElementById(id).style.display = "none";
}

// Start dashboard when page loads
document.addEventListener("DOMContentLoaded", loadDashboard);
