/* =====================================================================
   PlanXTour App Bootstrap, Navigation & SPA Hash Router
   ===================================================================== */

PXT.currentView = 'home';

PXT.loadDestinations = async function () {
  if (!PXT.state.destinations.length) {
    PXT.state.destinations = await PXT.api('/api/public/destinations');
  }
};

PXT.loadFacets = async function () {
  PXT.state.facets = await PXT.api('/api/public/facets');
};

PXT.renderNav = function () {
  const u = PXT.state.user;
  const actions = document.getElementById('nav-actions');
  const portalLinks = document.getElementById('portal-nav-link');

  if (u) {
    let label = 'Tourist Portal', target = 'tourist';
    if (u.role === 'ROLE_GUIDE') { label = 'Guide Portal'; target = 'guide'; }
    if (u.role === 'ROLE_ADMIN') { label = 'Admin Portal'; target = 'admin'; }
    portalLinks.innerHTML = `<button class="nav-link ${PXT.currentView===target?'active':''}" onclick="PXT.go('${target}')">${label}</button>`;
    actions.innerHTML = `
      <span class="user-chip">${PXT.esc(u.fullName.split(' ')[0])}</span>
      <button class="btn btn-sm btn-outline" onclick="PXT.logout()">Log Out</button>`;
  } else {
    portalLinks.innerHTML = '';
    actions.innerHTML = `
      <button class="btn btn-sm btn-outline" onclick="PXT.go('login')">Log In</button>
      <button class="btn btn-sm btn-primary" onclick="PXT.go('register-tourist')">Join Free</button>`;
  }

  document.querySelectorAll('.nav-links .nav-link[data-view]').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.view === PXT.currentView);
  });
};

PXT.go = async function (view, params = {}) {
  PXT.currentView = view;
  if (PXT.state.activeMap) { PXT.state.activeMap.remove(); PXT.state.activeMap = null; }
  document.getElementById('nav-links')?.classList.remove('open');
  window.location.hash = '#' + view;
  PXT.renderNav();

  const root = document.getElementById('app-root');
  window.scrollTo({ top: 0, behavior: 'instant' });

  try {
    switch (view) {
      case 'home': await PXT.Public.renderHome(root); break;
      case 'destinations': await PXT.Public.renderDestinations(root); break;
      case 'attractions': await PXT.Public.renderAttractions(root); break;
      case 'guides': await PXT.Public.renderGuides(root); break;
      case 'map': await PXT.Public.renderMap(root, params); break;
      case 'budget': await PXT.Public.renderBudget(root, params); break;
      case 'login': PXT.Public.renderLogin(root); break;
      case 'register-tourist': PXT.Public.renderRegisterTourist(root); break;
      case 'register-guide': await PXT.Public.renderRegisterGuide(root); break;
      case 'tourist': await PXT.Tourist.render(root, params); break;
      case 'guide': await PXT.Guide.render(root, params); break;
      case 'admin': await PXT.Admin.render(root, params); break;
      default: await PXT.Public.renderHome(root);
    }
  } catch (e) {
    PXT.toast(e.message || 'Unable to load this view right now.', 'error');
  }
};

PXT.logout = async function () {
  try {
    await PXT.api('/api/auth/logout', { method: 'POST' });
  } catch (_) {}
  PXT.state.user = null;
  PXT.renderNav();
  PXT.toast('Logged out safely.');
  PXT.go('home');
};

(async function init() {
  try {
    const me = await PXT.api('/api/auth/me');
    if (me && me.authenticated) PXT.state.user = me.user;
  } catch (_) {}
  const initialHash = (window.location.hash || '#home').replace('#', '') || 'home';
  PXT.renderNav();
  PXT.go(initialHash);
})();
