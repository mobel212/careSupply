document.addEventListener('DOMContentLoaded', () => {
  const current = window.location.pathname.replace(/\/$/, '') || '/';
  const links = [...document.querySelectorAll('.side-nav a')];
  let best = null;
  links.forEach((link) => {
    const target = new URL(link.href, window.location.origin).pathname.replace(/\/$/, '') || '/';
    if ((target === current || current.startsWith(target + '/')) && (!best || target.length > best.target.length)) best = {link, target};
  });
  if (best) {
    best.link.classList.add('active');
    best.link.setAttribute('aria-current', 'page');
  }
  const pageHeading = document.querySelector('main h1, .container h1, .container-fluid h1, h1');
  const title = document.querySelector('.topbar-context strong');
  if (title && pageHeading && pageHeading.textContent.trim()) title.textContent = pageHeading.textContent.trim();

  // Local table filters: all filtering and sorting stays in the browser.
  const normalize = (value) => (value || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLocaleLowerCase('fr').trim();
  document.querySelectorAll('.table-responsive table').forEach((table) => {
    const headerCells = [...table.querySelectorAll('thead th')];
    const body = table.tBodies[0];
    if (!body || !headerCells.length) return;
    const rows = [...body.rows].filter((row) => !row.querySelector('.empty-state'));
    if (!rows.length) return;
    const labels = headerCells.map((cell) => normalize(cell.textContent));
    const controls = document.createElement('div');
    controls.className = 'search-bar';
    controls.style.marginBottom = '1rem';
    let search = null;
    const searchable = table.dataset.filterOnlyType !== 'true' && labels.some((label) => /produit|nom|code|lot|type|operation|reference/.test(label));
    if (searchable) {
      search = document.createElement('input'); search.type = 'search';
      search.placeholder = 'Rechercher...'; search.setAttribute('aria-label', 'Rechercher dans le tableau');
      controls.append(search);
    }
    const filters = [];
    labels.forEach((label, index) => {
      if (!/statut|categorie|conservation|resultat/.test(label)) return;
      const values = [...new Set(rows.map((row) => normalize(row.cells[index]?.innerText)).filter((v) => v && v !== '-'))].sort();
      if (values.length < 2) return;
      const select = document.createElement('select'); select.setAttribute('aria-label', `Filtrer par ${headerCells[index].textContent.trim()}`);
      const all = document.createElement('option'); all.value = ''; all.textContent = `Tous — ${headerCells[index].textContent.trim()}`; select.append(all);
      values.forEach((value) => { const option = document.createElement('option'); option.value = value; option.textContent = value; select.append(option); });
      controls.append(select); filters.push({select, index});
    });
    if (controls.children.length) table.parentElement.insertBefore(controls, table);
    const apply = () => rows.forEach((row) => {
      const textMatch = !search || normalize(row.innerText).includes(normalize(search.value));
      const filterMatch = filters.every(({select, index}) => !select.value || normalize(row.cells[index]?.innerText) === select.value);
      row.hidden = !(textMatch && filterMatch);
    });
    search?.addEventListener('input', apply); filters.forEach(({select}) => select.addEventListener('change', apply));
    const dateIndex = labels.findIndex((label) => /date de demande/.test(label));
    if (dateIndex >= 0) {
      const head = headerCells[dateIndex]; head.tabIndex = 0; head.title = 'Cliquer pour changer l’ordre';
      let ascending = false;
      const sort = () => { ascending = !ascending; rows.sort((a, b) => {
        const parse = (value) => { const m = value.match(/(\d{1,2})\/(\d{1,2})\/(\d{4})/); return m ? new Date(+m[3], +m[2] - 1, +m[1]).getTime() : Date.parse(value); };
        const av = parse(a.cells[dateIndex]?.innerText || ''); const bv = parse(b.cells[dateIndex]?.innerText || '');
        return (av - bv) * (ascending ? 1 : -1);
      }).forEach((row) => body.append(row)); apply(); };
      head.addEventListener('click', sort); head.addEventListener('keydown', (event) => { if (event.key === 'Enter' || event.key === ' ') sort(); });
    }
  });
});
