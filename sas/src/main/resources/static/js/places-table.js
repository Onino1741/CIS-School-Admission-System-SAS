/** P06 seat table – loads from API, or spec demo rows when the API is offline. */
(function () {
  const DEMO = [
    { programmeCode: 'DSE', level: 'S1', capacity: 2, deadline: '2026-11-24' },
    { programmeCode: 'DSE', level: 'S2', capacity: 30, deadline: '2026-12-31' },
    { programmeCode: 'DSE', level: 'S3', capacity: 30, deadline: '2026-12-31' },
    { programmeCode: 'DSE', level: 'S4', capacity: 30, deadline: '2026-12-31' },
    { programmeCode: 'DSE', level: 'S5', capacity: 30, deadline: '2026-12-31' },
    { programmeCode: 'DSE', level: 'S6', capacity: 30, deadline: '2026-12-31' },
    { programmeCode: 'IB', level: 'S1', capacity: 1, deadline: '2026-11-24' },
    { programmeCode: 'IB', level: 'S2', capacity: 20, deadline: '2026-12-31' },
    { programmeCode: 'IB', level: 'S3', capacity: 20, deadline: '2026-12-31' },
    { programmeCode: 'IB', level: 'S4', capacity: 20, deadline: '2026-12-31' },
    { programmeCode: 'IB', level: 'S5', capacity: 20, deadline: '2026-12-31' },
    { programmeCode: 'IB', level: 'S6', capacity: 20, deadline: '2026-12-31' }
  ];

  function renderPlaces(places) {
    const body = document.getElementById('seat-body');
    if (!body) return;
    const today = new Date().toISOString().slice(0, 10);
    body.innerHTML = places.map(p =>
      `<tr><td><strong>${esc(p.programmeCode)} ${esc(p.level)}</strong></td><td>${p.capacity}</td><td>${esc(p.deadline)} ${today > p.deadline ? '<span class="badge badge-pending">Closed</span>' : '<span class="badge badge-success">Open</span>'}</td></tr>`
    ).join('') || '<tr><td colspan="3">Not published</td></tr>';
  }

  API.get('/api/programmes/places').then(renderPlaces).catch(() => renderPlaces(DEMO));
})();