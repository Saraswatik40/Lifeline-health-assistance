// Life Line Dashboard & Module Controllers
let currentUser = null;
let ovChart = null;
let cachedDoctors = [];
let cachedRecords = [];
let cachedMedicines = [];
let cachedTips = [];
let cachedContacts = [];
const selectedSymptoms = new Set();

const SECTION_TITLES = {
  overview: 'Dashboard Overview',
  chatbot: 'AI Health Assistant (Educational Mode)',
  symptoms: 'Symptom Checker',
  appointments: 'Doctors & Appointments',
  records: 'Health Records Management',
  medicines: 'Medicine Reminders',
  tips: 'Health Tips',
  emergency: 'Emergency Assistance',
  profile: 'User Profile Management',
  admin: 'Admin Dashboard'
};

const COMMON_SYMPTOMS = [
  'Fever', 'Headache', 'Cough', 'Sore throat', 'Cold', 'Fatigue',
  'Nausea', 'Stomach pain', 'Acidity', 'Dizziness', 'Joint pain',
  'Back pain', 'Skin rash', 'Itching', 'Migraine', 'Insomnia',
  'Chest pain', 'Shortness of breath', 'Palpitations'
];

// Init
document.addEventListener('DOMContentLoaded', async () => {
  document.getElementById('currentDateLabel').textContent = new Date().toLocaleDateString('en-IN', {
    weekday: 'long', day: 'numeric', month: 'long', year: 'numeric'
  });

  try {
    currentUser = await API.get('/api/auth/me');
  } catch {
    window.location.href = '/login.html';
    return;
  }

  document.getElementById('topUserName').textContent = currentUser.fullName;
  document.getElementById('topUserAvatar').textContent = getInitials(currentUser.fullName);
  document.getElementById('welcomeName').textContent = currentUser.fullName.split(' ')[0];
  const isAdmin = currentUser.role === 'ROLE_ADMIN';
  document.getElementById('topUserRole').textContent = isAdmin ? 'ADMIN' : 'PATIENT';
  if (isAdmin) {
    document.getElementById('adminNavGroup').classList.remove('d-none');
  }

  // Sidebar navigation events
  document.querySelectorAll('.sidebar-link[data-section]').forEach(link => {
    link.addEventListener('click', () => navigateTo(link.dataset.section));
  });

  // Mobile drawer
  const sidebar = document.getElementById('sidebar');
  const backdrop = document.getElementById('sidebarBackdrop');
  const closeDrawer = () => { sidebar.classList.remove('open'); backdrop.classList.remove('open'); };
  document.getElementById('openSidebarBtn').onclick = () => { sidebar.classList.add('open'); backdrop.classList.add('open'); };
  document.getElementById('closeSidebarBtn').onclick = closeDrawer;
  backdrop.onclick = closeDrawer;

  // Logout
  document.getElementById('logoutBtn').addEventListener('click', async () => {
    try { await API.post('/api/auth/logout', {}); } catch { /* ignore */ }
    window.location.href = '/login.html';
  });

  // Bind all module forms & controls
  bindChatbot();
  bindSymptoms();
  bindAppointments();
  bindRecords();
  bindMedicines();
  bindEmergency();
  bindProfile();

  // Hash routing support
  window.addEventListener('hashchange', () => {
    const hash = window.location.hash.replace('#', '') || 'overview';
    navigateTo(hash, false);
  });

  const initial = window.location.hash.replace('#', '') || 'overview';
  navigateTo(initial, false);
});

function navigateTo(section, updateHash = true) {
  if (section === 'admin' && (!currentUser || currentUser.role !== 'ROLE_ADMIN')) {
    showToast('Admin access required', 'danger');
    section = 'overview';
  }
  if (!SECTION_TITLES[section]) section = 'overview';

  document.querySelectorAll('.section-view').forEach(s => s.classList.remove('active'));
  document.getElementById(`section-${section}`).classList.add('active');
  document.querySelectorAll('.sidebar-link[data-section]').forEach(l => {
    l.classList.toggle('active', l.dataset.section === section);
  });
  document.getElementById('pageTitle').textContent = SECTION_TITLES[section];
  document.getElementById('sidebar').classList.remove('open');
  document.getElementById('sidebarBackdrop').classList.remove('open');

  if (updateHash) history.replaceState(null, '', `#${section}`);

  // Lazy-load section data
  switch (section) {
    case 'overview': loadOverview(); break;
    case 'chatbot': loadChatHistory(); break;
    case 'symptoms': loadSymptomHistory(); break;
    case 'appointments': loadDoctors(); loadAppointments(); break;
    case 'records': loadRecords(); break;
    case 'medicines': loadMedicines(); break;
    case 'tips': loadTips(); break;
    case 'emergency': loadEmergency(); break;
    case 'profile': loadProfile(); break;
    case 'admin': if (window.loadAdminDashboard) window.loadAdminDashboard(); break;
  }
}

// 1. OVERVIEW
async function loadOverview() {
  try {
    const data = await API.get('/api/dashboard/summary');
    const s = data.stats;
    document.getElementById('kpiUpcoming').textContent = s.upcomingAppointments;
    document.getElementById('kpiRecords').textContent = s.medicalRecords;
    document.getElementById('kpiMedicines').textContent = s.activeMedicines;
    document.getElementById('kpiSymptoms').textContent = s.symptomChecks;
    document.getElementById('ovProfilePct').textContent = `${s.profileCompletion}%`;
    document.getElementById('ovProfileBar').style.width = `${s.profileCompletion}%`;
    document.getElementById('ovBloodGroup').textContent = data.bloodGroup;

    if (data.featuredTip) {
      document.getElementById('ovTipTitle').textContent = data.featuredTip.title;
      document.getElementById('ovTipSummary').textContent = data.featuredTip.summary;
    }

    const tbody = document.getElementById('ovAppointmentsBody');
    if (!data.recentAppointments.length) {
      tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted py-3">No appointments booked yet.</td></tr>';
    } else {
      tbody.innerHTML = data.recentAppointments.map(a => `
        <tr>
          <td><strong>${escapeHtml(a.doctorName)}</strong><div class="text-muted" style="font-size:0.75rem;">${escapeHtml(a.specialization)}</div></td>
          <td>${formatDate(a.appointmentDate)} · ${formatTime(a.appointmentTime)}</td>
          <td><span class="badge bg-light text-dark border">${escapeHtml(a.consultationType)}</span></td>
          <td><span class="status-pill status-${escapeHtml(a.status)}">${escapeHtml(a.status)}</span></td>
        </tr>`).join('');
    }

    // Chart.js appointment donut
    const allAppts = await API.get('/api/appointments');
    const counts = { PENDING: 0, CONFIRMED: 0, COMPLETED: 0, CANCELLED: 0 };
    allAppts.forEach(a => { if (counts[a.status] !== undefined) counts[a.status]++; });
    const total = allAppts.length;
    const ctx = document.getElementById('ovAppointmentChart');
    if (ovChart) ovChart.destroy();
    ovChart = new Chart(ctx, {
      type: 'doughnut',
      data: {
        labels: total ? ['Pending', 'Confirmed', 'Completed', 'Cancelled'] : ['No Visits Yet'],
        datasets: [{
          data: total ? [counts.PENDING, counts.CONFIRMED, counts.COMPLETED, counts.CANCELLED] : [1],
          backgroundColor: total ? ['#f59e0b', '#16a34a', '#0d6efd', '#94a3b8'] : ['#e2ecf8'],
          borderWidth: 0
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { position: 'bottom', labels: { boxWidth: 12, font: { size: 11 } } } },
        cutout: '66%'
      }
    });
  } catch (err) {
    showToast(err.message, 'danger');
  }
}

// 2. CHATBOT
function bindChatbot() {
  document.getElementById('chatForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const input = document.getElementById('chatInput');
    const msg = input.value.trim();
    if (!msg) return;
    input.value = '';
    await sendChatMessage(msg);
  });
  document.getElementById('clearChatBtn').addEventListener('click', async () => {
    if (!confirm('Clear your entire chat history?')) return;
    await API.delete('/api/chat/history');
    loadChatHistory();
    showToast('Chat history cleared', 'info');
  });
}

function sendQuickPrompt(text) {
  document.getElementById('chatInput').value = text;
  sendChatMessage(text);
  document.getElementById('chatInput').value = '';
}

async function loadChatHistory() {
  const container = document.getElementById('chatMessages');
  try {
    const msgs = await API.get('/api/chat/history');
    if (!msgs.length) {
      container.innerHTML = `
        <div class="chat-bubble bot">
          Hello ${escapeHtml(currentUser.fullName.split(' ')[0])}! I'm the Life Line Educational Health Assistant (Offline Fallback Mode).<br><br>
          Ask me about common symptoms, hydration, nutrition, blood pressure, diabetes, sleep, stress, or medicine safety.
        </div>`;
      return;
    }
    container.innerHTML = msgs.map(m => renderChatBubble(m.sender, m.message)).join('');
    container.scrollTop = container.scrollHeight;
  } catch (err) {
    showToast(err.message, 'danger');
  }
}

async function sendChatMessage(message) {
  const container = document.getElementById('chatMessages');
  const sendBtn = document.getElementById('chatSendBtn');
  container.insertAdjacentHTML('beforeend', renderChatBubble('USER', message));
  container.scrollTop = container.scrollHeight;
  sendBtn.disabled = true;

  try {
    const res = await API.post('/api/chat/message', { message });
    container.insertAdjacentHTML('beforeend', renderChatBubble('BOT', res.botMessage.message));
    container.scrollTop = container.scrollHeight;
  } catch (err) {
    showToast(err.message, 'danger');
  } finally {
    sendBtn.disabled = false;
  }
}

function renderChatBubble(sender, text) {
  const isUser = sender === 'USER';
  const urgent = !isUser && text.includes('[URGENT SAFETY ALERT]');
  return `<div class="chat-bubble ${isUser ? 'user' : 'bot'} ${urgent ? 'urgent' : ''}">${escapeHtml(text)}</div>`;
}

// 3. SYMPTOM CHECKER
function bindSymptoms() {
  const container = document.getElementById('symptomChipsContainer');
  container.innerHTML = COMMON_SYMPTOMS.map(s =>
    `<button type="button" class="symptom-chip" data-sym="${escapeHtml(s)}">${escapeHtml(s)}</button>`
  ).join('');
  container.querySelectorAll('.symptom-chip').forEach(btn => {
    btn.addEventListener('click', () => {
      const s = btn.dataset.sym;
      if (selectedSymptoms.has(s)) {
        selectedSymptoms.delete(s);
        btn.classList.remove('selected');
      } else {
        selectedSymptoms.add(s);
        btn.classList.add('selected');
      }
    });
  });

  document.getElementById('symptomForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const extra = document.getElementById('customSymptoms').value
      .split(',').map(s => s.trim()).filter(Boolean);
    const symptoms = [...selectedSymptoms, ...extra];
    if (!symptoms.length) {
      showToast('Please select or enter at least one symptom', 'warning');
      return;
    }
    try {
      const res = await API.post('/api/symptoms/check', {
        symptoms,
        duration: document.getElementById('symDuration').value,
        severity: document.getElementById('symSeverity').value,
        additionalNotes: document.getElementById('symNotes').value
      });
      renderSymptomResult(res);
      loadSymptomHistory();
      showToast('Symptom check completed', 'success');
    } catch (err) {
      showToast(err.message, 'danger');
    }
  });
}

function renderSymptomResult(res) {
  const card = document.getElementById('symptomResultCard');
  const alertHtml = res.emergencyAlert
    ? `<div class="alert alert-danger fw-semibold small mb-3"><i class="bi bi-exclamation-octagon-fill me-1"></i>Urgent symptoms detected! Call <strong>108</strong> or <strong>112</strong> immediately.</div>`
    : '';
  card.innerHTML = `
    ${alertHtml}
    <div class="d-flex justify-content-between align-items-center mb-3">
      <h5 class="fw-bold mb-0">Assessment Result</h5>
      <span class="status-pill status-${escapeHtml(res.urgencyLevel)}">${escapeHtml(res.urgencyLevel)} URGENCY</span>
    </div>
    <div class="small text-muted mb-3"><strong>Symptoms:</strong> ${escapeHtml((res.symptoms || []).join(', '))} · ${escapeHtml(res.duration)} · ${escapeHtml(res.severity)}</div>
    <div class="p-3 rounded-3 bg-primary-subtle bg-opacity-50 mb-3">
      <div class="small text-primary fw-bold">RECOMMENDED SPECIALIST</div>
      <div class="fw-bold fs-6">${escapeHtml(res.recommendedSpecialization)}</div>
    </div>
    <h6 class="fw-bold small text-uppercase text-muted">Possible Educational Causes</h6>
    <ul class="small mb-3">${(res.possibleCauses || []).map(c => `<li>${escapeHtml(c)}</li>`).join('')}</ul>
    <h6 class="fw-bold small text-uppercase text-muted">Self-Care Guidance</h6>
    <ul class="small mb-3">${(res.selfCareGuidance || []).map(g => `<li>${escapeHtml(g)}</li>`).join('')}</ul>
    <div class="d-flex flex-wrap gap-2 mb-2">
      <button class="btn btn-primary btn-sm" onclick="bookSpecialist('${escapeHtml(res.recommendedSpecialization)}')">
        <i class="bi bi-calendar-plus me-1"></i>Book ${escapeHtml(res.recommendedSpecialization)} Visit
      </button>
      ${res.emergencyAlert ? '<a href="tel:108" class="btn btn-danger btn-sm"><i class="bi bi-telephone-fill me-1"></i>Call 108 Now</a>' : ''}
    </div>
    <div class="text-muted" style="font-size:0.75rem;"><i class="bi bi-info-circle me-1"></i>${escapeHtml(res.disclaimer)}</div>`;
}

function bookSpecialist(spec) {
  navigateTo('appointments');
  setTimeout(() => {
    const filter = document.getElementById('docSpecFilter');
    const match = [...filter.options].find(o => spec.toLowerCase().includes(o.value.toLowerCase()));
    filter.value = match ? match.value : 'ALL';
    loadDoctors();
  }, 150);
}

async function loadSymptomHistory() {
  try {
    const list = await API.get('/api/symptoms/history');
    const container = document.getElementById('symptomHistoryList');
    if (!list.length) {
      container.innerHTML = '<div class="text-muted text-center py-2">No symptom checks saved yet.</div>';
      return;
    }
    container.innerHTML = list.slice(0, 8).map(item => `
      <div class="p-3 rounded-3 border bg-light d-flex justify-content-between align-items-start gap-2">
        <div>
          <div class="fw-semibold">${escapeHtml(item.symptoms)}</div>
          <div class="text-muted" style="font-size:0.78rem;">${escapeHtml(item.recommendedSpecialization)} · ${escapeHtml(item.duration)} · ${formatDate(item.createdAt)}</div>
        </div>
        <div class="d-flex align-items-center gap-2">
          <span class="status-pill status-${escapeHtml(item.urgencyLevel)}">${escapeHtml(item.urgencyLevel)}</span>
          <button class="btn btn-sm btn-link text-danger p-0" onclick="deleteSymptomLog(${item.id})"><i class="bi bi-trash"></i></button>
        </div>
      </div>`).join('');
  } catch (err) {
    showToast(err.message, 'danger');
  }
}

async function deleteSymptomLog(id) {
  await API.delete(`/api/symptoms/history/${id}`);
  loadSymptomHistory();
  showToast('Entry deleted', 'info');
}

// 4. DOCTORS & APPOINTMENTS
function bindAppointments() {
  document.getElementById('docFilterBtn').addEventListener('click', loadDoctors);
  document.getElementById('docSpecFilter').addEventListener('change', loadDoctors);
  document.getElementById('docSearchInput').addEventListener('keypress', e => { if (e.key === 'Enter') loadDoctors(); });

  document.getElementById('bookForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
      await API.post('/api/appointments', {
        doctorId: document.getElementById('bkDoctorId').value || null,
        doctorName: document.getElementById('bkDoctorName').value.trim(),
        specialization: document.getElementById('bkSpecialization').value.trim(),
        consultationType: document.getElementById('bkType').value,
        appointmentDate: document.getElementById('bkDate').value,
        appointmentTime: document.getElementById('bkTime').value,
        notes: document.getElementById('bkNotes').value.trim()
      });
      bootstrap.Modal.getInstance(document.getElementById('bookModal')).hide();
      showToast('Appointment booked successfully!', 'success');
      loadAppointments();
    } catch (err) {
      showToast(err.message, 'danger');
    }
  });
}

async function loadDoctors() {
  const spec = document.getElementById('docSpecFilter').value;
  const search = document.getElementById('docSearchInput').value.trim();
  const params = new URLSearchParams();
  if (spec && spec !== 'ALL') params.set('specialization', spec);
  if (search) params.set('search', search);
  try {
    cachedDoctors = await API.get(`/api/doctors?${params.toString()}`);
    const grid = document.getElementById('doctorsGrid');
    if (!cachedDoctors.length) {
      grid.innerHTML = '<div class="col-12 text-center text-muted py-4">No doctors match your search.</div>';
      return;
    }
    grid.innerHTML = cachedDoctors.map(d => `
      <div class="col-md-6 col-xl-4">
        <div class="border rounded-4 p-3 h-100 d-flex flex-column bg-white">
          <div class="d-flex align-items-center gap-3 mb-2">
            <div class="doctor-avatar"><i class="bi bi-person-badge"></i></div>
            <div>
              <div class="fw-bold">${escapeHtml(d.fullName)}</div>
              <span class="badge bg-primary-subtle text-primary">${escapeHtml(d.specialization)}</span>
            </div>
          </div>
          <div class="small text-muted mb-1"><i class="bi bi-hospital me-1 text-primary"></i>${escapeHtml(d.hospital || 'Life Line Clinic')}</div>
          <div class="small text-muted mb-2"><i class="bi bi-clock me-1 text-primary"></i>${escapeHtml(d.availableDays || 'Mon-Fri')} · ${escapeHtml(d.availableHours || '9 AM - 5 PM')}</div>
          <div class="small text-muted mb-3 flex-fill">${escapeHtml(d.bio || '')}</div>
          <div class="d-flex justify-content-between align-items-center pt-2 border-top">
            <span class="small"><strong>₹${escapeHtml(d.consultationFee || 500)}</strong> · <i class="bi bi-star-fill text-warning"></i> ${escapeHtml(d.rating)}</span>
            <button class="btn btn-primary btn-sm" onclick="openBookModal(${d.id})">Book Now</button>
          </div>
        </div>
      </div>`).join('');
  } catch (err) {
    showToast(err.message, 'danger');
  }
}

function openBookModal(doctorId = null) {
  document.getElementById('bookForm').reset();
  const doc = doctorId ? cachedDoctors.find(d => d.id === doctorId) : null;
  document.getElementById('bkDoctorId').value = doc ? doc.id : '';
  document.getElementById('bkDoctorName').value = doc ? doc.fullName : '';
  document.getElementById('bkSpecialization').value = doc ? doc.specialization : '';
  const tomorrow = new Date(Date.now() + 86400000).toISOString().split('T')[0];
  document.getElementById('bkDate').value = tomorrow;
  document.getElementById('bkDate').min = new Date().toISOString().split('T')[0];
  document.getElementById('bkTime').value = '10:30';
  new bootstrap.Modal(document.getElementById('bookModal')).show();
}

async function loadAppointments() {
  try {
    const list = await API.get('/api/appointments');
    const tbody = document.getElementById('appointmentsTableBody');
    if (!list.length) {
      tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-4">You have no appointments yet. Pick a specialist above to book!</td></tr>';
      return;
    }
    tbody.innerHTML = list.map(a => `
      <tr>
        <td class="fw-semibold">${escapeHtml(a.doctorName)}</td>
        <td>${escapeHtml(a.specialization)}</td>
        <td><span class="badge bg-light text-dark border">${a.consultationType === 'VIDEO' ? '<i class="bi bi-camera-video me-1"></i>Video' : '<i class="bi bi-building me-1"></i>In-Person'}</span></td>
        <td>${formatDate(a.appointmentDate)} · ${formatTime(a.appointmentTime)}</td>
        <td><span class="status-pill status-${escapeHtml(a.status)}">${escapeHtml(a.status)}</span></td>
        <td class="text-end">
          ${a.status === 'PENDING' || a.status === 'CONFIRMED' ? `<button class="btn btn-outline-warning btn-sm me-1" onclick="cancelAppointment(${a.id})">Cancel</button>` : ''}
          <button class="btn btn-outline-danger btn-sm" onclick="deleteAppointment(${a.id})"><i class="bi bi-trash"></i></button>
        </td>
      </tr>`).join('');
  } catch (err) {
    showToast(err.message, 'danger');
  }
}

async function cancelAppointment(id) {
  if (!confirm('Cancel this appointment?')) return;
  try {
    await API.put(`/api/appointments/${id}/cancel`);
    showToast('Appointment cancelled', 'info');
    loadAppointments();
  } catch (err) { showToast(err.message, 'danger'); }
}

async function deleteAppointment(id) {
  if (!confirm('Permanently delete this appointment?')) return;
  try {
    await API.delete(`/api/appointments/${id}`);
    showToast('Appointment deleted', 'info');
    loadAppointments();
  } catch (err) { showToast(err.message, 'danger'); }
}

// 5. HEALTH RECORDS
function bindRecords() {
  document.getElementById('recordSearchInput').addEventListener('input', renderRecords);
  document.getElementById('recordForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('recId').value;
    const payload = {
      recordTitle: document.getElementById('recTitle').value.trim(),
      recordType: document.getElementById('recType').value,
      recordDate: document.getElementById('recDate').value,
      doctorName: document.getElementById('recDoctor').value.trim(),
      hospitalName: document.getElementById('recHospital').value.trim(),
      description: document.getElementById('recDescription').value.trim()
    };
    try {
      if (id) {
        await API.put(`/api/records/${id}`, payload);
        showToast('Medical record updated', 'success');
      } else {
        await API.post('/api/records', payload);
        showToast('Medical record added', 'success');
      }
      bootstrap.Modal.getInstance(document.getElementById('recordModal')).hide();
      loadRecords();
    } catch (err) { showToast(err.message, 'danger'); }
  });
}

async function loadRecords() {
  try {
    cachedRecords = await API.get('/api/records');
    renderRecords();
  } catch (err) { showToast(err.message, 'danger'); }
}

function renderRecords() {
  const q = document.getElementById('recordSearchInput').value.trim().toLowerCase();
  const list = cachedRecords.filter(r =>
    !q || (r.recordTitle || '').toLowerCase().includes(q)
      || (r.doctorName || '').toLowerCase().includes(q)
      || (r.hospitalName || '').toLowerCase().includes(q)
      || (r.recordType || '').toLowerCase().includes(q)
  );
  const grid = document.getElementById('recordsGrid');
  if (!list.length) {
    grid.innerHTML = '<div class="col-12 text-center text-muted py-4">No medical records found. Click "Add Record" to upload your first entry.</div>';
    return;
  }
  grid.innerHTML = list.map(r => `
    <div class="col-md-6 col-xl-4">
      <div class="border rounded-4 p-3 h-100 d-flex flex-column bg-white">
        <div class="d-flex justify-content-between align-items-start mb-2">
          <span class="badge bg-primary-subtle text-primary">${escapeHtml(r.recordType || 'General')}</span>
          <span class="small text-muted">${formatDate(r.recordDate)}</span>
        </div>
        <h6 class="fw-bold mb-1">${escapeHtml(r.recordTitle)}</h6>
        <div class="small text-muted mb-2"><i class="bi bi-person-badge me-1"></i>${escapeHtml(r.doctorName || '—')} · ${escapeHtml(r.hospitalName || '—')}</div>
        <p class="small text-secondary flex-fill mb-3">${escapeHtml(r.description || 'No notes added.')}</p>
        <div class="d-flex gap-2 pt-2 border-top">
          <button class="btn btn-soft-blue btn-sm flex-fill" onclick="openRecordModal(${r.id})"><i class="bi bi-pencil me-1"></i>Edit</button>
          <button class="btn btn-outline-danger btn-sm" onclick="deleteRecord(${r.id})"><i class="bi bi-trash"></i></button>
        </div>
      </div>
    </div>`).join('');
}

function openRecordModal(id = null) {
  document.getElementById('recordForm').reset();
  const r = id ? cachedRecords.find(x => x.id === id) : null;
  document.getElementById('recordModalTitle').textContent = r ? 'Edit Medical Record' : 'Add Medical Record';
  document.getElementById('recId').value = r ? r.id : '';
  document.getElementById('recTitle').value = r ? r.recordTitle : '';
  document.getElementById('recType').value = r ? (r.recordType || 'General') : 'Lab Report';
  document.getElementById('recDate').value = r && r.recordDate ? r.recordDate : new Date().toISOString().split('T')[0];
  document.getElementById('recDoctor').value = r ? (r.doctorName || '') : '';
  document.getElementById('recHospital').value = r ? (r.hospitalName || '') : '';
  document.getElementById('recDescription').value = r ? (r.description || '') : '';
  new bootstrap.Modal(document.getElementById('recordModal')).show();
}

async function deleteRecord(id) {
  if (!confirm('Delete this medical record?')) return;
  await API.delete(`/api/records/${id}`);
  showToast('Medical record deleted', 'info');
  loadRecords();
}

// 6. MEDICINES
function bindMedicines() {
  document.getElementById('medicineForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('medId').value;
    const payload = {
      medicineName: document.getElementById('medName').value.trim(),
      dosage: document.getElementById('medDosage').value.trim(),
      frequency: document.getElementById('medFrequency').value,
      reminderTime: document.getElementById('medTime').value || null,
      startDate: document.getElementById('medStart').value || null,
      endDate: document.getElementById('medEnd').value || null,
      notes: document.getElementById('medNotes').value.trim(),
      active: true
    };
    try {
      if (id) {
        await API.put(`/api/medicines/${id}`, payload);
        showToast('Medicine reminder updated', 'success');
      } else {
        await API.post('/api/medicines', payload);
        showToast('Medicine reminder added', 'success');
      }
      bootstrap.Modal.getInstance(document.getElementById('medicineModal')).hide();
      loadMedicines();
    } catch (err) { showToast(err.message, 'danger'); }
  });
}

async function loadMedicines() {
  try {
    cachedMedicines = await API.get('/api/medicines');
    const tbody = document.getElementById('medicinesTableBody');
    if (!cachedMedicines.length) {
      tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">No medicine reminders yet. Add your daily prescriptions or vitamins!</td></tr>';
      return;
    }
    tbody.innerHTML = cachedMedicines.map(m => `
      <tr>
        <td><strong>${escapeHtml(m.medicineName)}</strong><div class="text-muted" style="font-size:0.75rem;">${escapeHtml(m.notes || '')}</div></td>
        <td>${escapeHtml(m.dosage)}</td>
        <td>${escapeHtml(m.frequency)}</td>
        <td>${formatTime(m.reminderTime)}</td>
        <td>${formatDate(m.startDate)} – ${formatDate(m.endDate)}</td>
        <td><span class="status-pill ${m.active ? 'status-CONFIRMED' : 'status-CANCELLED'}">${m.active ? 'ACTIVE' : 'PAUSED'}</span></td>
        <td class="text-end">
          <button class="btn btn-soft-blue btn-sm me-1" onclick="toggleMedicine(${m.id})">${m.active ? 'Pause' : 'Resume'}</button>
          <button class="btn btn-outline-primary btn-sm me-1" onclick="openMedicineModal(${m.id})"><i class="bi bi-pencil"></i></button>
          <button class="btn btn-outline-danger btn-sm" onclick="deleteMedicine(${m.id})"><i class="bi bi-trash"></i></button>
        </td>
      </tr>`).join('');
  } catch (err) { showToast(err.message, 'danger'); }
}

function openMedicineModal(id = null) {
  document.getElementById('medicineForm').reset();
  const m = id ? cachedMedicines.find(x => x.id === id) : null;
  document.getElementById('medicineModalTitle').textContent = m ? 'Edit Medicine Reminder' : 'Add Medicine Reminder';
  document.getElementById('medId').value = m ? m.id : '';
  document.getElementById('medName').value = m ? m.medicineName : '';
  document.getElementById('medDosage').value = m ? m.dosage : '';
  document.getElementById('medFrequency').value = m ? m.frequency : 'Once Daily';
  document.getElementById('medTime').value = m && m.reminderTime ? String(m.reminderTime).slice(0, 5) : '08:00';
  document.getElementById('medStart').value = m && m.startDate ? m.startDate : new Date().toISOString().split('T')[0];
  document.getElementById('medEnd').value = m && m.endDate ? m.endDate : '';
  document.getElementById('medNotes').value = m ? (m.notes || '') : '';
  new bootstrap.Modal(document.getElementById('medicineModal')).show();
}

async function toggleMedicine(id) {
  await API.put(`/api/medicines/${id}/toggle`);
  loadMedicines();
}

async function deleteMedicine(id) {
  if (!confirm('Delete this medicine reminder?')) return;
  await API.delete(`/api/medicines/${id}`);
  showToast('Reminder deleted', 'info');
  loadMedicines();
}

// 7. HEALTH TIPS
let activeTipCategory = 'ALL';
async function loadTips(category = activeTipCategory) {
  activeTipCategory = category;
  try {
    const allTips = await API.get('/api/tips');
    cachedTips = allTips;
    const categories = ['ALL', ...new Set(allTips.map(t => t.category))];
    document.getElementById('tipCategoryPills').innerHTML = categories.map(c =>
      `<button class="btn btn-sm ${c === activeTipCategory ? 'btn-primary' : 'btn-soft-blue'}" onclick="loadTips('${escapeHtml(c)}')">${escapeHtml(c)}</button>`
    ).join('');

    const filtered = activeTipCategory === 'ALL' ? allTips : allTips.filter(t => t.category === activeTipCategory);
    document.getElementById('tipsGrid').innerHTML = filtered.map(t => `
      <div class="col-md-6 col-xl-3">
        <div class="ll-card ll-card-hover p-4 h-100 d-flex flex-column">
          <div class="icon-box icon-blue mb-3"><i class="bi ${escapeHtml(t.iconClass || 'bi-heart-pulse')}"></i></div>
          <span class="badge bg-primary-subtle text-primary align-self-start mb-2">${escapeHtml(t.category)}</span>
          <h6 class="fw-bold">${escapeHtml(t.title)}</h6>
          <p class="small text-muted flex-fill">${escapeHtml(t.summary || '')}</p>
          <button class="btn btn-link btn-sm p-0 align-self-start fw-semibold text-decoration-none" onclick="viewTip(${t.id})">Read Full Tip →</button>
        </div>
      </div>`).join('');
  } catch (err) { showToast(err.message, 'danger'); }
}

function viewTip(id) {
  const t = cachedTips.find(x => x.id === id);
  if (!t) return;
  document.getElementById('tipDetailTitle').textContent = t.title;
  document.getElementById('tipDetailCat').textContent = t.category;
  document.getElementById('tipDetailSummary').textContent = t.summary || '';
  document.getElementById('tipDetailContent').textContent = t.content || '';
  new bootstrap.Modal(document.getElementById('tipDetailModal')).show();
}

// 8. EMERGENCY
function bindEmergency() {
  document.getElementById('emergencyForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('emId').value;
    const payload = {
      name: document.getElementById('emName').value.trim(),
      relationship: document.getElementById('emRel').value.trim(),
      phone: document.getElementById('emPhone').value.trim(),
      category: document.getElementById('emCategory').value,
      address: document.getElementById('emAddress').value.trim()
    };
    try {
      if (id) {
        await API.put(`/api/emergency/contacts/${id}`, payload);
        showToast('Contact updated', 'success');
      } else {
        await API.post('/api/emergency/contacts', payload);
        showToast('Emergency contact saved', 'success');
      }
      bootstrap.Modal.getInstance(document.getElementById('emergencyModal')).hide();
      loadEmergency();
    } catch (err) { showToast(err.message, 'danger'); }
  });
}

async function loadEmergency() {
  try {
    const data = await API.get('/api/emergency');
    const c = data.medicalCard;
    document.getElementById('emCardName').textContent = c.fullName;
    document.getElementById('emCardBlood').textContent = c.bloodGroup;
    document.getElementById('emCardPhone').textContent = c.phone || 'Not set';
    document.getElementById('emCardAllergies').textContent = c.allergies;
    document.getElementById('emCardConditions').textContent = c.chronicConditions;
    document.getElementById('emCardPrimaryContact').textContent = c.emergencyContact
      ? `${c.emergencyContactName ? c.emergencyContactName + ' — ' : ''}${c.emergencyContact}`
      : 'Not set — update in Profile';

    document.getElementById('emHelplinesList').innerHTML = data.helplines.map(h => `
      <a href="tel:${escapeHtml(h.phone)}" class="d-flex justify-content-between align-items-center p-2 px-3 rounded-3 border text-decoration-none text-dark bg-light">
        <div>
          <div class="fw-semibold small">${escapeHtml(h.name)}</div>
          <div class="text-muted" style="font-size:0.75rem;">${escapeHtml(h.relationship || '')}</div>
        </div>
        <span class="badge bg-danger fs-6 px-3 py-2">${escapeHtml(h.phone)}</span>
      </a>`).join('');

    cachedContacts = data.personalContacts || [];
    const list = document.getElementById('personalContactsList');
    if (!cachedContacts.length) {
      list.innerHTML = '<div class="col-12 text-center text-muted py-4">No personal emergency contacts saved yet. Add a family member or doctor!</div>';
      return;
    }
    list.innerHTML = cachedContacts.map(p => `
      <div class="col-md-6">
        <div class="border rounded-4 p-3 h-100 bg-white">
          <div class="d-flex justify-content-between align-items-start mb-1">
            <span class="badge bg-danger-subtle text-danger">${escapeHtml(p.category)}</span>
            <div class="d-flex gap-1">
              <button class="btn btn-sm btn-link p-0 text-primary" onclick="openEmergencyModal(${p.id})"><i class="bi bi-pencil"></i></button>
              <button class="btn btn-sm btn-link p-0 text-danger ms-2" onclick="deleteEmergencyContact(${p.id})"><i class="bi bi-trash"></i></button>
            </div>
          </div>
          <div class="fw-bold">${escapeHtml(p.name)}</div>
          <div class="small text-muted mb-2">${escapeHtml(p.relationship || 'Contact')} ${p.address ? '· ' + escapeHtml(p.address) : ''}</div>
          <a href="tel:${escapeHtml(p.phone)}" class="btn btn-outline-danger btn-sm w-100"><i class="bi bi-telephone-fill me-1"></i>${escapeHtml(p.phone)}</a>
        </div>
      </div>`).join('');
  } catch (err) { showToast(err.message, 'danger'); }
}

function openEmergencyModal(id = null) {
  document.getElementById('emergencyForm').reset();
  const c = id ? cachedContacts.find(x => x.id === id) : null;
  document.getElementById('emModalTitle').textContent = c ? 'Edit Emergency Contact' : 'Add Emergency Contact';
  document.getElementById('emId').value = c ? c.id : '';
  document.getElementById('emName').value = c ? c.name : '';
  document.getElementById('emRel').value = c ? (c.relationship || '') : '';
  document.getElementById('emPhone').value = c ? c.phone : '';
  document.getElementById('emCategory').value = c ? (c.category || 'PERSONAL') : 'PERSONAL';
  document.getElementById('emAddress').value = c ? (c.address || '') : '';
  new bootstrap.Modal(document.getElementById('emergencyModal')).show();
}

async function deleteEmergencyContact(id) {
  if (!confirm('Remove this emergency contact?')) return;
  await API.delete(`/api/emergency/contacts/${id}`);
  showToast('Contact deleted', 'info');
  loadEmergency();
}

// 9. PROFILE
function bindProfile() {
  document.getElementById('profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const numOrNull = id => {
      const v = document.getElementById(id).value;
      return v === '' ? null : Number(v);
    };
    const payload = {
      fullName: document.getElementById('profFullName').value.trim(),
      phone: document.getElementById('profPhone').value.trim(),
      healthProfile: {
        age: numOrNull('profAge'),
        gender: document.getElementById('profGender').value,
        bloodGroup: document.getElementById('profBloodGroup').value,
        heightCm: numOrNull('profHeight'),
        weightKg: numOrNull('profWeight'),
        allergies: document.getElementById('profAllergies').value.trim(),
        chronicConditions: document.getElementById('profConditions').value.trim(),
        emergencyContactName: document.getElementById('profEmName').value.trim(),
        emergencyContact: document.getElementById('profEmPhone').value.trim(),
        address: document.getElementById('profAddress').value.trim()
      }
    };
    try {
      const updated = await API.put('/api/profile', payload);
      renderProfileData(updated);
      document.getElementById('topUserName').textContent = updated.fullName;
      document.getElementById('topUserAvatar').textContent = getInitials(updated.fullName);
      document.getElementById('welcomeName').textContent = updated.fullName.split(' ')[0];
      showToast('Profile saved successfully!', 'success');
    } catch (err) { showToast(err.message, 'danger'); }
  });

  document.getElementById('passwordForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
      const res = await API.put('/api/profile/password', {
        currentPassword: document.getElementById('curPwd').value,
        newPassword: document.getElementById('newPwd').value
      });
      document.getElementById('passwordForm').reset();
      showToast(res.message || 'Password updated!', 'success');
    } catch (err) { showToast(err.message, 'danger'); }
  });
}

async function loadProfile() {
  try {
    const data = await API.get('/api/profile');
    renderProfileData(data);
  } catch (err) { showToast(err.message, 'danger'); }
}

function renderProfileData(data) {
  document.getElementById('profFullName').value = data.fullName || '';
  document.getElementById('profEmail').value = data.email || '';
  document.getElementById('profPhone').value = data.phone || '';
  document.getElementById('profileCompletionBadge').textContent = `${data.completionPercentage || 0}% Complete`;

  const hp = data.healthProfile || {};
  document.getElementById('profAge').value = hp.age ?? '';
  document.getElementById('profGender').value = hp.gender || '';
  document.getElementById('profBloodGroup').value = hp.bloodGroup || '';
  document.getElementById('profHeight').value = hp.heightCm ?? '';
  document.getElementById('profWeight').value = hp.weightKg ?? '';
  document.getElementById('profAllergies').value = hp.allergies || '';
  document.getElementById('profConditions').value = hp.chronicConditions || '';
  document.getElementById('profEmName').value = hp.emergencyContactName || '';
  document.getElementById('profEmPhone').value = hp.emergencyContact || '';
  document.getElementById('profAddress').value = hp.address || '';

  if (hp.bmi) {
    document.getElementById('profBmiValue').textContent = hp.bmi;
    let cat = 'Normal Weight';
    if (hp.bmi < 18.5) cat = 'Underweight';
    else if (hp.bmi >= 25 && hp.bmi < 30) cat = 'Overweight';
    else if (hp.bmi >= 30) cat = 'Obese';
    document.getElementById('profBmiCategory').textContent = cat;
  } else {
    document.getElementById('profBmiValue').textContent = '—';
    document.getElementById('profBmiCategory').textContent = 'Add height & weight';
  }
}
