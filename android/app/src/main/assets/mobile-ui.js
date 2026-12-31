(function () {
  'use strict';
  if (window.__nihongoMobileUiInstalled) return;
  window.__nihongoMobileUiInstalled = true;

  var media = window.matchMedia('(max-width: 760px)');
  var primary = ['Beranda', 'Jalur Belajar', 'Latihan', 'Kamus'];
  var extra = [
    { name: 'Mock Test', title: 'Simulasi ujian', desc: 'JLPT dan JFT-Basic', symbol: '試' },
    { name: 'Lab Bahasa', title: 'Lab bahasa', desc: 'Menulis dan urutan goresan', symbol: '書' },
    { name: 'Progres Saya', title: 'Progres belajar', desc: 'XP, streak, dan riwayat', symbol: '進' }
  ];

  function sheetItem(name, title, desc, symbol) {
    return '<button class="mobile-sheet-item" type="button" data-mobile-nav="' + name + '">' +
      '<span class="mobile-sheet-symbol">' + symbol + '</span>' +
      '<span><strong>' + title + '</strong><small>' + desc + '</small></span></button>';
  }

  function sheetHeader(kicker, title) {
    return '<div class="mobile-sheet-handle"></div><div class="mobile-sheet-heading">' +
      '<div><span class="eyebrow">' + kicker + '</span><h2>' + title + '</h2></div>' +
      '<button class="mobile-sheet-close" type="button" data-mobile-close aria-label="Tutup">×</button></div>';
  }

  function openSheet(kind) {
    if (typeof window.openDrawer !== 'function') return;
    var html;
    if (kind === 'quick') {
      html = sheetHeader('AKSI CEPAT', 'Mulai belajar') +
        '<div class="mobile-sheet-grid">' +
        sheetItem('Jalur Belajar', 'Lanjutkan belajar', 'Pilih materi dan level', '学') +
        sheetItem('Latihan', 'Latihan cepat', 'Drill dan flashcard', '練') +
        sheetItem('Mock Test', 'Simulasi ujian', 'Uji kemampuan JLPT/JFT', '試') +
        '<button class="mobile-sheet-item" type="button" data-mobile-search><span class="mobile-sheet-symbol">探</span><span><strong>Cari materi</strong><small>Temukan pelajaran dan kosakata</small></span></button>' +
        '</div>';
    } else {
      html = sheetHeader('MENU NIHONGO', 'Jelajahi aplikasi') +
        '<div class="mobile-sheet-grid">' +
        extra.map(function (item) { return sheetItem(item.name, item.title, item.desc, item.symbol); }).join('') +
        '</div><div class="mobile-sheet-divider"></div>' +
        '<div class="mobile-sheet-footer">' +
        '<button type="button" data-mobile-action="settings">Pengaturan</button>' +
        '<button type="button" data-mobile-action="help">Pusat bantuan</button>' +
        '</div>';
    }
    window.openDrawer(html);
    var drawer = document.querySelector('#drawer-root .drawer');
    var scrim = document.querySelector('#drawer-root .drawer-scrim');
    if (drawer) {
      drawer.classList.add('mobile-sheet');
      drawer.setAttribute('aria-label', kind === 'quick' ? 'Aksi cepat' : 'Menu aplikasi');
    }
    if (scrim) scrim.classList.add('mobile-sheet-scrim');
    updateFabVisibility();
  }

  function syncBottomNav() {
    var bar = document.getElementById('tabbar');
    if (!bar || !media.matches) return;
    var buttons = Array.prototype.slice.call(bar.querySelectorAll('button[data-nav]'));
    var byName = {};
    buttons.forEach(function (button) { byName[button.getAttribute('data-nav')] = button; });
    var desired = primary.map(function (name) { return byName[name]; }).filter(Boolean);
    var more = bar.querySelector('.mobile-more-button');
    var expected = desired.concat(more ? [more] : []);
    var current = Array.prototype.slice.call(bar.children);
    if (current.length !== expected.length || current.some(function (node, i) { return node !== expected[i]; })) {
      while (bar.firstChild) bar.removeChild(bar.firstChild);
      desired.forEach(function (button) { bar.appendChild(button); });
      if (!more) {
        more = document.createElement('button');
        more.type = 'button';
        more.className = 'mobile-more-button';
        more.setAttribute('data-mobile-sheet', 'more');
        more.setAttribute('aria-label', 'Lainnya');
        more.innerHTML = '<span class="mobile-more-symbol" aria-hidden="true">···</span><span>Lainnya</span>';
      }
      bar.appendChild(more);
    }
    var page = document.getElementById('bc-page');
    var activePage = page ? page.textContent : '';
    if (more) more.classList.toggle('on', extra.some(function (item) { return item.name === activePage; }));
  }

  function updateFabVisibility() {
    var fab = document.getElementById('mobile-fab');
    if (!fab) return;
    var modalOpen = !!(document.getElementById('modal-root') || {}).innerHTML;
    var drawerOpen = !!(document.getElementById('drawer-root') || {}).innerHTML;
    fab.hidden = !media.matches || modalOpen || drawerOpen;
  }

  function installFab() {
    if (document.getElementById('mobile-fab')) return;
    var fab = document.createElement('button');
    fab.id = 'mobile-fab';
    fab.className = 'mobile-fab';
    fab.type = 'button';
    fab.setAttribute('data-mobile-sheet', 'quick');
    fab.setAttribute('aria-label', 'Buka aksi cepat belajar');
    fab.innerHTML = '<span class="mobile-fab-mark" aria-hidden="true">学</span><span>Mulai</span>';
    document.body.appendChild(fab);
    updateFabVisibility();
  }

  document.addEventListener('click', function (event) {
    var target = event.target && event.target.closest ? event.target : null;
    if (!target) return;
    var close = target.closest('[data-mobile-close]');
    if (close) {
      event.preventDefault();
      event.stopImmediatePropagation();
      if (typeof window.closeDrawer === 'function') window.closeDrawer();
      updateFabVisibility();
      return;
    }
    var nav = target.closest('[data-mobile-nav]');
    if (nav) {
      event.preventDefault();
      event.stopImmediatePropagation();
      var page = nav.getAttribute('data-mobile-nav');
      if (typeof window.closeDrawer === 'function') window.closeDrawer();
      if (typeof window.navigate === 'function') window.navigate(page);
      updateFabVisibility();
      return;
    }
    var search = target.closest('[data-mobile-search]');
    if (search) {
      event.preventDefault();
      event.stopImmediatePropagation();
      if (typeof window.closeDrawer === 'function') window.closeDrawer();
      if (typeof window.openSearch === 'function') window.openSearch();
      updateFabVisibility();
      return;
    }
    var action = target.closest('[data-mobile-action]');
    if (action) {
      event.preventDefault();
      event.stopImmediatePropagation();
      var name = action.getAttribute('data-mobile-action');
      if (typeof window.closeDrawer === 'function') window.closeDrawer();
      if (name === 'settings') {
        var settingsButton = document.getElementById('nav-settings');
        if (settingsButton) settingsButton.click();
      } else if (name === 'help') {
        var helpButton = document.getElementById('nav-help');
        if (helpButton) helpButton.click();
      }
      updateFabVisibility();
      return;
    }
    var trigger = target.closest('[data-mobile-sheet]');
    if (trigger) {
      event.preventDefault();
      event.stopImmediatePropagation();
      openSheet(trigger.getAttribute('data-mobile-sheet'));
      return;
    }
  }, true);

  function init() {
    document.body.classList.add('nihongo-mobile-ui');
    installFab();
    syncBottomNav();
    var bar = document.getElementById('tabbar');
    if (bar) new MutationObserver(syncBottomNav).observe(bar, { childList: true });
    ['modal-root', 'drawer-root'].forEach(function (id) {
      var root = document.getElementById(id);
      if (root) new MutationObserver(updateFabVisibility).observe(root, { childList: true, subtree: true });
    });
    media.addEventListener ? media.addEventListener('change', function () {
      syncBottomNav();
      updateFabVisibility();
    }) : media.addListener(function () {
      syncBottomNav();
      updateFabVisibility();
    });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init, { once: true });
  else init();
})();