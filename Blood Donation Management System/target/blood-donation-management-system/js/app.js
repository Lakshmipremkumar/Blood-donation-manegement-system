(function () {
    const isPagesFolder = window.location.pathname.includes('/pages/');
    const apiBase = isPagesFolder ? '../api' : 'api';
    const pageBase = isPagesFolder ? '.' : 'pages';

    const chartState = {
        stockChart: null,
        requestChart: null
    };

    function apiUrl(path) {
        return `${apiBase}/${path}`;
    }

    async function apiFetch(path, options = {}) {
        const response = await fetch(apiUrl(path), {
            credentials: 'same-origin',
            headers: options.body instanceof URLSearchParams ? {
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
            } : options.headers || {},
            ...options
        });

        const contentType = response.headers.get('content-type') || '';
        const data = contentType.includes('application/json') ? await response.json() : await response.text();

        if (!response.ok || (data && data.success === false)) {
            const message = data && data.message ? data.message : 'Request failed.';
            throw new Error(message);
        }

        return data;
    }

    function formDataToParams(form) {
        return new URLSearchParams(new FormData(form));
    }

    function escapeHtml(value) {
        return String(value ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function formatDate(value) {
        if (!value) {
            return 'N/A';
        }
        const date = new Date(value);
        if (Number.isNaN(date.getTime())) {
            return String(value);
        }
        return date.toLocaleDateString();
    }

    function statusClass(status) {
        const normalized = String(status || '').toLowerCase();
        if (normalized.includes('approve')) {
            return 'status-approved';
        }
        if (normalized.includes('reject')) {
            return 'status-rejected';
        }
        if (normalized.includes('low')) {
            return 'status-low';
        }
        if (normalized.includes('eligible')) {
            return 'status-eligible';
        }
        return 'status-pending';
    }

    function showAlert(container, message, type = 'success') {
        if (!container) {
            return;
        }
        container.innerHTML = `
            <div class="alert alert-${type} alert-dismissible fade show" role="alert">
                ${escapeHtml(message)}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        `;
    }

    function clearAlert(container) {
        if (container) {
            container.innerHTML = '';
        }
    }

    function setTableRows(tbody, html, emptyText) {
        if (!tbody) {
            return;
        }
        tbody.innerHTML = html || `<tr><td colspan="100%" class="text-center text-muted py-4">${escapeHtml(emptyText)}</td></tr>`;
    }

    function logout() {
        apiFetch('auth?action=logout', { method: 'GET' })
            .finally(() => {
                window.location.href = isPagesFolder ? '../index.html' : 'index.html';
            });
    }

    function bindForm(formId, action, onSuccess) {
        const form = document.getElementById(formId);
        const alertZone = document.querySelector(`[data-alert-for="${formId}"]`);
        if (!form) {
            return;
        }

        form.addEventListener('submit', async (event) => {
            event.preventDefault();
            clearAlert(alertZone);
            const params = formDataToParams(form);
            params.set('action', action);

            try {
                const result = await apiFetch(form.dataset.endpoint, {
                    method: 'POST',
                    body: params
                });

                showAlert(alertZone, result.message || 'Operation completed.', 'success');
                form.reset();
                if (typeof onSuccess === 'function') {
                    onSuccess(result);
                }
            } catch (error) {
                showAlert(alertZone, error.message, 'danger');
            }
        });
    }

    function buildBadgedStatus(status) {
        return `<span class="status-badge ${statusClass(status)}">${escapeHtml(status)}</span>`;
    }

    function wireLogoutButtons() {
        document.querySelectorAll('[data-action="logout"]').forEach((button) => {
            button.addEventListener('click', logout);
        });
    }

    async function initAuthPage(pageName) {
        if (pageName === 'admin-login') {
            bindForm('adminLoginForm', 'adminLogin', (result) => {
                window.location.href = result.redirect || (isPagesFolder ? 'dashboard.html' : 'pages/dashboard.html');
            });
        }

        if (pageName === 'donor-register') {
            bindForm('donorRegisterForm', 'donorRegister', (result) => {
                window.location.href = result.redirect || (isPagesFolder ? 'donor-dashboard.html' : 'pages/donor-dashboard.html');
            });
        }

        if (pageName === 'donor-login') {
            bindForm('donorLoginForm', 'donorLogin', (result) => {
                window.location.href = result.redirect || (isPagesFolder ? 'donor-dashboard.html' : 'pages/donor-dashboard.html');
            });
        }

        if (pageName === 'hospital-register') {
            bindForm('hospitalRegisterForm', 'hospitalRegister', (result) => {
                window.location.href = result.redirect || (isPagesFolder ? 'hospital-dashboard.html' : 'pages/hospital-dashboard.html');
            });
        }

        if (pageName === 'hospital-login') {
            bindForm('hospitalLoginForm', 'hospitalLogin', (result) => {
                window.location.href = result.redirect || (isPagesFolder ? 'hospital-dashboard.html' : 'pages/hospital-dashboard.html');
            });
        }
    }

    function renderDonorsTable(donors) {
        const tbody = document.querySelector('#donorsTable tbody');
        if (!tbody) {
            return;
        }

        if (!donors.length) {
            setTableRows(tbody, '', 'No donors found.');
            return;
        }

        tbody.innerHTML = donors.map((donor) => `
            <tr>
                <td>${escapeHtml(donor.donorId)}</td>
                <td>${escapeHtml(donor.fullName)}</td>
                <td>${escapeHtml(donor.bloodGroup)}</td>
                <td>${escapeHtml(donor.city)}</td>
                <td>${escapeHtml(donor.phone)}</td>
                <td>${buildBadgedStatus(donor.eligibilityStatus)}</td>
                <td>${escapeHtml(formatDate(donor.lastDonationDate))}</td>
                <td>
                    <button class="btn btn-sm btn-outline-primary me-2" data-edit-donor="${donor.donorId}">Edit</button>
                    <button class="btn btn-sm btn-outline-danger" data-delete-donor="${donor.donorId}">Delete</button>
                </td>
            </tr>
        `).join('');

        tbody.querySelectorAll('[data-edit-donor]').forEach((button) => {
            button.addEventListener('click', async () => {
                const donorId = button.dataset.editDonor;
                const donor = donors.find((item) => String(item.donorId) === String(donorId));
                if (!donor) {
                    return;
                }
                const form = document.getElementById('donorForm');
                if (!form) {
                    return;
                }
                Object.entries(donor).forEach(([key, value]) => {
                    const field = form.querySelector(`[name="${key}"]`);
                    if (field) {
                        field.value = value || '';
                    }
                });
                form.querySelector('[name="action"]').value = 'update';
                window.scrollTo({ top: 0, behavior: 'smooth' });
            });
        });

        tbody.querySelectorAll('[data-delete-donor]').forEach((button) => {
            button.addEventListener('click', async () => {
                if (!confirm('Delete this donor?')) {
                    return;
                }
                const params = new URLSearchParams();
                params.set('action', 'delete');
                params.set('donorId', button.dataset.deleteDonor);
                try {
                    await apiFetch('donors', { method: 'POST', body: params });
                    loadDonors();
                } catch (error) {
                    alert(error.message);
                }
            });
        });
    }

    async function loadDonors(customParams = null) {
        const params = customParams || new URLSearchParams({ action: 'list' });
        const result = await apiFetch(`donors?${params.toString()}`, { method: 'GET' });
        renderDonorsTable(result.data || []);
    }

    function renderStockTable(stocks) {
        const tbody = document.querySelector('#stockTable tbody');
        if (!tbody) {
            return;
        }

        if (!stocks.length) {
            setTableRows(tbody, '', 'No blood stock records found.');
            return;
        }

        tbody.innerHTML = stocks.map((stock) => `
            <tr>
                <td>${escapeHtml(stock.bloodGroup)}</td>
                <td>${escapeHtml(stock.unitsAvailable)}</td>
                <td>${escapeHtml(stock.lowStockThreshold)}</td>
                <td>${buildBadgedStatus(stock.unitsAvailable <= stock.lowStockThreshold ? 'Low Stock' : 'Available')}</td>
            </tr>
        `).join('');
    }

    async function loadStock(action = 'list') {
        const result = await apiFetch(`stock?action=${action}`, { method: 'GET' });
        renderStockTable(result.data || []);
        if (action === 'lowStock') {
            const messageBox = document.getElementById('stockNotice');
            if (messageBox) {
                messageBox.innerHTML = `<div class="alert alert-warning">Low stock items loaded.</div>`;
            }
        }
    }

    function renderRequestsTable(requests, mode = 'admin') {
        const tbody = document.querySelector('#requestsTable tbody');
        if (!tbody) {
            return;
        }

        if (!requests.length) {
            setTableRows(tbody, '', 'No blood requests found.');
            return;
        }

        tbody.innerHTML = requests.map((request) => {
            const actionButtons = mode === 'admin'
                ? `
                    <button class="btn btn-sm btn-success me-2" data-request-status="${request.requestId}" data-status="Approved">Approve</button>
                    <button class="btn btn-sm btn-danger" data-request-status="${request.requestId}" data-status="Rejected">Reject</button>
                `
                : '';

            return `
                <tr>
                    <td>${escapeHtml(request.requestId)}</td>
                    <td>${escapeHtml(request.hospitalName || request.hospitalId)}</td>
                    <td>${escapeHtml(request.patientName)}</td>
                    <td>${escapeHtml(request.bloodGroup)}</td>
                    <td>${escapeHtml(request.unitsRequired)}</td>
                    <td>${escapeHtml(request.urgencyLevel)}</td>
                    <td>${buildBadgedStatus(request.requestStatus)}</td>
                    <td>${escapeHtml(formatDate(request.requestDate))}</td>
                    <td>${actionButtons}</td>
                </tr>
            `;
        }).join('');

        tbody.querySelectorAll('[data-request-status]').forEach((button) => {
            button.addEventListener('click', async () => {
                const params = new URLSearchParams();
                params.set('action', 'status');
                params.set('requestId', button.dataset.requestStatus);
                params.set('status', button.dataset.status);
                try {
                    await apiFetch('requests', { method: 'POST', body: params });
                    loadRequests();
                } catch (error) {
                    alert(error.message);
                }
            });
        });
    }

    async function loadRequests(action = 'list') {
        const result = await apiFetch(`requests?action=${action}`, { method: 'GET' });
        renderRequestsTable(result.data || [], 'admin');
    }

    function renderMessagesTable(messages) {
        const tbody = document.querySelector('#messagesTable tbody');
        if (!tbody) {
            return;
        }

        if (!messages.length) {
            setTableRows(tbody, '', 'No messages found.');
            return;
        }

        tbody.innerHTML = messages.map((message) => `
            <tr>
                <td>${escapeHtml(message.messageId)}</td>
                <td>${escapeHtml(message.senderName)}</td>
                <td>${escapeHtml(message.senderType)}</td>
                <td>${escapeHtml(message.subject)}</td>
                <td>${buildBadgedStatus(message.replyStatus)}</td>
                <td>${escapeHtml(formatDate(message.createdAt))}</td>
                <td><button class="btn btn-sm btn-outline-success" data-close-message="${message.messageId}">Close</button></td>
            </tr>
        `).join('');

        tbody.querySelectorAll('[data-close-message]').forEach((button) => {
            button.addEventListener('click', async () => {
                const params = new URLSearchParams();
                params.set('action', 'close');
                params.set('messageId', button.dataset.closeMessage);
                await apiFetch('contact', { method: 'POST', body: params });
                loadMessages();
            });
        });
    }

    async function loadMessages() {
        const result = await apiFetch('contact?action=list', { method: 'GET' });
        renderMessagesTable(result.data || []);
    }

    function renderReportTable(donations) {
        const tbody = document.querySelector('#reportTable tbody');
        if (!tbody) {
            return;
        }

        if (!donations.length) {
            setTableRows(tbody, '', 'No report records found.');
            return;
        }

        tbody.innerHTML = donations.map((donation) => `
            <tr>
                <td>${escapeHtml(donation.donationId)}</td>
                <td>${escapeHtml(donation.donorName)}</td>
                <td>${escapeHtml(donation.bloodGroup)}</td>
                <td>${escapeHtml(donation.unitsDonated)}</td>
                <td>${escapeHtml(formatDate(donation.donationDate))}</td>
                <td>${escapeHtml(donation.certificateNo)}</td>
                <td><a class="btn btn-sm btn-outline-primary" target="_blank" href="../api/reports?action=certificate&certificateNo=${encodeURIComponent(donation.certificateNo)}">View Certificate</a></td>
            </tr>
        `).join('');
    }

    async function loadReport() {
        const startDate = document.getElementById('reportStartDate')?.value || '';
        const endDate = document.getElementById('reportEndDate')?.value || '';
        const params = new URLSearchParams({ action: 'donations', startDate, endDate });
        const result = await apiFetch(`reports?${params.toString()}`, { method: 'GET' });
        renderReportTable(result.data || []);
    }

    async function loadDashboard() {
        const result = await apiFetch('dashboard', { method: 'GET' });
        const metrics = {
            totalDonors: result.totalDonors,
            totalHospitals: result.totalHospitals,
            totalBloodUnits: result.totalBloodUnits,
            pendingRequests: result.pendingRequests,
            approvedRequests: result.approvedRequests,
            totalDonations: result.totalDonations,
            lowStockCount: result.lowStockCount
        };

        Object.entries(metrics).forEach(([key, value]) => {
            const element = document.getElementById(key);
            if (element) {
                element.textContent = value;
            }
        });

        const stockCtx = document.getElementById('stockChart');
        if (stockCtx && window.Chart) {
            if (chartState.stockChart) {
                chartState.stockChart.destroy();
            }
            chartState.stockChart = new Chart(stockCtx, {
                type: 'doughnut',
                data: {
                    labels: (result.stockChart || []).map((item) => item.label),
                    datasets: [{
                        data: (result.stockChart || []).map((item) => item.value),
                        backgroundColor: ['#b42318', '#ef4444', '#f97316', '#0f766e', '#14b8a6', '#1d4ed8', '#60a5fa', '#fb7185']
                    }]
                },
                options: { responsive: true, maintainAspectRatio: false }
            });
        }

        const requestCtx = document.getElementById('requestStatusChart');
        if (requestCtx && window.Chart) {
            if (chartState.requestChart) {
                chartState.requestChart.destroy();
            }
            chartState.requestChart = new Chart(requestCtx, {
                type: 'bar',
                data: {
                    labels: (result.requestStatusChart || []).map((item) => item.label),
                    datasets: [{
                        label: 'Requests',
                        data: (result.requestStatusChart || []).map((item) => item.value),
                        backgroundColor: ['#f97316', '#0f766e', '#b42318']
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
                }
            });
        }

        const tbody = document.querySelector('#recentDonationsTable tbody');
        if (tbody) {
            if (!result.recentDonations || !result.recentDonations.length) {
                setTableRows(tbody, '', 'No recent donations found.');
            } else {
                tbody.innerHTML = result.recentDonations.map((donation) => `
                    <tr>
                        <td>${escapeHtml(donation.donationId)}</td>
                        <td>${escapeHtml(donation.donorName)}</td>
                        <td>${escapeHtml(donation.bloodGroup)}</td>
                        <td>${escapeHtml(donation.unitsDonated)}</td>
                        <td>${escapeHtml(formatDate(donation.donationDate))}</td>
                        <td>${escapeHtml(donation.certificateNo)}</td>
                    </tr>
                `).join('');
            }
        }
    }

    async function loadDonorDashboard() {
        const compatibilityForm = document.getElementById('compatibilityForm');
        const compatibilityResult = document.getElementById('compatibilityResult');
        if (compatibilityForm) {
            compatibilityForm.addEventListener('submit', async (event) => {
                event.preventDefault();
                const recipient = compatibilityForm.querySelector('[name="recipientBloodGroup"]').value;
                const result = await apiFetch(`compatibility?recipientBloodGroup=${encodeURIComponent(recipient)}`, { method: 'GET' });
                compatibilityResult.innerHTML = `
                    <div class="alert alert-info">
                        Compatible donor groups for <strong>${escapeHtml(recipient)}</strong>: ${escapeHtml((result.compatibleDonorGroups || []).join(', '))}
                    </div>
                `;
            });
        }

        bindForm('donorProfileForm', 'profileUpdate');
    }

    async function loadHospitalDashboard() {
        bindForm('hospitalRequestForm', 'create');
        const result = await apiFetch('requests?action=history', { method: 'GET' });
        renderRequestsTable(result.data || [], 'hospital');
    }

    function initIndexPage() {
        const cards = document.querySelectorAll('[data-animate-card]');
        cards.forEach((card, index) => {
            card.style.animationDelay = `${index * 80}ms`;
            card.classList.add('animate__animated', 'animate__fadeInUp');
        });
    }

    async function initPage() {
        const pageName = document.body.dataset.page || 'index';
        wireLogoutButtons();
        initIndexPage();
        await initAuthPage(pageName);

        if (pageName === 'dashboard') {
            await loadDashboard();
            bindForm('stockForm', 'save', () => loadStock());
            const donorSearchForm = document.getElementById('donorSearchForm');
            if (donorSearchForm) {
                donorSearchForm.addEventListener('submit', async (event) => {
                    event.preventDefault();
                    const params = new URLSearchParams(new FormData(donorSearchForm));
                    params.set('action', donorSearchForm.querySelector('[name="searchMode"]').value);
                    const result = await apiFetch(`donors?${params.toString()}`, { method: 'GET' });
                    renderDonorsTable(result.data || []);
                });
            }
            await loadDonors();
            await loadStock();
            await loadRequests();
            await loadMessages();
        }

        if (pageName === 'donor-management') {
            bindForm('donorForm', 'create');
            await loadDonors();
            const searchBloodGroupForm = document.getElementById('searchBloodGroupForm');
            const searchCityForm = document.getElementById('searchCityForm');
            if (searchBloodGroupForm) {
                searchBloodGroupForm.addEventListener('submit', async (event) => {
                    event.preventDefault();
                    const params = new URLSearchParams(new FormData(searchBloodGroupForm));
                    params.set('action', 'searchBloodGroup');
                    const result = await apiFetch(`donors?${params.toString()}`, { method: 'GET' });
                    renderDonorsTable(result.data || []);
                });
            }
            if (searchCityForm) {
                searchCityForm.addEventListener('submit', async (event) => {
                    event.preventDefault();
                    const params = new URLSearchParams(new FormData(searchCityForm));
                    params.set('action', 'searchCity');
                    const result = await apiFetch(`donors?${params.toString()}`, { method: 'GET' });
                    renderDonorsTable(result.data || []);
                });
            }
        }

        if (pageName === 'blood-stock') {
            bindForm('stockForm', 'save', () => loadStock());
            await loadStock();
        }

        if (pageName === 'blood-requests') {
            await loadRequests();
        }

        if (pageName === 'hospital-dashboard') {
            await loadHospitalDashboard();
        }

        if (pageName === 'donor-dashboard') {
            await loadDonorDashboard();
        }

        if (pageName === 'contact') {
            bindForm('contactForm', 'create');
            if (document.getElementById('messagesTable')) {
                await loadMessages();
            }
        }

        if (pageName === 'reports') {
            const reportForm = document.getElementById('reportForm');
            if (reportForm) {
                reportForm.addEventListener('submit', async (event) => {
                    event.preventDefault();
                    await loadReport();
                });
            }
            await loadReport();
        }
    }

    document.addEventListener('DOMContentLoaded', () => {
        initPage().catch((error) => {
            const alertZone = document.getElementById('pageAlert');
            if (alertZone) {
                showAlert(alertZone, error.message, 'danger');
            } else {
                console.error(error);
            }
        });
    });
})();
