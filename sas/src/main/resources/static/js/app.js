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
    toast.style = `position:fixed; top:20px; left:50%; transform:translateX(-50%); padding:12px 24px; border-radius:6px; color:#fff; font-weight:500; z-index:1000; transition:opacity 0.3s; opacity:0;`;
    document.body.appendChild(toast);
  }
  toast.style.background = type === 'error' ? 'var(--danger)' : 'var(--success)';
  toast.textContent = msg;
  toast.style.opacity = '1';
  setTimeout(() => toast.style.opacity = '0', 3000);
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
  
  let navHtml = `<a href="index.html" class="${activePage === 'home' ? 'active' : ''}">Home</a>`;
  navHtml += `<a href="school-info.html" class="${activePage === 'info' ? 'active' : ''}">School Info</a>`;
  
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
    <div class="logo"><span>CIS</span> Christian International School</div>
    <div class="nav-links">${navHtml}</div>
  `;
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
