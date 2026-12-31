/* =====================================================================
   PlanXTour Guide Portal:
   Dashboard & Zero-Commission Earnings Summary, Profile & Photo/ID Upload,
   Destination Certification Quizzes (12 Qs, >=80% pass), Availability,
   Packages, Booking Requests & Tour Completion Confirmation
   ===================================================================== */

PXT.Guide = {
  activeTab: 'dashboard',

  async render(root, params = {}) {
    if (!PXT.state.user || PXT.state.user.role !== 'ROLE_GUIDE') {
      PXT.toast('Please log in as a Guide to access this portal.', 'error');
      return PXT.go('login');
    }
    if (params.tab) PXT.Guide.activeTab = params.tab;

    root.innerHTML = `
      <div class="page-header"><div class="container flex-between">
        <div>
          <h1>Guide Portal</h1>
          <p class="muted" style="margin:0;">Welcome, ${PXT.esc(PXT.state.user.fullName)} &middot; Manage profile, certification quiz, availability, and bookings.</p>
        </div>
        <span class="badge ${PXT.badgeClass(PXT.state.user.guideApprovalStatus)}">Status: ${PXT.esc(PXT.state.user.guideApprovalStatus || 'PENDING')}</span>
      </div></div>
      <div class="container section" style="padding-top:18px;">
        <div class="portal-tabs">
          <button class="tab-btn ${PXT.Guide.activeTab==='dashboard'?'active':''}" onclick="PXT.Guide.switchTab('dashboard')">Dashboard &amp; Earnings</button>
          <button class="tab-btn ${PXT.Guide.activeTab==='bookings'?'active':''}" onclick="PXT.Guide.switchTab('bookings')">Bookings</button>
          <button class="tab-btn ${PXT.Guide.activeTab==='quiz'?'active':''}" onclick="PXT.Guide.switchTab('quiz')">Certification Quiz</button>
          <button class="tab-btn ${PXT.Guide.activeTab==='availability'?'active':''}" onclick="PXT.Guide.switchTab('availability')">Availability</button>
          <button class="tab-btn ${PXT.Guide.activeTab==='profile'?'active':''}" onclick="PXT.Guide.switchTab('profile')">Profile, Rates &amp; ID</button>
          <button class="tab-btn ${PXT.Guide.activeTab==='packages'?'active':''}" onclick="PXT.Guide.switchTab('packages')">Tour Packages</button>
        </div>
        <div id="guide-content"></div>
      </div>`;
    PXT.Guide.loadTab();
  },

  switchTab(tab) {
    PXT.Guide.activeTab = tab;
    document.querySelectorAll('.portal-tabs .tab-btn').forEach(b => {
      b.classList.toggle('active', b.getAttribute('onclick')?.includes(`'${tab}'`));
    });
    PXT.Guide.loadTab();
  },

  async loadTab() {
    const el = document.getElementById('guide-content');
    if (!el) return;
    try {
      if (PXT.Guide.activeTab === 'dashboard') await PXT.Guide.tabDashboard(el);
      else if (PXT.Guide.activeTab === 'bookings') await PXT.Guide.tabBookings(el);
      else if (PXT.Guide.activeTab === 'quiz') await PXT.Guide.tabQuiz(el);
      else if (PXT.Guide.activeTab === 'availability') await PXT.Guide.tabAvailability(el);
      else if (PXT.Guide.activeTab === 'profile') await PXT.Guide.tabProfile(el);
      else if (PXT.Guide.activeTab === 'packages') await PXT.Guide.tabPackages(el);
    } catch (e) { el.innerHTML = `<div class="notice warn">${PXT.esc(e.message)}</div>`; }
  },

  async tabDashboard(el) {
    const d = await PXT.api('/api/guide/dashboard');
    const p = d.profile;
    el.innerHTML = `
      ${p.approvalStatus !== 'APPROVED' ? `
        <div class="notice warn mb-3"><span>⚠️</span><div>
          <strong>Approval Pending (${PXT.esc(p.approvalStatus)}):</strong>
          To appear publicly and receive booking requests, complete both steps:
          (1) Pass a destination quiz with ≥80% (${p.quizPassed ? '✓ Done' : 'Pending'}) and
          (2) Submit identity details for Admin verification (${p.identityVerified ? '✓ Verified' : 'Pending'}).
          ${p.adminRemarks ? `<br><strong>Admin Note:</strong> ${PXT.esc(p.adminRemarks)}` : ''}
        </div></div>` : ''}
      <div class="grid-4 mb-3">
        <div class="kpi-card"><div class="kpi-label">Pending Requests</div><div class="kpi-val">${d.stats.pendingRequests}</div></div>
        <div class="kpi-card"><div class="kpi-label">Upcoming Tours</div><div class="kpi-val">${d.stats.upcomingTours}</div></div>
        <div class="kpi-card"><div class="kpi-label">Completed Tours</div><div class="kpi-val">${d.stats.completedTours}</div></div>
        <div class="kpi-card"><div class="kpi-label">Est. Earnings (0% Fee)</div><div class="kpi-val">${PXT.inr(d.stats.estimatedEarnings)}</div><div class="kpi-sub">Upcoming: ${PXT.inr(d.stats.upcomingEstimatedValue)}</div></div>
      </div>
      <div class="notice mb-3"><span>ℹ️</span><span>${PXT.esc(d.earningsDisclaimer)}</span></div>
      <div class="grid-2">
        <div class="card"><div class="card-body">
          <h3 class="mb-2">Verification Checklist</h3>
          <div class="budget-row"><span>Destination Quiz (≥80%)</span><span class="badge ${p.quizPassed?'badge-success':'badge-warning'}">${p.quizPassed?'Passed':'Pending'}</span></div>
          <div class="budget-row"><span>Identity Verification</span><span class="badge ${p.identityVerified?'badge-success':'badge-warning'}">${p.identityVerified?'Verified':'Pending'}</span></div>
          <div class="budget-row"><span>Admin Approval</span><span class="badge ${PXT.badgeClass(p.approvalStatus)}">${PXT.esc(p.approvalStatus)}</span></div>
          <div class="budget-row"><span>Average Rating</span><strong>★ ${Number(p.averageRating).toFixed(1)} (${p.totalReviews} reviews)</strong></div>
          <div class="budget-row"><span>Platform Commission</span><strong style="color:var(--success);">0% (₹0)</strong></div>
          ${p.adminRemarks ? `<div class="notice mt-2" style="padding:10px 12px;"><span>💬</span><span class="xs"><strong>Admin Remark:</strong> ${PXT.esc(p.adminRemarks)}</span></div>` : ''}
        </div></div>
        <div class="card"><div class="card-body">
          <h3 class="mb-2">Recent Quiz Attempts</h3>
          ${d.quizAttempts.length ? d.quizAttempts.slice(0,5).map(a => `
            <div class="flex-between mb-1" style="padding:9px;background:var(--surface-alt);border-radius:8px;">
              <div><strong>${PXT.esc(a.destination.name)}</strong><br><span class="xs muted">${a.correctAnswers}/${a.totalQuestions} correct</span></div>
              <span class="badge ${a.passed?'badge-success':'badge-danger'}">${Number(a.scorePercentage).toFixed(0)}% · ${a.passed?'PASS':'RETRY'}</span>
            </div>`).join('') : `<p class="small muted">No quiz attempts yet. <button class="btn btn-sm btn-primary" onclick="PXT.Guide.switchTab('quiz')">Take a Quiz</button></p>`}
        </div></div>
      </div>`;
  },

  async tabBookings(el) {
    const list = await PXT.api('/api/guide/bookings');
    el.innerHTML = list.length ? `<div class="table-wrap"><table>
      <thead><tr><th>Ref</th><th>Tourist &amp; Destination</th><th>Notes &amp; Replies</th><th>Dates</th><th>Est. Charge</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>${list.map(b => `<tr>
        <td><strong>${PXT.esc(b.bookingReference)}</strong></td>
        <td><strong>${PXT.esc(b.tourist.fullName)}</strong><br><span class="xs muted">${PXT.esc(b.destination.name)} &middot; ${b.groupSize} pax</span>
          ${(b.status==='ACCEPTED' || b.status==='COMPLETED')
            ? `<br><span class="badge badge-success" style="margin-top:4px;">📞 ${PXT.esc(b.tourist.phone || 'Not provided')}</span>`
            : (b.status==='PENDING' ? `<br><span class="xs muted">Mobile shared after you accept</span>` : '')}
        </td>
        <td class="xs" style="max-width:240px;">
          ${b.specialNotes ? `<div><strong>Tourist Note:</strong> ${PXT.esc(b.specialNotes)}</div>` : ''}
          ${b.guideResponseNote ? `<div style="margin-top:4px;padding:4px 7px;background:var(--primary-soft);border-radius:5px;color:var(--primary);"><strong>Your Reply:</strong> ${PXT.esc(b.guideResponseNote)}</div>` : ''}
          ${(!b.specialNotes && !b.guideResponseNote) ? `<span class="muted">—</span>` : ''}
        </td>
        <td class="xs">${b.startDate}<br>to ${b.endDate}</td>
        <td>${PXT.inr(b.estimatedGuideCharge)}<br><span class="xs muted">${PXT.esc(b.rateType)}</span></td>
        <td><span class="badge ${PXT.badgeClass(b.status)}">${PXT.esc(b.status)}</span>
          ${b.status==='ACCEPTED' ? `<br><span class="xs muted">Tourist: ${b.touristConfirmedComplete?'✓':'…'} Guide: ${b.guideConfirmedComplete?'✓':'…'}</span>` : ''}
        </td>
        <td>
          <div class="flex flex-wrap" style="gap:4px;">
            ${b.status==='PENDING' ? `
              <button class="btn btn-sm btn-success" onclick="PXT.Guide.decide(${b.id},'ACCEPTED')">Accept</button>
              <button class="btn btn-sm btn-danger" onclick="PXT.Guide.decide(${b.id},'REJECTED')">Reject</button>` : ''}
            ${b.status==='ACCEPTED' && !b.guideConfirmedComplete ? `
              <button class="btn btn-sm btn-primary" onclick="PXT.Guide.confirmComplete(${b.id})">Confirm Complete</button>` : ''}
          </div>
        </td>
      </tr>`).join('')}</tbody>
    </table></div>` : `<div class="empty-state">No booking requests received yet.</div>`;
  },

  async decide(id, status) {
    const note = prompt(status === 'ACCEPTED' ? 'Optional confirmation note for tourist:' : 'Optional reason for declining:') || '';
    try {
      await PXT.api(`/api/guide/bookings/${id}/decision`, {
        method: 'POST', body: { status, guideResponseNote: note }
      });
      PXT.toast(`Booking ${status.toLowerCase()}!`, 'success');
      PXT.Guide.loadTab();
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async confirmComplete(id) {
    await PXT.api(`/api/guide/bookings/${id}/confirm-complete`, { method: 'POST' });
    PXT.toast('Completion confirmed!', 'success');
    PXT.Guide.loadTab();
  },

  async tabQuiz(el) {
    const dests = await PXT.api('/api/guide/quizzes/destinations');
    const attempts = await PXT.api('/api/guide/quizzes/attempts');
    el.innerHTML = `
      <div class="notice mb-3"><span>📝</span><span>Each destination quiz contains 10–15 curated questions. Score <strong>≥80%</strong> to automatically earn quiz certification for that destination.</span></div>
      <div class="card mb-3" style="padding:18px;">
        <div class="flex flex-wrap" style="justify-content:space-between;">
          <div class="form-group" style="min-width:260px;flex:1;">
            <label>Choose Destination Quiz</label>
            <select id="qz-dest" class="form-control">
              ${dests.map(d => `<option value="${d.id}">${PXT.esc(d.name)} (${PXT.esc(d.stateOrUt)})</option>`).join('')}
            </select>
          </div>
          <button class="btn btn-accent" style="align-self:flex-end;" onclick="PXT.Guide.startQuiz()">Start Quiz</button>
        </div>
      </div>
      <div id="quiz-area"></div>
      <h3 class="mt-4 mb-2">Previous Attempts</h3>
      ${attempts.length ? `<div class="table-wrap"><table><thead><tr><th>Destination</th><th>Score</th><th>Result</th><th>Date</th></tr></thead><tbody>
        ${attempts.map(a => `<tr><td>${PXT.esc(a.destination.name)}</td><td>${a.correctAnswers}/${a.totalQuestions} (${Number(a.scorePercentage).toFixed(1)}%)</td><td><span class="badge ${a.passed?'badge-success':'badge-danger'}">${a.passed?'PASSED':'FAILED'}</span></td><td class="xs">${String(a.attemptedAt).replace('T',' ').slice(0,16)}</td></tr>`).join('')}
      </tbody></table></div>` : `<p class="small muted">No attempts yet.</p>`}`;
  },

  async startQuiz() {
    const destId = Number(document.getElementById('qz-dest').value);
    const qs = await PXT.api('/api/guide/quizzes/' + destId);
    document.getElementById('quiz-area').innerHTML = `
      <form id="quiz-form" onsubmit="event.preventDefault(); PXT.Guide.submitQuiz(${destId});">
        ${qs.map((q, idx) => `
          <div class="quiz-question">
            <strong>Q${idx + 1}. ${PXT.esc(q.questionText)}</strong>
            ${['A','B','C','D'].map(opt => {
              const txt = q['option' + opt];
              return `<label class="quiz-opt"><input type="radio" name="q_${q.id}" value="${opt}" required> <span><strong>${opt}.</strong> ${PXT.esc(txt)}</span></label>`;
            }).join('')}
          </div>`).join('')}
        <button type="submit" class="btn btn-primary btn-lg">Submit Answers for Auto-Scoring</button>
      </form>`;
  },

  async submitQuiz(destId) {
    const answers = {};
    document.querySelectorAll('#quiz-form input[type="radio"]:checked').forEach(r => {
      const qid = r.name.replace('q_', '');
      answers[qid] = r.value;
    });
    try {
      const res = await PXT.api('/api/guide/quizzes/submit', {
        method: 'POST', body: { destinationId: destId, answers }
      });
      PXT.toast(res.passed
        ? `Congratulations! You scored ${Number(res.scorePercentage).toFixed(1)}% (PASSED).`
        : `You scored ${Number(res.scorePercentage).toFixed(1)}%. Minimum 80% needed — try again!`,
        res.passed ? 'success' : 'error');
      PXT.Guide.tabQuiz(document.getElementById('guide-content'));
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async tabAvailability(el) {
    const list = await PXT.api('/api/guide/availability');
    el.innerHTML = `
      <div class="grid-2" style="align-items:start;">
        <form class="card" style="padding:20px;" onsubmit="event.preventDefault(); PXT.Guide.saveAvail();">
          <h3 class="mb-2">Set Date Availability</h3>
          <div class="form-group mb-2"><label>Date</label><input id="av-date" type="date" class="form-control" value="${PXT.todayPlus(7)}" required></div>
          <div class="form-group mb-2"><label>Availability</label>
            <select id="av-flag" class="form-control"><option value="false">Unavailable / Blocked</option><option value="true">Available</option></select>
          </div>
          <div class="form-group mb-2"><label>Notes</label><input id="av-notes" class="form-control" placeholder="e.g. Family event, festival duty"></div>
          <button type="submit" class="btn btn-primary">Save Date Status</button>
        </form>
        <div class="card" style="padding:20px;">
          <h3 class="mb-2">Saved Date Entries (${list.length})</h3>
          ${list.length ? `<div class="table-wrap"><table><thead><tr><th>Date</th><th>Status</th><th>Notes</th><th></th></tr></thead><tbody>
            ${list.map(a => `<tr><td>${a.availableDate}</td><td><span class="badge ${a.available?'badge-success':'badge-danger'}">${a.available?'Available':'Blocked'}</span></td><td class="xs">${PXT.esc(a.notes||'')}</td><td><button class="btn btn-sm btn-danger" onclick="PXT.Guide.delAvail(${a.id})">&times;</button></td></tr>`).join('')}
          </tbody></table></div>` : `<p class="small muted">All future dates default to available unless blocked or booked.</p>`}
        </div>
      </div>`;
  },

  async saveAvail() {
    await PXT.api('/api/guide/availability', {
      method: 'POST',
      body: {
        availableDate: document.getElementById('av-date').value,
        available: document.getElementById('av-flag').value === 'true',
        notes: document.getElementById('av-notes').value
      }
    });
    PXT.toast('Availability updated.', 'success');
    PXT.Guide.loadTab();
  },

  async delAvail(id) {
    await PXT.api('/api/guide/availability/' + id, { method: 'DELETE' });
    PXT.Guide.loadTab();
  },

  async tabProfile(el) {
    await PXT.loadDestinations();
    const d = await PXT.api('/api/guide/dashboard');
    const p = d.profile;
    el.innerHTML = `
      <div class="grid-2" style="align-items:start;">
        <form class="card" style="padding:22px;" onsubmit="event.preventDefault(); PXT.Guide.saveProfile();">
          <h3 class="mb-2">Profile, Languages &amp; Indicative Charges</h3>
          <div class="form-grid mb-2">
            <div class="form-group"><label>Full Name</label><input id="gp-name" class="form-control" value="${PXT.esc(p.fullName)}" required></div>
            <div class="form-group"><label>Service City</label><input id="gp-city" class="form-control" value="${PXT.esc(p.serviceCity || '')}"></div>
            <div class="form-group"><label>Experience (yrs)</label><input id="gp-exp" type="number" class="form-control" value="${p.experienceYears}"></div>
            <div class="form-group"><label>Service Radius (km)</label><input id="gp-rad" type="number" class="form-control" value="${p.serviceRadiusKm || 25}"></div>
          </div>
          <div class="form-grid mb-2" style="grid-template-columns:repeat(3,1fr);">
            <div class="form-group"><label>Daily (₹)</label><input id="gp-daily" type="number" class="form-control" value="${p.dailyRate}"></div>
            <div class="form-group"><label>Half-Day (₹)</label><input id="gp-half" type="number" class="form-control" value="${p.halfDayRate}"></div>
            <div class="form-group"><label>Hourly (₹)</label><input id="gp-hour" type="number" class="form-control" value="${p.hourlyRate}"></div>
          </div>
          <div class="form-group mb-2"><label>Languages (comma-separated)</label><input id="gp-langs" class="form-control" value="${PXT.esc(p.languages.join(', '))}"></div>
          <div class="form-group mb-2"><label>Specializations (comma-separated)</label><input id="gp-specs" class="form-control" value="${PXT.esc(p.specializations.join(', '))}"></div>
          <div class="form-group mb-2"><label>Assigned Destinations (Ctrl/Cmd-click multiple)</label>
            <select id="gp-dests" class="form-control" multiple style="height:120px;">
              ${PXT.state.destinations.map(dest => `<option value="${dest.id}" ${p.destinationIds.includes(dest.id)?'selected':''}>${PXT.esc(dest.name)} (${PXT.esc(dest.stateOrUt)})</option>`).join('')}
            </select>
          </div>
          <div class="form-group mb-2"><label>Bio</label><textarea id="gp-bio" class="form-control">${PXT.esc(p.bio || '')}</textarea></div>
          <button type="submit" class="btn btn-primary">Save Profile &amp; Charges</button>
        </form>

        <div>
          <form class="card mb-3" style="padding:20px;" onsubmit="event.preventDefault(); PXT.Guide.uploadPhoto();">
            <h3 class="mb-2">Profile Photo</h3>
            <div class="flex mb-2">${PXT.avatarHtml(p, true)}<span class="small muted">JPG, PNG, or WEBP (max 5 MB). Displayed publicly on your guide card.</span></div>
            <input id="gp-photo-file" type="file" accept=".jpg,.jpeg,.png,.webp" class="form-control mb-2" required>
            <button type="submit" class="btn btn-outline btn-sm">Upload Photo</button>
          </form>

          <form class="card" style="padding:20px;" onsubmit="event.preventDefault(); PXT.Guide.submitIdentity();">
            <h3 class="mb-1">Identity Verification (Private)</h3>
            <p class="xs muted mb-2">Documents are stored outside public folders and accessible strictly to you and Admin. Current: ${p.identityVerified ? '<span class="badge badge-success">Verified</span>' : '<span class="badge badge-warning">Pending Verification</span>'} ${p.idNumberMasked ? `(${PXT.esc(p.idType)} ${PXT.esc(p.idNumberMasked)})` : ''}</p>
            <div class="form-grid mb-2">
              <div class="form-group"><label>ID Type</label>
                <select id="id-type" class="form-control"><option>Aadhaar</option><option>Passport</option><option>Driving Licence</option><option>Voter ID</option></select>
              </div>
              <div class="form-group"><label>ID Number</label><input id="id-num" class="form-control" required placeholder="Stored masked"></div>
            </div>
            <div class="form-group mb-2"><label>Supporting Document (JPG/PNG/PDF, optional)</label><input id="id-file" type="file" accept=".jpg,.jpeg,.png,.pdf" class="form-control"></div>
            <div class="flex">
              <button type="submit" class="btn btn-accent btn-sm">Submit for Admin Verification</button>
              ${p.hasIdentityDocument ? `<a class="btn btn-outline btn-sm" href="/api/files/identity/${p.id}">Download My Doc</a>` : ''}
            </div>
          </form>
        </div>
      </div>`;
  },

  async saveProfile() {
    const destIds = [...document.getElementById('gp-dests').selectedOptions].map(o => Number(o.value));
    await PXT.api('/api/guide/profile', {
      method: 'PUT',
      body: {
        fullName: document.getElementById('gp-name').value,
        serviceCity: document.getElementById('gp-city').value,
        experienceYears: Number(document.getElementById('gp-exp').value || 0),
        serviceRadiusKm: Number(document.getElementById('gp-rad').value || 25),
        dailyRate: Number(document.getElementById('gp-daily').value || 0),
        halfDayRate: Number(document.getElementById('gp-half').value || 0),
        hourlyRate: Number(document.getElementById('gp-hour').value || 0),
        languages: document.getElementById('gp-langs').value.split(',').map(s=>s.trim()).filter(Boolean),
        specializations: document.getElementById('gp-specs').value.split(',').map(s=>s.trim()).filter(Boolean),
        destinationIds: destIds,
        bio: document.getElementById('gp-bio').value
      }
    });
    PXT.toast('Guide profile updated!', 'success');
    PXT.Guide.loadTab();
  },

  async uploadPhoto() {
    const f = document.getElementById('gp-photo-file').files[0];
    if (!f) return;
    const fd = new FormData(); fd.append('file', f);
    try {
      await PXT.api('/api/guide/photo', { method: 'POST', body: fd });
      PXT.toast('Profile photo uploaded!', 'success');
      PXT.Guide.loadTab();
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async submitIdentity() {
    const fd = new FormData();
    fd.append('idType', document.getElementById('id-type').value);
    fd.append('idNumber', document.getElementById('id-num').value);
    const f = document.getElementById('id-file').files[0];
    if (f) fd.append('document', f);
    try {
      await PXT.api('/api/guide/identity', { method: 'POST', body: fd });
      PXT.toast('Identity details submitted securely for Admin verification.', 'success');
      PXT.Guide.loadTab();
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async tabPackages(el) {
    await PXT.loadDestinations();
    const pkgs = await PXT.api('/api/guide/packages');
    el.innerHTML = `
      <div class="grid-2" style="align-items:start;">
        <form class="card" style="padding:20px;" onsubmit="event.preventDefault(); PXT.Guide.addPackage();">
          <h3 class="mb-2">Create Indicative Tour Package</h3>
          <div class="form-group mb-2"><label>Package Name</label><input id="pk-name" class="form-control" required placeholder="e.g. Old City Sunrise Walk"></div>
          <div class="form-grid mb-2">
            <div class="form-group"><label>Duration Type</label><select id="pk-type" class="form-control"><option>HOURLY</option><option>HALF_DAY</option><option selected>FULL_DAY</option><option>MULTI_DAY</option></select></div>
            <div class="form-group"><label>Hours</label><input id="pk-hrs" type="number" min="1" value="8" class="form-control"></div>
            <div class="form-group"><label>Indicative Charge (₹)</label><input id="pk-charge" type="number" min="0" value="2000" class="form-control" required></div>
            <div class="form-group"><label>Destination</label><select id="pk-dest" class="form-control">${PXT.state.destinations.map(d=>`<option value="${d.id}">${PXT.esc(d.name)}</option>`).join('')}</select></div>
          </div>
          <div class="form-group mb-2"><label>Description</label><textarea id="pk-desc" class="form-control"></textarea></div>
          <button type="submit" class="btn btn-primary">Add Package</button>
        </form>
        <div class="card" style="padding:20px;">
          <h3 class="mb-2">My Packages (${pkgs.length})</h3>
          ${pkgs.map(p => `<div class="card mb-2" style="background:var(--surface-alt);"><div class="card-body" style="padding:12px;">
            <div class="flex-between"><strong>${PXT.esc(p.packageName)}</strong><strong style="color:var(--primary);">${PXT.inr(p.indicativeCharge)}</strong></div>
            <div class="xs muted">${PXT.esc(p.durationType)} · ${p.durationHours} hrs ${p.destination?'· '+PXT.esc(p.destination.name):''}</div>
            <p class="small muted mt-1">${PXT.esc(p.description||'')}</p>
          </div></div>`).join('')}
        </div>
      </div>`;
  },

  async addPackage() {
    await PXT.api('/api/guide/packages', {
      method: 'POST',
      body: {
        packageName: document.getElementById('pk-name').value,
        durationType: document.getElementById('pk-type').value,
        durationHours: Number(document.getElementById('pk-hrs').value),
        indicativeCharge: Number(document.getElementById('pk-charge').value),
        destinationId: Number(document.getElementById('pk-dest').value),
        description: document.getElementById('pk-desc').value
      }
    });
    PXT.toast('Package saved!', 'success');
    PXT.Guide.loadTab();
  }
};
