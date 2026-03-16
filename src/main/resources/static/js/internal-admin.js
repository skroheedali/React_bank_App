const internalState = {
    token: localStorage.getItem('ali_internal_token') || '',
    role: localStorage.getItem('ali_internal_role') || '',
    adminId: localStorage.getItem('ali_internal_admin') || '',
    otpSessionToken: ''
};

function setInternalMessage(message, type = 'muted') {
    const target = document.getElementById('internalAuthMessage') || document.getElementById('internalAdminMessage');
    if (!target) {
        return;
    }
    target.className = `small mt-2 text-${type}`;
    target.textContent = message;
}

async function api(url, options = {}, secured = true) {
    const headers = {
        'Content-Type': 'application/json',
        ...(options.headers || {})
    };
    if (secured) {
        headers.Authorization = `Bearer ${internalState.token}`;
    }
    const response = await fetch(url, { ...options, headers });
    const text = await response.text();
    let data = {};
    try {
        data = text ? JSON.parse(text) : {};
    } catch (_e) {
        data = text;
    }
    if (!response.ok) {
        throw new Error(data.message || 'Request failed');
    }
    return data;
}

async function downloadCsv(url, filename) {
    const response = await fetch(url, {
        headers: { Authorization: `Bearer ${internalState.token}` }
    });
    if (!response.ok) {
        throw new Error('Failed to download report');
    }
    const blob = await response.blob();
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(link.href);
}

function customerRow(customer) {
    const status = customer.active ? 'ACTIVE' : 'INACTIVE';
    const blockStatus = customer.blocked ? 'BLOCKED' : 'CLEAR';
    return `<tr>
        <td>${customer.id}</td>
        <td>${customer.name}</td>
        <td>${customer.email}</td>
        <td>${customer.accountsCount ?? 0}</td>
        <td>${customer.kycStatus}</td>
        <td>${status} / ${blockStatus}</td>
        <td>
            <button class="btn btn-sm btn-outline-primary freeze-btn" data-id="${customer.id}" data-freeze="${!customer.frozen}">${customer.frozen ? 'Unfreeze' : 'Freeze'}</button>
            <button class="btn btn-sm btn-outline-danger block-btn" data-id="${customer.id}" data-blocked="${!customer.blocked}">${customer.blocked ? 'Unblock' : 'Block'}</button>
            <button class="btn btn-sm btn-outline-warning close-btn" data-id="${customer.id}">Close</button>
            <button class="btn btn-sm btn-outline-secondary reset-cred-btn" data-id="${customer.id}">Reset Login</button>
        </td>
    </tr>`;
}

function accountRow(account) {
    return `<tr>
        <td>${account.id}</td>
        <td>${account.customerName} (#${account.customerId})</td>
        <td>${account.accountNumber}</td>
        <td>${account.accountType}</td>
        <td>₹${Number(account.transactionLimit || 0).toFixed(2)}</td>
        <td>₹${Number(account.balance || 0).toFixed(2)}</td>
        <td>${account.active ? 'ACTIVE' : 'INACTIVE'}</td>
        <td>
            <button class="btn btn-sm btn-outline-primary account-toggle-btn" data-id="${account.id}" data-active="${!account.active}">${account.active ? 'Deactivate' : 'Activate'}</button>
            <button class="btn btn-sm btn-outline-secondary account-upgrade-btn" data-id="${account.id}" data-nexttype="${account.accountType === 'SAVINGS' ? 'CURRENT' : 'FIXED_DEPOSIT'}">Upgrade</button>
        </td>
    </tr>`;
}

function transactionRow(txn) {
    const riskParts = [];
    if (txn.suspicious) riskParts.push('Suspicious');
    if (txn.failureReason) riskParts.push(txn.failureReason);
    if (txn.clientIp) riskParts.push(`IP: ${txn.clientIp}`);
    return `<tr>
        <td>${txn.id}</td>
        <td>${txn.customerName} (#${txn.customerId})</td>
        <td>${txn.type}</td>
        <td>${txn.status}</td>
        <td>₹${Number(txn.amount).toFixed(2)}</td>
        <td>${txn.accountNumber}</td>
        <td>${riskParts.join(' | ') || '-'}</td>
        <td>
            <button class="btn btn-sm btn-outline-primary suspicious-btn" data-id="${txn.id}" data-suspicious="${!txn.suspicious}">${txn.suspicious ? 'Clear' : 'Mark'}</button>
            <button class="btn btn-sm btn-outline-danger block-txn-btn" data-id="${txn.id}">Block</button>
            <button class="btn btn-sm btn-outline-warning reverse-btn" data-id="${txn.id}">Reverse</button>
        </td>
    </tr>`;
}

function loanRow(loan) {
    return `<tr>
        <td>${loan.id}</td>
        <td>${loan.customer?.name ?? '-'}</td>
        <td>${loan.loanType}</td>
        <td>₹${Number(loan.amount).toFixed(2)}</td>
        <td>${loan.status}</td>
        <td>
            <button class="btn btn-sm btn-outline-success loan-review" data-id="${loan.id}" data-approve="true">Approve</button>
            <button class="btn btn-sm btn-outline-danger loan-review" data-id="${loan.id}" data-approve="false">Reject</button>
            <button class="btn btn-sm btn-outline-primary loan-emi" data-id="${loan.id}">EMI</button>
        </td>
    </tr>`;
}

function fraudRow(alert) {
    return `<tr>
        <td>${alert.type}</td>
        <td>${alert.severity}</td>
        <td>${alert.customerId ?? '-'}</td>
        <td>${alert.accountNumber ?? '-'}</td>
        <td>${alert.createdAt}</td>
        <td><button class="btn btn-sm btn-outline-success resolve-alert-btn" data-id="${alert.id}">Resolve</button></td>
    </tr>`;
}

function alertRow(alert) {
    return `<tr>
        <td>${alert.type}</td>
        <td>${alert.severity}</td>
        <td>${alert.message}</td>
        <td>${alert.createdAt}</td>
        <td>${alert.resolved ? 'Resolved' : `<button class="btn btn-sm btn-outline-success resolve-alert-btn" data-id="${alert.id}">Resolve</button>`}</td>
    </tr>`;
}

function staffRow(staff) {
    return `<tr>
        <td>${staff.id}</td>
        <td>${staff.adminId}</td>
        <td>${staff.role}</td>
        <td>${staff.active}</td>
        <td><button class="btn btn-sm btn-outline-primary staff-toggle" data-id="${staff.id}" data-active="${!staff.active}">${staff.active ? 'Disable' : 'Enable'}</button></td>
    </tr>`;
}

async function loadOverview() {
    const data = await api('/internal/api/admin/overview');
    document.getElementById('ovCustomers').textContent = data.totalCustomers;
    document.getElementById('ovBalance').textContent = `₹${Number(data.totalBankBalance || 0).toFixed(2)}`;
    document.getElementById('ovDailyTxn').textContent = data.dailyTransactions;
    document.getElementById('ovLoans').textContent = data.activeLoans;
    document.getElementById('ovFraudAlerts').textContent = data.fraudAlerts || 0;
    document.getElementById('ovRevenue').textContent = `₹${Number(data.dailyRevenue || 0).toFixed(2)}`;
    document.getElementById('ovMonthly').textContent = (data.monthlyTransactions || []).map(p => `${p.month}:${p.count}`).join(' | ');
}

async function loadCustomers(query = '') {
    const data = await api(`/internal/api/admin/customers${query ? `?q=${encodeURIComponent(query)}` : ''}`);
    document.getElementById('internalCustomersBody').innerHTML = data.map(customerRow).join('') || '<tr><td colspan="7" class="text-center">No customers</td></tr>';
}

async function loadAccounts() {
    const data = await api('/internal/api/admin/accounts');
    document.getElementById('internalAccountsBody').innerHTML = data.map(accountRow).join('') || '<tr><td colspan="8" class="text-center">No accounts</td></tr>';
}

async function loadTransactions(filters = {}) {
    const params = new URLSearchParams();
    Object.entries(filters).forEach(([k, v]) => v && params.append(k, v));
    const query = params.toString() ? `?${params.toString()}` : '';
    const data = await api(`/internal/api/admin/transactions${query}`);
    document.getElementById('internalTransactionsBody').innerHTML = data.map(transactionRow).join('') || '<tr><td colspan="8" class="text-center">No transactions</td></tr>';
}

async function loadLoans() {
    const data = await api('/internal/api/admin/loans?status=PENDING');
    document.getElementById('internalLoansBody').innerHTML = data.map(loanRow).join('') || '<tr><td colspan="6" class="text-center">No pending loans</td></tr>';
}

async function loadAlerts(unresolvedOnly = true) {
    const data = await api(`/internal/api/admin/alerts?unresolvedOnly=${unresolvedOnly}`);
    document.getElementById('internalAlertsBody').innerHTML = data.map(alertRow).join('') || '<tr><td colspan="5" class="text-center">No alerts</td></tr>';
    document.getElementById('internalFraudBody').innerHTML = data.map(fraudRow).join('') || '<tr><td colspan="6" class="text-center">No fraud alerts</td></tr>';
}

async function loadStaff() {
    const data = await api('/internal/api/admin/staff');
    document.getElementById('internalStaffBody').innerHTML = data.map(staffRow).join('') || '<tr><td colspan="5" class="text-center">No staff</td></tr>';
}

async function loadReportSummary() {
    const data = await api('/internal/api/admin/reports/summary');
    document.getElementById('reportSummary').textContent = `Customers: ${data.totalCustomers} | Active: ${data.activeCustomers} | Blocked: ${data.blockedCustomers} | Total Transactions: ${data.totalTransactions} | Daily Revenue: ₹${Number(data.dailyRevenue || 0).toFixed(2)} | Fraud Alerts: ${data.fraudAlerts}`;
}

function bindLoginPage() {
    const loginForm = document.getElementById('internalLoginForm');
    const otpForm = document.getElementById('otpForm');
    if (!loginForm) {
        return;
    }

    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = Object.fromEntries(new FormData(loginForm).entries());
        try {
            const response = await api('/internal/api/auth/login', {
                method: 'POST',
                body: JSON.stringify(payload)
            }, false);
            internalState.otpSessionToken = response.otpSessionToken;
            setInternalMessage(`OTP sent. ${response.otpHint}`, 'success');
            otpForm.classList.remove('d-none');
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    otpForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const loginPayload = Object.fromEntries(new FormData(loginForm).entries());
        const otpPayload = Object.fromEntries(new FormData(otpForm).entries());
        const payload = {
            adminId: loginPayload.adminId,
            otp: otpPayload.otp,
            otpSessionToken: internalState.otpSessionToken
        };
        try {
            const response = await api('/internal/api/auth/verify-otp', {
                method: 'POST',
                body: JSON.stringify(payload)
            }, false);
            localStorage.setItem('ali_internal_token', response.token);
            localStorage.setItem('ali_internal_role', response.role);
            localStorage.setItem('ali_internal_admin', response.adminId);
            window.location.href = '/internal/admin-dashboard';
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });
}

function bindDashboard() {
    const roleChip = document.getElementById('internalRoleChip');
    if (!roleChip) {
        return;
    }

    if (!internalState.token) {
        window.location.href = '/internal/admin-login';
        return;
    }

    roleChip.textContent = internalState.role || 'UNKNOWN';

    Promise.all([
        loadOverview(),
        loadCustomers(),
        loadAccounts(),
        loadTransactions(),
        loadLoans(),
        loadAlerts(true),
        loadReportSummary(),
        loadStaff()
    ]).catch((error) => setInternalMessage(error.message, 'danger'));

    document.getElementById('internalLogoutBtn').addEventListener('click', () => {
        localStorage.removeItem('ali_internal_token');
        localStorage.removeItem('ali_internal_role');
        localStorage.removeItem('ali_internal_admin');
        window.location.href = '/internal/admin-login';
    });

    document.getElementById('internalCreateCustomerForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = Object.fromEntries(new FormData(e.target).entries());
        payload.initialDeposit = Number(payload.initialDeposit);
        try {
            await api('/internal/api/admin/customers', { method: 'POST', body: JSON.stringify(payload) });
            setInternalMessage('Customer created successfully', 'success');
            e.target.reset();
            await loadCustomers();
            await loadOverview();
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    document.getElementById('internalCustomerSearch').addEventListener('input', async (e) => {
        await loadCustomers(e.target.value);
    });

    document.getElementById('internalCustomersBody').addEventListener('click', async (e) => {
        const target = e.target;
        try {
            if (target.classList.contains('freeze-btn')) {
                await api(`/internal/api/admin/customers/${target.dataset.id}/freeze?freeze=${target.dataset.freeze}`, { method: 'POST' });
                await loadCustomers();
            }
            if (target.classList.contains('block-btn')) {
                await api(`/internal/api/admin/customers/${target.dataset.id}/block?blocked=${target.dataset.blocked}`, { method: 'POST' });
                await loadCustomers();
            }
            if (target.classList.contains('close-btn')) {
                await api(`/internal/api/admin/customers/${target.dataset.id}/close`, { method: 'POST' });
                await loadCustomers();
            }
            if (target.classList.contains('reset-cred-btn')) {
                const result = await api(`/internal/api/admin/customers/${target.dataset.id}/reset-credentials`, { method: 'POST' });
                window.alert(`Temporary password: ${result.temporaryPassword}`);
            }
            await loadOverview();
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    document.getElementById('internalCreateAccountForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = Object.fromEntries(new FormData(e.target).entries());
        try {
            await api(`/internal/api/admin/accounts?customerId=${payload.customerId}&accountType=${payload.accountType}&initialDeposit=${payload.initialDeposit || 0}`, { method: 'POST' });
            setInternalMessage('Account created successfully', 'success');
            e.target.reset();
            await loadAccounts();
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    document.getElementById('internalAccountsBody').addEventListener('click', async (e) => {
        const target = e.target;
        try {
            if (target.classList.contains('account-toggle-btn')) {
                await api(`/internal/api/admin/accounts/${target.dataset.id}`, {
                    method: 'PUT',
                    body: JSON.stringify({ active: target.dataset.active })
                });
                await loadAccounts();
            }
            if (target.classList.contains('account-upgrade-btn')) {
                await api(`/internal/api/admin/accounts/${target.dataset.id}`, {
                    method: 'PUT',
                    body: JSON.stringify({ accountType: target.dataset.nexttype })
                });
                await loadAccounts();
            }
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    document.getElementById('internalTransactionFilterForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const filters = Object.fromEntries(new FormData(e.target).entries());
        await loadTransactions(filters);
    });

    document.getElementById('internalTransactionsBody').addEventListener('click', async (e) => {
        const target = e.target;
        try {
            if (target.classList.contains('suspicious-btn')) {
                await api(`/internal/api/admin/transactions/${target.dataset.id}/suspicious?suspicious=${target.dataset.suspicious}`, { method: 'POST' });
                await loadTransactions();
            }
            if (target.classList.contains('block-txn-btn')) {
                await api(`/internal/api/admin/transactions/${target.dataset.id}/block`, { method: 'POST' });
                await loadTransactions();
                await loadAlerts(true);
            }
            if (target.classList.contains('reverse-btn')) {
                await api(`/internal/api/admin/transactions/${target.dataset.id}/reverse`, { method: 'POST' });
                await loadTransactions();
            }
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    document.getElementById('internalLoansBody').addEventListener('click', async (e) => {
        const target = e.target;
        try {
            if (target.classList.contains('loan-review')) {
                await api(`/internal/api/admin/loans/${target.dataset.id}/review?approve=${target.dataset.approve}&interestRate=10.5`, { method: 'POST' });
                await loadLoans();
                await loadOverview();
            }
            if (target.classList.contains('loan-emi')) {
                const schedule = await api(`/internal/api/admin/loans/${target.dataset.id}/emi-schedule?tenureMonths=12`);
                const first3 = schedule.slice(0, 3).map(s => `M${s.month}: EMI ₹${s.emi}`).join(' | ');
                window.alert(first3 || 'No EMI schedule generated');
            }
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    document.getElementById('internalAlertsBody').addEventListener('click', async (e) => {
        const target = e.target;
        if (target.classList.contains('resolve-alert-btn')) {
            await api(`/internal/api/admin/alerts/${target.dataset.id}/resolve`, { method: 'POST' });
            await loadAlerts(true);
            await loadOverview();
        }
    });

    document.getElementById('internalFraudBody').addEventListener('click', async (e) => {
        const target = e.target;
        if (target.classList.contains('resolve-alert-btn')) {
            await api(`/internal/api/admin/alerts/${target.dataset.id}/resolve`, { method: 'POST' });
            await loadAlerts(true);
            await loadOverview();
        }
    });

    document.getElementById('refreshAlertsBtn').addEventListener('click', async () => {
        await loadAlerts(true);
    });

    document.getElementById('exportTxnBtn').addEventListener('click', () => {
        downloadCsv('/internal/api/admin/reports/transactions', 'daily-transaction-report.csv');
    });

    document.getElementById('exportCustomerBtn').addEventListener('click', () => {
        downloadCsv('/internal/api/admin/reports/customers', 'customer-activity-report.csv');
    });

    document.getElementById('loadReportSummaryBtn').addEventListener('click', async () => {
        await loadReportSummary();
    });

    document.getElementById('internalSettingForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = Object.fromEntries(new FormData(e.target).entries());
        try {
            await api('/internal/api/admin/settings', { method: 'POST', body: JSON.stringify(payload) });
            setInternalMessage('Setting saved', 'success');
            e.target.reset();
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    document.getElementById('internalStaffForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = Object.fromEntries(new FormData(e.target).entries());
        try {
            await api('/internal/api/admin/staff', { method: 'POST', body: JSON.stringify(payload) });
            setInternalMessage('Staff created', 'success');
            e.target.reset();
            await loadStaff();
        } catch (error) {
            setInternalMessage(error.message, 'danger');
        }
    });

    document.getElementById('internalStaffBody').addEventListener('click', async (e) => {
        const target = e.target;
        if (target.classList.contains('staff-toggle')) {
            await api(`/internal/api/admin/staff/${target.dataset.id}/active?active=${target.dataset.active}`, { method: 'POST' });
            await loadStaff();
        }
    });

    setInterval(async () => {
        try {
            const currentAlerts = await api('/internal/api/admin/alerts?unresolvedOnly=true');
            if (currentAlerts.length > 0) {
                const top = currentAlerts[0];
                setInternalMessage(`ALERT: ${top.title}`, 'warning');
            }
            await loadOverview();
        } catch (_error) {
            // no-op
        }
    }, 15000);
}

document.addEventListener('DOMContentLoaded', () => {
    bindLoginPage();
    bindDashboard();
});
