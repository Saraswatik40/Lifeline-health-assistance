// Admin Dashboard Module
let adminChart = null;
let admDoctorsCache = [];
let admTipsCache = [];

document.addEventListener('DOMContentLoaded', () => {
  const docForm = document.getElementById('adminDoctorForm');
  if (docForm) {
    docForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const id = document.getElementById('admDocId').value;
      const payload = {
        fullName: document.getElementById('admDocName').value.trim(),
        specialization: document.getElementById('admDocSpec').value.trim(),
        hospital: document.getElementById('admDocHospital').value.trim(),
        experienceYears: Number(document.getElementById('admDocExp').value) || 5,
        consultationFee: Number(document.getElementById('admDocFee').value) || 500,
        availableDays: document.getElementById('admDocDays').value.trim() || 'Mon - Fri',
        availableHours: document.getElementById('admDocHours').value.trim() || '09:00 AM - 05:00 PM',
        bio: document.getElementById('admDocBio').value.trim(),
        active: true
      };
      try {
        if (id) await API.put(`/api/admin/doctors/${id}`, payload);
        else await API.post('/api/admin/doctors', payload);
        bootstrap.Modal.getInstance(document.getElementById('adminDoctorModal')).hide();
        showToast('Doctor saved successfully', 'success');
        loadAdminDashboard();
      } catch (err) { showToast(err.message, 'danger'); }
    });
  }

  const tipForm = document.getElementById('adminTipForm');
  if (tipForm) {
    tipForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      const id = document.getElementById('admTipId').value;
      const payload = {
        title: document.getElementById('admTipTitle').value.trim(),
        category: document.getElementById('admTipCategory').value.trim(),
        iconClass: document.getElementById('admTipIcon').value.trim() || 'bi-heart-pulse',
        summary: document.getElementById('admTipSummary').value.trim(),
        content: document.getElementById('admTipContent').value.trim()
      };
      try {
        if (id) await API.put(`/api/admin/tips/${id}`, payload);
        else await API.post('/api/admin/tips', payload);
        bootstrap.Modal.getInstance(document.getElementById('adminTipModal')).hide();
        showToast('Health tip saved', 'success');
        loadAdminDashboard();
      } catch (err) { showToast(err.message, 'danger'); }
    });
  }
});

window.loadAdminDashboard = async function () {
  try {
    const [stats, users, appointments, doctors, tips] = await Promise.all([
      API.get('/api/admin/stats'),
      API.get('/api/admin/users'),
      API.get('/api/admin/appointments'),
      API.get('/api/admin/doctors'),
      API.get('/api/tips')
    ]);

    document.getElementById('admUsers').textContent = stats.totalUsers;
    document.getElementById('admDoctors').textContent = stats.totalDoctors;
    document.getElementById('admAppointments').textContent = stats.totalAppointments;
    document.getElementById('admRecords').textContent = stats.totalMedicalRecords;

    // Chart
    const ctx = document.getElementById('adminOverviewChart');
    if (adminChart) adminChart.destroy();
    adminChart = new Chart(ctx, {
      type: 'bar',
      data: {
        labels: ['Users', 'Doctors', 'Pending Visits', 'Confirmed Visits', 'Completed Visits', 'Records', 'Tips', 'Symptom Checks'],
        datasets: [{
          label: 'Count',
          data: [
            stats.totalUsers, stats.totalDoctors, stats.pendingAppointments,
            stats.confirmedAppointments, stats.completedAppointments,
            stats.totalMedicalRecords, stats.totalHealthTips, stats.totalSymptomChecks
          ],
          backgroundColor: ['#0d6efd', '#0ea5a4', '#f59e0b', '#16a34a', '#2563eb', '#6366f1', '#0891b2', '#ec4899'],
          borderRadius: 8
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
      }
    });

    // Users table
    document.getElementById('admUsersBody').innerHTML = users.map(u => `
      <tr>
        <td class="fw-semibold">${escapeHtml(u.fullName)}</td>
        <td>${escapeHtml(u.email)}</td>
        <td><span class="badge ${u.role === 'ROLE_ADMIN' ? 'bg-primary' : 'bg-light text-dark border'}">${u.role === 'ROLE_ADMIN' ? 'ADMIN' : 'USER'}</span></td>
        <td>${u.appointmentCount} / ${u.recordCount}</td>
        <td><span class="status-pill ${u.enabled ? 'status-CONFIRMED' : 'status-HIGH'}">${u.enabled ? 'ACTIVE' : 'DISABLED'}</span></td>
        <td class="text-end">
          <button class="btn btn-soft-blue btn-sm me-1" onclick="admToggleUser(${u.id})">${u.enabled ? 'Disable' : 'Enable'}</button>
          <button class="btn btn-outline-primary btn-sm" onclick="admSwitchRole(${u.id}, '${u.role === 'ROLE_ADMIN' ? 'ROLE_USER' : 'ROLE_ADMIN'}')">Make ${u.role === 'ROLE_ADMIN' ? 'User' : 'Admin'}</button>
        </td>
      </tr>`).join('');

    // Appointments table
    document.getElementById('admAppointmentsBody').innerHTML = appointments.length
      ? appointments.map(a => `
        <tr>
          <td><strong>${escapeHtml(a.patientName || '—')}</strong><div class="text-muted" style="font-size:0.75rem;">${escapeHtml(a.patientEmail || '')}</div></td>
          <td>${escapeHtml(a.doctorName)}<div class="text-muted" style="font-size:0.75rem;">${escapeHtml(a.specialization)}</div></td>
          <td>${formatDate(a.appointmentDate)} · ${formatTime(a.appointmentTime)}</td>
          <td><span class="status-pill status-${escapeHtml(a.status)}">${escapeHtml(a.status)}</span></td>
          <td class="text-end">
            <select class="form-select form-select-sm d-inline-block" style="width:140px;" onchange="admUpdateAppointment(${a.id}, this.value)">
              ${['PENDING','CONFIRMED','COMPLETED','CANCELLED'].map(s => `<option value="${s}" ${a.status === s ? 'selected' : ''}>${s}</option>`).join('')}
            </select>
          </td>
        </tr>`).join('')
      : '<tr><td colspan="5" class="text-center text-muted py-3">No appointments in the system yet.</td></tr>';

    // Doctors table
    admDoctorsCache = doctors;
    document.getElementById('admDoctorsBody').innerHTML = doctors.map(d => `
      <tr>
        <td class="fw-semibold">${escapeHtml(d.fullName)}</td>
        <td>${escapeHtml(d.specialization)}</td>
        <td>${escapeHtml(d.hospital || '—')}</td>
        <td>₹${escapeHtml(d.consultationFee || 500)}</td>
        <td><span class="status-pill ${d.active ? 'status-CONFIRMED' : 'status-CANCELLED'}">${d.active ? 'ACTIVE' : 'INACTIVE'}</span></td>
        <td class="text-end">
          <button class="btn btn-soft-blue btn-sm me-1" onclick="openAdminDoctorModal(${d.id})"><i class="bi bi-pencil"></i></button>
          <button class="btn btn-outline-danger btn-sm" onclick="admDeleteDoctor(${d.id})"><i class="bi bi-trash"></i></button>
        </td>
      </tr>`).join('');

    // Tips table
    admTipsCache = tips;
    document.getElementById('admTipsBody').innerHTML = tips.map(t => `
      <tr>
        <td class="fw-semibold">${escapeHtml(t.title)}</td>
        <td><span class="badge bg-primary-subtle text-primary">${escapeHtml(t.category)}</span></td>
        <td class="text-muted">${escapeHtml((t.summary || '').slice(0, 70))}</td>
        <td class="text-end">
          <button class="btn btn-soft-blue btn-sm me-1" onclick="openAdminTipModal(${t.id})"><i class="bi bi-pencil"></i></button>
          <button class="btn btn-outline-danger btn-sm" onclick="admDeleteTip(${t.id})"><i class="bi bi-trash"></i></button>
        </td>
      </tr>`).join('');
  } catch (err) {
    showToast(err.message, 'danger');
  }
};

async function admToggleUser(id) {
  try { await API.put(`/api/admin/users/${id}/toggle-status`); showToast('User status updated', 'success'); loadAdminDashboard(); }
  catch (err) { showToast(err.message, 'danger'); }
}

async function admSwitchRole(id, role) {
  try { await API.put(`/api/admin/users/${id}/role`, { role }); showToast('User role updated', 'success'); loadAdminDashboard(); }
  catch (err) { showToast(err.message, 'danger'); }
}

async function admUpdateAppointment(id, status) {
  try { await API.put(`/api/admin/appointments/${id}/status`, { status }); showToast(`Appointment marked ${status}`, 'success'); loadAdminDashboard(); }
  catch (err) { showToast(err.message, 'danger'); }
}

function openAdminDoctorModal(id = null) {
  document.getElementById('adminDoctorForm').reset();
  const d = id ? admDoctorsCache.find(x => x.id === id) : null;
  document.getElementById('admDocModalTitle').textContent = d ? 'Edit Doctor' : 'Add Doctor';
  document.getElementById('admDocId').value = d ? d.id : '';
  document.getElementById('admDocName').value = d ? d.fullName : '';
  document.getElementById('admDocSpec').value = d ? d.specialization : '';
  document.getElementById('admDocHospital').value = d ? (d.hospital || '') : '';
  document.getElementById('admDocExp').value = d ? (d.experienceYears || '') : 5;
  document.getElementById('admDocFee').value = d ? (d.consultationFee || '') : 500;
  document.getElementById('admDocDays').value = d ? (d.availableDays || '') : 'Mon - Fri';
  document.getElementById('admDocHours').value = d ? (d.availableHours || '') : '09:00 AM - 05:00 PM';
  document.getElementById('admDocBio').value = d ? (d.bio || '') : '';
  new bootstrap.Modal(document.getElementById('adminDoctorModal')).show();
}

async function admDeleteDoctor(id) {
  if (!confirm('Remove this doctor from the directory?')) return;
  try { await API.delete(`/api/admin/doctors/${id}`); showToast('Doctor removed', 'info'); loadAdminDashboard(); }
  catch (err) { showToast(err.message, 'danger'); }
}

function openAdminTipModal(id = null) {
  document.getElementById('adminTipForm').reset();
  const t = id ? admTipsCache.find(x => x.id === id) : null;
  document.getElementById('admTipModalTitle').textContent = t ? 'Edit Health Tip' : 'Add Health Tip';
  document.getElementById('admTipId').value = t ? t.id : '';
  document.getElementById('admTipTitle').value = t ? t.title : '';
  document.getElementById('admTipCategory').value = t ? t.category : '';
  document.getElementById('admTipIcon').value = t ? (t.iconClass || 'bi-heart-pulse') : 'bi-heart-pulse';
  document.getElementById('admTipSummary').value = t ? (t.summary || '') : '';
  document.getElementById('admTipContent').value = t ? (t.content || '') : '';
  new bootstrap.Modal(document.getElementById('adminTipModal')).show();
}

async function admDeleteTip(id) {
  if (!confirm('Delete this health tip?')) return;
  try { await API.delete(`/api/admin/tips/${id}`); showToast('Health tip deleted', 'info'); loadAdminDashboard(); }
  catch (err) { showToast(err.message, 'danger'); }
}
