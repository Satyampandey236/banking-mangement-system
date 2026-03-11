const API_BASE = '/api';
let currentToken = '';
let currentUserRole = '';
let currentUsername = '';

// --- VIEW NAVIGATION ---
function showDashboard() {
    document.getElementById('landing-page').style.display = 'none';
    document.getElementById('dashboard-container').style.display = 'flex';
    document.getElementById('dashboard-container').classList.add('active');
    
    document.getElementById('logged-in-user').innerText = currentUsername;
    
    if (currentUserRole !== 'admin') {
        document.querySelector('.nav-item[data-target="create-account-view"]').style.display = 'none';
        document.querySelector('.nav-item[data-target="history-view"]').style.display = 'none';
        document.querySelectorAll('.admin-only-item').forEach(el => el.style.display = 'none');
        document.querySelector('.nav-item[data-target="dashboard-view"]').click();
    } else {
        document.querySelector('.nav-item[data-target="create-account-view"]').style.display = 'block';
        document.querySelector('.nav-item[data-target="history-view"]').style.display = 'block';
        document.querySelectorAll('.admin-only-item').forEach(el => el.style.display = 'block');
        document.querySelector('.nav-item[data-target="dashboard-view"]').click();
    }
}

function showLanding() {
    document.getElementById('dashboard-container').style.display = 'none';
    document.getElementById('dashboard-container').classList.remove('active');
    document.getElementById('landing-page').style.display = 'block';
}

function logout() {
    currentToken = '';
    currentUserRole = '';
    currentUsername = '';
    showLanding();
    showToast('Logged out successfully', 'success');
}

// --- MODAL CONTROLS ---
function openModal(modalId) {
    document.getElementById(modalId).classList.add('active');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

function switchModal(closeId, openId) {
    closeModal(closeId);
    openModal(openId);
}

// Close modals when clicking outside
window.onclick = function(event) {
    if (event.target.classList.contains('modal')) {
        event.target.classList.remove('active');
    }
}

// --- TOAST NOTIFICATIONS ---
function showToast(message, type = 'success') {
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    const icon = type === 'success' ? 'bx-check-circle' : 'bx-error-circle';
    const bgColor = type === 'success' ? 'rgba(0, 230, 118, 0.15)' : 'rgba(255, 23, 68, 0.15)';
    const borderColor = type === 'success' ? 'var(--success)' : 'var(--danger)';
    toast.style.background = 'var(--glass-bg)';
    toast.style.backdropFilter = 'blur(16px)';
    toast.style.border = `1px solid ${borderColor}`;
    toast.style.boxShadow = `0 4px 12px ${bgColor}`;
    toast.style.color = 'var(--text-main)';
    toast.innerHTML = `<i class='bx ${icon}' style="color:${borderColor}"></i> <span>${message}</span>`;
    container.appendChild(toast);
    setTimeout(() => {
        toast.style.animation = 'fadeOut 0.3s forwards';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}


// --- SIDEBAR NAVIGATION (Dashboard) ---
document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', () => {
        document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
        item.classList.add('active');
        
        const targetId = item.getAttribute('data-target');
        document.querySelectorAll('.view-section').forEach(sec => sec.classList.remove('active'));
        document.getElementById(targetId).classList.add('active');
        document.getElementById('page-title').innerText = item.innerText.trim();

        if (targetId === 'dashboard-view') loadAccounts();
        if (targetId === 'transactions-view') loadUserTransactions();
        if (targetId === 'history-view') loadAllHistory();
        if (targetId === 'admin-logs-view') loadAdminLogs();
    });
});

// Initialize on load if dashboard is visible
if (document.getElementById('dashboard-container').classList.contains('active')) {
    loadAccounts();
    if(typeof loadDashboard === 'function') loadDashboard();
}

// --- SCROLL ANIMATIONS ---
document.addEventListener('DOMContentLoaded', () => {
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('is-visible');
            }
        });
    }, { threshold: 0.1 });

    document.querySelectorAll('.animate-on-scroll').forEach((el) => {
        observer.observe(el);
    });
});

document.getElementById('logout-btn').addEventListener('click', logout);

// --- ANIMATION UTILS ---
function animateValue(obj, start, end, duration) {
    let startTimestamp = null;
    const step = (timestamp) => {
        if (!startTimestamp) startTimestamp = timestamp;
        const progress = Math.min((timestamp - startTimestamp) / duration, 1);
        
        // Easing function for smoother stop
        const easeOutQuart = 1 - Math.pow(1 - progress, 4);
        const currentVal = Math.floor(progress * (end - start) + start);
        
        // Format with commas and 2 decimals if it's a currency, else just commas for counts
        if(obj.id.includes('balance') || obj.id.includes('amount')) {
             obj.innerHTML = "$" + currentVal.toLocaleString('en-US') + ".00";
        } else {
             obj.innerHTML = currentVal.toLocaleString('en-US');
        }
        
        if (progress < 1) {
            window.requestAnimationFrame(step);
        } else {
            // Ensure exact final value is set
            if(obj.id.includes('balance') || obj.id.includes('amount')) {
                 obj.innerHTML = "$" + end.toLocaleString('en-US', {minimumFractionDigits: 2, maximumFractionDigits: 2});
            } else {
                 obj.innerHTML = end.toLocaleString('en-US');
            }
        }
    };
    window.requestAnimationFrame(step);
}


// --- AUTHENTICATION ---
document.getElementById('login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const u = document.getElementById('username').value;
    const p = document.getElementById('password').value;
    
    try {
        const res = await fetch(`${API_BASE}/login`, {
            method: 'POST',
            body: JSON.stringify({ username: u, password: p })
        });
        const data = await res.json();
        
        if (data.status === "success") {
            currentToken = data.token;
            currentUserRole = data.role;
            currentUsername = u === 'admin' ? 'Administrator' : `User #${u}`;
            
            closeModal('login-modal');
            showDashboard();
            showToast('Login Successful');
            document.getElementById('login-form').reset();
        } else {
            showToast('Invalid credentials', 'error');
        }
    } catch(err) {
        showToast('Connection error', 'error');
    }
});


// --- PUBLIC SIGN UP ---
document.getElementById('public-signup-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        action: "create",
        accountNumber: document.getElementById('su-accNum').value,
        name: document.getElementById('su-name').value,
        type: document.getElementById('su-type').value,
        password: document.getElementById('su-password').value,
        initialDeposit: parseFloat(document.getElementById('su-deposit').value)
    };
    
    try {
        const res = await fetch(`${API_BASE}/accounts`, {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.status === "success" || data.message.includes("successfully")) {
            showToast("Account Created! You can now log in.", "success");
            switchModal('signup-modal', 'login-modal');
            document.getElementById('public-signup-form').reset();
        } else {
            showToast(data.message, 'error');
        }
    } catch(err) {
        showToast('Error connecting to server', 'error');
    }
});


// --- ADMIN DASHBOARD ACTIONS ---

// Admin Create Account
document.getElementById('create-account-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        action: "create",
        accountNumber: document.getElementById('ca-accNum').value,
        name: document.getElementById('ca-name').value,
        type: document.getElementById('ca-type').value,
        initialDeposit: parseFloat(document.getElementById('ca-deposit').value)
    };
    
    try {
        const res = await fetch(`${API_BASE}/accounts`, {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.status === "success" || data.message.includes("successfully")) {
            showToast(data.message, 'success');
            document.getElementById('create-account-form').reset();
        } else {
            showToast(data.message, 'error');
        }
    } catch(err) {
        showToast('Error creating account', 'error');
    }
});

// Load Accounts List
async function loadAccounts() {
    try {
        const res = await fetch(`${API_BASE}/accounts?token=${currentToken}`);
        const data = await res.json();
        const tbody = document.getElementById('accounts-tbody');
        tbody.innerHTML = '';
        
        document.getElementById('total-accounts-count').innerText = data.length;

        let totalBalance = 0;
        let recentCount = 0;
        
        // Count recent txns if they have them, but we only have user accounts here.
        // For simplicity we will fetch globally recent tx if admin, else we will fetch for current user later.
        
        data.forEach(acc => {
            totalBalance += acc.balance;
            const tr = document.createElement('tr');
            
            const isFrozen = acc.status === 'FROZEN';
            const disableButtons = isFrozen ? 'disabled style="opacity:0.5; cursor:not-allowed;"' : '';
            
            let actionButtons = `
                <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
                    <button class="btn btn-sm btn-primary" onclick="openDepositModal('${acc.accountNumber}')" ${disableButtons}><i class='bx bx-down-arrow-circle'></i> Deposit</button>
                    <button class="btn btn-sm btn-outline" onclick="openWithdrawModal('${acc.accountNumber}', ${acc.balance})" ${disableButtons}><i class='bx bx-up-arrow-circle'></i> Withdraw</button>
                    <button class="btn btn-sm btn-outline" onclick="showFullStatement('${acc.accountNumber}')"><i class='bx bx-list-ul'></i> Statement</button>
            `;
            
            if (currentUserRole === 'admin') {
                const freezeBtnHtml = isFrozen 
                    ? `<button class="btn btn-sm btn-outline ml-1" onclick="freezeAccount('${acc.accountNumber}')" style="color:var(--success);border-color:var(--success)" title="Unfreeze Account"><i class='bx bx-play'></i> Unfreeze</button>`
                    : `<button class="btn btn-sm btn-outline ml-1" onclick="freezeAccount('${acc.accountNumber}')" style="color:orange;border-color:orange" title="Freeze Account"><i class='bx bx-pause'></i> Freeze</button>`;

                actionButtons += `
                    <button class="btn btn-sm btn-outline ml-1" onclick="openEditModal('${acc.accountNumber}', '${acc.name}', '${acc.type}')"><i class='bx bx-edit'></i></button>
                    ${freezeBtnHtml}
                    <button class="btn btn-sm btn-outline ml-1" onclick="deleteAccount('${acc.accountNumber}')" style="color:var(--danger-color);border-color:var(--danger-color)" title="Delete Account"><i class='bx bx-trash'></i> Delete</button>
                `;
            }
            actionButtons += `</div>`;

            let badgesHtml = `<span class="badge" style="background: rgba(212, 175, 55, 0.15); color: var(--primary); padding: 0.3rem 0.6rem; border-radius: 6px; border: 1px solid var(--border); box-shadow: var(--gold-glow);">${acc.type}</span>`;
            if(isFrozen) {
                badgesHtml += ` <span class="badge badge-frozen" style="background: rgba(255, 165, 0, 0.15); color: orange; padding: 0.3rem 0.6rem; border-radius: 6px; border: 1px solid orange;">FROZEN</span>`;
            }

            tr.innerHTML = `
                <td><strong>#${acc.accountNumber}</strong></td>
                <td>${acc.name}</td>
                <td>${badgesHtml}</td>
                <td style="color: var(--primary); text-shadow: var(--gold-glow);"><strong>$${acc.balance.toFixed(2)}</strong></td>
                <td>${actionButtons}</td>
            `;
            tbody.appendChild(tr);
        });
        
        // Update Dashboard Stats with Animation
        animateValue(document.getElementById('total-accounts-count'), 0, data.length, 1200);
        
        // We don't have a total-balance element in HTML, but if we add one:
        const tbElement = document.getElementById('total-balance-display');
        if (tbElement) {
             animateValue(tbElement, 0, totalBalance, 1500);
        }
        
        // Fetch recent transactions count for dashboard
        try {
             let txRes;
             if(currentUserRole === 'admin') {
                  txRes = await fetch(`${API_BASE}/transactions?token=${currentToken}&type=all`);
             } else {
                  // For a user, we normally have token=user_XXXX. Just taking the current user ID
                  txRes = await fetch(`${API_BASE}/transactions?token=${currentToken}&type=account&accountNumber=${currentUsername.split('#')[1]}`);
             }
             if(txRes.ok) {
                 const txData = await txRes.json();
                 let count = txData.transactions ? txData.transactions.length : (txData.data ? txData.data.length : 0);
                 animateValue(document.getElementById('recent-transactions-count'), 0, count > 30 ? 30 : count, 1000);
             }
        } catch(e) {}
        
    } catch(err) {
        showToast('Failed to aggregate accounts', 'error');
    }
}

// Open Edit Modal
function openEditModal(accNum, name, type) {
    document.getElementById('ea-accNum').value = accNum;
    document.getElementById('ea-name').value = name;
    document.getElementById('ea-type').value = type;
    openModal('edit-account-modal');
}

// Submit Edit Form
document.getElementById('edit-account-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        action: "update",
        accountNumber: document.getElementById('ea-accNum').value,
        name: document.getElementById('ea-name').value,
        type: document.getElementById('ea-type').value
    };
    
    try {
        const res = await fetch(`${API_BASE}/accounts`, {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.status === "success" || data.message.includes("successfully")) {
            showToast(data.message, 'success');
            closeModal('edit-account-modal');
            loadAccounts();
        } else {
            showToast(data.message, 'error');
        }
    } catch(err) {
        showToast('Error updating account', 'error');
    }
});

// Delete Account
async function deleteAccount(accNum) {
    if (!confirm(`Are you sure you want to permanently delete account #${accNum}? This action cannot be undone.`)) {
        return;
    }
    
    const payload = {
        action: "delete",
        accountNumber: accNum,
        adminId: currentUsername
    };
    
    try {
        const res = await fetch(`${API_BASE}/accounts`, {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.status === "success" || data.message.includes("deleted")) {
            showToast(data.message, 'success');
            loadAccounts();
        } else {
            showToast(data.message, 'error');
        }
    } catch(err) {
        showToast('Error deleting account', 'error');
    }
}

// Freeze Account
async function freezeAccount(accNum) {
    if (!confirm(`Are you sure you want to change the freeze status of account #${accNum}?`)) {
        return;
    }
    
    const payload = {
        action: "freeze",
        accountNumber: accNum,
        adminId: currentUsername
    };
    
    try {
        const res = await fetch(`${API_BASE}/accounts`, {
            method: 'POST',
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.status === "success" || data.message.includes("now ACTIVE") || data.message.includes("FROZEN")) {
            showToast(data.message, 'success');
            loadAccounts();
        } else {
            showToast(data.message, 'error');
        }
    } catch(err) {
        showToast('Error modifying account status', 'error');
    }
}

// Deposit/Withdraw Toggle
document.querySelectorAll('.toggle-dw').forEach(btn => {
    btn.addEventListener('click', (e) => {
        document.querySelectorAll('.toggle-dw').forEach(b => b.classList.remove('active', 'btn-primary'));
        document.querySelectorAll('.toggle-dw').forEach(b => b.classList.add('btn-outline'));
        
        e.target.classList.remove('btn-outline');
        e.target.classList.add('btn-primary', 'active');
        
        const action = e.target.getAttribute('data-action');
        document.getElementById('dw-action').value = action;
        document.getElementById('dw-submit-btn').innerText = action === 'deposit' ? 'Perform Deposit' : 'Perform Withdrawal';
    });
});

// Deposit/Withdraw Execute
document.getElementById('dw-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        action: document.getElementById('dw-action').value,
        accountNumber: document.getElementById('dw-accNum').value,
        amount: parseFloat(document.getElementById('dw-amount').value)
    };
    
    try {
        const res = await fetch(`${API_BASE}/transactions`, { method: 'POST', body: JSON.stringify(payload) });
        const data = await res.json();
        if(data.message.includes("successfully")) {
            showToast(data.message, 'success');
            document.getElementById('dw-form').reset();
        } else {
            showToast(data.message, 'error');
        }
    } catch (err) {
        showToast('Transaction failed', 'error');
    }
});

// Transfer
document.getElementById('transfer-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        action: "transfer",
        fromAccount: document.getElementById('tr-fromAcc').value,
        toAccount: document.getElementById('tr-toAcc').value,
        amount: parseFloat(document.getElementById('tr-amount').value)
    };
    
    try {
        const res = await fetch(`${API_BASE}/transactions`, { method: 'POST', body: JSON.stringify(payload) });
        const data = await res.json();
        if(data.message.includes("successfully")) {
            showToast(data.message, 'success');
            document.getElementById('transfer-form').reset();
        } else {
            showToast(data.message, 'error');
        }
    } catch (err) {
        showToast('Transfer failed', 'error');
    }
});

// Mini Statement
async function showMiniStatement(accNum) {
    try {
        const res = await fetch(`${API_BASE}/transactions?token=${currentToken}&accountNumber=${accNum}&type=mini`);
        const data = await res.json();
        
        document.getElementById('modal-acc-num').innerText = accNum;
        const tbody = document.getElementById('mini-stmt-tbody');
        tbody.innerHTML = '';
        
        if (data.data && data.data.length > 0) {
            data.data.forEach(tx => {
                const date = tx.date;
                const type = tx.type;
                const amt = tx.amount;
                
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${date}</td>
                    <td><b class="type-${type.split('_')[0]}">${type}</b></td>
                    <td>$${amt}</td>
                `;
                tbody.appendChild(tr);
            });
        } else if (data.transactions && data.transactions.length > 0) {
            data.transactions.forEach(tx => {
                const parts = tx.split("] ");
                const date = parts[0].replace("[", "");
                const details = parts[1];
                
                let type = "OTHER";
                let amt = "$0.00";
                
                if (details.includes("Deposited")) { type = "DEPOSIT"; }
                else if (details.includes("Withdrew")) { type = "WITHDRAWAL"; }
                else if (details.includes("Transferred to")) { type = "TRANSFER OUT"; }
                else if (details.includes("Received from")) { type = "TRANSFER IN"; }
                else if (details.includes("Account created")) { type = "CREATED"; }
                
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${date}</td>
                    <td><b class="type-${type.split(' ')[0]}">${type}</b></td>
                    <td>${details}</td>
                `;
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = '<tr><td colspan="3" style="text-align:center">No transactions found.</td></tr>';
        }
        openModal('mini-stmt-modal');
    } catch(err) {
        showToast('Error loading statement', 'error');
    }
}

// --- NEW TRANSACTION MODALS ---

// Deposit
function openDepositModal(accNum) {
    document.getElementById('dep-accNum').value = accNum;
    document.getElementById('dep-modal-acc').innerText = accNum;
    document.getElementById('deposit-form').reset();
    openModal('deposit-modal');
}

document.getElementById('deposit-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        action: 'deposit',
        accountNumber: document.getElementById('dep-accNum').value,
        amount: parseFloat(document.getElementById('dep-amount').value)
    };
    
    try {
        const res = await fetch(`${API_BASE}/transactions`, { method: 'POST', body: JSON.stringify(payload) });
        const data = await res.json();
        if(data.message && data.message.includes("successfully")) {
            showToast(data.message, 'success');
            closeModal('deposit-modal');
            loadAccounts(); // Refresh dashboard balance instantly
        } else {
            showToast(data.message, 'error');
        }
    } catch (err) {
        showToast('Deposit failed', 'error');
    }
});

// Withdraw
function openWithdrawModal(accNum, balance) {
    document.getElementById('with-accNum').value = accNum;
    document.getElementById('with-modal-acc').innerText = accNum;
    document.getElementById('with-modal-bal').innerText = `$${balance.toFixed(2)}`;
    document.getElementById('withdraw-form').reset();
    openModal('withdraw-modal');
}

document.getElementById('withdraw-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
        action: 'withdraw',
        accountNumber: document.getElementById('with-accNum').value,
        amount: parseFloat(document.getElementById('with-amount').value)
    };
    
    try {
        const res = await fetch(`${API_BASE}/transactions`, { method: 'POST', body: JSON.stringify(payload) });
        const data = await res.json();
        if(data.message && data.message.includes("successfully")) {
            showToast(data.message, 'success');
            closeModal('withdraw-modal');
            loadAccounts(); // Refresh dashboard balance instantly
        } else {
            showToast(data.message, 'error');
        }
    } catch (err) {
        showToast('Withdrawal failed', 'error');
    }
});

// Full Statement Modal (for specific account)
async function showFullStatement(accNum) {
    try {
        // Technically the backend only provides a mini-statement API right now for regular users
        // that returns the raw string lines. We'll parse it out into the full table format.
        const res = await fetch(`${API_BASE}/transactions?token=${currentToken}&accountNumber=${accNum}&type=mini`);
        const data = await res.json();
        
        document.getElementById('full-stmt-acc-num').innerText = accNum;
        const tbody = document.getElementById('full-stmt-tbody');
        tbody.innerHTML = '';
        
        if (data.data && data.data.length > 0) {
            data.data.reverse().forEach((tx, index) => {
                const date = tx.date;
                const type = tx.type;
                const amt = tx.amount;
                const bal = tx.balanceAfter;
                const txnId = tx.txnId;
                
                let amtDisplay = amt > 0 ? `$${parseFloat(amt).toFixed(2)}` : "-";
                
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td style="padding:10px; border-bottom:1px solid #eee;">${txnId}</td>
                    <td style="padding:10px; border-bottom:1px solid #eee;">${date}</td>
                    <td style="padding:10px; border-bottom:1px solid #eee;"><b class="type-${type.split('_')[0]}">${type.replace(/_/g, ' ')}</b></td>
                    <td style="padding:10px; border-bottom:1px solid #eee; font-weight:bold; color:${type.includes('DEPOSIT') || type.includes('IN') || type.includes('CREATED') ? 'var(--success)' : (type.includes('WITHDRAW') || type.includes('OUT') ? 'var(--danger)' : 'black')}">${type.includes('WITHDRAW') || type.includes('OUT') ? '-' : (amt > 0 ? '+' : '')}${amtDisplay}</td>
                    <td style="padding:10px; border-bottom:1px solid #eee; color:#666;">$${parseFloat(bal).toFixed(2)}</td>
                `;
                tbody.appendChild(tr);
            });
        } else if (data.transactions && data.transactions.length > 0) {
            let runningBalance = 0; // We will attempt to calculate backward if possible, or just display the raw info
            
            data.transactions.forEach((tx, index) => {
                const parts = tx.split("] ");
                const date = parts[0] ? parts[0].replace("[", "") : "Unknown";
                const details = parts[1] || "";
                
                let type = "OTHER";
                let amt = 0;
                
                if (details.includes("Deposited")) { type = "DEPOSIT"; }
                else if (details.includes("Withdrew")) { type = "WITHDRAWAL"; }
                else if (details.includes("Transferred to")) { type = "TRANSFER OUT"; }
                else if (details.includes("Received from")) { type = "TRANSFER IN"; }
                else if (details.includes("Account created")) { type = "CREATED"; }
                
                // Extract amount from details string e.g., "Deposited $500.0" -> 500.0
                const amountMatch = details.match(/\$([\d\.]+)/);
                if (amountMatch && amountMatch[1]) {
                    amt = parseFloat(amountMatch[1]);
                }
                
                let amtDisplay = amt > 0 ? `$${amt.toFixed(2)}` : "-";
                
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td style="padding:10px; border-bottom:1px solid #eee;">TXN-${1000 + index}</td>
                    <td style="padding:10px; border-bottom:1px solid #eee;">${date}</td>
                    <td style="padding:10px; border-bottom:1px solid #eee;"><b class="type-${type.split(' ')[0]}">${type}</b></td>
                    <td style="padding:10px; border-bottom:1px solid #eee; font-weight:bold; color:${type.includes('DEPOSIT') || type.includes('IN') || type.includes('CREATED') ? 'var(--success)' : (type.includes('WITHDRAW') || type.includes('OUT') ? 'var(--danger)' : 'black')}">${type.includes('WITHDRAW') || type.includes('OUT') ? '-' : (amt > 0 ? '+' : '')}${amtDisplay}</td>
                    <td style="padding:10px; border-bottom:1px solid #eee; color:#666;">-</td>
                `;
                tbody.appendChild(tr);
            });
        } else {
            tbody.innerHTML = '<tr><td colspan="5" style="text-align:center; padding: 20px;">No transactions found for this account.</td></tr>';
        }
        openModal('full-stmt-modal');
    } catch(err) {
        showToast('Error loading statement', 'error');
    }
}

// User-specific transactions tab history
async function loadUserTransactions() {
    if (currentUserRole === 'admin') {
         // for admin we should perhaps show global, but this view is really for the user.
    } else {
        try {
            const accNum = currentUsername.split('#')[1];
            const res = await fetch(`${API_BASE}/transactions?token=${currentToken}&type=account&accountNumber=${accNum}`);
            const data = await res.json();
            const tbody = document.getElementById('user-tx-tbody');
            tbody.innerHTML = '';
            
            if (data.data && data.data.length > 0) {
                data.data.reverse().forEach((tx, index) => {
                    const date = tx.date;
                    const type = tx.type;
                    const amt = tx.amount;
                    const bal = tx.balanceAfter;
                    const txnId = tx.txnId;
                    
                    let amtDisplay = amt > 0 ? `$${parseFloat(amt).toFixed(2)}` : "-";
                    
                    const tr = document.createElement('tr');
                    tr.innerHTML = `
                        <td>${txnId}</td>
                        <td>${date}</td>
                        <td>#${accNum}</td>
                        <td><b class="type-${type.split('_')[0]}">${type.replace(/_/g, ' ')}</b></td>
                        <td style="font-weight:bold; color:${type.includes('DEPOSIT') || type.includes('IN') || type.includes('CREATED') ? 'var(--success)' : (type.includes('WITHDRAW') || type.includes('OUT') ? 'var(--danger)' : 'black')}">${type.includes('WITHDRAW') || type.includes('OUT') ? '-' : (amt > 0 ? '+' : '')}${amtDisplay}</td>
                        <td style="color:#666;">$${parseFloat(bal).toFixed(2)}</td>
                    `;
                    tbody.appendChild(tr);
                });
            } else {
                 tbody.innerHTML = '<tr><td colspan="6" style="text-align:center">No transactions found.</td></tr>';
            }
        } catch(err) {
            showToast('Error loading user history', 'error');
        }
    }
}

// Global History
async function loadAllHistory() {
    try {
        const res = await fetch(`${API_BASE}/transactions?token=${currentToken}&type=all`);
        const data = await res.json();
        const tbody = document.getElementById('history-tbody');
        tbody.innerHTML = '';
        
        if (data.transactions && data.transactions.length > 0) {
            data.transactions.reverse().forEach(tx => {
                const parts = tx.split("] ");
                const date = parts[0].replace("[", "");
                const details = parts[1];
                
                let type = "OTHER";
                if (details.includes("Deposited")) type = "DEPOSIT";
                if (details.includes("Withdrew")) type = "WITHDRAWAL";
                if (details.includes("Transferred")) type = "TRANSFER";
                if (details.includes("Received")) type = "RECEIPT";
                if (details.includes("Account created")) type = "CREATED";

                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${date}</td>
                    <td>All Accounts</td>
                    <td><b class="type-${type}">${type}</b></td>
                    <td>${details}</td>
                `;
                tbody.appendChild(tr);
            });
        }
    } catch(err) {
        showToast('Error loading global history', 'error');
    }
}
// Admin Activity Log
async function loadAdminLogs() {
    try {
        const res = await fetch(`${API_BASE}/accounts?token=${currentToken}&type=logs`);
        const data = await res.json();
        const tbody = document.getElementById('admin-logs-tbody');
        tbody.innerHTML = '';
        
        if (data.data && data.data.length > 0) {
            data.data.reverse().forEach(log => {
                const tr = document.createElement('tr');
                let actionColor = "white";
                if(log.action.includes("Deleted")) actionColor = "var(--danger)";
                else if(log.action.includes("Froze")) actionColor = "orange";
                else if(log.action.includes("Unfroze")) actionColor = "var(--success)";
                
                tr.innerHTML = `
                    <td>${log.timestamp}</td>
                    <td>${log.adminId}</td>
                    <td><b style="color:${actionColor}">${log.action}</b></td>
                    <td>#${log.targetAccount}</td>
                `;
                tbody.appendChild(tr);
            });
        } else {
             tbody.innerHTML = '<tr><td colspan="4" style="text-align:center">No admin activity found.</td></tr>';
        }
    } catch(err) {
        showToast('Error loading admin logs', 'error');
    }
}
