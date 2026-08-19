import "./styles.css";
import { categoryMeta, lessons, sourceLibrary, getLesson } from "./curriculum.js";

const app = document.querySelector("#app");
const storageKey = "sharno-academy-progress-v1";
const defaultState = {
  completed: [],
  drafts: {},
  activeLesson: lessons[0].id,
  streak: 1,
  lastVisit: new Date().toISOString().slice(0, 10)
};

let state = loadState();
let route = location.hash.slice(1) || "map";
let searchQuery = "";
let selectedCategory = "all";

function loadState() {
  try {
    const saved = JSON.parse(localStorage.getItem(storageKey) || "{}");
    const today = new Date().toISOString().slice(0, 10);
    const yesterday = new Date(Date.now() - 86400000).toISOString().slice(0, 10);
    const streak = saved.lastVisit === yesterday
      ? (saved.streak || 0) + 1
      : saved.lastVisit === today ? (saved.streak || 1) : 1;
    return { ...defaultState, ...saved, streak, lastVisit: today };
  } catch {
    return { ...defaultState };
  }
}

function saveState() {
  localStorage.setItem(storageKey, JSON.stringify(state));
}

function escapeHtml(value = "") {
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function progress() {
  const completed = new Set(state.completed);
  const xp = lessons.filter((item) => completed.has(item.id)).reduce((sum, item) => sum + item.xp, 0);
  return {
    count: completed.size,
    percent: Math.round((completed.size / lessons.length) * 100),
    xp,
    rank: xp < 500 ? "Новичок" : xp < 1500 ? "Моддер" : xp < 3000 ? "Клиентщик" : "Архитектор"
  };
}

function isUnlocked(index) {
  return index === 0 || state.completed.includes(lessons[index - 1].id) || state.completed.includes(lessons[index].id);
}

function navigate(nextRoute) {
  location.hash = nextRoute;
}

function renderShell(content) {
  const p = progress();
  app.innerHTML = `
    <div class="app-shell">
      <header class="topbar">
        <button class="brand" data-route="map" aria-label="На карту курса">
          <span class="brand-cube"><i></i><i></i><i></i></span>
          <span>Sharno <b>Academy</b></span>
        </button>
        <nav class="topnav" aria-label="Основная навигация">
          <button class="${route === "map" ? "active" : ""}" data-route="map">Карта</button>
          <button class="${route === "catalog" ? "active" : ""}" data-route="catalog">Каталог</button>
          <button class="${route === "sources" ? "active" : ""}" data-route="sources">Источники</button>
        </nav>
        <div class="profile">
          <span class="streak" title="Серия дней">🔥 ${state.streak}</span>
          <span class="xp">${p.xp} XP</span>
          <span class="avatar">A</span>
        </div>
      </header>
      <aside class="sidebar">
        <div class="side-progress">
          <div class="side-progress-label"><span>${p.rank}</span><b>${p.percent}%</b></div>
          <div class="progress-track"><i style="width:${p.percent}%"></i></div>
          <small>${p.count} из ${lessons.length} уровней</small>
        </div>
        <div class="side-title">Направления</div>
        <div class="side-categories">
          ${Object.entries(categoryMeta).map(([key, meta]) => {
            const items = lessons.filter((item) => item.category === key);
            const done = items.filter((item) => state.completed.includes(item.id)).length;
            return `<button data-filter="${key}" style="--cat:${meta.color}">
              <span class="side-icon">${meta.icon}</span>
              <span><b>${meta.short}</b><small>${done}/${items.length}</small></span>
            </button>`;
          }).join("")}
        </div>
      </aside>
      <main class="main-content">${content}</main>
    </div>`;
}

function renderMap() {
  const p = progress();
  const activeIndex = Math.max(0, lessons.findIndex((item) => item.id === state.activeLesson));
  renderShell(`
    <section class="hero">
      <div>
        <span class="eyebrow">Fabric 1.21.4 · Java 21 · твой исходный код</span>
        <h1>Научись создавать<br><em>Minecraft-клиент</em></h1>
        <p>От первого класса и Sprint до MSDF-шрифтов, packet rotation, KillAura, GlowESP и собственного HUD.</p>
        <div class="hero-actions">
          <button class="primary" data-open="${lessons[activeIndex].id}">Продолжить обучение <span>→</span></button>
          <button class="secondary" data-route="catalog">Все ${lessons.length} уровней</button>
        </div>
      </div>
      <div class="hero-visual" aria-hidden="true">
        <div class="world-grid"></div>
        <div class="pixel-sun"></div>
        <div class="block block-one"><i></i><i></i><i></i></div>
        <div class="block block-two"><i></i><i></i><i></i></div>
        <div class="code-float"><span>public class</span><b>Module</b><small>{ onTick(); }</small></div>
      </div>
    </section>
    <section class="dashboard">
      <article class="stat-card">
        <span>Твой прогресс</span><b>${p.percent}%</b>
        <div class="progress-track large"><i style="width:${p.percent}%"></i></div>
        <small>${p.count} уровней завершено</small>
      </article>
      <article class="stat-card"><span>Опыт</span><b>${p.xp} <small>XP</small></b><p>${p.rank}</p></article>
      <article class="stat-card"><span>Серия</span><b>${state.streak} <small>дн.</small></b><p>Возвращайся завтра</p></article>
      <article class="stat-card"><span>Практика</span><b>${lessons.filter((l) => l.task).length}</b><p>задач и игровых тестов</p></article>
    </section>
    <section class="path-section">
      <div class="section-heading">
        <div><span class="eyebrow">Учебный маршрут</span><h2>Карта уровней</h2></div>
        <p>Каждый урок использует реальные классы проекта. Проходи по порядку или открой уровень для просмотра.</p>
      </div>
      <div class="learning-path">
        ${lessons.slice(0, 30).map((item, index) => {
          const meta = categoryMeta[item.category];
          const done = state.completed.includes(item.id);
          return `<div class="path-row ${index % 2 ? "reverse" : ""}">
            <div class="path-copy">
              <span>${meta.title}</span>
              <h3>${escapeHtml(item.title)}</h3>
              <p>${escapeHtml(item.subtitle)}</p>
            </div>
            <button class="level-node ${done ? "done" : ""} ${!isUnlocked(index) ? "locked" : ""}"
              style="--cat:${meta.color}" data-open="${item.id}" aria-label="Уровень ${item.level}: ${escapeHtml(item.title)}">
              <span>${done ? "✓" : item.level}</span>
              <small>${item.xp} XP</small>
            </button>
            <div class="path-art" style="--cat:${meta.color}">
              <b>${meta.icon}</b><i></i><i></i>
            </div>
          </div>`;
        }).join("")}
      </div>
      <div class="labs-banner">
        <div><span class="eyebrow">После основной кампании</span><h3>18 исследовательских лабораторий</h3>
        <p>Scissor, fallback fonts, shield breaker, ShaderToy, диагностика чёрного экрана и другие темы.</p></div>
        <button class="secondary light" data-route="catalog">Открыть лаборатории →</button>
      </div>
    </section>
  `);
}

function renderCatalog() {
  const filtered = lessons.filter((item) => {
    const categoryMatch = selectedCategory === "all" || item.category === selectedCategory;
    const haystack = `${item.title} ${item.subtitle} ${categoryMeta[item.category].title}`.toLowerCase();
    return categoryMatch && haystack.includes(searchQuery.toLowerCase());
  });
  renderShell(`
    <section class="page-head">
      <span class="eyebrow">Полная программа</span>
      <h1>Каталог уроков</h1>
      <p>Основная кампания и лаборатории по реальным файлам Sharno.</p>
    </section>
    <section class="catalog-tools">
      <label class="search"><span>⌕</span><input id="catalog-search" value="${escapeHtml(searchQuery)}" placeholder="Поиск: Sprint, fonts, mixin..." /></label>
      <div class="filter-chips">
        <button data-filter="all" class="${selectedCategory === "all" ? "active" : ""}">Все</button>
        ${Object.entries(categoryMeta).map(([key, meta]) =>
          `<button data-filter="${key}" class="${selectedCategory === key ? "active" : ""}" style="--cat:${meta.color}">${meta.short}</button>`
        ).join("")}
      </div>
    </section>
    <section class="lesson-grid">
      ${filtered.map((item) => {
        const meta = categoryMeta[item.category];
        const done = state.completed.includes(item.id);
        return `<article class="lesson-card" style="--cat:${meta.color}">
          <div class="lesson-card-top"><span>${meta.icon}</span><small>Уровень ${item.level}</small>${done ? "<i>✓</i>" : ""}</div>
          <h3>${escapeHtml(item.title)}</h3>
          <p>${escapeHtml(item.subtitle)}</p>
          <div class="lesson-meta"><span>${item.difficulty}</span><span>${item.estimated}</span><b>+${item.xp} XP</b></div>
          <button data-open="${item.id}">${done ? "Повторить" : "Открыть"} <span>→</span></button>
        </article>`;
      }).join("") || `<div class="empty-state"><b>Ничего не найдено</b><p>Измени запрос или категорию.</p></div>`}
    </section>
  `);
  const input = document.querySelector("#catalog-search");
  input?.addEventListener("input", (event) => {
    searchQuery = event.target.value;
    renderCatalog();
    bindGlobal();
    document.querySelector("#catalog-search")?.focus();
  });
}

function renderSources() {
  renderShell(`
    <section class="page-head">
      <span class="eyebrow">Проверенная библиотека</span>
      <h1>Источники и совместимость</h1>
      <p>Ссылки предоставлены владельцем проекта. Перед использованием конкретной идеи проверь доступность темы, версию Minecraft и mappings; код Sharno остаётся главным эталоном.</p>
    </section>
    <section class="compat-note">
      <span>!</span><div><b>Правило совместимости</b><p>Не копируй class/method names между Forge, Mojmap и Yarn. Сначала найди эквивалент в текущих mappings, затем собери проект.</p></div>
    </section>
    <section class="source-list">
      ${sourceLibrary.map((source) => `<article class="${source.kind === "Исключено" ? "excluded" : ""}">
        <span class="source-kind">${source.kind}</span>
        <div><h3>${escapeHtml(source.title)}</h3><p>${escapeHtml(source.note)}</p><small>Использование: ${source.usedIn}</small></div>
        <a href="${source.url}" target="_blank" rel="noreferrer">Открыть ↗</a>
      </article>`).join("")}
    </section>
  `);
}

function codeBlock(code, label = "Код из проекта") {
  return `<div class="code-card">
    <div class="code-head"><span>${label}</span><button data-copy>Копировать</button></div>
    <pre><code>${escapeHtml(code)}</code></pre>
  </div>`;
}

function renderTask(item) {
  const task = item.task;
  const draft = state.drafts[item.id] || task.starter || "";
  if (task.type === "quiz") {
    return `<div class="practice-card">
      <span class="practice-label">Контрольный вопрос</span>
      <h2>${escapeHtml(task.title)}</h2><p>${escapeHtml(task.prompt)}</p>
      <div class="answer-list">${task.options.map((option, index) =>
        `<label><input type="radio" name="task-answer" value="${index}"><span>${escapeHtml(option)}</span></label>`
      ).join("")}</div>
      <button class="primary" id="check-task">Проверить ответ</button>
      <div class="task-result" id="task-result"></div>
    </div>`;
  }
  if (task.type === "field") {
    return `<div class="practice-card">
      <span class="practice-label">Практика в игре</span>
      <h2>${escapeHtml(task.title)}</h2><p>${escapeHtml(task.prompt)}</p>
      <textarea id="task-editor" class="field-editor" placeholder="${escapeHtml(task.placeholder)}">${escapeHtml(draft)}</textarea>
      <div class="editor-footer"><small>Минимум ${task.minLength} символов</small><button class="primary" id="check-task">Сохранить отчёт</button></div>
      <div class="task-result" id="task-result"></div>
    </div>`;
  }
  return `<div class="practice-card">
    <span class="practice-label">Задача с автопроверкой</span>
    <h2>${escapeHtml(task.title)}</h2><p>${escapeHtml(task.prompt)}</p>
    <div class="editor-shell">
      <div class="editor-top"><span>Solution.java</span><small>локальная проверка структуры</small></div>
      <textarea id="task-editor" spellcheck="false">${escapeHtml(draft)}</textarea>
    </div>
    <div class="editor-footer">
      <button class="hint-button" id="show-solution">Показать решение</button>
      <button class="primary" id="check-task">Проверить код</button>
    </div>
    <div class="task-result" id="task-result"></div>
    <div id="solution-box" class="solution-box" hidden>${codeBlock(task.solution, "Эталонное решение")}</div>
  </div>`;
}

function renderLesson(id) {
  const item = getLesson(id);
  state.activeLesson = item.id;
  saveState();
  const index = lessons.findIndex((lesson) => lesson.id === item.id);
  const meta = categoryMeta[item.category];
  const done = state.completed.includes(item.id);
  const categoryItems = lessons.filter((lesson) => lesson.category === item.category);
  const categoryDone = categoryItems.filter((lesson) => state.completed.includes(lesson.id)).length;
  renderShell(`
    <section class="lesson-page" style="--cat:${meta.color}">
      <div class="lesson-breadcrumb"><button data-route="catalog">Каталог</button><span>/</span><b>${meta.title}</b></div>
      <div class="lesson-titlebar">
        <div><span class="lesson-level">Уровень ${item.level}</span><h1>${escapeHtml(item.title)}</h1><p>${escapeHtml(item.subtitle)}</p></div>
        <div class="lesson-facts"><span>${item.difficulty}</span><span>${item.estimated}</span><b>+${item.xp} XP</b></div>
      </div>
      <div class="lesson-layout">
        <article class="lesson-body">
          <section>
            <span class="eyebrow">Теория</span>
            ${item.theory.map((paragraph, i) => `<div class="theory-point"><span>${i + 1}</span><p>${escapeHtml(paragraph)}</p></div>`).join("")}
            ${item.terms.length ? `<div class="term-row">${item.terms.map((term) => `<code>${term}</code>`).join("")}</div>` : ""}
          </section>
          <section>
            <div class="source-path"><span>Файл проекта</span><code>${escapeHtml(item.sourcePath)}</code></div>
            ${codeBlock(item.code)}
          </section>
          ${item.checkpoints.length ? `<section class="checkpoint-card"><span class="eyebrow">Проверь понимание</span>
            ${item.checkpoints.map((check, qIndex) => `<div class="mini-question" data-answer="${check.answer}">
              <b>${qIndex + 1}. ${escapeHtml(check.q)}</b>
              <div>${check.options.map((option, optionIndex) =>
                `<button data-mini-answer="${optionIndex}">${escapeHtml(option)}</button>`
              ).join("")}</div>
            </div>`).join("")}
          </section>` : ""}
          <section>${renderTask(item)}</section>
          <div class="lesson-nav">
            <button class="secondary" ${index === 0 ? "disabled" : ""} data-open="${lessons[Math.max(0, index - 1)].id}">← Предыдущий</button>
            <button class="complete-button ${done ? "done" : ""}" id="complete-lesson">${done ? "✓ Уровень завершён" : "Завершить уровень"}</button>
            <button class="secondary" ${index === lessons.length - 1 ? "disabled" : ""} data-open="${lessons[Math.min(lessons.length - 1, index + 1)].id}">Следующий →</button>
          </div>
        </article>
        <aside class="lesson-toc">
          <div class="toc-icon">${meta.icon}</div>
          <b>${meta.title}</b><p>${meta.description}</p>
          <div class="toc-progress"><span>Прогресс категории</span><b>${categoryDone}/${categoryItems.length}</b></div>
          <div class="progress-track"><i style="width:${Math.round(categoryDone / categoryItems.length * 100)}%"></i></div>
          <small>Автопроверка проверяет структуру. Финальная истина — clean build и проверка в игре.</small>
        </aside>
      </div>
    </section>
  `);
  bindLesson(item);
}

function checkTask(item) {
  const task = item.task;
  let passed = false;
  let messages = [];
  if (task.type === "quiz") {
    const checked = document.querySelector('input[name="task-answer"]:checked');
    passed = Boolean(checked) && Number(checked.value) === task.answer;
    messages = [checked ? (passed ? "Верно — логика выбрана правильно." : "Пока неверно. Вернись к теории.") : "Выбери один вариант."];
  } else {
    const editor = document.querySelector("#task-editor");
    const value = editor?.value || "";
    state.drafts[item.id] = value;
    saveState();
    if (task.type === "field") {
      passed = value.trim().length >= task.minLength;
      messages = [passed ? "Отчёт сохранён. Практика зафиксирована." : `Нужно ещё ${Math.max(0, task.minLength - value.trim().length)} символов наблюдений.`];
    } else {
      const failed = task.checks.filter((check) => {
        if (check.kind === "contains") return !value.includes(check.value);
        if (check.kind === "regex") return !(new RegExp(check.value, "m")).test(value);
        return false;
      });
      passed = failed.length === 0;
      messages = passed ? ["Все структурные проверки пройдены. Теперь проверь компиляцию."] : failed.map((check) => check.message);
    }
  }
  const result = document.querySelector("#task-result");
  if (result) {
    result.className = `task-result ${passed ? "success" : "error"}`;
    result.innerHTML = `<b>${passed ? "Готово" : "Есть что исправить"}</b>${messages.map((message) => `<span>${escapeHtml(message)}</span>`).join("")}`;
  }
  if (passed) document.querySelector("#complete-lesson")?.classList.add("ready");
}

function bindLesson(item) {
  document.querySelector("#check-task")?.addEventListener("click", () => checkTask(item));
  document.querySelector("#show-solution")?.addEventListener("click", () => {
    const box = document.querySelector("#solution-box");
    if (box) box.hidden = !box.hidden;
  });
  document.querySelector("#task-editor")?.addEventListener("input", (event) => {
    state.drafts[item.id] = event.target.value;
    saveState();
  });
  document.querySelector("#complete-lesson")?.addEventListener("click", () => {
    if (!state.completed.includes(item.id)) state.completed.push(item.id);
    else state.completed = state.completed.filter((id) => id !== item.id);
    saveState();
    renderLesson(item.id);
    bindGlobal();
  });
  document.querySelectorAll(".mini-question").forEach((question) => {
    question.querySelectorAll("[data-mini-answer]").forEach((button) => button.addEventListener("click", () => {
      question.querySelectorAll("button").forEach((item) => item.classList.remove("correct", "wrong"));
      const correct = Number(button.dataset.miniAnswer) === Number(question.dataset.answer);
      button.classList.add(correct ? "correct" : "wrong");
      if (!correct) question.querySelector(`[data-mini-answer="${question.dataset.answer}"]`)?.classList.add("correct");
    }));
  });
}

function bindGlobal() {
  document.querySelectorAll("[data-route]").forEach((button) =>
    button.addEventListener("click", () => navigate(button.dataset.route))
  );
  document.querySelectorAll("[data-open]").forEach((button) =>
    button.addEventListener("click", () => navigate(`lesson/${button.dataset.open}`))
  );
  document.querySelectorAll("[data-filter]").forEach((button) =>
    button.addEventListener("click", () => {
      selectedCategory = button.dataset.filter;
      if (route !== "catalog") navigate("catalog");
      else render();
    })
  );
  document.querySelectorAll("[data-copy]").forEach((button) =>
    button.addEventListener("click", async () => {
      const text = button.closest(".code-card")?.querySelector("code")?.textContent || "";
      await navigator.clipboard.writeText(text);
      button.textContent = "Скопировано";
      setTimeout(() => { button.textContent = "Копировать"; }, 1200);
    })
  );
}

function render() {
  route = location.hash.slice(1) || "map";
  if (route.startsWith("lesson/")) renderLesson(route.split("/")[1]);
  else if (route === "catalog") renderCatalog();
  else if (route === "sources") renderSources();
  else renderMap();
  bindGlobal();
  window.scrollTo({ top: 0, behavior: "instant" });
}

window.addEventListener("hashchange", render);
render();
