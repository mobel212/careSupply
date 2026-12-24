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
});
