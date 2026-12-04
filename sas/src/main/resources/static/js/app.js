const API = {
  async request(method, url, data) {
    const options = { method, headers: {}, credentials: 'same-origin' };
    if (data) { options.headers['Content-Type'] = 'application/json'; options.body = JSON.stringify(data); }
    const res = await fetch(url, options);
    const isJson = res.headers.get('content-type')?.includes('application/json');
    const body = isJson ? await res.json() : await res.text();
    if (!res.ok) throw new Error((body && (body.error || body.message)) || 'Request failed');
    return body;
  },
  get: (url) => API.request('GET', url),
  post: (url, data) => API.request('POST', url, data)
};

function showToast(msg, type = 'error') {
  let toast = document.getElementById('toast');
  if (!toast) {
    toast = document.createElement('div'); toast.id = 'toast';
    toast.style.opacity = '0';
    document.body.appendChild(toast);
  }
  toast.style.background = type === 'error' ? 'linear-gradient(135deg,#f87171,#dc2626)' : 'linear-gradient(135deg,#34d399,#059669)';
  toast.textContent = (type === 'error' ? '\u26A0 ' : '\u2713 ') + msg;
  toast.style.opacity = '1';
  clearTimeout(toast._timer);
  toast._timer = setTimeout(() => toast.style.opacity = '0', 3500);
}

function esc(value) {
  return String(value ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

async function getSession() {
  try { return await API.get('/api/auth/me'); } catch { return null; }
}

async function initHeader(activePage) {
  const user = await getSession();
  const header = document.querySelector('.header');
  if (!header) return;
  
  const schoolNav = [
    ['p02', 'School Background'],
    ['p03', 'Facilities'],
    ['p04', 'Programme'],
    ['p05', 'Course Description'],
    ['p06', 'Admission']
  ];
  const currentSection = (location.hash || '#p02').replace('#', '');
  let navHtml = `<a href="index.html" class="${activePage === 'home' ? 'active' : ''}">Home</a>`;
  schoolNav.forEach(([id, label]) => {
    const on = activePage === 'info' && currentSection === id;
    navHtml += `<a href="school-info.html#${id}" class="${on ? 'active' : ''}">${label}</a>`;
  });
  navHtml += `<a href="mailbox.html" class="${activePage === 'mailbox' ? 'active' : ''}">Mailbox</a>`;
  
  if (user) {
    if (user.role === 'ADMIN') {
      navHtml += `<a href="admin.html" class="${activePage === 'admin' ? 'active' : ''}">Admin</a>`;
    } else {
      navHtml += `<a href="dashboard.html" class="${activePage === 'dashboard' ? 'active' : ''}">Dashboard</a>`;
      navHtml += `<a href="apply.html" class="${activePage === 'apply' ? 'active' : ''}">Apply</a>`;
    }
    navHtml += `<span style="color:#cbd5e1; margin-left:16px; font-size:13px;">${esc(user.name)}</span>`;
    navHtml += `<button onclick="logout()" class="btn btn-secondary" style="padding:4px 12px; margin-left:16px; font-size:12px;">Sign Out</button>`;
  } else {
    navHtml += `<a href="login.html" class="${activePage === 'login' ? 'active' : ''}">Login</a>`;
    navHtml += `<a href="register.html" class="btn btn-primary" style="padding:6px 12px; font-size:13px;">Register</a>`;
  }
  
  header.innerHTML = `
    <a href="index.html" class="logo" style="color:#fff;text-decoration:none;"><span>CIS</span> Christian International School</a>
    <div class="nav-links">${navHtml}</div>
  `;
  if (!document.querySelector('.site-footer')) {
    const footer = document.createElement('footer');
    footer.className = 'site-footer';
    footer.innerHTML = '<strong>Christian International School</strong> &middot; 33 King Lam St, Lai Chi Kok, Hong Kong<br>School Admission System &middot; SEHS4701 Group Project';
    document.body.appendChild(footer);
  }
}

async function logout() {
  await API.post('/api/auth/logout');
  window.location.href = 'index.html';
}

async function requireAuth() {
  const user = await getSession();
  if (!user) { window.location.href = 'login.html'; return null; }
  return user;
}
