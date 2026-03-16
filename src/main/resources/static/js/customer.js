async function fetchJson(url, options = {}) {
    const response = await fetch(url, options);
    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        throw new Error(data.message || 'Request failed');
    }
    return data;
}

function setMessage(el, message, type) {
    el.className = `small mt-2 text-${type}`;
    el.textContent = message;
}

function animateValue(el, end, options = {}) {
    if (!el) {
        return;
    }

    const {
        duration = 900,
        decimals = 0,
        prefix = '',
        suffix = ''
    } = options;

    const start = Number(el.dataset.currentValue ?? 0);
    const target = Number(end || 0);
    const startTime = performance.now();

    function frame(now) {
        const progress = Math.min((now - startTime) / duration, 1);
        const eased = 1 - Math.pow(1 - progress, 3);
        const current = start + (target - start) * eased;
        el.textContent = `${prefix}${current.toFixed(decimals)}${suffix}`;

        if (progress < 1) {
            requestAnimationFrame(frame);
        } else {
            el.dataset.currentValue = String(target);
            el.textContent = `${prefix}${target.toFixed(decimals)}${suffix}`;
        }
    }

    requestAnimationFrame(frame);
}

function transactionRow(txn) {
    const typeClass = txn.transactionType === 'CREDIT' ? 'text-credit' : 'text-debit';
    return `<tr>
        <td>${txn.id}</td>
        <td class="${typeClass}">${txn.transactionType}</td>
        <td>${txn.status ?? 'SUCCESS'}</td>
        <td>₹${Number(txn.amount).toFixed(2)}</td>
        <td>${txn.date}</td>
        <td>${txn.referenceAccountNumber ?? '-'}</td>
    </tr>`;
}

function beneficiaryRow(beneficiary) {
    return `<tr>
        <td>${beneficiary.nickname}</td>
        <td><button class="btn btn-link btn-sm p-0 beneficiary-account" data-account="${beneficiary.accountNumber}">${beneficiary.accountNumber}</button></td>
    </tr>`;
}

function myLoanRow(loan) {
    return `<tr>
        <td>${loan.loanId}</td>
        <td>${loan.loanType}</td>
        <td>₹${Number(loan.amount || 0).toFixed(2)}</td>
        <td>${loan.status}</td>
        <td>${loan.decisionNote ?? '-'}</td>
    </tr>`;
}

function toQueryString(params) {
    const searchParams = new URLSearchParams();
    Object.entries(params || {}).forEach(([key, value]) => {
        if (value !== null && value !== undefined && String(value).trim() !== '') {
            searchParams.append(key, value);
        }
    });
    const query = searchParams.toString();
    return query ? `?${query}` : '';
}

async function loadAccount() {
    const account = await fetchJson('/customer/account');
    document.getElementById('accountNumber').textContent = account.accountNumber;
    document.getElementById('accountTypeChip').textContent = account.accountType || 'SAVINGS';
    animateValue(document.getElementById('balance'), Number(account.balance), {
        decimals: 2,
        prefix: '₹'
    });
}

async function loadTransactions(filters = {}) {
    const transactions = await fetchJson(`/customer/transactions${toQueryString(filters)}`);
    document.getElementById('customerTransactionsTableBody').innerHTML = transactions.map(transactionRow).join('') || '<tr><td colspan="6" class="text-center">No transactions found</td></tr>';
    animateValue(document.getElementById('customerTransactionCount'), transactions.length);
}

async function loadBeneficiaries() {
    const beneficiaries = await fetchJson('/customer/beneficiaries');
    document.getElementById('beneficiaryTableBody').innerHTML = beneficiaries.map(beneficiaryRow).join('') || '<tr><td colspan="2" class="text-center">No beneficiaries</td></tr>';
}

async function loadProfile() {
    const profile = await fetchJson('/customer/profile');
    const profileForm = document.getElementById('profileForm');
    profileForm.name.value = profile.name || '';
    profileForm.email.value = profile.email || '';
    profileForm.phone.value = profile.phone || '';
    document.getElementById('notificationsEnabled').checked = Boolean(profile.notificationsEnabled);
}

    async function loadCard() {
        try {
            const cards = await fetchJson('/api/features/credit-card/list');
            const listDiv = document.getElementById('creditCardsList');
            if (cards.length > 0) {
                listDiv.innerHTML = cards.map(c => `
                    <div class="border p-3 mb-2 rounded border-${c.frozen ? 'danger' : 'primary'}">
                        <p class="mb-1"><strong>${c.cardType}</strong> - ${c.cardNumber}</p>
                        <p class="mb-1 small">Limit: ₹${c.creditLimit} | Available: ₹${c.availableCredit}</p>
                        <button class="btn btn-sm btn-outline-${c.frozen ? 'success' : 'danger'}" onclick="toggleCardFreeze(${c.id})">${c.frozen ? 'Unfreeze' : 'Freeze'} Card</button>
                    </div>
                `).join('');
            } else {
                listDiv.innerHTML = '<p class="text-muted small">No active credit cards.</p>';
            }
        } catch (e) {
            document.getElementById('creditCardsList').innerHTML = '<p class="text-muted small">Failed to load cards.</p>';
        }
    }

    // Attach toggleCardFreeze directly to window to handle inline onclick events safely
    window.toggleCardFreeze = async function(id) {
        if(confirm("Are you sure you want to change freeze status of this card?")) {
            await fetchJson(`/api/features/credit-card/toggle-freeze?cardId=${id}`, { method: 'POST' });
            loadCard(); // reload cards
        }
    };

    async function loadDetailedAccountProfile() {
        try {
            const acc = await fetchJson('/api/features/account/profile');
            document.getElementById('apHolderName').textContent = acc.accountHolderName || '-';
            document.getElementById('apAccountNumber').textContent = acc.accountNumber || '-';
            document.getElementById('apBankName').textContent = acc.bankName || '-';
            document.getElementById('apBranchName').textContent = acc.branchName || '-';
            document.getElementById('apIfscCode').textContent = acc.ifscCode || '-';
            document.getElementById('apAccountType').textContent = acc.accountType || '-';
            document.getElementById('apMmid').textContent = acc.mmid || 'Not Assigned';
        } catch(e) {
            console.error('Failed to load detailed profile');
        }
    }

async function loadLoan() {
    const loan = await fetchJson('/customer/loan');
    document.getElementById('loanType').textContent = loan.loanType;
    document.getElementById('loanStatus').textContent = loan.status;
    document.getElementById('loanOutstanding').textContent = `₹${Number(loan.outstandingAmount || 0).toFixed(2)}`;
    document.getElementById('loanEmi').textContent = `₹${Number(loan.emiAmount || 0).toFixed(2)}`;
    document.getElementById('loanDueDate').textContent = loan.nextDueDate;
}

async function loadMyLoans() {
    const loans = await fetchJson('/customer/loans');
    document.getElementById('myLoansTableBody').innerHTML = loans.map(myLoanRow).join('') || '<tr><td colspan="5" class="text-center">No loan applications</td></tr>';
}

function updateStatementLink(filters) {
    const link = document.getElementById('downloadStatementBtn');
    link.href = `/customer/transactions/export${toQueryString(filters)}`;
}

document.addEventListener('DOMContentLoaded', () => {
    const transferForm = document.getElementById('transferForm');
    const transferMessageEl = document.getElementById('transferMessage');
    const beneficiaryForm = document.getElementById('beneficiaryForm');
    const beneficiaryMessageEl = document.getElementById('beneficiaryMessage');
    const filterForm = document.getElementById('historyFilterForm');
    const profileForm = document.getElementById('profileForm');
    const profileMessageEl = document.getElementById('profileMessage');
    const passwordForm = document.getElementById('passwordForm');
    const settingsForm = document.getElementById('settingsForm');
    const settingsMessageEl = document.getElementById('settingsMessage');
    const loanForm = document.getElementById('loanForm');
    const loanMessageEl = document.getElementById('loanMessage');
    const toggleCardBtn = document.getElementById('toggleCardBtn');

    let currentFilters = {};

    loadAccount();
    loadTransactions(currentFilters);
    loadBeneficiaries();
    loadProfile();
    loadCard();
    loadDetailedAccountProfile();
    loadLoan();
    loadMyLoans();
    updateStatementLink(currentFilters);

    document.getElementById('shareAccountBtn').addEventListener('click', () => {
        const details = `Account Details: \nName: ${document.getElementById('apHolderName').textContent}\nAccount No: ${document.getElementById('apAccountNumber').textContent}\nIFSC: ${document.getElementById('apIfscCode').textContent}`;
        if (navigator.share) {
            navigator.share({ title: 'My Account Details', text: details });
        } else {
            prompt('Copy these details to share:', details);
        }
    });

    // Pre-populate modal when it opens
    document.getElementById('editProfileModal').addEventListener('show.bs.modal', () => {
        document.getElementById('editHolderNameInput').value = document.getElementById('apHolderName').textContent.trim();
        document.getElementById('editIfscDisplay').value = document.getElementById('apIfscCode').textContent.trim();
        document.getElementById('editProfileModalMessage').textContent = '';
    });

    // Save button handler
    document.getElementById('saveProfileDetailsBtn').addEventListener('click', async () => {
        const newName = document.getElementById('editHolderNameInput').value.trim();
        const msgEl = document.getElementById('editProfileModalMessage');
        if (!newName) {
            setMessage(msgEl, 'Name cannot be empty.', 'danger');
            return;
        }
        try {
            await fetchJson('/api/features/account/update-name', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ accountHolderName: newName })
            });
            setMessage(msgEl, 'Profile updated successfully!', 'success');
            // Update displayed name immediately
            document.getElementById('apHolderName').textContent = newName;
            // Close modal after 1s
            setTimeout(() => {
                bootstrap.Modal.getInstance(document.getElementById('editProfileModal')).hide();
            }, 1000);
        } catch (err) {
            setMessage(msgEl, err.message, 'danger');
        }
    });

    const applyCardForm = document.getElementById('applyCardForm');
    if(applyCardForm) {
        applyCardForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const cardType = new FormData(applyCardForm).get('cardType');
            try {
                const res = await fetchJson(`/api/features/credit-card/apply?cardType=${cardType}`, { method: 'POST' });
                setMessage(document.getElementById('cardMessage'), res.message, 'success');
                loadCard(); // reload cards after applying
            } catch(e) {
                setMessage(document.getElementById('cardMessage'), e.message, 'danger');
            }
        });
    }

    document.getElementById('beneficiaryTableBody').addEventListener('click', (event) => {
        const target = event.target;
        if (target.classList.contains('beneficiary-account')) {
            transferForm.toAccountNumber.value = target.dataset.account;
            transferForm.toAccountNumber.focus();
        }
    });

    transferForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(transferForm);
        const payload = {
            toAccountNumber: formData.get('toAccountNumber'),
            amount: Number(formData.get('amount'))
        };

        if (!window.confirm(`Confirm transfer of ₹${payload.amount.toFixed(2)} to account ${payload.toAccountNumber}?`)) {
            return;
        }

        try {
            await fetchJson('/customer/transfer', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            setMessage(transferMessageEl, 'Transfer completed successfully', 'success');
            transferForm.reset();
            await loadAccount();
            await loadTransactions(currentFilters);
        } catch (error) {
            setMessage(transferMessageEl, error.message, 'danger');
        }
    });

    beneficiaryForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(beneficiaryForm);
        const payload = {
            nickname: formData.get('nickname'),
            accountNumber: formData.get('accountNumber')
        };
        try {
            await fetchJson('/customer/beneficiaries', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            beneficiaryForm.reset();
            setMessage(beneficiaryMessageEl, 'Beneficiary added successfully', 'success');
            await loadBeneficiaries();
        } catch (error) {
            setMessage(beneficiaryMessageEl, error.message, 'danger');
        }
    });

    filterForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(filterForm);
        currentFilters = {
            fromDate: formData.get('fromDate'),
            toDate: formData.get('toDate'),
            type: formData.get('type'),
            status: formData.get('status')
        };
        await loadTransactions(currentFilters);
        updateStatementLink(currentFilters);
    });

    profileForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(profileForm);
        const payload = {
            name: formData.get('name'),
            email: formData.get('email'),
            phone: formData.get('phone')
        };
        try {
            await fetchJson('/customer/profile', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            setMessage(profileMessageEl, 'Profile updated successfully', 'success');
        } catch (error) {
            setMessage(profileMessageEl, error.message, 'danger');
        }
    });

    passwordForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(passwordForm);
        const payload = {
            currentPassword: formData.get('currentPassword'),
            newPassword: formData.get('newPassword')
        };
        try {
            await fetchJson('/customer/change-password', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            passwordForm.reset();
            setMessage(settingsMessageEl, 'Password changed successfully', 'success');
        } catch (error) {
            setMessage(settingsMessageEl, error.message, 'danger');
        }
    });

    settingsForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(settingsForm);
        const payload = {
            mpin: formData.get('mpin'),
            notificationsEnabled: document.getElementById('notificationsEnabled').checked
        };
        try {
            await fetchJson('/customer/settings', {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            setMessage(settingsMessageEl, 'Settings saved successfully', 'success');
        } catch (error) {
            setMessage(settingsMessageEl, error.message, 'danger');
        }
    });

    loanForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(loanForm);
        const payload = {
            loanType: formData.get('loanType'),
            amount: Number(formData.get('amount')),
            loanDurationMonths: Number(formData.get('loanDurationMonths')),
            customerId: String(formData.get('customerId')),
            income: Number(formData.get('income')),
            purpose: String(formData.get('purpose'))
        };

        try {
            await fetchJson('/customer/loan/apply', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            setMessage(loanMessageEl, 'Loan application submitted with status Pending and sent to Loan Management', 'success');
            loanForm.reset();
            await loadLoan();
            await loadMyLoans();
        } catch (error) {
            setMessage(loanMessageEl, error.message, 'danger');
        }
    });

    // NEW FEATURES INTEGRATION
    const upiForm = document.getElementById('upiForm');
    const upiMessageEl = document.getElementById('upiMessage');
    const generateStaticQrBtn = document.getElementById('generateStaticQrBtn');
    const nfcForm = document.getElementById('nfcForm');
    const nfcMessageEl = document.getElementById('nfcMessage');

    async function loadUpiProfile() {
        try {
            const upi = await fetchJson('/api/features/upi/profile');
            if(upi && upi.upiId) {
                document.getElementById('upiCreateDiv').style.display = 'none';
                document.getElementById('upiProfileDetails').style.display = 'block';
                document.getElementById('upiIdDisplay').textContent = upi.upiId;
                if(upi.qrCodeUrl) document.getElementById('upiQrCode').src = upi.qrCodeUrl;
            }
        } catch (e) {
            // No profile found, show create section
            document.getElementById('upiCreateDiv').style.display = 'block';
            document.getElementById('upiProfileDetails').style.display = 'none';
        }
    }

    if(upiForm) {
        upiForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const upiPin = new FormData(upiForm).get('upiPin');
            try {
                await fetchJson('/api/features/upi/create?upiPin=' + encodeURIComponent(upiPin), { method: 'POST' });
                setMessage(upiMessageEl, 'UPI Created Successfully!', 'success');
                loadUpiProfile();
            } catch (err) {
                setMessage(upiMessageEl, err.message, 'danger');
            }
        });
        loadUpiProfile();
    }

    if(generateStaticQrBtn) {
        generateStaticQrBtn.addEventListener('click', async () => {
            try {
                const res = await fetchJson('/api/features/qr/generate');
                if(res.qrCodeUrl) {
                    document.getElementById('staticQrCode').src = res.qrCodeUrl;
                }
            } catch(e) {
               console.error('Failed to generate QR');
            }
        });
    }

    if(nfcForm) {
        nfcForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const token = new FormData(nfcForm).get('merchantToken');
            const amt = new FormData(nfcForm).get('amount');
            try {
                const res = await fetchJson(`/api/features/nfc/pay?merchantToken=${encodeURIComponent(token)}&amount=${encodeURIComponent(amt)}`, { method: 'POST' });
                setMessage(nfcMessageEl, res.message || 'Payment Successful via NFC!', 'success');
                nfcForm.reset();
                loadAccount(); // update balance
                loadTransactions(currentFilters);
            } catch(err) {
                 setMessage(nfcMessageEl, err.message, 'danger');
            }
        });
    }

});
