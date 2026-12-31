/* =====================================================================
   PlanXTour Admin Portal:
   Stats Dashboard, Tourists, Guides & ID Verification/Approval,
   Destinations CRUD, Attractions CRUD, Quizzes CRUD & Results,
   Bookings, Complaints Resolution, Reviews Moderation
   ===================================================================== */

PXT.Admin = {
  activeTab: 'dashboard',

  async render(root, params = {}) {
    if (!PXT.state.user || PXT.state.user.role !== 'ROLE_ADMIN') {
      PXT.toast('Administrator access required.', 'error');
      return PXT.go('login');
    }
    if (params.tab) PXT.Admin.activeTab = params.tab;
    root.innerHTML = `
      <div class="page-header"><div class="container flex-between">
        <div>
          <h1>Admin Portal</h1>
          <p class="muted" style="margin:0;">Manage Indian destinations, attractions, guide identity verification, quizzes, bookings, reviews, and complaints.</p>
        </div>
        <span class="badge badge-primary">ROLE_ADMIN</span>
      </div></div>
      <div class="container section" style="padding-top:18px;">
        <div class="portal-tabs">
          <button class="tab-btn ${PXT.Admin.activeTab==='dashboard'?'active':''}" onclick="PXT.Admin.switchTab('dashboard')">Overview</button>
          <button class="tab-btn ${PXT.Admin.activeTab==='guides'?'active':''}" onclick="PXT.Admin.switchTab('guides')">Guides &amp; Verify</button>
          <button class="tab-btn ${PXT.Admin.activeTab==='tourists'?'active':''}" onclick="PXT.Admin.switchTab('tourists')">Tourists</button>
          <button class="tab-btn ${PXT.Admin.activeTab==='destinations'?'active':''}" onclick="PXT.Admin.switchTab('destinations')">Destinations</button>
          <button class="tab-btn ${PXT.Admin.activeTab==='attractions'?'active':''}" onclick="PXT.Admin.switchTab('attractions')">Attractions</button>
          <button class="tab-btn ${PXT.Admin.activeTab==='quizzes'?'active':''}" onclick="PXT.Admin.switchTab('quizzes')">Quizzes &amp; Results</button>
          <button class="tab-btn ${PXT.Admin.activeTab==='bookings'?'active':''}" onclick="PXT.Admin.switchTab('bookings')">Bookings</button>
          <button class="tab-btn ${PXT.Admin.activeTab==='complaints'?'active':''}" onclick="PXT.Admin.switchTab('complaints')">Complaints</button>
          <button class="tab-btn ${PXT.Admin.activeTab==='reviews'?'active':''}" onclick="PXT.Admin.switchTab('reviews')">Reviews</button>
        </div>
        <div id="admin-content"></div>
      </div>`;
    PXT.Admin.loadTab();
  },

  switchTab(tab) {
    PXT.Admin.activeTab = tab;
    document.querySelectorAll('.portal-tabs .tab-btn').forEach(b => {
      b.classList.toggle('active', b.getAttribute('onclick')?.includes(`'${tab}'`));
    });
    PXT.Admin.loadTab();
  },

  async loadTab() {
    const el = document.getElementById('admin-content');
    if (!el) return;
    try {
      const fn = {
        dashboard: PXT.Admin.tabDashboard,
        guides: PXT.Admin.tabGuides,
        tourists: PXT.Admin.tabTourists,
        destinations: PXT.Admin.tabDestinations,
        attractions: PXT.Admin.tabAttractions,
        quizzes: PXT.Admin.tabQuizzes,
        bookings: PXT.Admin.tabBookings,
        complaints: PXT.Admin.tabComplaints,
        reviews: PXT.Admin.tabReviews
      }[PXT.Admin.activeTab];
      await fn(el);
    } catch (e) { el.innerHTML = `<div class="notice warn">${PXT.esc(e.message)}</div>`; }
  },

  async tabDashboard(el) {
    const { stats: s } = await PXT.api('/api/admin/dashboard');
    el.innerHTML = `
      <div class="grid-4 mb-3">
        <div class="kpi-card"><div class="kpi-label">States &amp; UTs</div><div class="kpi-val">${s.statesCovered} + ${s.utsCovered}</div><div class="kpi-sub">All India covered</div></div>
        <div class="kpi-card"><div class="kpi-label">Destinations</div><div class="kpi-val">${s.destinations}</div><div class="kpi-sub">${s.attractions} attractions</div></div>
        <div class="kpi-card"><div class="kpi-label">Tourists</div><div class="kpi-val">${s.tourists}</div><div class="kpi-sub">${s.reviewsTotal} reviews</div></div>
        <div class="kpi-card"><div class="kpi-label">Guides</div><div class="kpi-val">${s.guidesTotal}</div><div class="kpi-sub">${s.guidesApproved} approved · ${s.guidesPending} pending</div></div>
        <div class="kpi-card"><div class="kpi-label">Quiz Questions</div><div class="kpi-val">${s.quizQuestions}</div><div class="kpi-sub">${s.quizAttempts} attempts</div></div>
        <div class="kpi-card"><div class="kpi-label">Bookings</div><div class="kpi-val">${s.bookingsTotal}</div><div class="kpi-sub">${s.bookingsCompleted} completed</div></div>
        <div class="kpi-card"><div class="kpi-label">Open Complaints</div><div class="kpi-val" style="color:var(--accent);">${s.openComplaints}</div></div>
        <div class="kpi-card"><div class="kpi-label">Platform Revenue</div><div class="kpi-val" style="color:var(--success);">₹0</div><div class="kpi-sub">Free / 0% commission</div></div>
      </div>`;
  },

  async tabGuides(el) {
    const list = await PXT.api('/api/admin/guides');
    el.innerHTML = `<div class="table-wrap"><table>
      <thead><tr><th>Guide</th><th>City &amp; Rates</th><th>Quiz</th><th>Identity Proof</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>${list.map(g => `<tr>
        <td><strong>${PXT.esc(g.fullName)}</strong><br><span class="xs muted">${PXT.esc(g.destinations.join(', '))}</span></td>
        <td class="xs">${PXT.esc(g.serviceCity||'—')}<br>${PXT.inr(g.dailyRate)}/day</td>
        <td><span class="badge ${g.quizPassed?'badge-success':'badge-warning'}">${g.quizPassed?'Passed':'Pending'}</span></td>
        <td class="xs">${PXT.esc(g.idType||'None')} ${PXT.esc(g.idNumberMasked||'')}
          <br><span class="badge ${g.identityVerified?'badge-success':'badge-warning'}">${g.identityVerified?'Verified':'Unverified'}</span>
          ${g.hasIdentityDocument ? ` <a href="/api/files/identity/${g.id}">Download ID</a>`:''}
        </td>
        <td><span class="badge ${PXT.badgeClass(g.approvalStatus)}">${PXT.esc(g.approvalStatus)}</span>
          ${g.adminRemarks ? `<br><span class="xs muted" style="display:inline-block;margin-top:4px;max-width:190px;"><strong>Remark:</strong> ${PXT.esc(g.adminRemarks)}</span>` : ''}
        </td>
        <td><div class="flex flex-wrap" style="gap:4px;">
          <button class="btn btn-sm btn-success" onclick="PXT.Admin.reviewGuide(${g.id},true,'APPROVED')">Verify &amp; Approve</button>
          <button class="btn btn-sm btn-danger" onclick="PXT.Admin.reviewGuide(${g.id},false,'REJECTED')">Reject</button>
        </div></td>
      </tr>`).join('')}</tbody>
    </table></div>`;
  },

  async reviewGuide(id, idVerified, status) {
    const remarks = prompt('Optional admin remarks:') || '';
    await PXT.api(`/api/admin/guides/${id}/review`, {
      method: 'PUT', body: { identityVerified: idVerified, approvalStatus: status, adminRemarks: remarks }
    });
    PXT.toast(`Guide updated to ${status}.`, 'success');
    PXT.Admin.loadTab();
  },

  async tabTourists(el) {
    const list = await PXT.api('/api/admin/tourists');
    el.innerHTML = `<div class="table-wrap"><table>
      <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Status</th><th>Action</th></tr></thead>
      <tbody>${list.map(u => `<tr>
        <td>#${u.id}</td><td><strong>${PXT.esc(u.fullName)}</strong></td><td>${PXT.esc(u.email)}</td><td>${PXT.esc(u.phone||'—')}</td>
        <td><span class="badge ${u.active?'badge-success':'badge-danger'}">${u.active?'Active':'Disabled'}</span></td>
        <td><button class="btn btn-sm btn-outline" onclick="PXT.Admin.toggleUser(${u.id})">${u.active?'Disable':'Enable'}</button></td>
      </tr>`).join('')}</tbody>
    </table></div>`;
  },

  async toggleUser(id) {
    await PXT.api(`/api/admin/users/${id}/toggle-active`, { method: 'PATCH' });
    PXT.Admin.loadTab();
  },

  async tabDestinations(el) {
    const list = await PXT.api('/api/admin/destinations');
    el.innerHTML = `
      <div class="flex-between mb-2"><h3>Destinations (${list.length})</h3><button class="btn btn-accent btn-sm" onclick="PXT.Admin.openAddDest()">+ Add Destination</button></div>
      <div class="table-wrap"><table>
        <thead><tr><th>Name</th><th>State / UT</th><th>Type</th><th>Category</th><th>Daily Est.</th><th>Coords</th><th></th></tr></thead>
        <tbody>${list.map(d => `<tr>
          <td><strong>${PXT.esc(d.name)}</strong><br><span class="xs muted">${PXT.esc(d.city)}</span></td>
          <td>${PXT.esc(d.stateOrUt)}</td><td><span class="badge">${PXT.esc(d.regionType)}</span></td>
          <td><span class="badge badge-primary">${PXT.esc(d.category)}</span></td>
          <td>${PXT.inr(d.estimatedDailyBudget)}</td>
          <td class="xs">${d.latitude.toFixed(3)}, ${d.longitude.toFixed(3)}</td>
          <td><button class="btn btn-sm btn-danger" onclick="PXT.Admin.delDest(${d.id})">Delete</button></td>
        </tr>`).join('')}</tbody>
      </table></div>`;
  },

  openAddDest() {
    PXT.openModal('Add New Destination', `
      <form onsubmit="event.preventDefault(); PXT.Admin.saveDest();">
        <div class="form-grid mb-2">
          <div class="form-group"><label>Name</label><input id="ad-name" class="form-control" required></div>
          <div class="form-group"><label>State / UT</label><input id="ad-state" class="form-control" required></div>
          <div class="form-group"><label>Region Type</label><select id="ad-type" class="form-control"><option>STATE</option><option>UT</option></select></div>
          <div class="form-group"><label>City</label><input id="ad-city" class="form-control" required></div>
          <div class="form-group"><label>Category</label><select id="ad-cat" class="form-control"><option>HERITAGE</option><option>NATURE</option><option>MOUNTAIN</option><option>BEACH</option><option>SPIRITUAL</option><option>WILDLIFE</option><option>ADVENTURE</option></select></div>
          <div class="form-group"><label>Best Season</label><input id="ad-season" class="form-control" value="Oct - Mar" required></div>
          <div class="form-group"><label>Latitude</label><input id="ad-lat" type="number" step="0.0001" class="form-control" required value="26.9124"></div>
          <div class="form-group"><label>Longitude</label><input id="ad-lng" type="number" step="0.0001" class="form-control" required value="75.7873"></div>
          <div class="form-group"><label>Stay/Day (₹)</label><input id="ad-acc" type="number" value="1500" class="form-control"></div>
          <div class="form-group"><label>Food/Day (₹)</label><input id="ad-food" type="number" value="600" class="form-control"></div>
          <div class="form-group"><label>Transport/Day (₹)</label><input id="ad-trans" type="number" value="500" class="form-control"></div>
          <div class="form-group"><label>Sightseeing/Day (₹)</label><input id="ad-sight" type="number" value="250" class="form-control"></div>
        </div>
        <div class="form-group mb-2"><label>Description</label><textarea id="ad-desc" class="form-control" required></textarea></div>
        <button type="submit" class="btn btn-primary">Create Destination</button>
      </form>`);
  },

  async saveDest() {
    await PXT.api('/api/admin/destinations', {
      method: 'POST',
      body: {
        name: document.getElementById('ad-name').value,
        stateOrUt: document.getElementById('ad-state').value,
        regionType: document.getElementById('ad-type').value,
        city: document.getElementById('ad-city').value,
        category: document.getElementById('ad-cat').value,
        bestSeason: document.getElementById('ad-season').value,
        latitude: Number(document.getElementById('ad-lat').value),
        longitude: Number(document.getElementById('ad-lng').value),
        accommodationPerDay: Number(document.getElementById('ad-acc').value),
        foodPerDay: Number(document.getElementById('ad-food').value),
        transportPerDay: Number(document.getElementById('ad-trans').value),
        sightseeingPerDay: Number(document.getElementById('ad-sight').value),
        description: document.getElementById('ad-desc').value
      }
    });
    PXT.closeModal(); PXT.toast('Destination created!', 'success'); PXT.Admin.loadTab();
  },

  async delDest(id) {
    if (!confirm('Delete this destination and its attractions?')) return;
    await PXT.api('/api/admin/destinations/' + id, { method: 'DELETE' });
    PXT.Admin.loadTab();
  },

  async tabAttractions(el) {
    await PXT.loadDestinations();
    const list = await PXT.api('/api/admin/attractions');
    el.innerHTML = `
      <div class="flex-between mb-2"><h3>Attractions (${list.length})</h3><button class="btn btn-accent btn-sm" onclick="PXT.Admin.openAddAttr()">+ Add Attraction</button></div>
      <div class="table-wrap"><table>
        <thead><tr><th>Attraction</th><th>Destination</th><th>Category</th><th>Slot</th><th>Entry</th><th></th></tr></thead>
        <tbody>${list.slice(0,120).map(a => `<tr>
          <td><strong>${PXT.esc(a.name)}</strong></td><td>${PXT.esc(a.destination.name)}</td>
          <td>${PXT.esc(a.category)}</td><td><span class="badge">${PXT.esc(a.recommendedSlot)}</span></td>
          <td>${PXT.inr(a.entryFee)}</td>
          <td><button class="btn btn-sm btn-danger" onclick="PXT.Admin.delAttr(${a.id})">Delete</button></td>
        </tr>`).join('')}</tbody>
      </table></div>`;
  },

  openAddAttr() {
    PXT.openModal('Add Attraction', `
      <form onsubmit="event.preventDefault(); PXT.Admin.saveAttr();">
        <div class="form-grid mb-2">
          <div class="form-group"><label>Destination</label><select id="aa-dest" class="form-control">${PXT.state.destinations.map(d=>`<option value="${d.id}">${PXT.esc(d.name)}</option>`).join('')}</select></div>
          <div class="form-group"><label>Name</label><input id="aa-name" class="form-control" required></div>
          <div class="form-group"><label>Category</label><select id="aa-cat" class="form-control"><option>Heritage</option><option>Nature</option><option>Spiritual</option><option>Beach</option><option>Mountain</option><option>Wildlife</option><option>Adventure</option></select></div>
          <div class="form-group"><label>Best Slot</label><select id="aa-slot" class="form-control"><option>MORNING</option><option>AFTERNOON</option><option>EVENING</option></select></div>
          <div class="form-group"><label>Latitude</label><input id="aa-lat" type="number" step="0.0001" value="26.98" class="form-control" required></div>
          <div class="form-group"><label>Longitude</label><input id="aa-lng" type="number" step="0.0001" value="75.85" class="form-control" required></div>
          <div class="form-group"><label>Entry Fee (₹)</label><input id="aa-fee" type="number" value="50" class="form-control"></div>
          <div class="form-group"><label>Duration (hrs)</label><input id="aa-dur" type="number" step="0.5" value="2" class="form-control"></div>
        </div>
        <div class="form-group mb-2"><label>Description</label><textarea id="aa-desc" class="form-control" required></textarea></div>
        <button type="submit" class="btn btn-primary">Save Attraction</button>
      </form>`);
  },

  async saveAttr() {
    await PXT.api('/api/admin/attractions', {
      method: 'POST',
      body: {
        destinationId: Number(document.getElementById('aa-dest').value),
        name: document.getElementById('aa-name').value,
        category: document.getElementById('aa-cat').value,
        recommendedSlot: document.getElementById('aa-slot').value,
        latitude: Number(document.getElementById('aa-lat').value),
        longitude: Number(document.getElementById('aa-lng').value),
        entryFee: Number(document.getElementById('aa-fee').value),
        visitDurationHours: Number(document.getElementById('aa-dur').value),
        description: document.getElementById('aa-desc').value
      }
    });
    PXT.closeModal(); PXT.toast('Attraction added!', 'success'); PXT.Admin.loadTab();
  },

  async delAttr(id) {
    await PXT.api('/api/admin/attractions/' + id, { method: 'DELETE' });
    PXT.Admin.loadTab();
  },

  async tabQuizzes(el) {
    await PXT.loadDestinations();
    const [qs, attempts] = await Promise.all([
      PXT.api('/api/admin/quizzes/questions'),
      PXT.api('/api/admin/quizzes/attempts')
    ]);
    el.innerHTML = `
      <div class="grid-2 mb-3" style="align-items:start;">
        <form class="card" style="padding:18px;" onsubmit="event.preventDefault(); PXT.Admin.addQuestion();">
          <h3 class="mb-2">Add Quiz Question</h3>
          <div class="form-group mb-1"><label>Destination</label><select id="qq-dest" class="form-control">${PXT.state.destinations.map(d=>`<option value="${d.id}">${PXT.esc(d.name)}</option>`).join('')}</select></div>
          <div class="form-group mb-1"><label>Question</label><textarea id="qq-text" class="form-control" required></textarea></div>
          <div class="form-grid mb-1">
            <div class="form-group"><label>Option A</label><input id="qq-a" class="form-control" required></div>
            <div class="form-group"><label>Option B</label><input id="qq-b" class="form-control" required></div>
            <div class="form-group"><label>Option C</label><input id="qq-c" class="form-control" required></div>
            <div class="form-group"><label>Option D</label><input id="qq-d" class="form-control" required></div>
          </div>
          <div class="form-group mb-2"><label>Correct Option</label><select id="qq-ok" class="form-control"><option>A</option><option>B</option><option>C</option><option>D</option></select></div>
          <button type="submit" class="btn btn-primary btn-sm">Add Question</button>
        </form>
        <div class="card" style="padding:18px;">
          <h3 class="mb-2">Quiz Attempts &amp; Results (${attempts.length})</h3>
          <div class="table-wrap"><table><thead><tr><th>Guide</th><th>Destination</th><th>Score</th><th>Result</th></tr></thead><tbody>
            ${attempts.map(a => `<tr><td>${PXT.esc(a.guide.user.fullName)}</td><td>${PXT.esc(a.destination.name)}</td><td>${a.correctAnswers}/${a.totalQuestions} (${Number(a.scorePercentage).toFixed(0)}%)</td><td><span class="badge ${a.passed?'badge-success':'badge-danger'}">${a.passed?'PASS':'FAIL'}</span></td></tr>`).join('')}
          </tbody></table></div>
        </div>
      </div>
      <h3 class="mb-1">Question Bank (${qs.length} questions)</h3>
      <div class="table-wrap"><table><thead><tr><th>Destination</th><th>Question</th><th>Answer</th><th></th></tr></thead><tbody>
        ${qs.slice(0,80).map(q => `<tr><td>${PXT.esc(q.destination.name)}</td><td class="small">${PXT.esc(q.questionText)}</td><td><span class="badge badge-primary">${q.correctOption}</span></td><td><button class="btn btn-sm btn-danger" onclick="PXT.Admin.delQ(${q.id})">&times;</button></td></tr>`).join('')}
      </tbody></table></div>`;
  },

  async addQuestion() {
    await PXT.api('/api/admin/quizzes/questions', {
      method: 'POST',
      body: {
        destinationId: Number(document.getElementById('qq-dest').value),
        questionText: document.getElementById('qq-text').value,
        optionA: document.getElementById('qq-a').value,
        optionB: document.getElementById('qq-b').value,
        optionC: document.getElementById('qq-c').value,
        optionD: document.getElementById('qq-d').value,
        correctOption: document.getElementById('qq-ok').value
      }
    });
    PXT.toast('Quiz question added!', 'success'); PXT.Admin.loadTab();
  },

  async delQ(id) {
    await PXT.api('/api/admin/quizzes/questions/' + id, { method: 'DELETE' });
    PXT.Admin.loadTab();
  },

  async tabBookings(el) {
    const list = await PXT.api('/api/admin/bookings');
    el.innerHTML = `<div class="table-wrap"><table>
      <thead><tr><th>Ref</th><th>Tourist</th><th>Guide</th><th>Destination</th><th>Notes &amp; Replies</th><th>Dates</th><th>Est. Charge</th><th>Status</th></tr></thead>
      <tbody>${list.map(b => `<tr>
        <td><strong>${PXT.esc(b.bookingReference)}</strong></td>
        <td><strong>${PXT.esc(b.tourist.fullName)}</strong><br><span class="xs muted">📞 ${PXT.esc(b.tourist.phone || '—')}</span></td>
        <td><strong>${PXT.esc(b.guide.user.fullName)}</strong><br><span class="xs muted">📞 ${PXT.esc(b.guide.user.phone || '—')}</span></td>
        <td>${PXT.esc(b.destination.name)}</td>
        <td class="xs" style="max-width:220px;">
          ${b.specialNotes ? `<div><strong>Tourist:</strong> ${PXT.esc(b.specialNotes)}</div>` : ''}
          ${b.guideResponseNote ? `<div style="margin-top:3px;"><strong>Guide:</strong> ${PXT.esc(b.guideResponseNote)}</div>` : ''}
          ${(!b.specialNotes && !b.guideResponseNote) ? `<span class="muted">—</span>` : ''}
        </td>
        <td class="xs">${b.startDate} to ${b.endDate}</td><td>${PXT.inr(b.estimatedGuideCharge)}</td>
        <td><span class="badge ${PXT.badgeClass(b.status)}">${PXT.esc(b.status)}</span></td>
      </tr>`).join('')}</tbody>
    </table></div>`;
  },

  async tabComplaints(el) {
    const list = await PXT.api('/api/admin/complaints');
    el.innerHTML = `<div class="table-wrap"><table>
      <thead><tr><th>User</th><th>Subject &amp; Details</th><th>Status</th><th>Action</th></tr></thead>
      <tbody>${list.map(c => `<tr>
        <td>${PXT.esc(c.submittedBy.fullName)}<br><span class="xs muted">${PXT.esc(c.submittedBy.email)}</span></td>
        <td><strong>${PXT.esc(c.subject)}</strong><br><span class="xs muted">${PXT.esc(c.description)}</span>${c.adminResolution?`<br><span class="xs"><strong>Resolution:</strong> ${PXT.esc(c.adminResolution)}</span>`:''}</td>
        <td><span class="badge ${PXT.badgeClass(c.status)}">${PXT.esc(c.status)}</span></td>
        <td><button class="btn btn-sm btn-primary" onclick="PXT.Admin.resolveComplaint(${c.id})">Resolve</button></td>
      </tr>`).join('')}</tbody>
    </table></div>`;
  },

  async resolveComplaint(id) {
    const res = prompt('Enter resolution notes:');
    if (res === null) return;
    await PXT.api('/api/admin/complaints/' + id, {
      method: 'PUT', body: { status: 'RESOLVED', adminResolution: res }
    });
    PXT.toast('Complaint marked resolved.', 'success'); PXT.Admin.loadTab();
  },

  async tabReviews(el) {
    const list = await PXT.api('/api/admin/reviews');
    el.innerHTML = `<div class="table-wrap"><table>
      <thead><tr><th>Tourist</th><th>Guide</th><th>Rating</th><th>Comment</th><th>Visibility</th><th>Action</th></tr></thead>
      <tbody>${list.map(r => `<tr>
        <td>${PXT.esc(r.tourist.fullName)}</td><td>${PXT.esc(r.guide.user.fullName)}</td>
        <td><span class="badge badge-warning">${'★'.repeat(r.rating)}</span></td>
        <td class="small">${PXT.esc(r.comment)}</td>
        <td><span class="badge ${r.visible?'badge-success':'badge-danger'}">${r.visible?'Visible':'Hidden'}</span></td>
        <td><button class="btn btn-sm btn-outline" onclick="PXT.Admin.toggleReview(${r.id})">${r.visible?'Hide':'Show'}</button></td>
      </tr>`).join('')}</tbody>
    </table></div>`;
  },

  async toggleReview(id) {
    await PXT.api(`/api/admin/reviews/${id}/toggle-visibility`, { method: 'PATCH' });
    PXT.Admin.loadTab();
  }
};
