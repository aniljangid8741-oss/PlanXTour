/* =====================================================================
   PlanXTour Public Portal Views:
   Home, Explore Destinations, Search Attractions, Find Guides, Map,
   Budget Calculator, Login, Tourist & Guide Registration
   ===================================================================== */

PXT.Public = {

  async renderHome(root) {
    let stats = { states: 28, unionTerritories: 8, destinations: 76, attractions: 200, approvedGuides: 4, quizzesAvailable: 8 };
    let featured = [];
    let guides = [];
    try {
      [stats, featured, guides] = await Promise.all([
        PXT.api('/api/public/stats'),
        PXT.api('/api/public/destinations'),
        PXT.api('/api/public/guides')
      ]);
    } catch (e) { PXT.toast(e.message, 'error'); }

    const pickNames = ['Jaipur', 'Alleppey (Alappuzha)', 'Leh & Pangong', 'Varanasi', 'North Goa', 'Hampi'];
    const showcase = pickNames.map(n => featured.find(d => d.name === n)).filter(Boolean);
    const displayDests = showcase.length >= 6 ? showcase : featured.slice(0, 6);

    root.innerHTML = `
      <section class="hero">
        <div class="container">
          <div class="hero-content">
            <span class="hero-kicker">All 28 States &amp; 8 Union Territories</span>
            <h1>Plan smarter journeys across India with verified local guides.</h1>
            <p>Discover iconic destinations, build day-wise itineraries, estimate trip budgets, split group expenses, and connect directly with verified local guides across India.</p>
            <div class="hero-ctas">
              <button class="btn btn-accent btn-lg" onclick="PXT.go('destinations')">Explore Destinations</button>
              <button class="btn btn-outline btn-lg" style="background:rgba(255,255,255,0.14);color:#fff;border-color:rgba(255,255,255,0.45);" onclick="PXT.go('guides')">Find a Local Guide</button>
              <button class="btn btn-outline btn-lg" style="background:rgba(255,255,255,0.14);color:#fff;border-color:rgba(255,255,255,0.45);" onclick="PXT.go('budget')">Budget Calculator</button>
            </div>
          </div>
        </div>
      </section>

      <div class="hero-stats-bar">
        <div class="container">
          <div class="stats-strip">
            <div class="stat-mini"><div class="num">${stats.states}</div><div class="lbl">Indian States</div></div>
            <div class="stat-mini"><div class="num">${stats.unionTerritories}</div><div class="lbl">Union Territories</div></div>
            <div class="stat-mini"><div class="num">${stats.destinations}</div><div class="lbl">Curated Destinations</div></div>
            <div class="stat-mini"><div class="num">${stats.attractions}</div><div class="lbl">Local Attractions</div></div>
            <div class="stat-mini"><div class="num">${stats.approvedGuides}</div><div class="lbl">Verified Guides</div></div>
            <div class="stat-mini"><div class="num">0%</div><div class="lbl">Platform Commission</div></div>
          </div>
        </div>
      </div>

      <section class="section">
        <div class="container">
          <div class="flex-between section-header">
            <div>
              <h2>Iconic Destinations</h2>
              <p>Handpicked destinations across India's states and union territories.</p>
            </div>
            <button class="btn btn-outline" onclick="PXT.go('destinations')">View all ${stats.destinations} destinations &rarr;</button>
          </div>
          <div class="grid-3">
            ${displayDests.map(d => PXT.Public.destCardHtml(d)).join('')}
          </div>
        </div>
      </section>

      <section class="section" style="background:var(--surface-alt); border-top:1px solid var(--border); border-bottom:1px solid var(--border);">
        <div class="container">
          <div class="flex-between section-header">
            <div>
              <h2>Featured Verified Guides</h2>
              <p>Every guide passes a destination-specific quiz (≥80%) and identity review before appearing publicly. Charges shown are indicative for direct coordination.</p>
            </div>
            <button class="btn btn-outline" onclick="PXT.go('guides')">Browse all guides &rarr;</button>
          </div>
          <div class="grid-2">
            ${guides.slice(0, 4).map(g => PXT.Public.guideCardHtml(g)).join('')}
          </div>
        </div>
      </section>

      <section class="section">
        <div class="container">
          <div class="section-header" style="text-align:center; max-width:680px; margin:0 auto 28px;">
            <h2>Everything you need to plan a better trip</h2>
            <p>Plan confidently from destination discovery to day-by-day schedules and guide coordination.</p>
          </div>
          <div class="grid-3">
            <div class="card"><div class="card-body">
              <div class="badge badge-primary mb-1">Trip Planning</div>
              <div class="card-title">Day-wise Itineraries &amp; PDF Export</div>
              <p class="small muted">Pick your dates and attractions to build an editable day-wise itinerary and download it as a formatted PDF for easy travel reference.</p>
            </div></div>
            <div class="card"><div class="card-body">
              <div class="badge badge-accent mb-1">Direct Coordination</div>
              <div class="card-title">Zero-Commission Guide Booking</div>
              <p class="small muted">Send booking requests with automatic double-booking prevention. Contact numbers are shared after acceptance, with mutual confirmation before reviews.</p>
            </div></div>
            <div class="card"><div class="card-body">
              <div class="badge badge-success mb-1">Interactive Maps</div>
              <div class="card-title">Explore Places &amp; Guide Areas</div>
              <p class="small muted">View attraction pins and approximate city-level guide service zones on OpenStreetMap while keeping private guide locations protected.</p>
            </div></div>
          </div>
        </div>
      </section>`;
  },

  destCardHtml(d, isFav = false) {
    return `
      <article class="card card-hover">
        <img class="card-img" src="${PXT.esc(d.imageUrl || '/images/nature.jpg')}" alt="${PXT.esc(d.name)}" loading="lazy">
        <div class="card-body">
          <div class="flex-between mb-1">
            <span class="badge badge-primary">${PXT.esc(d.category)}</span>
            <span class="badge">${PXT.esc(d.regionType === 'UT' ? 'UT' : 'State')}</span>
          </div>
          <div class="card-title">${PXT.esc(d.name)}</div>
          <div class="card-sub">${PXT.esc(d.city)}, ${PXT.esc(d.stateOrUt)} &middot; Best: ${PXT.esc(d.bestSeason)}</div>
          <p class="small muted" style="display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;">${PXT.esc(d.description)}</p>
        </div>
        <div class="card-footer">
          <div><span class="xs muted">Est. / day</span><br><strong style="color:var(--primary);">${PXT.inr(d.estimatedDailyBudget)}</strong></div>
          <div class="flex" style="gap:6px;">
            ${PXT.state.user && PXT.state.user.role === 'ROLE_TOURIST'
              ? `<button class="btn btn-sm btn-outline" onclick="PXT.Tourist.toggleFavourite(${d.id}, this)" title="Save favourite">${isFav ? '♥ Saved' : '♡ Save'}</button>`
              : ''}
            <button class="btn btn-sm btn-primary" onclick="PXT.Public.openDestination(${d.id})">Details</button>
          </div>
        </div>
      </article>`;
  },

  guideCardHtml(g) {
    return `
      <article class="card card-hover">
        <div class="card-body">
          <div class="flex" style="align-items:flex-start; gap:14px;">
            ${PXT.avatarHtml(g)}
            <div style="flex:1; min-width:0;">
              <div class="flex-between">
                <div class="card-title" style="margin:0;">${PXT.esc(g.fullName)}</div>
                <span class="badge badge-success">★ ${Number(g.averageRating || 0).toFixed(1)} (${g.totalReviews})</span>
              </div>
              <div class="card-sub" style="margin-bottom:6px;">${PXT.esc(g.serviceCity || 'India')} &middot; ${g.experienceYears} yrs exp &middot; ${g.completedTours} tours</div>
              <p class="small muted" style="margin-bottom:8px;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;">${PXT.esc(g.bio || 'Verified local tour guide ready to coordinate custom walks.')}</p>
              <div class="tags">
                ${g.destinations.slice(0, 3).map(d => `<span class="badge badge-primary">${PXT.esc(d)}</span>`).join('')}
                ${g.languages.slice(0, 3).map(l => `<span class="badge">${PXT.esc(l)}</span>`).join('')}
              </div>
            </div>
          </div>
        </div>
        <div class="card-footer">
          <div class="small">
            <strong>${PXT.inr(g.dailyRate)}</strong>/day &middot;
            <span class="muted">${PXT.inr(g.halfDayRate)} half &middot; ${PXT.inr(g.hourlyRate)}/hr</span>
          </div>
          <button class="btn btn-sm btn-primary" onclick="PXT.Public.openGuide(${g.id})">View &amp; Book</button>
        </div>
      </article>`;
  },

  async renderDestinations(root) {
    await PXT.loadFacets();
    root.innerHTML = `
      <div class="page-header"><div class="container">
        <h1>Explore Destinations Across India</h1>
        <p class="muted">Browse all 28 Indian states and 8 Union Territories with locally stored attraction data and daily budgets.</p>
      </div></div>
      <div class="container section" style="padding-top:24px;">
        <form class="filter-bar" id="dest-filter-form" onsubmit="event.preventDefault(); PXT.Public.loadDestinationList();">
          <div class="form-group"><label for="df-q">Search</label><input id="df-q" class="form-control" placeholder="City, state, destination..."></div>
          <div class="form-group"><label for="df-state">State / UT</label>
            <select id="df-state" class="form-control"><option value="">All States &amp; UTs</option>
              ${PXT.state.facets.states.map(s => `<option value="${PXT.esc(s)}">${PXT.esc(s)}</option>`).join('')}
            </select>
          </div>
          <div class="form-group"><label for="df-cat">Category</label>
            <select id="df-cat" class="form-control"><option value="">All Categories</option>
              ${PXT.state.facets.categories.map(c => `<option value="${PXT.esc(c)}">${PXT.esc(c)}</option>`).join('')}
            </select>
          </div>
          <div class="form-group"><label for="df-type">Region Type</label>
            <select id="df-type" class="form-control"><option value="">States &amp; UTs</option><option value="STATE">States (28)</option><option value="UT">Union Territories (8)</option></select>
          </div>
          <div class="form-group"><label for="df-budget">Max Daily Budget (₹)</label><input id="df-budget" type="number" class="form-control" placeholder="e.g. 2500"></div>
          <button type="submit" class="btn btn-primary">Apply Filters</button>
        </form>
        <div id="dest-results-count" class="small muted mb-2"></div>
        <div id="dest-grid" class="grid-3"></div>
      </div>`;
    PXT.Public.loadDestinationList();
  },

  async loadDestinationList() {
    const params = new URLSearchParams();
    const q = document.getElementById('df-q')?.value;
    const st = document.getElementById('df-state')?.value;
    const cat = document.getElementById('df-cat')?.value;
    const rt = document.getElementById('df-type')?.value;
    const mb = document.getElementById('df-budget')?.value;
    if (q) params.set('q', q);
    if (st) params.set('state', st);
    if (cat) params.set('category', cat);
    if (rt) params.set('regionType', rt);
    if (mb) params.set('maxBudget', mb);

    const list = await PXT.api('/api/public/destinations?' + params.toString());
    document.getElementById('dest-results-count').textContent = `Showing ${list.length} destination(s)`;
    const grid = document.getElementById('dest-grid');
    if (!list.length) {
      grid.innerHTML = `<div class="empty-state" style="grid-column:1/-1;">No destinations match your filters. Try clearing one filter.</div>`;
      return;
    }
    let favIds = new Set();
    if (PXT.state.user && PXT.state.user.role === 'ROLE_TOURIST') {
      try {
        const favs = await PXT.api('/api/tourist/favourites');
        favIds = new Set(favs.map(f => f.destination.id));
      } catch (_) {}
    }
    grid.innerHTML = list.map(d => PXT.Public.destCardHtml(d, favIds.has(d.id))).join('');
  },

  async openDestination(id) {
    try {
      const data = await PXT.api('/api/public/destinations/' + id);
      const d = data.destination;
      const body = `
        <img src="${PXT.esc(d.imageUrl || '/images/nature.jpg')}" style="width:100%;height:220px;object-fit:cover;border-radius:10px;margin-bottom:16px;">
        <div class="flex-between mb-1">
          <div class="tags" style="margin:0;">
            <span class="badge badge-primary">${PXT.esc(d.category)}</span>
            <span class="badge">${PXT.esc(d.stateOrUt)} (${PXT.esc(d.regionType)})</span>
            <span class="badge badge-warning">Best: ${PXT.esc(d.bestSeason)}</span>
            ${data.hasQuiz ? '<span class="badge badge-success">Guide Quiz Available</span>' : ''}
          </div>
          <span class="xs muted">Coords: ${d.latitude.toFixed(4)}, ${d.longitude.toFixed(4)}</span>
        </div>
        <p>${PXT.esc(d.description)}</p>
        <div class="grid-4 mb-3">
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Stay / Day</div><div class="kpi-val" style="font-size:1.25rem;">${PXT.inr(d.accommodationPerDay)}</div></div>
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Food / Day</div><div class="kpi-val" style="font-size:1.25rem;">${PXT.inr(d.foodPerDay)}</div></div>
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Transport</div><div class="kpi-val" style="font-size:1.25rem;">${PXT.inr(d.transportPerDay)}</div></div>
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Sightseeing</div><div class="kpi-val" style="font-size:1.25rem;">${PXT.inr(d.sightseeingPerDay)}</div></div>
        </div>
        <h4>Key Attractions (${data.attractions.length})</h4>
        <div class="mb-3">
          ${data.attractions.map(a => `
            <div class="card mb-1"><div class="card-body" style="padding:12px;">
              <div class="flex-between">
                <strong>${PXT.esc(a.name)}</strong>
                <span class="badge">${PXT.esc(a.recommendedSlot)} &middot; ${a.visitDurationHours} hrs &middot; ${Number(a.entryFee) > 0 ? PXT.inr(a.entryFee) : 'Free'}</span>
              </div>
              <p class="small muted" style="margin:4px 0 0;">${PXT.esc(a.description)}</p>
            </div></div>`).join('')}
        </div>
        <h4>Verified Guides Here (${data.guides.length})</h4>
        ${data.guides.length
          ? `<div class="grid-2 mb-3">${data.guides.map(g => `
              <div class="card"><div class="card-body" style="padding:12px;">
                <div class="flex">${PXT.avatarHtml(g)}
                  <div><strong>${PXT.esc(g.fullName)}</strong><br><span class="xs muted">★ ${Number(g.averageRating).toFixed(1)} &middot; ${PXT.inr(g.dailyRate)}/day</span></div>
                </div>
                <button class="btn btn-sm btn-primary mt-1" onclick="PXT.Public.openGuide(${g.id})">View &amp; Request Booking</button>
              </div></div>`).join('')}</div>`
          : `<p class="small muted mb-3">No verified guides assigned to this destination yet.</p>`}
        <div class="flex flex-wrap">
          <button class="btn btn-accent" onclick="PXT.closeModal(); PXT.go('budget', {destId:${d.id}})">Estimate Budget</button>
          <button class="btn btn-primary" onclick="PXT.closeModal(); PXT.go('map', {destId:${d.id}})">View on Map</button>
          ${PXT.state.user && PXT.state.user.role === 'ROLE_TOURIST'
            ? `<button class="btn btn-outline" onclick="PXT.closeModal(); PXT.go('tourist', {tab:'planner', destId:${d.id}})">Build Itinerary</button>`
            : `<button class="btn btn-outline" onclick="PXT.closeModal(); PXT.go('login')">Login to Plan Trip</button>`}
        </div>`;
      PXT.openModal(d.name, body);
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async renderAttractions(root) {
    root.innerHTML = `
      <div class="page-header"><div class="container">
        <h1>Search Attractions</h1>
        <p class="muted">Find monuments, beaches, lakes, temples, sanctuaries, and viewpoints stored locally.</p>
      </div></div>
      <div class="container section" style="padding-top:24px;">
        <form class="filter-bar" onsubmit="event.preventDefault(); PXT.Public.loadAttractions();">
          <div class="form-group"><label for="af-q">Keyword</label><input id="af-q" class="form-control" placeholder="Fort, lake, temple, cave..."></div>
          <div class="form-group"><label for="af-cat">Category</label>
            <select id="af-cat" class="form-control">
              <option value="">All Categories</option>
              <option>Heritage</option><option>Nature</option><option>Spiritual</option>
              <option>Beach</option><option>Mountain</option><option>Wildlife</option><option>Adventure</option>
            </select>
          </div>
          <button type="submit" class="btn btn-primary">Search</button>
        </form>
        <div id="attr-count" class="small muted mb-2"></div>
        <div id="attr-grid" class="grid-3"></div>
      </div>`;
    PXT.Public.loadAttractions();
  },

  async loadAttractions() {
    const params = new URLSearchParams();
    const q = document.getElementById('af-q')?.value;
    const c = document.getElementById('af-cat')?.value;
    if (q) params.set('q', q);
    if (c) params.set('category', c);
    const list = await PXT.api('/api/public/attractions?' + params.toString());
    document.getElementById('attr-count').textContent = `Found ${list.length} attraction(s)`;
    document.getElementById('attr-grid').innerHTML = list.length ? list.map(a => `
      <div class="card card-hover"><div class="card-body">
        <div class="flex-between mb-1"><span class="badge badge-primary">${PXT.esc(a.category)}</span><span class="badge">${PXT.esc(a.recommendedSlot)}</span></div>
        <div class="card-title">${PXT.esc(a.name)}</div>
        <div class="card-sub">${PXT.esc(a.destination.name)}, ${PXT.esc(a.destination.stateOrUt)}</div>
        <p class="small muted">${PXT.esc(a.description)}</p>
      </div>
      <div class="card-footer">
        <span class="xs muted">${a.visitDurationHours} hrs &middot; ${Number(a.entryFee) > 0 ? 'Entry ' + PXT.inr(a.entryFee) : 'Free Entry'}</span>
        <button class="btn btn-sm btn-outline" onclick="PXT.Public.openDestination(${a.destination.id})">Destination</button>
      </div></div>`).join('') : `<div class="empty-state" style="grid-column:1/-1;">No matching attractions found.</div>`;
  },

  async renderGuides(root) {
    await PXT.loadDestinations();
    root.innerHTML = `
      <div class="page-header"><div class="container">
        <h1>Find Verified Local Guides</h1>
        <p class="muted">Filter by destination, language, specialization, rating, or indicative daily charge. Charges are for coordination only — 0% platform commission.</p>
      </div></div>
      <div class="container section" style="padding-top:24px;">
        <form class="filter-bar" onsubmit="event.preventDefault(); PXT.Public.loadGuidesList();">
          <div class="form-group"><label for="gf-q">Name / City</label><input id="gf-q" class="form-control" placeholder="e.g. Jaipur, Arjun..."></div>
          <div class="form-group"><label for="gf-dest">Destination</label>
            <select id="gf-dest" class="form-control"><option value="">Any Destination</option>
              ${PXT.state.destinations.map(d => `<option value="${d.id}">${PXT.esc(d.name)} (${PXT.esc(d.stateOrUt)})</option>`).join('')}
            </select>
          </div>
          <div class="form-group"><label for="gf-lang">Language</label><input id="gf-lang" class="form-control" placeholder="English, Hindi, French..."></div>
          <div class="form-group"><label for="gf-spec">Specialization</label><input id="gf-spec" class="form-control" placeholder="Heritage, Food, Trekking..."></div>
          <div class="form-group"><label for="gf-price">Max Daily Rate (₹)</label><input id="gf-price" type="number" class="form-control" placeholder="e.g. 2500"></div>
          <div class="form-group"><label for="gf-rating">Min Rating</label>
            <select id="gf-rating" class="form-control"><option value="">Any</option><option value="4">4.0+</option><option value="4.5">4.5+</option><option value="4.8">4.8+</option></select>
          </div>
          <button type="submit" class="btn btn-primary">Filter Guides</button>
        </form>
        <div id="guides-grid" class="grid-2"></div>
      </div>`;
    PXT.Public.loadGuidesList();
  },

  async loadGuidesList() {
    const p = new URLSearchParams();
    ['gf-q:q', 'gf-dest:destinationId', 'gf-lang:language', 'gf-spec:specialization', 'gf-price:maxDailyRate', 'gf-rating:minRating'].forEach(pair => {
      const [id, key] = pair.split(':');
      const v = document.getElementById(id)?.value;
      if (v) p.set(key, v);
    });
    const list = await PXT.api('/api/public/guides?' + p.toString());
    document.getElementById('guides-grid').innerHTML = list.length
      ? list.map(g => PXT.Public.guideCardHtml(g)).join('')
      : `<div class="empty-state" style="grid-column:1/-1;">No approved guides match those filters right now.</div>`;
  },

  async openGuide(id) {
    try {
      const data = await PXT.api('/api/public/guides/' + id);
      const g = data.guide;
      const isTourist = PXT.state.user && PXT.state.user.role === 'ROLE_TOURIST';
      const body = `
        <div class="flex mb-3" style="align-items:flex-start; gap:16px;">
          ${PXT.avatarHtml(g, true)}
          <div style="flex:1;">
            <div class="flex-between">
              <h3 style="margin:0;">${PXT.esc(g.fullName)}</h3>
              <span class="badge badge-success">★ ${Number(g.averageRating).toFixed(1)} (${g.totalReviews} reviews)</span>
            </div>
            <div class="small muted">${PXT.esc(g.serviceCity || 'India')} &middot; ${g.experienceYears} years experience &middot; ${g.completedTours} completed tours</div>
            <div class="tags">
              <span class="badge badge-success">✓ Identity Verified</span>
              <span class="badge badge-primary">✓ Quiz Certified (≥80%)</span>
              ${g.languages.map(l => `<span class="badge">${PXT.esc(l)}</span>`).join('')}
            </div>
          </div>
        </div>
        <p>${PXT.esc(g.bio || '')}</p>
        <div class="grid-3 mb-2">
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Full Day</div><div class="kpi-val" style="font-size:1.3rem;">${PXT.inr(g.dailyRate)}</div></div>
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Half Day</div><div class="kpi-val" style="font-size:1.3rem;">${PXT.inr(g.halfDayRate)}</div></div>
          <div class="kpi-card" style="padding:12px;"><div class="kpi-label">Hourly</div><div class="kpi-val" style="font-size:1.3rem;">${PXT.inr(g.hourlyRate)}</div></div>
        </div>
        <div class="notice mb-3"><span>ℹ️</span><span><strong>Direct Coordination Only:</strong> PlanXTour does not collect payments or deduct commission. Charges are indicative and settled directly offline.</span></div>

        <h4 class="mb-1">Check Availability &amp; Send Booking Request</h4>
        <form id="booking-req-form" class="card" style="padding:16px; background:var(--surface-alt);">
          <div class="form-grid">
            <div class="form-group"><label>Destination</label>
              <select id="bk-dest" class="form-control">
                ${g.destinationIds.map((did, idx) => `<option value="${did}">${PXT.esc(g.destinations[idx])}</option>`).join('')}
              </select>
            </div>
            <div class="form-group"><label>Rate Type</label>
              <select id="bk-rate" class="form-control"><option value="FULL_DAY">Full Day (${PXT.inr(g.dailyRate)}/day)</option><option value="HALF_DAY">Half Day (${PXT.inr(g.halfDayRate)}/day)</option><option value="HOURLY">Hourly (${PXT.inr(g.hourlyRate)}/hr)</option></select>
            </div>
            <div class="form-group"><label>Start Date</label><input id="bk-start" type="date" class="form-control" value="${PXT.todayPlus(5)}" required></div>
            <div class="form-group"><label>End Date</label><input id="bk-end" type="date" class="form-control" value="${PXT.todayPlus(6)}" required></div>
            <div class="form-group"><label>Group Size</label><input id="bk-size" type="number" min="1" max="50" class="form-control" value="2" required></div>
            <div class="form-group"><label>Hours (if Hourly)</label><input id="bk-hrs" type="number" min="1" max="12" class="form-control" value="4"></div>
          </div>
          <div class="form-group mt-1"><label>Notes for Guide</label><textarea id="bk-notes" class="form-control" placeholder="Share preferred starting time, interests, accessibility needs..."></textarea></div>
          <div id="avail-feedback" class="small mt-1"></div>
          <div class="flex flex-wrap mt-2">
            <button type="button" class="btn btn-outline" onclick="PXT.Public.checkGuideAvail(${g.id})">Check Availability</button>
            ${isTourist
              ? `<button type="button" class="btn btn-accent" onclick="PXT.Public.submitBooking(${g.id})">Send Booking Request</button>`
              : `<button type="button" class="btn btn-primary" onclick="PXT.closeModal(); PXT.go('login')">Login as Tourist to Book</button>`}
          </div>
        </form>

        ${data.unavailableDates.length ? `<p class="xs muted mt-2"><strong>Guide Blocked Dates:</strong> ${data.unavailableDates.join(', ')}</p>` : ''}
        ${data.bookedRanges.length ? `<p class="xs muted"><strong>Already Booked Ranges:</strong> ${data.bookedRanges.map(r => `${r.startDate} to ${r.endDate} (${r.status})`).join(' · ')}</p>` : ''}

        <h4 class="mt-3 mb-1">Traveler Reviews (${data.reviews.length})</h4>
        ${data.reviews.length ? data.reviews.map(r => `
          <div class="card mb-1"><div class="card-body" style="padding:12px;">
            <div class="flex-between"><strong>${PXT.esc(r.tourist.fullName)}</strong><span class="badge badge-warning">${'★'.repeat(r.rating)}</span></div>
            <p class="small muted" style="margin:4px 0 0;">${PXT.esc(r.comment)}</p>
          </div></div>`).join('') : `<p class="small muted">No reviews yet. Reviews can be submitted only after a completed booking.</p>`}`;
      PXT.openModal('Guide Profile · ' + g.fullName, body);
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async checkGuideAvail(guideId) {
    const startDate = document.getElementById('bk-start').value;
    const endDate = document.getElementById('bk-end').value;
    try {
      const res = await PXT.api(`/api/public/guides/${guideId}/availability?startDate=${startDate}&endDate=${endDate}`);
      const el = document.getElementById('avail-feedback');
      el.innerHTML = res.available
        ? `<span class="badge badge-success">✓ ${PXT.esc(res.reason)}</span>`
        : `<span class="badge badge-danger">✕ ${PXT.esc(res.reason)}</span>`;
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async submitBooking(guideId) {
    try {
      const res = await PXT.api('/api/tourist/bookings', {
        method: 'POST',
        body: {
          guideId,
          destinationId: Number(document.getElementById('bk-dest').value),
          startDate: document.getElementById('bk-start').value,
          endDate: document.getElementById('bk-end').value,
          rateType: document.getElementById('bk-rate').value,
          hoursRequested: Number(document.getElementById('bk-hrs').value || 4),
          groupSize: Number(document.getElementById('bk-size').value || 1),
          specialNotes: document.getElementById('bk-notes').value
        }
      });
      PXT.toast(`Booking request ${res.bookingReference} sent!`, 'success');
      PXT.closeModal();
      PXT.go('tourist', { tab: 'bookings' });
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async renderMap(root, params = {}) {
    await PXT.loadDestinations();
    root.innerHTML = `
      <div class="page-header"><div class="container">
        <h1>Interactive Destination &amp; Guide Area Map</h1>
        <p class="muted">Explore destinations, attractions, and city-level guide service areas. Private live guide locations are never exposed.</p>
      </div></div>
      <div class="container section" style="padding-top:24px;">
        <div class="filter-bar" style="grid-template-columns: 2fr 1fr 1fr auto;">
          <div class="form-group"><label for="map-dest">Focus Destination</label>
            <select id="map-dest" class="form-control">
              <option value="">All India Overview</option>
              ${PXT.state.destinations.map(d => `<option value="${d.id}" ${params.destId == d.id ? 'selected' : ''}>${PXT.esc(d.name)} — ${PXT.esc(d.stateOrUt)}</option>`).join('')}
            </select>
          </div>
          <div class="form-group"><label>Legend</label>
            <div class="small muted">● Teal: Destination &middot; ▲ Pin: Attraction &middot; ◯ Dashed: Guide Area</div>
          </div>
          <div class="form-group"><label>Privacy</label>
            <div class="xs muted">City-level guide service radius only.</div>
          </div>
          <button class="btn btn-primary" onclick="PXT.Public.loadMapData()">Update Map</button>
        </div>
        <div class="map-box">
          <div id="pxt-map" style="height:100%; width:100%;"></div>
          <div class="map-offline-banner">Map data &copy; OpenStreetMap contributors</div>
        </div>
      </div>`;
    PXT.Public.loadMapData();
  },

  async loadMapData() {
    const destId = document.getElementById('map-dest')?.value;
    const qs = destId ? `?destinationId=${destId}` : '';
    const data = await PXT.api('/api/public/map-data' + qs);

    if (PXT.state.activeMap) {
      PXT.state.activeMap.remove();
      PXT.state.activeMap = null;
    }

    const center = destId && data.destinations.length
      ? [data.destinations[0].latitude, data.destinations[0].longitude]
      : [22.9734, 78.6569];
    const zoom = destId ? 11 : 5;
    const map = PXT.initLeafletMap('pxt-map', center, zoom);
    PXT.state.activeMap = map;
    if (!map) return;

    // Guide approximate service areas (privacy-safe circles!)
    data.guideAreas.forEach(g => {
      const circle = L.circle([g.baseLatitude, g.baseLongitude], {
        radius: (g.serviceRadiusKm || 20) * 1000,
        color: '#0f4c4c',
        weight: 2,
        dashArray: '5,5',
        fillColor: '#0f4c4c',
        fillOpacity: 0.08
      }).addTo(map);
      circle.bindPopup(`
        <div style="min-width:190px;">
          <strong>${PXT.esc(g.fullName)}</strong><br>
          <span style="font-size:12px;color:#555;">Service Area: ${PXT.esc(g.serviceCity || '')} (~${g.serviceRadiusKm} km)</span><br>
          <span style="font-size:12px;">★ ${Number(g.averageRating).toFixed(1)} &middot; ${PXT.inr(g.dailyRate)}/day</span><br>
          <button onclick="PXT.Public.openGuide(${g.id})" style="margin-top:6px;padding:4px 10px;background:#0f4c4c;color:#fff;border:none;border-radius:4px;cursor:pointer;">View Profile</button>
        </div>`);
    });

    // Destinations
    data.destinations.forEach(d => {
      L.circleMarker([d.latitude, d.longitude], {
        radius: 7, fillColor: '#0f4c4c', color: '#fff', weight: 2, fillOpacity: 0.92
      }).addTo(map).bindPopup(`
        <strong>${PXT.esc(d.name)}</strong><br>
        <span style="font-size:12px;">${PXT.esc(d.stateOrUt)} &middot; ${PXT.inr(d.estimatedDailyBudget)}/day</span><br>
        <button onclick="PXT.Public.openDestination(${d.id})" style="margin-top:6px;padding:4px 10px;background:#c95b2b;color:#fff;border:none;border-radius:4px;cursor:pointer;">Explore</button>`);
    });

    // Attractions (when focused or zoomed)
    if (destId) {
      data.attractions.forEach(a => {
        L.marker([a.latitude, a.longitude]).addTo(map).bindPopup(`
          <strong>${PXT.esc(a.name)}</strong><br>
          <span style="font-size:12px;">${PXT.esc(a.category)} &middot; ${PXT.esc(a.recommendedSlot)}</span><br>
          <span style="font-size:12px;">Entry: ${Number(a.entryFee) > 0 ? PXT.inr(a.entryFee) : 'Free'}</span>`);
      });
    }
  },

  async renderBudget(root, params = {}) {
    await PXT.loadDestinations();
    const guides = await PXT.api('/api/public/guides');
    root.innerHTML = `
      <div class="page-header"><div class="container">
        <h1>Trip Budget Calculator</h1>
        <p class="muted">Estimate accommodation, food, local transport, sightseeing, and optional guide charges using local destination averages.</p>
      </div></div>
      <div class="container section" style="padding-top:24px;">
        <div class="grid-2" style="align-items:start;">
          <form class="card" style="padding:22px;" onsubmit="event.preventDefault(); PXT.Public.runBudget();">
            <h3 class="mb-2">Trip Parameters</h3>
            <div class="form-group mb-2"><label>Destination</label>
              <select id="bc-dest" class="form-control">
                ${PXT.state.destinations.map(d => `<option value="${d.id}" ${params.destId == d.id ? 'selected' : ''}>${PXT.esc(d.name)} (${PXT.esc(d.stateOrUt)}) — ${PXT.inr(d.estimatedDailyBudget)}/day</option>`).join('')}
              </select>
            </div>
            <div class="form-grid mb-2">
              <div class="form-group"><label>Number of Days</label><input id="bc-days" type="number" min="1" max="60" value="3" class="form-control" required></div>
              <div class="form-group"><label>Number of Tourists</label><input id="bc-tourists" type="number" min="1" max="50" value="2" class="form-control" required></div>
            </div>
            <div class="form-grid mb-2">
              <div class="form-group"><label>Include Local Guide (Optional)</label>
                <select id="bc-guide" class="form-control">
                  <option value="">No guide</option>
                  ${guides.map(g => `<option value="${g.id}">${PXT.esc(g.fullName)} (${PXT.inr(g.dailyRate)}/day)</option>`).join('')}
                </select>
              </div>
              <div class="form-group"><label>Guide Charge Type</label>
                <select id="bc-rate" class="form-control"><option value="FULL_DAY">Full Day</option><option value="HALF_DAY">Half Day</option><option value="HOURLY">Hourly</option></select>
              </div>
            </div>
            <button type="submit" class="btn btn-accent btn-lg" style="width:100%;">Calculate Estimated Budget</button>
          </form>

          <div class="card" style="padding:22px;" id="bc-output">
            <h3>Estimated Breakdown</h3>
            <p class="muted small">Adjust trip parameters on the left to calculate an exact estimate.</p>
          </div>
        </div>
      </div>`;
    PXT.Public.runBudget();
  },

  async runBudget() {
    const gid = document.getElementById('bc-guide').value;
    const res = await PXT.api('/api/public/budget/calculate', {
      method: 'POST',
      body: {
        destinationId: Number(document.getElementById('bc-dest').value),
        days: Number(document.getElementById('bc-days').value || 1),
        tourists: Number(document.getElementById('bc-tourists').value || 1),
        guideId: gid ? Number(gid) : null,
        guideRateType: document.getElementById('bc-rate').value
      }
    });
    document.getElementById('bc-output').innerHTML = `
      <h3>${PXT.esc(res.destinationName)} &middot; ${res.days} Day(s)</h3>
      <p class="small muted mb-2">Estimate for ${res.tourists} tourist(s)</p>
      <div class="budget-row"><span>Accommodation</span><strong>${PXT.inr(res.accommodationTotal)}</strong></div>
      <div class="budget-row"><span>Food &amp; Dining</span><strong>${PXT.inr(res.foodTotal)}</strong></div>
      <div class="budget-row"><span>Local Transport</span><strong>${PXT.inr(res.transportTotal)}</strong></div>
      <div class="budget-row"><span>Sightseeing &amp; Entry Fees</span><strong>${PXT.inr(res.sightseeingTotal)}</strong></div>
      <div class="budget-row"><span>Guide Charges (Info Only)</span><strong>${PXT.inr(res.guideTotal)}</strong></div>
      <div class="budget-row total"><span>Grand Total</span><span>${PXT.inr(res.grandTotal)}</span></div>
      <div class="flex-between mt-2"><span class="small muted">Estimated Cost Per Person</span><strong style="color:var(--accent); font-size:1.1rem;">${PXT.inr(res.perPersonTotal)}</strong></div>
      <div class="notice mt-3"><span>ℹ️</span><span class="xs">${PXT.esc(res.disclaimer)}</span></div>`;
  },

  renderLogin(root) {
    root.innerHTML = `
      <div class="container auth-wrap">
        <div class="auth-card">
          <h2 class="serif">Welcome back to PlanXTour</h2>
          <p class="small muted mb-2">Log in to access your Tourist, Guide, or Admin portal.</p>
          <form onsubmit="event.preventDefault(); PXT.Public.doLogin();">
            <div class="form-group mb-2"><label>Email</label><input id="lg-email" type="email" class="form-control" required placeholder="you@example.com"></div>
            <div class="form-group mb-2"><label>Password</label><input id="lg-pass" type="password" class="form-control" required placeholder="••••••••"></div>
            <button type="submit" class="btn btn-primary btn-lg" style="width:100%;">Log In</button>
          </form>
          <div class="flex-between mt-2 small">
            <a href="#register-tourist" onclick="event.preventDefault(); PXT.go('register-tourist')">Register as Tourist</a>
            <a href="#register-guide" onclick="event.preventDefault(); PXT.go('register-guide')">Register as Guide</a>
          </div>
          <div class="demo-creds">
            <strong>Quick Sign-In (Sample Accounts)</strong><br>
            <button type="button" class="btn btn-sm btn-outline" onclick="PXT.Public.fillDemo('tourist@planxtour.local','Tourist@123')">Tourist</button>
            <button type="button" class="btn btn-sm btn-outline" onclick="PXT.Public.fillDemo('guide@planxtour.local','Guide@123')">Guide</button>
            <button type="button" class="btn btn-sm btn-outline" onclick="PXT.Public.fillDemo('admin@planxtour.local','Admin@123')">Admin</button>
          </div>
        </div>
      </div>`;
  },

  fillDemo(email, pass) {
    document.getElementById('lg-email').value = email;
    document.getElementById('lg-pass').value = pass;
  },

  async doLogin() {
    try {
      const user = await PXT.api('/api/auth/login', {
        method: 'POST',
        body: { email: document.getElementById('lg-email').value, password: document.getElementById('lg-pass').value }
      });
      PXT.state.user = user;
      PXT.renderNav();
      PXT.toast('Welcome, ' + user.fullName + '!', 'success');
      if (user.role === 'ROLE_ADMIN') PXT.go('admin');
      else if (user.role === 'ROLE_GUIDE') PXT.go('guide');
      else PXT.go('tourist');
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  renderRegisterTourist(root) {
    root.innerHTML = `
      <div class="container auth-wrap">
        <div class="auth-card">
          <h2 class="serif">Create Tourist Account</h2>
          <p class="small muted mb-2">Save favourites, generate editable itineraries, split group expenses, and book verified guides.</p>
          <form onsubmit="event.preventDefault(); PXT.Public.doRegisterTourist();">
            <div class="form-group mb-2"><label>Full Name</label><input id="rt-name" class="form-control" required></div>
            <div class="form-grid mb-2">
              <div class="form-group"><label>Email</label><input id="rt-email" type="email" class="form-control" required></div>
              <div class="form-group"><label>Phone</label><input id="rt-phone" class="form-control" placeholder="98xxxxxxxx"></div>
            </div>
            <div class="form-grid mb-2">
              <div class="form-group"><label>Password (min 6 chars)</label><input id="rt-pass" type="password" minlength="6" class="form-control" required></div>
              <div class="form-group"><label>Preferred Language</label><input id="rt-lang" class="form-control" placeholder="English, Hindi"></div>
            </div>
            <div class="form-grid mb-2">
              <div class="form-group"><label>Home City</label><input id="rt-city" class="form-control"></div>
              <div class="form-group"><label>Travel Style</label>
                <select id="rt-style" class="form-control"><option>Heritage & Culture</option><option>Nature & Relaxation</option><option>Adventure & Trekking</option><option>Spiritual</option><option>Budget Backpacking</option></select>
              </div>
            </div>
            <button type="submit" class="btn btn-primary btn-lg" style="width:100%;">Create Tourist Account</button>
          </form>
        </div>
      </div>`;
  },

  async doRegisterTourist() {
    try {
      const user = await PXT.api('/api/auth/register/tourist', {
        method: 'POST',
        body: {
          fullName: document.getElementById('rt-name').value,
          email: document.getElementById('rt-email').value,
          phone: document.getElementById('rt-phone').value,
          password: document.getElementById('rt-pass').value,
          preferredLanguage: document.getElementById('rt-lang').value,
          preferredCity: document.getElementById('rt-city').value,
          travelStyle: document.getElementById('rt-style').value
        }
      });
      PXT.state.user = user;
      PXT.renderNav();
      PXT.toast('Account created! Welcome to PlanXTour.', 'success');
      PXT.go('tourist');
    } catch (e) { PXT.toast(e.message, 'error'); }
  },

  async renderRegisterGuide(root) {
    await PXT.loadDestinations();
    root.innerHTML = `
      <div class="container auth-wrap" style="max-width:680px;">
        <div class="auth-card">
          <h2 class="serif">Register as Local Guide</h2>
          <p class="small muted mb-2">After registering, pass your destination quiz (≥80%) and submit identity proof for Admin approval. Zero platform commission!</p>
          <form onsubmit="event.preventDefault(); PXT.Public.doRegisterGuide();">
            <div class="form-grid mb-2">
              <div class="form-group"><label>Full Name</label><input id="rg-name" class="form-control" required></div>
              <div class="form-group"><label>Email</label><input id="rg-email" type="email" class="form-control" required></div>
              <div class="form-group"><label>Password (min 6 chars)</label><input id="rg-pass" type="password" minlength="6" class="form-control" required></div>
              <div class="form-group"><label>Phone</label><input id="rg-phone" class="form-control"></div>
              <div class="form-group"><label>Service City</label><input id="rg-city" class="form-control" placeholder="e.g. Jaipur"></div>
              <div class="form-group"><label>Experience (Years)</label><input id="rg-exp" type="number" min="0" value="2" class="form-control"></div>
            </div>
            <div class="form-grid mb-2" style="grid-template-columns:repeat(3,1fr);">
              <div class="form-group"><label>Full Day (₹)</label><input id="rg-daily" type="number" value="2000" class="form-control"></div>
              <div class="form-group"><label>Half Day (₹)</label><input id="rg-half" type="number" value="1200" class="form-control"></div>
              <div class="form-group"><label>Hourly (₹)</label><input id="rg-hour" type="number" value="350" class="form-control"></div>
            </div>
            <div class="form-group mb-2"><label>Primary Destination</label>
              <select id="rg-dest" class="form-control">
                ${PXT.state.destinations.map(d => `<option value="${d.id}">${PXT.esc(d.name)} (${PXT.esc(d.stateOrUt)})</option>`).join('')}
              </select>
            </div>
            <div class="form-grid mb-2">
              <div class="form-group"><label>Languages (comma-separated)</label><input id="rg-langs" class="form-control" value="English, Hindi"></div>
              <div class="form-group"><label>Specializations (comma-separated)</label><input id="rg-specs" class="form-control" value="Heritage Walks, Food Tours"></div>
            </div>
            <div class="form-group mb-2"><label>Short Bio</label><textarea id="rg-bio" class="form-control" placeholder="Tell travelers about your local expertise..."></textarea></div>
            <button type="submit" class="btn btn-accent btn-lg" style="width:100%;">Submit Guide Registration</button>
          </form>
        </div>
      </div>`;
  },

  async doRegisterGuide() {
    try {
      const user = await PXT.api('/api/auth/register/guide', {
        method: 'POST',
        body: {
          fullName: document.getElementById('rg-name').value,
          email: document.getElementById('rg-email').value,
          password: document.getElementById('rg-pass').value,
          phone: document.getElementById('rg-phone').value,
          serviceCity: document.getElementById('rg-city').value,
          experienceYears: Number(document.getElementById('rg-exp').value || 0),
          dailyRate: Number(document.getElementById('rg-daily').value || 2000),
          halfDayRate: Number(document.getElementById('rg-half').value || 1200),
          hourlyRate: Number(document.getElementById('rg-hour').value || 350),
          destinationIds: [Number(document.getElementById('rg-dest').value)],
          languages: document.getElementById('rg-langs').value.split(',').map(s => s.trim()).filter(Boolean),
          specializations: document.getElementById('rg-specs').value.split(',').map(s => s.trim()).filter(Boolean),
          bio: document.getElementById('rg-bio').value
        }
      });
      PXT.state.user = user;
      PXT.renderNav();
      PXT.toast('Guide registered! Next, take your certification quiz & submit ID.', 'success');
      PXT.go('guide');
    } catch (e) { PXT.toast(e.message, 'error'); }
  }
};
