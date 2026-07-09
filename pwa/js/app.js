/**
 * НейроДиетолог PWA — главный модуль UI.
 */
import {
  MEALS, GENDERS, ACTIVITIES, GOALS, FORMULAS, THEMES, FOOD_DB,
  targets, dayTotals, advice, epochDay, formatDayLabel,
} from './data.js';
import { loadState, saveState, clearAll } from './store.js';

let state = loadState();
let tab = location.hash.replace('#', '') || 'diary';
let deferredInstall = null;

const $app = document.getElementById('app');

// ---- Service Worker ----
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./sw.js').catch(console.warn);
  });
}

// ---- PWA install prompt ----
window.addEventListener('beforeinstallprompt', (e) => {
  e.preventDefault();
  deferredInstall = e;
  render();
});

function persist() {
  saveState(state);
  render();
}

function setTab(t) {
  tab = t;
  location.hash = t;
  render();
}

function applyTheme() {
  const mode = state.settings.themeMode;
  let dark = false;
  if (mode === 'dark') dark = true;
  else if (mode === 'system') dark = window.matchMedia('(prefers-color-scheme: dark)').matches;
  document.documentElement.dataset.theme = dark ? 'dark' : 'light';
}

window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', applyTheme);
window.addEventListener('hashchange', () => {
  tab = location.hash.replace('#', '') || 'diary';
  render();
});

function esc(s) {
  const d = document.createElement('div');
  d.textContent = s;
  return d.innerHTML;
}

function t() { return targets(state.profile); }

function entriesForDate(day) {
  return state.entries.filter((e) => e.dateEpochDay === day).sort((a, b) => b.timestamp - a.timestamp);
}

function allFoods() {
  return [...state.customFoods, ...FOOD_DB].sort((a, b) => a.name.localeCompare(b.name, 'ru'));
}

// ==================== RENDER ====================

function render() {
  applyTheme();
  const s = state.settings;

  if (!s.agreementAccepted) {
    $app.innerHTML = renderAgreement();
    bindAgreement();
    return;
  }
  if (!s.onboardingDone) {
    $app.innerHTML = renderOnboarding();
    bindOnboarding();
    return;
  }

  const showNav = tab !== 'profile';
  $app.innerHTML = `
    <main class="screen ${showNav ? '' : 'no-nav'}">${renderTab()}</main>
    ${showNav ? renderNav() : ''}
  `;
  bindTab();
}

function renderNav() {
  const items = [
    { id: 'diary', icon: '📅', label: 'Дневник' },
    { id: 'add', icon: '➕', label: 'Добавить' },
    { id: 'stats', icon: '📊', label: 'Статистика' },
    { id: 'settings', icon: '⚙️', label: 'Настройки' },
  ];
  return `<nav class="bottom-nav">${items.map((i) =>
    `<button class="nav-item ${tab === i.id ? 'active' : ''}" data-tab="${i.id}">
      <span class="icon">${i.icon}</span>${i.label}
    </button>`
  ).join('')}</nav>`;
}

function renderTab() {
  switch (tab) {
    case 'add': return renderAdd();
    case 'stats': return renderStats();
    case 'settings': return renderSettings();
    case 'profile': return renderProfile();
    default: return renderDiary();
  }
}

// ---- Agreement ----
function renderAgreement() {
  return `<div class="screen no-nav">
    <h1>🍏 Пользовательское соглашение</h1>
    <p class="subtitle">НейроДиетолог — калькулятор калорий и БЖУ</p>
    <div class="card agreement-scroll">
      <h3>1. Общие положения</h3>
      <p>Приложение предназначено для расчёта суточной нормы калорий и БЖУ, ведения дневника питания и рекомендаций.</p>
      <h3>2. Не является медицинской услугой</h3>
      <p>Приложение носит справочно-информационный характер и НЕ заменяет консультацию врача или диетолога.</p>
      <h3>3. Точность расчётов</h3>
      <p>Значения калорийности и БЖУ приблизительны (погрешность ±15–20%).</p>
      <h3>4. Данные пользователя</h3>
      <p>Все данные хранятся локально на вашем устройстве и не передаются третьим лицам.</p>
      <h3>5. Ответственность</h3>
      <p>Вы используете приложение на свой риск.</p>
    </div>
    <label class="checkbox-row">
      <input type="checkbox" id="agree-check">
      <span>Я прочитал(а) и принимаю условия соглашения</span>
    </label>
    <button class="btn btn-primary" id="agree-btn" disabled>✓ Принять и продолжить</button>
  </div>`;
}

function bindAgreement() {
  const chk = document.getElementById('agree-check');
  const btn = document.getElementById('agree-btn');
  chk.onchange = () => { btn.disabled = !chk.checked; };
  btn.onclick = () => {
    state.settings.agreementAccepted = true;
    persist();
  };
}

// ---- Onboarding ----
function renderOnboarding() {
  const p = state.profile;
  const tg = t();
  return `<div class="screen no-nav">
    <h1>Давайте познакомимся 👋</h1>
    <p class="subtitle">Эти данные нужны для расчёта персональной нормы калорий и БЖУ.</p>
    <div class="card">
      <input type="text" id="ob-name" placeholder="Имя (необязательно)" value="${esc(p.name)}">
      <p><strong>Пол</strong></p>
      <div class="chips" id="ob-gender">${GENDERS.map((g) =>
        `<button class="chip ${p.gender === g.id ? 'active' : ''}" data-v="${g.id}">${g.title}</button>`
      ).join('')}</div>
      ${stepperHtml('ob-age', 'Возраст', p.age, 'лет')}
      ${stepperHtml('ob-height', 'Рост', p.heightCm, 'см')}
      ${stepperHtml('ob-weight', 'Вес', p.weightKg.toFixed(1), 'кг')}
    </div>
    <div class="card">
      <h2>Уровень активности</h2>
      ${ACTIVITIES.map((a) =>
        `<div class="option ${p.activity === a.id ? 'active' : ''}" data-act="${a.id}">
          ${a.title}<small>${a.desc}</small>
        </div>`
      ).join('')}
    </div>
    <div class="card">
      <h2>Цель</h2>
      ${GOALS.map((g) =>
        `<div class="option ${p.goal === g.id ? 'active' : ''}" data-goal="${g.id}">
          ${g.emoji} ${g.title}
        </div>`
      ).join('')}
    </div>
    <div class="card" style="text-align:center">
      <h2>Ваша норма</h2>
      <p style="font-size:2rem;font-weight:700;color:var(--primary)">${tg.kcal} <small style="font-size:1rem">ккал/день</small></p>
      <p>Б ${tg.protein} г · Ж ${tg.fat} г · У ${tg.carbs} г</p>
    </div>
    <button class="btn btn-primary" id="ob-done">Начать пользоваться →</button>
  </div>`;
}

function stepperHtml(id, label, val, unit) {
  return `<div class="stepper" data-id="${id}">
    <span>${label}</span>
    <div style="display:flex;align-items:center;gap:8px">
      <button class="minus" data-id="${id}">−</button>
      <span class="val" id="${id}-val">${val} ${unit}</span>
      <button class="plus" data-id="${id}">+</button>
    </div>
  </div>`;
}

function bindOnboarding() {
  const p = state.profile;
  document.getElementById('ob-name').oninput = (e) => { p.name = e.target.value; persist(); };
  document.querySelectorAll('#ob-gender .chip').forEach((el) => {
    el.onclick = () => { p.gender = el.dataset.v; persist(); };
  });
  document.querySelectorAll('[data-act]').forEach((el) => {
    el.onclick = () => { p.activity = el.dataset.act; persist(); };
  });
  document.querySelectorAll('[data-goal]').forEach((el) => {
    el.onclick = () => { p.goal = el.dataset.goal; persist(); };
  });
  document.querySelectorAll('.stepper .minus, .stepper .plus').forEach((btn) => {
    btn.onclick = () => {
      const id = btn.dataset.id;
      const plus = btn.classList.contains('plus');
      if (id === 'ob-age') p.age = Math.min(100, Math.max(10, p.age + (plus ? 1 : -1)));
      if (id === 'ob-height') p.heightCm = Math.min(230, Math.max(120, p.heightCm + (plus ? 1 : -1)));
      if (id === 'ob-weight') p.weightKg = Math.min(250, Math.max(30, +(p.weightKg + (plus ? 0.5 : -0.5)).toFixed(1)));
      persist();
    };
  });
  document.getElementById('ob-done').onclick = () => {
    state.settings.onboardingDone = true;
    persist();
  };
}

// ---- Diary ----
function renderDiary() {
  const day = state.selectedDate;
  const entries = entriesForDate(day);
  const totals = dayTotals(entries);
  const tg = t();
  const left = tg.kcal - totals.kcal;
  const pct = Math.min(100, (totals.kcal / tg.kcal) * 100);
  const over = totals.kcal > tg.kcal;

  const ring = `
    <div class="ring-wrap">
      <div class="ring">
        <svg width="190" height="190" viewBox="0 0 190 190">
          <circle cx="95" cy="95" r="78" fill="none" stroke="var(--surface-variant)" stroke-width="18"/>
          <circle cx="95" cy="95" r="78" fill="none" stroke="${over ? 'var(--error)' : 'var(--primary)'}"
            stroke-width="18" stroke-linecap="round"
            stroke-dasharray="${2 * Math.PI * 78}" stroke-dashoffset="${2 * Math.PI * 78 * (1 - pct / 100)}"/>
        </svg>
        <div class="ring-center">
          <div class="num" style="color:${over ? 'var(--error)' : ''}">${Math.abs(Math.round(left))}</div>
          <div class="lbl">${left >= 0 ? 'ккал осталось' : 'ккал перебор'}</div>
          <div class="sub">${Math.round(totals.kcal)} / ${tg.kcal}</div>
        </div>
      </div>
    </div>`;

  const macros = state.settings.showMacros ? `
    ${macroBar('Белки', totals.protein, tg.protein, 'var(--protein)')}
    ${macroBar('Жиры', totals.fat, tg.fat, 'var(--fat)')}
    ${macroBar('Углеводы', totals.carbs, tg.carbs, 'var(--carb)')}` : '';

  const mealsHtml = MEALS.map((meal) => {
    const list = entries.filter((e) => e.meal === meal.id);
    if (!list.length) return '';
    const kcal = list.reduce((s, e) => s + e.kcal, 0);
    return `<div class="card meal-group">
      <div class="meal-head"><span>${meal.emoji} ${meal.title}</span><span>${Math.round(kcal)} ккал</span></div>
      ${list.map((e) => `<div class="entry">
        <div class="entry-info"><div>${esc(e.name)}</div>
          <small>${Math.round(e.grams)} г · Б ${Math.round(e.protein)} · Ж ${Math.round(e.fat)} · У ${Math.round(e.carbs)}</small></div>
        <span class="entry-kcal">${Math.round(e.kcal)}</span>
        <button class="entry-del" data-del="${e.id}">✕</button>
      </div>`).join('')}
    </div>`;
  }).join('');

  const empty = entries.length ? '' : `<div class="card" style="text-align:center;padding:24px">
    <div style="font-size:2.5rem">🍽️</div><h2>Пока ничего не добавлено</h2>
    <p class="subtitle">Откройте вкладку «Добавить»</p></div>`;

  const installBanner = (!window.matchMedia('(display-mode: standalone)').matches && deferredInstall)
    ? `<div class="install-banner"><span>Установите приложение на главный экран</span>
       <button id="install-btn">Установить</button></div>` : '';

  return `${installBanner}
    <div class="date-nav">
      <button id="day-prev">‹</button>
      <div class="date-title" id="day-today">
        <strong>${formatDayLabel(day)}</strong>
        <span>нажмите для «Сегодня»</span>
      </div>
      <button id="day-next">›</button>
    </div>
    <div class="card">${ring}${macros}</div>
    <div class="card">💡 <strong>Совет:</strong> ${advice(totals, tg)}</div>
    ${empty}${mealsHtml}`;
}

function macroBar(label, val, goal, color) {
  const pct = goal > 0 ? Math.min(100, (val / goal) * 100) : 0;
  return `<div class="macro"><div class="macro-head"><span>${label}</span><span>${Math.round(val)} / ${goal} г</span></div>
    <div class="macro-bar"><div class="macro-fill" style="width:${pct}%;background:${color}"></div></div></div>`;
}

// ---- Add ----
function renderAdd() {
  return `<h1>Добавить еду</h1>
    <p class="subtitle">Выберите приём пищи и продукт</p>
    <div class="chips" id="meal-chips">${MEALS.map((m) =>
      `<button class="chip ${state._meal === m.id ? 'active' : ''}" data-meal="${m.id}">${m.emoji} ${m.title}</button>`
    ).join('')}</div>
    <input type="search" id="food-search" placeholder="Поиск продукта...">
    <button class="btn btn-ghost" id="create-food" style="margin-bottom:12px">+ Создать свой продукт</button>
    <div id="food-list"></div>
    <div id="portion-modal"></div>`;
}

function renderFoodList(filter = '') {
  const list = allFoods().filter((f) => !filter || f.name.toLowerCase().includes(filter.toLowerCase()));
  const el = document.getElementById('food-list');
  if (!el) return;
  el.innerHTML = list.map((f) => `<div class="food-item" data-food="${f.id}">
    <div><strong>${esc(f.name)}</strong><br><small>${f.category} · Б ${f.protein} · Ж ${f.fat} · У ${f.carbs}</small></div>
    <div class="food-kcal">${Math.round(f.kcal)}<br><small>ккал/100г</small></div>
  </div>`).join('');
  el.querySelectorAll('.food-item').forEach((item) => {
    item.onclick = () => showPortionModal(item.dataset.food);
  });
}

function showPortionModal(foodId) {
  const food = allFoods().find((f) => f.id === foodId);
  if (!food) return;
  const meal = state._meal || 'breakfast';
  const modal = document.getElementById('portion-modal');
  modal.innerHTML = `<div class="modal-backdrop" id="modal-close">
    <div class="modal" onclick="event.stopPropagation()">
      <h2>${esc(food.name)}</h2>
      <input type="number" id="portion-grams" value="100" min="1" placeholder="Вес порции, г">
      <p id="portion-preview" style="margin:8px 0;color:var(--primary);font-weight:600"></p>
      <div class="modal-actions">
        <button class="btn btn-ghost" id="modal-cancel">Отмена</button>
        <button class="btn btn-primary" id="modal-add">Добавить</button>
      </div>
    </div></div>`;
  const gramsInput = document.getElementById('portion-grams');
  const previewEl = document.getElementById('portion-preview');
  const updatePreview = () => {
    const g = +gramsInput.value || 0;
    previewEl.textContent = `Итого: ${Math.round(food.kcal * g / 100)} ккал · Б ${Math.round(food.protein * g / 100)} · Ж ${Math.round(food.fat * g / 100)} · У ${Math.round(food.carbs * g / 100)}`;
  };
  gramsInput.oninput = updatePreview;
  updatePreview();
  document.getElementById('modal-cancel').onclick = () => { modal.innerHTML = ''; };
  document.getElementById('modal-close').onclick = (e) => { if (e.target.id === 'modal-close') modal.innerHTML = ''; };
  document.getElementById('modal-add').onclick = () => {
    const grams = +gramsInput.value;
    if (grams <= 0) return;
    state.entries.push({
      id: crypto.randomUUID(),
      name: food.name,
      meal,
      grams,
      kcal: food.kcal * grams / 100,
      protein: food.protein * grams / 100,
      fat: food.fat * grams / 100,
      carbs: food.carbs * grams / 100,
      dateEpochDay: state.selectedDate,
      timestamp: Date.now(),
    });
    modal.innerHTML = '';
    persist();
    setTab('diary');
  };
}

function showCreateFoodModal() {
  const modal = document.getElementById('portion-modal');
  modal.innerHTML = `<div class="modal-backdrop" id="modal-close">
    <div class="modal" onclick="event.stopPropagation()">
      <h2>Новый продукт</h2>
      <p class="subtitle">Ценность на 100 г</p>
      <input type="text" id="cf-name" placeholder="Название">
      <input type="number" id="cf-kcal" placeholder="Калории, ккал">
      <input type="number" id="cf-p" placeholder="Белки, г">
      <input type="number" id="cf-f" placeholder="Жиры, г">
      <input type="number" id="cf-c" placeholder="Углеводы, г">
      <div class="modal-actions">
        <button class="btn btn-ghost" id="modal-cancel">Отмена</button>
        <button class="btn btn-primary" id="modal-save">Сохранить</button>
      </div>
    </div></div>`;
  document.getElementById('modal-cancel').onclick = () => { modal.innerHTML = ''; };
  document.getElementById('modal-close').onclick = (e) => { if (e.target.id === 'modal-close') modal.innerHTML = ''; };
  document.getElementById('modal-save').onclick = () => {
    const name = document.getElementById('cf-name').value.trim();
    if (!name) return;
    state.customFoods.push({
      id: 'custom_' + crypto.randomUUID(),
      name,
      category: 'Мои продукты',
      kcal: +document.getElementById('cf-kcal').value || 0,
      protein: +document.getElementById('cf-p').value || 0,
      fat: +document.getElementById('cf-f').value || 0,
      carbs: +document.getElementById('cf-c').value || 0,
    });
    modal.innerHTML = '';
    renderFoodList(document.getElementById('food-search')?.value || '');
    persist();
  };
}

// ---- Stats ----
function renderStats() {
  const tg = t();
  const today = epochDay();
  const days = [];
  for (let i = 6; i >= 0; i--) {
    const d = today - i;
    const kcal = dayTotals(entriesForDate(d)).kcal;
    days.push({ d, kcal, label: new Date(d * 86400000).toLocaleDateString('ru', { weekday: 'short' }) });
  }
  const max = Math.max(tg.kcal, ...days.map((x) => x.kcal), 1);
  const logged = days.filter((x) => x.kcal > 0);
  const avg = logged.length ? logged.reduce((s, x) => s + x.kcal, 0) / logged.length : 0;

  return `<h1>Статистика</h1><p class="subtitle">За последние 7 дней</p>
    <div class="card">
      <h2>Калории по дням</h2>
      <div class="chart">${days.map((x) => {
        const h = Math.max(4, (x.kcal / max) * 120);
        const over = x.kcal > tg.kcal;
        return `<div class="bar-col">
          <div class="bar-val">${x.kcal > 0 ? Math.round(x.kcal) : ''}</div>
          <div class="bar ${over ? 'over' : ''}" style="height:${h}px"></div>
          <div class="bar-lbl">${x.label}</div>
        </div>`;
      }).join('')}</div>
    </div>
    <div class="stat-grid">
      <div class="card stat-card"><small>Среднее/день</small><div class="val">${Math.round(avg)}</div><small>ккал</small></div>
      <div class="card stat-card"><small>Норма</small><div class="val">${tg.kcal}</div><small>ккал</small></div>
      <div class="card stat-card"><small>Дней с записями</small><div class="val">${logged.length}</div><small>из 7</small></div>
      <div class="card stat-card"><small>BMR</small><div class="val">${tg.bmr}</div><small>ккал</small></div>
    </div>
    <div class="card">
      <h2>Ваши нормы</h2>
      ${infoRow('Базовый метаболизм (BMR)', tg.bmr + ' ккал')}
      ${infoRow('Суточный расход (TDEE)', tg.tdee + ' ккал')}
      ${infoRow('Цель по калориям', tg.kcal + ' ккал')}
      ${infoRow('Белки', tg.protein + ' г')}
      ${infoRow('Жиры', tg.fat + ' г')}
      ${infoRow('Углеводы', tg.carbs + ' г')}
    </div>`;
}

function infoRow(l, v) {
  return `<div style="display:flex;justify-content:space-between;padding:6px 0"><span>${l}</span><strong>${v}</strong></div>`;
}

// ---- Settings ----
function renderSettings() {
  const s = state.settings;
  const p = state.profile;
  return `<h1>Настройки</h1>
    <div class="card" style="cursor:pointer" id="open-profile">
      <strong>${esc(p.name || 'Профиль и цели')}</strong><br>
      <small style="color:var(--text-muted)">${GENDERS.find(g=>g.id===p.gender)?.title}, ${p.age} лет · ${GOALS.find(g=>g.id===p.goal)?.title}</small>
    </div>
    <h2>Внешний вид</h2>
    <div class="card">
      <div class="chips">${THEMES.map((th) =>
        `<button class="chip ${s.themeMode === th.id ? 'active' : ''}" data-theme="${th.id}">${th.title}</button>`
      ).join('')}</div>
    </div>
    <h2>Дневник</h2>
    <div class="card">
      <div class="switch-row"><div><strong>Показывать БЖУ</strong><small>На главном экране</small></div>
        <input type="checkbox" id="sw-macros" ${s.showMacros ? 'checked' : ''}></div>
      <div class="switch-row"><div><strong>Напоминание о воде</strong><small>${s.dailyWaterGoalMl} мл/день</small></div>
        <input type="checkbox" id="sw-water" ${s.waterReminder ? 'checked' : ''}></div>
    </div>
    <h2>Данные</h2>
    <div class="card">
      <button class="btn btn-danger" id="clear-diary" style="margin-bottom:8px">Очистить дневник</button>
      <button class="btn btn-danger" id="reset-all">Сбросить все данные</button>
    </div>
    <p class="subtitle" style="text-align:center;margin-top:16px">НейроДиетолог PWA · v1.0</p>`;
}

// ---- Profile ----
function renderProfile() {
  const p = state.profile;
  const tg = t();
  return `<div class="top-bar"><button id="profile-back">←</button><h1>Профиль</h1></div>
    <div class="card">
      <input type="text" id="pr-name" value="${esc(p.name)}" placeholder="Имя">
      <p><strong>Пол</strong></p>
      <div class="chips">${GENDERS.map((g) =>
        `<button class="chip ${p.gender === g.id ? 'active' : ''}" data-g="${g.id}">${g.title}</button>`
      ).join('')}</div>
      ${stepperHtml('pr-age', 'Возраст', p.age, 'лет')}
      ${stepperHtml('pr-height', 'Рост', p.heightCm, 'см')}
      ${stepperHtml('pr-weight', 'Вес', p.weightKg.toFixed(1), 'кг')}
    </div>
    <div class="card"><h2>Активность</h2>
      ${ACTIVITIES.map((a) =>
        `<div class="option ${p.activity === a.id ? 'active' : ''}" data-act="${a.id}">${a.title}<small>${a.desc}</small></div>`
      ).join('')}
    </div>
    <div class="card"><h2>Цель</h2>
      ${GOALS.map((g) =>
        `<div class="option ${p.goal === g.id ? 'active' : ''}" data-goal="${g.id}">${g.emoji} ${g.title}</div>`
      ).join('')}
    </div>
    <div class="card"><h2>Формула</h2>
      <div class="chips">${FORMULAS.map((f) =>
        `<button class="chip ${p.formula === f.id ? 'active' : ''}" data-formula="${f.id}">${f.title}</button>`
      ).join('')}</div>
    </div>
    <div class="card" style="text-align:center">
      <h2>Итоговая норма</h2>
      <p style="font-size:1.8rem;font-weight:700;color:var(--primary)">${tg.kcal} ккал</p>
      <p>Б ${tg.protein} · Ж ${tg.fat} · У ${tg.carbs} г</p>
    </div>`;
}

// ---- Bind events ----
function bindTab() {
  document.querySelectorAll('.nav-item').forEach((el) => {
    el.onclick = () => setTab(el.dataset.tab);
  });

  if (tab === 'diary') {
    document.getElementById('day-prev')?.addEventListener('click', () => { state.selectedDate--; persist(); });
    document.getElementById('day-next')?.addEventListener('click', () => { state.selectedDate++; persist(); });
    document.getElementById('day-today')?.addEventListener('click', () => { state.selectedDate = epochDay(); persist(); });
    document.querySelectorAll('[data-del]').forEach((el) => {
      el.onclick = () => { state.entries = state.entries.filter((e) => e.id !== el.dataset.del); persist(); };
    });
    document.getElementById('install-btn')?.addEventListener('click', async () => {
      if (deferredInstall) { await deferredInstall.prompt(); deferredInstall = null; render(); }
    });
  }

  if (tab === 'add') {
    if (!state._meal) state._meal = 'breakfast';
    document.querySelectorAll('#meal-chips .chip').forEach((el) => {
      el.onclick = () => { state._meal = el.dataset.meal; render(); };
    });
    const search = document.getElementById('food-search');
    search.oninput = () => renderFoodList(search.value);
    document.getElementById('create-food').onclick = showCreateFoodModal;
    renderFoodList();
  }

  if (tab === 'settings') {
    document.getElementById('open-profile').onclick = () => setTab('profile');
    document.querySelectorAll('[data-theme]').forEach((el) => {
      el.onclick = () => { state.settings.themeMode = el.dataset.theme; persist(); };
    });
    document.getElementById('sw-macros').onchange = (e) => {
      state.settings.showMacros = e.target.checked; persist();
    };
    document.getElementById('sw-water').onchange = (e) => {
      state.settings.waterReminder = e.target.checked; persist();
    };
    document.getElementById('clear-diary').onclick = () => {
      if (confirm('Очистить все записи дневника?')) { state.entries = []; persist(); }
    };
    document.getElementById('reset-all').onclick = () => {
      if (confirm('Сбросить все данные? Действие необратимо.')) {
        clearAll();
        state = loadState();
        render();
      }
    };
  }

  if (tab === 'profile') {
    const p = state.profile;
    document.getElementById('profile-back').onclick = () => setTab('settings');
    document.getElementById('pr-name').oninput = (e) => { p.name = e.target.value; persist(); };
    document.querySelectorAll('[data-g]').forEach((el) => {
      el.onclick = () => { p.gender = el.dataset.g; persist(); };
    });
    document.querySelectorAll('[data-act]').forEach((el) => {
      el.onclick = () => { p.activity = el.dataset.act; persist(); };
    });
    document.querySelectorAll('[data-goal]').forEach((el) => {
      el.onclick = () => { p.goal = el.dataset.goal; persist(); };
    });
    document.querySelectorAll('[data-formula]').forEach((el) => {
      el.onclick = () => { p.formula = el.dataset.formula; persist(); };
    });
    document.querySelectorAll('.stepper .minus, .stepper .plus').forEach((btn) => {
      btn.onclick = () => {
        const id = btn.dataset.id;
        const plus = btn.classList.contains('plus');
        if (id === 'pr-age') p.age = Math.min(100, Math.max(10, p.age + (plus ? 1 : -1)));
        if (id === 'pr-height') p.heightCm = Math.min(230, Math.max(120, p.heightCm + (plus ? 1 : -1)));
        if (id === 'pr-weight') p.weightKg = Math.min(250, Math.max(30, +(p.weightKg + (plus ? 0.5 : -0.5)).toFixed(1)));
        persist();
      };
    });
  }
}

// Init
if (!['diary', 'add', 'stats', 'settings', 'profile'].includes(tab)) tab = 'diary';
render();
