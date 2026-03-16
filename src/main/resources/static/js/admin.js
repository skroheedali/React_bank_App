async function api(url, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        ...(options.headers || {})
    };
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

function setMessage(el, message, type) {
    if (!el) return;
    el.className = `small mt-2 text-${type}`;
    el.textContent = message;
}

async function downloadCsv(url, filename) {
    const response = await fetch(url);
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
        <td>${loan.customerId ?? '-'}</td>
        <td>${loan.loanType}</td>
        <td>₹${Number(loan.amount).toFixed(2)}</td>
        <td>${loan.status}</td>
        <td>
            ${loan.status === 'Pending'
            ? `<button class="btn btn-sm btn-outline-success loan-review" data-id="${loan.id.replace('LN', '')}" data-approve="true">Approve</button>
               <button class="btn btn-sm btn-outline-danger loan-review" data-id="${loan.id.replace('LN', '')}" data-approve="false">Decline</button>`
            : '<span class="text-muted">Reviewed</span>'}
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

async function loadOverview() {
    const data = await api('/admin/manager/overview');
    document.getElementById('ovCustomers').textContent = data.totalCustomers;
    document.getElementById('ovBalance').textContent = `₹${Number(data.totalBankBalance || 0).toFixed(2)}`;
    document.getElementById('ovDailyTxn').textContent = data.dailyTransactions;
    document.getElementById('ovLoans').textContent = data.activeLoans;
    document.getElementById('ovFraudAlerts').textContent = data.fraudAlerts || 0;
    document.getElementById('ovRevenue').textContent = `₹${Number(data.dailyRevenue || 0).toFixed(2)}`;
    document.getElementById('ovMonthly').textContent = (data.monthlyTransactions || []).map(p => `${p.month}:${p.count}`).join(' | ');
}

async function loadCustomers(query = '') {
    const data = await api(`/admin/manager/customers${query ? `?q=${encodeURIComponent(query)}` : ''}`);
    document.getElementById('customersTableBody').innerHTML = data.map(customerRow).join('') || '<tr><td colspan="7" class="text-center">No customers</td></tr>';
}

async function loadAccounts() {
    const data = await api('/admin/manager/accounts');
    document.getElementById('accountsTableBody').innerHTML = data.map(accountRow).join('') || '<tr><td colspan="8" class="text-center">No accounts</td></tr>';
}

async function loadTransactions(filters = {}) {
    const params = new URLSearchParams();
    Object.entries(filters).forEach(([k, v]) => v && params.append(k, v));
    const query = params.toString() ? `?${params.toString()}` : '';
    const data = await api(`/admin/manager/transactions${query}`);
    document.getElementById('transactionsTableBody').innerHTML = data.map(transactionRow).join('') || '<tr><td colspan="8" class="text-center">No transactions</td></tr>';
}

async function loadLoans(filters = { status: 'PENDING' }) {
    const params = new URLSearchParams();
    Object.entries(filters || {}).forEach(([k, v]) => v && params.append(k, v));
    const query = params.toString() ? `?${params.toString()}` : '';
    const data = await api(`/api/admin/loans${query}`);
    document.getElementById('loansTableBody').innerHTML = data.map(loanRow).join('') || '<tr><td colspan="6" class="text-center">No pending loans</td></tr>';
}

async function loadAlerts(unresolvedOnly = true) {
    const data = await api(`/admin/manager/alerts?unresolvedOnly=${unresolvedOnly}`);
    const fraudTypes = new Set([
        'FAILED_HIGH_VALUE_TRANSACTION',
        'FRAUD_DETECTED',
        'SUSPICIOUS_LOGIN',
        'LARGE_WITHDRAWAL',
        'UNAUTHORIZED_PAYMENT_ATTEMPT'
    ]);
    const fraudAlerts = data.filter((alert) => fraudTypes.has(alert.type));
    document.getElementById('alertsTableBody').innerHTML = data.map(alertRow).join('') || '<tr><td colspan="5" class="text-center">No alerts</td></tr>';
    document.getElementById('fraudTableBody').innerHTML = fraudAlerts.map(fraudRow).join('') || '<tr><td colspan="6" class="text-center">No fraud alerts</td></tr>';
}

async function loadReportSummary() {
    const data = await api('/admin/manager/reports/summary');
    document.getElementById('reportSummary').textContent = `Customers: ${data.totalCustomers} | Active: ${data.activeCustomers} | Blocked: ${data.blockedCustomers} | Total Transactions: ${data.totalTransactions} | Daily Revenue: ₹${Number(data.dailyRevenue || 0).toFixed(2)} | Fraud Alerts: ${data.fraudAlerts}`;
}

document.addEventListener('DOMContentLoaded', () => {
    const createCustomerForm = document.getElementById('createCustomerForm');
    const createCustomerMessage = document.getElementById('createCustomerMessage');

    Promise.all([
        loadOverview(),
        loadCustomers(),
        loadAccounts(),
        loadTransactions(),
        loadLoans(),
        loadAlerts(true),
        loadReportSummary()
    ]).catch((error) => setMessage(createCustomerMessage, error.message, 'danger'));

    createCustomerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = Object.fromEntries(new FormData(e.target).entries());
        payload.initialDeposit = Number(payload.initialDeposit);
        try {
            await api('/admin/manager/customers', { method: 'POST', body: JSON.stringify(payload) });
            setMessage(createCustomerMessage, 'Customer created successfully', 'success');
            e.target.reset();
            await loadCustomers();
            await loadOverview();
        } catch (error) {
            setMessage(createCustomerMessage, error.message, 'danger');
        }
    });

    document.getElementById('customerSearch').addEventListener('input', async (e) => {
        await loadCustomers(e.target.value);
    });

    document.getElementById('customersTableBody').addEventListener('click', async (e) => {
        const target = e.target;
        try {
            if (target.classList.contains('freeze-btn')) {
                await api(`/admin/manager/customers/${target.dataset.id}/freeze?freeze=${target.dataset.freeze}`, { method: 'POST' });
            }
            if (target.classList.contains('block-btn')) {
                await api(`/admin/manager/customers/${target.dataset.id}/block?blocked=${target.dataset.blocked}`, { method: 'POST' });
            }
            if (target.classList.contains('close-btn')) {
                await api(`/admin/manager/customers/${target.dataset.id}/close`, { method: 'POST' });
            }
            if (target.classList.contains('reset-cred-btn')) {
                const result = await api(`/admin/manager/customers/${target.dataset.id}/reset-credentials`, { method: 'POST' });
                window.alert(`Temporary password: ${result.temporaryPassword}`);
            }
            await loadCustomers();
            await loadOverview();
        } catch (error) {
            setMessage(createCustomerMessage, error.message, 'danger');
        }
    });

    document.getElementById('createAccountForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = Object.fromEntries(new FormData(e.target).entries());
        try {
            await api(`/admin/manager/accounts?customerId=${payload.customerId}&accountType=${payload.accountType}&initialDeposit=${payload.initialDeposit || 0}`, { method: 'POST' });
            e.target.reset();
            await loadAccounts();
        } catch (error) {
            setMessage(createCustomerMessage, error.message, 'danger');
        }
    });

    document.getElementById('accountsTableBody').addEventListener('click', async (e) => {
        const target = e.target;
        try {
            if (target.classList.contains('account-toggle-btn')) {
                await api(`/admin/manager/accounts/${target.dataset.id}`, {
                    method: 'PUT',
                    body: JSON.stringify({ active: target.dataset.active })
                });
            }
            if (target.classList.contains('account-upgrade-btn')) {
                await api(`/admin/manager/accounts/${target.dataset.id}`, {
                    method: 'PUT',
                    body: JSON.stringify({ accountType: target.dataset.nexttype })
                });
            }
            await loadAccounts();
        } catch (error) {
            setMessage(createCustomerMessage, error.message, 'danger');
        }
    });

    document.getElementById('transactionFilterForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const filters = Object.fromEntries(new FormData(e.target).entries());
        await loadTransactions(filters);
    });

    document.getElementById('transactionsTableBody').addEventListener('click', async (e) => {
        const target = e.target;
        try {
            if (target.classList.contains('suspicious-btn')) {
                await api(`/admin/manager/transactions/${target.dataset.id}/suspicious?suspicious=${target.dataset.suspicious}`, { method: 'POST' });
            }
            if (target.classList.contains('block-txn-btn')) {
                await api(`/admin/manager/transactions/${target.dataset.id}/block`, { method: 'POST' });
            }
            if (target.classList.contains('reverse-btn')) {
                await api(`/admin/manager/transactions/${target.dataset.id}/reverse`, { method: 'POST' });
            }
            await loadTransactions();
            await loadAlerts(true);
        } catch (error) {
            setMessage(createCustomerMessage, error.message, 'danger');
        }
    });

    document.getElementById('loansTableBody').addEventListener('click', async (e) => {
        const target = e.target;
        try {
            if (target.classList.contains('loan-review')) {
                if (target.dataset.approve === 'true') {
                    await api(`/api/admin/loan/${target.dataset.id}/approve?interestRate=10.5`, { method: 'PATCH' });
                } else {
                    await api(`/api/admin/loan/${target.dataset.id}/decline`, { method: 'PATCH' });
                }
                await loadLoans();
                await loadOverview();
            }
            if (target.classList.contains('loan-emi')) {
                const schedule = await api(`/admin/manager/loans/${target.dataset.id.replace('LN', '')}/emi-schedule?tenureMonths=12`);
                const first3 = schedule.slice(0, 3).map(s => `M${s.month}: EMI ₹${s.emi}`).join(' | ');
                window.alert(first3 || 'No EMI schedule generated');
            }
        } catch (error) {
            setMessage(createCustomerMessage, error.message, 'danger');
        }
    });

    document.getElementById('loanFilterForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const filters = Object.fromEntries(new FormData(e.target).entries());
        await loadLoans(filters);
    });

    document.getElementById('alertsTableBody').addEventListener('click', async (e) => {
        const target = e.target;
        if (target.classList.contains('resolve-alert-btn')) {
            await api(`/admin/manager/alerts/${target.dataset.id}/resolve`, { method: 'POST' });
            await loadAlerts(true);
            await loadOverview();
        }
    });

    document.getElementById('fraudTableBody').addEventListener('click', async (e) => {
        const target = e.target;
        if (target.classList.contains('resolve-alert-btn')) {
            await api(`/admin/manager/alerts/${target.dataset.id}/resolve`, { method: 'POST' });
            await loadAlerts(true);
            await loadOverview();
        }
    });

    document.getElementById('refreshAlertsBtn').addEventListener('click', async () => {
        await loadAlerts(true);
    });

    document.getElementById('exportTxnBtn').addEventListener('click', () => {
        downloadCsv('/admin/manager/reports/transactions', 'daily-transaction-report.csv');
    });

    document.getElementById('exportCustomerBtn').addEventListener('click', () => {
        downloadCsv('/admin/manager/reports/customers', 'customer-activity-report.csv');
    });

    document.getElementById('loadReportSummaryBtn').addEventListener('click', async () => {
        await loadReportSummary();
    });
});
