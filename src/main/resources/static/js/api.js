/* =====================================================================
   PlanXTour Shared Utilities, Fetch Client, Modal & Offline-Safe Map
   ===================================================================== */

window.PXT = window.PXT || {};

PXT.state = {
  user: null,
  destinations: [],
  facets: { states: [], categories: [], quizDestinationIds: [] },
  activeMap: null,
  currentTripId: null
};

PXT.esc = function (str) {
  if (str === null || str === undefined) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
};

PXT.inr = function (val) {
  const n = Number(val || 0);
  return '₹' + n.toLocaleString('en-IN', { maximumFractionDigits: 0 });
};

PXT.initials = function (name) {
  if (!name) return 'G';
  return name.trim().split(/\s+/).slice(0, 2).map(s => s[0].toUpperCase()).join('');
};

PXT.toast = function (msg, type = 'info') {
  const box = document.getElementById('toast-container');
  const el = document.createElement('div');
  el.className = 'toast ' + (type === 'error' ? 'error' : type === 'success' ? 'success' : '');
  el.textContent = msg;
  box.appendChild(el);
  setTimeout(() => { el.remove(); }, 3800);
};

PXT.api = async function (path, options = {}) {
  const cfg = {
    credentials: 'same-origin',
    headers: {},
    ...options
  };
  if (cfg.body && !(cfg.body instanceof FormData) && typeof cfg.body !== 'string') {
    cfg.headers['Content-Type'] = 'application/json';
    cfg.body = JSON.stringify(cfg.body);
  }
  const res = await fetch(path, cfg);
  if (res.status === 204) return null;
  const ct = res.headers.get('content-type') || '';
  const data = ct.includes('application/json') ? await res.json() : await res.text();
  if (!res.ok) {
    const message = (data && data.message) ? data.message : ('Request failed (' + res.status + ')');
    throw new Error(message);
  }
  return data;
};

PXT.openModal = function (title, bodyHtml) {
  const root = document.getElementById('modal-root');
  root.innerHTML = `
    <div class="modal-backdrop" onclick="if(event.target===this) PXT.closeModal()">
      <div class="modal" role="dialog" aria-modal="true">
        <div class="modal-head">
          <h3 style="margin:0; font-family: var(--font-serif);">${PXT.esc(title)}</h3>
          <button class="modal-close" aria-label="Close" onclick="PXT.closeModal()">&times;</button>
        </div>
        <div class="modal-body">${bodyHtml}</div>
      </div>
    </div>`;
};

PXT.closeModal = function () {
  document.getElementById('modal-root').innerHTML = '';
};

PXT.badgeClass = function (status) {
  switch ((status || '').toUpperCase()) {
    case 'APPROVED': case 'COMPLETED': case 'RESOLVED': case 'ACCEPTED': return 'badge-success';
    case 'PENDING': case 'IN_REVIEW': case 'OPEN': return 'badge-warning';
    case 'REJECTED': case 'CANCELLED': case 'DISMISSED': return 'badge-danger';
    default: return 'badge-primary';
  }
};

PXT.avatarHtml = function (guide, large = false) {
  const cls = large ? 'avatar avatar-lg' : 'avatar';
  if (guide.profilePhotoPath) {
    return `<img class="${cls}" src="${PXT.esc(guide.profilePhotoPath)}" alt="${PXT.esc(guide.fullName)}">`;
  }
  return `<div class="${cls}">${PXT.esc(PXT.initials(guide.fullName))}</div>`;
};

/**
 * Offline-resilient Leaflet Map initializer:
 * Loads OpenStreetMap tiles when online, and gracefully adds a local coordinate grid
 * canvas layer so attraction markers & guide service areas remain usable completely offline.
 */
PXT.initLeafletMap = function (containerId, center = [22.9734, 78.6569], zoom = 5) {
  const el = document.getElementById(containerId);
  if (!el) return null;
  if (typeof L === 'undefined') {
    el.innerHTML = `<div class="empty-state" style="height:100%;display:grid;place-items:center;">
      <div><h4>Map Unavailable</h4><p class="muted">Saved destination coordinates remain available in your trip planner.</p></div></div>`;
    return null;
  }

  // Ensure local bundled icons resolve properly offline
  L.Icon.Default.imagePath = '/vendor/leaflet/images/';

  const map = L.map(containerId, { zoomControl: true }).setView(center, zoom);

  // Subtle local coordinate grid layer for offline readability
  const OfflineGrid = L.GridLayer.extend({
    createTile: function (coords) {
      const tile = document.createElement('canvas');
      const size = this.getTileSize();
      tile.width = size.x; tile.height = size.y;
      const ctx = tile.getContext('2d');
      ctx.fillStyle = '#edf1ee';
      ctx.fillRect(0, 0, size.x, size.y);
      ctx.strokeStyle = '#d8e0db';
      ctx.lineWidth = 1;
      ctx.strokeRect(0, 0, size.x, size.y);
      ctx.fillStyle = '#9aa8a3';
      ctx.font = '10px sans-serif';
      ctx.fillText(`Grid ${coords.z}/${coords.x}/${coords.y}`, 8, 16);
      return tile;
    }
  });
  new OfflineGrid({ maxZoom: 18 }).addTo(map);

  // OpenStreetMap tile layer (zero API key, free attribution, optional when offline)
  const osm = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 18,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener">OpenStreetMap</a> contributors'
  });
  osm.addTo(map);
  return map;
};

PXT.todayPlus = function (days) {
  const d = new Date();
  d.setDate(d.getDate() + days);
  return d.toISOString().split('T')[0];
};
