/* =====================================================================
   PlanXTour Tourist Portal:
   Dashboard, Trip Planner & Day-wise Itinerary Generator (Manual Edit + PDF),
   Group Expense Splitting, Bookings & Reviews, Favourites, Complaints
   ===================================================================== */

PXT.Tourist = {
  activeTab: 'dashboard',
  prefillDestId: null,

  async render(root, params = {}) {
    if (!PXT.state.user || PXT.state.user.role !== 'ROLE_TOURIST') {
      PXT.toast('Please log in as a Tourist to access this portal.', 'error');
      return PXT.go('login');
    }
    if (params.tab) PXT.Tourist.activeTab = params.tab;
    if (params.destId) PXT.Tourist.prefillDestId = params.destId;

    root.innerHTML = `
      <div class="page-header"><div class="container flex-between">
        <div>
          <h1>Tourist Portal</h1>
          <p class="muted" style="margin:0;">Welcome, ${PXT.esc(PXT.state.user.fullName)} &middot; Plan itineraries, split expenses, and coordinate with verified guides.</p>
        </div>
        <button class="btn btn-accent" onclick="PXT.Tourist.switchTab('planner')">+ New Trip &amp; Itinerary</button>
      </div></div>
      <div class="container section" style="padding-top:18px;">
        <div class="portal-tabs">
          <button class="tab-btn ${PXT.Tourist.activeTab==='dashboard'?'active':''}" onclick="PXT.Tourist.switchTab('dashboard')">Dashboard</button>
          <button class="tab-btn ${PXT.Tourist.activeTab==='planner'?'active':''}" onclick="PXT.Tourist.switchTab('planner')">Trip Planner &amp; Itinerary</button>
          <button class="tab-btn ${PXT.Tourist.activeTab==='bookings'?'active':''}" onclick="PXT.Tourist.switchTab('bookings')">Bookings &amp; Reviews</button>
          <button class="tab-btn ${PXT.Tourist.activeTab==='favourites'?'active':''}" onclick="PXT.Tourist.switchTab('favourites')">Favourites</button>
          <button class="tab-btn ${PXT.Tourist.activeTab==='complaints'?'active':''}" onclick="PXT.Tourist.switchTab('complaints')">Complaints &amp; Support</button>
        </div>
        <div id="tourist-content"></div>
      </div>`;
    PXT.Tourist.loadTab();
  },

  switchTab(tab) {
    PXT.Tourist.activeTab = tab;
    document.querySelectorAll('.portal-tabs .tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelectorAll('.portal-tabs .tab-btn').forEach(b => {
      if (b.getAttribute('onclick')?.includes(`'${tab}'`)) b.classList.add('active');
    });
    PXT.Tourist.loadTab();
  },

  async loadTab() {
    const el = document.getElementById('tourist-content');
    if (!el) return;
    try {
      if (PXT.Tourist.activeTab === 'dashboard') await PXT.Tourist.tabDashboard(el);
      else if (PXT.Tourist.activeTab === 'planner') await PXT.Tourist.tabPlanner(el);
      else if (PXT.Tourist.activeTab === 'bookings') await PXT.Tourist.tabBookings(el);
      else if (PXT.Tourist.activeTab === 'favourites') await PXT.Tourist.tabFavourites(el);
      else if (PXT.Tourist.activeTab === 'complaints') await PXT.Tourist.tabComplaints(el);
    } catch (e) {
      el.innerHTML = `<div class="notice warn">${PXT.esc(e.message)}</div>`;
    }
  },

  async tabDashboard(el) {
    const d = await PXT.api('/api/tourist/dashboard');
    el.innerHTML = `
      <div class="grid-4 mb-3">
        <div class="kpi-card"><div class="kpi-label">Saved Trips</div><div class="kpi-val">${d.stats.totalTrips}</div></div>
        <div class="kpi-card"><div class="kpi-label">Active Bookings</div><div class="kpi-val">${d.stats.activeBookings}</div></div>
        <div class="kpi-card"><div class="kpi-label">Completed Tours</div><div class="kpi-val">${d.stats.completedBookings}</div></div>
        <div class="kpi-card"><div class="kpi-label">Favourites</div><div class="kpi-val">${d.stats.favourites}</div></div>
      </div>
      <div class="grid-2">
        <div class="card"><div class="card-body">
          <div class="flex-between mb-2"><h3 style="margin:0;">Recent Trips</h3><button class="btn btn-sm btn-outline" onclick="PXT.Tourist.switchTab('planner')">Open Planner</button></div>
          ${d.recentTrips.length ? d.recentTrips.map(t => `
            <div class="flex-between mb-1" style="padding:10px;background:var(--surface-alt);border-radius:8px;">
              <div><strong>${PXT.esc(t.title)}</strong><br><span class="xs muted">${PXT.esc(t.destination.name)} &middot; ${t.startDate} to ${t.endDate}</span></div>
              <button class="btn btn-sm btn-primary" onclick="PXT.Tourist.switchTab('planner'); setTimeout(()=>PXT.Tourist.openTrip(${t.id}),120);">View</button>
            </div>`).join('') : `<p class="small muted">No trips yet. Create your first day-wise itinerary!</p>`}
        </div></div>
        <div class="card"><div class="card-body">
          <div class="flex-between mb-2"><h3 style="margin:0;">Recent Bookings</h3><button class="btn btn-sm btn-outline" onclick="PXT.Tourist.switchTab('bookings')">Manage</button></div>
          ${d.recentBookings.length ? d.recentBookings.map(b => `
            <div class="flex-between mb-1" style="padding:10px;background:var(--surface-alt);border-radius:8px;">
              <div><strong>${PXT.esc(b.destination.name)}</strong><br><span class="xs muted">Guide: ${PXT.esc(b.guide.user.fullName)} &middot; ${b.startDate}</span></div>
              <span class="badge ${PXT.badgeClass(b.status)}">${PXT.esc(b.status)}</span>
            </div>`).join('') : `<p class="small muted">No booking requests yet.</p>`}
        </div></div>
      </div>`;
  },

  async tabPlanner(el) {
    await PXT.loadDestinations();
    const [trips, guides] = await Promise.all([
      PXT.api('/api/tourist/trips'),
      PXT.api('/api/public/guides')
    ]);
    const selectedDest = PXT.Tourist.prefillDestId || (PXT.state.destinations[0]?.id);
    PXT.Tourist.prefillDestId = null;

    el.innerHTML = `
      <div class="grid-2" style="align-items:start;">
        <form class="card" style="padding:20px;" onsubmit="event.preventDefault(); PXT.Tourist.generateTrip();">
          <h3 class="mb-1">Generate Day-Wise Itinerary</h3>
          <p class="xs muted mb-2">Select your dates and attractions to build a balanced morning, afternoon, and evening schedule with estimated costs.</p>
          <div class="form-group mb-2"><label>Trip Title</label><input id="tp-title" class="form-control" required placeholder="e.g. Rajasthan Heritage Escape"></div>
          <div class="form-group mb-2"><label>Destination</label>
            <select id="tp-dest" class="form-control" onchange="PXT.Tourist.loadDestAttractionsForPlanner()">
              ${PXT.state.destinations.map(d => `<option value="${d.id}" ${d.id == selectedDest ? 'selected' : ''}>${PXT.esc(d.name)} (${PXT.esc(d.stateOrUt)})</option>`).join('')}
            </select>
          </div>
          <div class="form-grid mb-2">
            <div class="form-group"><label>Start Date</label><input id="tp-start" type="date" class="form-control" value="${PXT.todayPlus(10)}" required></div>
            <div class="form-group"><label>End Date</label><input id="tp-end" type="date" class="form-control" value="${PXT.todayPlus(12)}" required></div>
            <div class="form-group"><label>Number of Tourists</label><input id="tp-num" type="number" min="1" max="50" value="2" class="form-control" required></div>
            <div class="form-group"><label>Optional Guide Estimate</label>
              <select id="tp-guide" class="form-control">
                <option value="">No guide</option>
                ${guides.map(g => `<option value="${g.id}">${PXT.esc(g.fullName)} (${PXT.inr(g.dailyRate)}/day)</option>`).join('')}
              </select>
            </div>
          </div>
          <div class="form-group mb-2">
            <label>Choose Attractions (leave all checked for auto-scheduling)</label>
            <div id="tp-attrs" class="card" style="padding:10px;max-height:150px;overflow-y:auto;background:var(--surface-alt);"></div>
          </div>
          <button type="submit" class="btn btn-accent btn-lg" style="width:100%;">Generate Itinerary &amp; Budget</button>
        </form>

        <div class="card" style="padding:20px;">
          <h3 class="mb-2">Your Saved Trips (${trips.length})</h3>
          ${trips.length ? trips.map(t => `
            <div class="card mb-2" style="background:var(--surface-alt);"><div class="card-body" style="padding:12px;">
              <div class="flex-between">
                <div><strong>${PXT.esc(t.title)}</strong><br><span class="xs muted">${PXT.esc(t.destination.name)} &middot; ${t.startDate} to ${t.endDate} &middot; ${t.numTourists} pax</span></div>
                <strong style="color:var(--primary);">${PXT.inr(t.totalEstimatedCost)}</strong>
              </div>
              <div class="flex flex-wrap mt-1" style="gap:6px;">
                <button class="btn btn-sm btn-primary" onclick="PXT.Tourist.openTrip(${t.id})">Open &amp; Edit</button>
                <a class="btn btn-sm btn-outline" href="/api/tourist/trips/${t.id}/pdf" target="_blank">Download PDF</a>
                <button class="btn btn-sm btn-danger" onclick="PXT.Tourist.deleteTrip(${t.id})">Delete</button>
              </div>
            </div></div>`).join('') : `<div class="empty-state">No trips saved yet.</div>`}
        </div>
      </div>
      <div id="trip-detail-area" class="mt-4"></div>`;

    PXT.Tourist.loadDestAttractionsForPlanner();
    if (trips.length) PXT.Tourist.openTrip(trips[0].id);
  },

  async loadDestAttractionsForPlanner() {
    const did = document.getElementById('tp-dest')?.value;
    if (!did) return;
    const list = await PXT.api('/api/public/attractions?destinationId=' + did);
    document.getElementById('tp-attrs').innerHTML = list.length
      ? list.map(a => `<label class="flex xs" style="margin-bottom:5px;cursor:pointer;">
          <input type="checkbox" class="tp-attr-cb" value="${a.id}" checked>
          <span><strong>${PXT.esc(a.name)}</strong> (${PXT.esc(a.recommendedSlot)}, ${Number(a.entryFee) > 0 ? PXT.inr(a.entryFee) : 'Free'})</span>
        </label>`).join('')
      : `<span class="xs muted">No attractions listed for this destination yet.</span>`;
  },

  async generateTrip() {
    const attractionIds = [...document.querySelectorAll('.tp-attr-cb:checked')].map(cb => Number(cb.value));
    const gid = document.getElementById('tp-guide').value;
    try {
      const res = await PXT.api('/api/tourist/trips/generate', {
        method: 'POST',
        body: {
          title: document.getElementById('tp-title').value,
          destinationId: Number(document.getElementById('tp-dest').value),
          startDate: document.getElementById('tp-start').value,
          endDate: document.getElementById('tp-end').value,
          numTourists: Number(document.getElementById('tp-num').value || 1),
          attractionIds,
          guideId: gid ? Number(gid) : null,
          guideRateType: 'FULL_DAY'
        }
      });
      PXT.toast('Itinerary generated and saved!', 'success');
      PXT.Tourist.tabPlanner(document.getElementById('tourist-content'));
      setTimeout(() => PXT.Tourist.openTrip(res.trip.id), 180);
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async deleteTrip(tripId) {
    if (!confirm('Delete this trip and its itinerary items?')) return;
    await PXT.api('/api/tourist/trips/' + tripId, { method: 'DELETE' });
    PXT.toast('Trip deleted.', 'success');
    PXT.Tourist.tabPlanner(document.getElementById('tourist-content'));
  },

  async openTrip(tripId) {
    PXT.state.currentTripId = tripId;
    const area = document.getElementById('trip-detail-area');
    if (!area) return;
    const data = await PXT.api('/api/tourist/trips/' + tripId);
    const t = data.trip;

    const byDay = {};
    data.items.forEach(it => { (byDay[it.dayNumber] = byDay[it.dayNumber] || []).push(it); });

    const settlements = data.splitSummary.settlements || [];

    area.innerHTML = `
      <div class="card" style="padding:24px;">
        <div class="flex-between mb-2">
          <div>
            <h2 class="serif" style="margin:0;">${PXT.esc(t.title)}</h2>
            <p class="small muted" style="margin:2px 0 0;">${PXT.esc(t.destination.name)}, ${PXT.esc(t.destination.stateOrUt)} &middot; ${t.startDate} to ${t.endDate} &middot; ${t.numTourists} tourist(s)</p>
          </div>
          <div class="flex flex-wrap">
            <button class="btn btn-sm btn-outline" onclick="PXT.Tourist.openAddItemModal(${t.id})">+ Add Activity</button>
            <a class="btn btn-sm btn-accent" href="/api/tourist/trips/${t.id}/pdf" target="_blank">⬇ Download PDF Itinerary</a>
          </div>
        </div>

        <div class="grid-4 mb-3">
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Stay</div><div class="kpi-val" style="font-size:1.2rem;">${PXT.inr(t.accommodationTotal)}</div></div>
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Food &amp; Transport</div><div class="kpi-val" style="font-size:1.2rem;">${PXT.inr(Number(t.foodTotal)+Number(t.transportTotal))}</div></div>
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Sightseeing &amp; Guide</div><div class="kpi-val" style="font-size:1.2rem;">${PXT.inr(Number(t.sightseeingTotal)+Number(t.guideTotal))}</div></div>
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Est. Total</div><div class="kpi-val" style="font-size:1.2rem;">${PXT.inr(t.totalEstimatedCost)}</div></div>
        </div>

        <h3 class="mb-1">Day-Wise Schedule (Editable)</h3>
        ${Object.keys(byDay).sort((a,b)=>a-b).map(day => {
          const items = byDay[day];
          return `
            <div class="day-block">
              <div class="day-head"><strong>Day ${day} · ${PXT.esc(items[0].dayTitle)}</strong><span class="xs">${items[0].dayDate || ''}</span></div>
              ${items.map(it => `
                <div class="day-item">
                  <div class="slot-label">${PXT.esc(it.timeSlot)}</div>
                  <div><strong>${PXT.esc(it.activityTitle)}</strong><br><span class="xs muted">${PXT.esc(it.activityNotes || '')}</span></div>
                  <div class="flex" style="gap:6px;">
                    <span class="badge">${PXT.inr(it.estimatedCost)}</span>
                    <button class="btn btn-sm btn-danger" onclick="PXT.Tourist.deleteItem(${t.id},${it.id})">&times;</button>
                  </div>
                </div>`).join('')}
            </div>`;
        }).join('')}

        <hr style="border:none;border-top:1px solid var(--border);margin:28px 0;">
        <h3>Group Expense Splitting</h3>
        <p class="small muted">Track shared trip bills locally and calculate who owes whom — zero online payment processing.</p>
        <div class="grid-2" style="align-items:start;">
          <form class="card" style="padding:16px;background:var(--surface-alt);" onsubmit="event.preventDefault(); PXT.Tourist.addExpense(${t.id});">
            <div class="form-grid mb-1">
              <div class="form-group"><label>Paid By</label><input id="ex-by" class="form-control" required placeholder="e.g. Ananya"></div>
              <div class="form-group"><label>Category</label><select id="ex-cat" class="form-control"><option>Accommodation</option><option>Food</option><option>Transport</option><option>Sightseeing</option><option>Guide Charge</option><option>Other</option></select></div>
              <div class="form-group"><label>Amount (₹)</label><input id="ex-amt" type="number" step="0.01" min="1" class="form-control" required></div>
              <div class="form-group"><label>Split Between (comma names)</label><input id="ex-split" class="form-control" required placeholder="Ananya, Priya, Vikram"></div>
            </div>
            <div class="form-group mb-2"><label>Description</label><input id="ex-desc" class="form-control" required placeholder="e.g. Shared cab to fort"></div>
            <button type="submit" class="btn btn-primary btn-sm">Add Shared Expense</button>
          </form>
          <div>
            <div class="card mb-2"><div class="card-body" style="padding:14px;">
              <div class="flex-between mb-1"><strong>Total Group Spend</strong><strong style="color:var(--primary);font-size:1.15rem;">${PXT.inr(data.splitSummary.totalSpent)}</strong></div>
              <div class="xs muted mb-1"><strong>Suggested Settlements:</strong></div>
              ${settlements.length ? settlements.map(s => `<div class="small" style="padding:4px 0;">• <strong>${PXT.esc(s.from)}</strong> pays <strong>${PXT.esc(s.to)}</strong> <strong style="color:var(--accent);">${PXT.inr(s.amount)}</strong></div>`).join('') : `<div class="xs muted">All settled!</div>`}
            </div></div>
            ${data.expenses.length ? `<div class="table-wrap"><table><thead><tr><th>Description</th><th>Paid By</th><th>Split</th><th>Amount</th><th></th></tr></thead><tbody>
              ${data.expenses.map(e => `<tr><td>${PXT.esc(e.description)}<br><span class="xs muted">${PXT.esc(e.category)}</span></td><td>${PXT.esc(e.paidByName)}</td><td class="xs">${PXT.esc(e.splitBetweenCsv)}</td><td><strong>${PXT.inr(e.amount)}</strong></td><td><button class="btn btn-sm btn-danger" onclick="PXT.Tourist.deleteExpense(${t.id},${e.id})">&times;</button></td></tr>`).join('')}
            </tbody></table></div>` : ''}
          </div>
        </div>
      </div>`;
    area.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  },

  openAddItemModal(tripId) {
    PXT.openModal('Add Itinerary Activity', `
      <form onsubmit="event.preventDefault(); PXT.Tourist.saveItem(${tripId});">
        <div class="form-grid mb-2">
          <div class="form-group"><label>Day Number</label><input id="ai-day" type="number" min="1" value="1" class="form-control" required></div>
          <div class="form-group"><label>Day Title</label><input id="ai-dtitle" class="form-control" value="Custom Sightseeing" required></div>
          <div class="form-group"><label>Time Slot</label><input id="ai-slot" class="form-control" value="Evening (06:30 PM)" required></div>
          <div class="form-group"><label>Est. Cost (₹)</label><input id="ai-cost" type="number" min="0" value="0" class="form-control"></div>
        </div>
        <div class="form-group mb-2"><label>Activity Title</label><input id="ai-title" class="form-control" required placeholder="e.g. Cultural puppet show & dinner"></div>
        <div class="form-group mb-2"><label>Notes</label><textarea id="ai-notes" class="form-control"></textarea></div>
        <button type="submit" class="btn btn-primary">Save Activity</button>
      </form>`);
  },

  async saveItem(tripId) {
    await PXT.api(`/api/tourist/trips/${tripId}/items`, {
      method: 'POST',
      body: {
        dayNumber: Number(document.getElementById('ai-day').value),
        dayTitle: document.getElementById('ai-dtitle').value,
        timeSlot: document.getElementById('ai-slot').value,
        activityTitle: document.getElementById('ai-title').value,
        activityNotes: document.getElementById('ai-notes').value,
        estimatedCost: Number(document.getElementById('ai-cost').value || 0),
        sortOrder: 9
      }
    });
    PXT.closeModal();
    PXT.toast('Activity added!', 'success');
    PXT.Tourist.openTrip(tripId);
  },

  async deleteItem(tripId, itemId) {
    await PXT.api(`/api/tourist/trips/${tripId}/items/${itemId}`, { method: 'DELETE' });
    PXT.Tourist.openTrip(tripId);
  },

  async addExpense(tripId) {
    try {
      await PXT.api(`/api/tourist/trips/${tripId}/expenses`, {
        method: 'POST',
        body: {
          paidByName: document.getElementById('ex-by').value,
          category: document.getElementById('ex-cat').value,
          amount: Number(document.getElementById('ex-amt').value),
          splitBetweenCsv: document.getElementById('ex-split').value,
          description: document.getElementById('ex-desc').value
        }
      });
      PXT.toast('Expense added & split recalculated!', 'success');
      PXT.Tourist.openTrip(tripId);
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async deleteExpense(tripId, exId) {
    await PXT.api(`/api/tourist/trips/${tripId}/expenses/${exId}`, { method: 'DELETE' });
    PXT.Tourist.openTrip(tripId);
  },

  async tabBookings(el) {
    const [bookings, reviews] = await Promise.all([
      PXT.api('/api/tourist/bookings'),
      PXT.api('/api/tourist/reviews')
    ]);
    const reviewedIds = new Set(reviews.map(r => r.booking.id));
    el.innerHTML = `
      <div class="notice mb-3"><span>ℹ️</span><span>Bookings coordinate schedules directly between tourists and guides. Confirm completion after the tour to unlock verified reviews. Zero online payments or commissions.</span></div>
      ${bookings.length ? `<div class="table-wrap"><table>
        <thead><tr><th>Ref</th><th>Destination &amp; Guide</th><th>Notes &amp; Replies</th><th>Dates</th><th>Rate (Est.)</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
          ${bookings.map(b => `<tr>
            <td><strong>${PXT.esc(b.bookingReference)}</strong></td>
            <td><strong>${PXT.esc(b.destination.name)}</strong><br><span class="xs muted">Guide: ${PXT.esc(b.guide.user.fullName)} &middot; ${b.groupSize} pax</span>
              ${(b.status==='ACCEPTED' || b.status==='COMPLETED')
                ? `<br><span class="badge badge-success" style="margin-top:4px;">📞 ${PXT.esc(b.guide.user.phone || 'Not provided')}</span>`
                : (b.status==='PENDING' ? `<br><span class="xs muted">Mobile shared after acceptance</span>` : '')}
            </td>
            <td class="xs" style="max-width:240px;">
              ${b.specialNotes ? `<div><strong>Your Note:</strong> ${PXT.esc(b.specialNotes)}</div>` : ''}
              ${b.guideResponseNote ? `<div style="margin-top:4px;padding:4px 7px;background:var(--primary-soft);border-radius:5px;color:var(--primary);"><strong>Guide Reply:</strong> ${PXT.esc(b.guideResponseNote)}</div>` : ''}
              ${(!b.specialNotes && !b.guideResponseNote) ? `<span class="muted">—</span>` : ''}
            </td>
            <td class="xs">${b.startDate}<br>to ${b.endDate}</td>
            <td>${PXT.inr(b.estimatedGuideCharge)}<br><span class="xs muted">${PXT.esc(b.rateType)}</span></td>
            <td><span class="badge ${PXT.badgeClass(b.status)}">${PXT.esc(b.status)}</span>
              ${b.status==='ACCEPTED' ? `<br><span class="xs muted">Tourist: ${b.touristConfirmedComplete?'✓':'…'} Guide: ${b.guideConfirmedComplete?'✓':'…'}</span>` : ''}
            </td>
            <td>
              <div class="flex flex-wrap" style="gap:4px;">
                ${(b.status==='PENDING' || b.status==='ACCEPTED') ? `<button class="btn btn-sm btn-danger" onclick="PXT.Tourist.cancelBooking(${b.id})">Cancel</button>` : ''}
                ${b.status==='ACCEPTED' && !b.touristConfirmedComplete ? `<button class="btn btn-sm btn-success" onclick="PXT.Tourist.confirmComplete(${b.id})">Confirm Complete</button>` : ''}
                ${b.status==='COMPLETED' && !reviewedIds.has(b.id) ? `<button class="btn btn-sm btn-accent" onclick="PXT.Tourist.openReviewModal(${b.id},'${PXT.esc(b.guide.user.fullName)}')">Write Review</button>` : ''}
                ${reviewedIds.has(b.id) ? `<span class="badge badge-success">Reviewed</span>` : ''}
              </div>
            </td>
          </tr>`).join('')}
        </tbody>
      </table></div>` : `<div class="empty-state">No bookings yet. <button class="btn btn-sm btn-primary" onclick="PXT.go('guides')">Find a Guide</button></div>`}`;
  },

  async cancelBooking(id) {
    if (!confirm('Cancel this booking request?')) return;
    await PXT.api(`/api/tourist/bookings/${id}/cancel`, { method: 'POST' });
    PXT.toast('Booking cancelled.', 'success');
    PXT.Tourist.loadTab();
  },

  async confirmComplete(id) {
    await PXT.api(`/api/tourist/bookings/${id}/confirm-complete`, { method: 'POST' });
    PXT.toast('Completion confirmed! Once both parties confirm, reviews unlock.', 'success');
    PXT.Tourist.loadTab();
  },

  openReviewModal(bookingId, guideName) {
    PXT.openModal('Review · ' + guideName, `
      <form onsubmit="event.preventDefault(); PXT.Tourist.submitReview(${bookingId});">
        <div class="form-group mb-2"><label>Rating</label>
          <select id="rv-rating" class="form-control"><option value="5">5 - Excellent</option><option value="4">4 - Very Good</option><option value="3">3 - Good</option><option value="2">2 - Fair</option><option value="1">1 - Poor</option></select>
        </div>
        <div class="form-group mb-2"><label>Your Review</label><textarea id="rv-comment" class="form-control" required minlength="5" placeholder="Share how the tour went..."></textarea></div>
        <button type="submit" class="btn btn-accent">Submit Verified Review</button>
      </form>`);
  },

  async submitReview(bookingId) {
    try {
      await PXT.api('/api/tourist/reviews', {
        method: 'POST',
        body: { bookingId, rating: Number(document.getElementById('rv-rating').value), comment: document.getElementById('rv-comment').value }
      });
      PXT.closeModal();
      PXT.toast('Thank you! Your review has been published.', 'success');
      PXT.Tourist.loadTab();
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async tabFavourites(el) {
    const favs = await PXT.api('/api/tourist/favourites');
    el.innerHTML = favs.length
      ? `<div class="grid-3">${favs.map(f => PXT.Public.destCardHtml(f.destination, true)).join('')}</div>`
      : `<div class="empty-state">No favourite destinations saved yet. <button class="btn btn-sm btn-primary" onclick="PXT.go('destinations')">Explore Destinations</button></div>`;
  },

  async toggleFavourite(destId, btn) {
    const saved = btn.textContent.includes('Saved');
    if (saved) {
      await PXT.api('/api/tourist/favourites/' + destId, { method: 'DELETE' });
      btn.textContent = '♡ Save';
      PXT.toast('Removed from favourites.');
    } else {
      await PXT.api('/api/tourist/favourites/' + destId, { method: 'POST' });
      btn.textContent = '♥ Saved';
      PXT.toast('Saved to favourites!', 'success');
    }
  },

  async tabComplaints(el) {
    const list = await PXT.api('/api/common/complaints/mine');
    el.innerHTML = `
      <div class="grid-2" style="align-items:start;">
        <form class="card" style="padding:20px;" onsubmit="event.preventDefault(); PXT.Tourist.submitComplaint();">
          <h3 class="mb-2">Submit Feedback or Complaint</h3>
          <div class="form-group mb-2"><label>Subject</label><input id="cp-sub" class="form-control" required></div>
          <div class="form-group mb-2"><label>Description</label><textarea id="cp-desc" class="form-control" required minlength="10"></textarea></div>
          <button type="submit" class="btn btn-primary">Submit Ticket</button>
        </form>
        <div class="card" style="padding:20px;">
          <h3 class="mb-2">My Tickets (${list.length})</h3>
          ${list.length ? list.map(c => `
            <div class="card mb-2" style="background:var(--surface-alt);"><div class="card-body" style="padding:12px;">
              <div class="flex-between"><strong>${PXT.esc(c.subject)}</strong><span class="badge ${PXT.badgeClass(c.status)}">${PXT.esc(c.status)}</span></div>
              <p class="small muted mt-1">${PXT.esc(c.description)}</p>
              ${c.adminResolution ? `<p class="xs"><strong>Admin Resolution:</strong> ${PXT.esc(c.adminResolution)}</p>` : ''}
            </div></div>`).join('') : `<p class="small muted">No tickets submitted.</p>`}
        </div>
      </div>`;
  },

  async submitComplaint() {
    try {
      await PXT.api('/api/common/complaints', {
        method: 'POST',
        body: { subject: document.getElementById('cp-sub').value, description: document.getElementById('cp-desc').value }
      });
      PXT.toast('Complaint submitted to Admin team.', 'success');
      PXT.Tourist.loadTab();
    } catch (e) { PXT.toast(e.message, 'error'); }
  }
};
