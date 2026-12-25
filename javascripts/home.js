/*
 * Homepage interactions: the build tool switch with its copy button, the run
 * modes of the JUnit example, and the tabs of the rule groups and features.
 */
(function () {
  "use strict";

  function initInstall(root) {
    var options = root.querySelectorAll("[data-install]");
    var snippets = root.querySelectorAll("[data-install-snippet]");
    var copy = root.querySelector("[data-install-copy]");

    options.forEach(function (option) {
      option.addEventListener("click", function () {
        var name = option.getAttribute("data-install");
        options.forEach(function (o) { o.setAttribute("aria-pressed", String(o === option)); });
        snippets.forEach(function (s) { s.hidden = s.getAttribute("data-install-snippet") !== name; });
      });
    });

    copy.addEventListener("click", function () {
      var shown = root.querySelector("[data-install-snippet]:not([hidden])");
      if (!shown || !navigator.clipboard) return;
      navigator.clipboard.writeText(shown.textContent.trim()).then(function () {
        copy.textContent = "Copied";
        setTimeout(function () { copy.textContent = "Copy"; }, 1600);
      });
    });
  }

  function initRun(root, note) {
    var modes = root.querySelectorAll("[data-mode]");
    var panels = root.querySelectorAll("[data-mode-panel]");

    modes.forEach(function (mode) {
      mode.addEventListener("click", function () {
        var name = mode.getAttribute("data-mode");
        modes.forEach(function (m) { m.setAttribute("aria-pressed", String(m === mode)); });
        panels.forEach(function (p) { p.hidden = p.getAttribute("data-mode-panel") !== name; });
        if (note) note.textContent = mode.getAttribute("data-note");
      });
    });
  }

  function initTabs(root) {
    var tabs = Array.prototype.slice.call(root.querySelectorAll("[role=tab]"));
    var panels = root.querySelectorAll("[role=tabpanel]");

    function select(tab, focus) {
      tabs.forEach(function (t) {
        var selected = t === tab;
        t.setAttribute("aria-selected", String(selected));
        t.tabIndex = selected ? 0 : -1;
      });
      panels.forEach(function (panel) {
        panel.hidden = panel.id !== tab.getAttribute("aria-controls");
      });
      if (focus) tab.focus();
    }

    tabs.forEach(function (tab, index) {
      tab.addEventListener("click", function () { select(tab, false); });
      tab.addEventListener("keydown", function (event) {
        var next = null;
        if (event.key === "ArrowDown" || event.key === "ArrowRight") next = tabs[(index + 1) % tabs.length];
        if (event.key === "ArrowUp" || event.key === "ArrowLeft") next = tabs[(index - 1 + tabs.length) % tabs.length];
        if (event.key === "Home") next = tabs[0];
        if (event.key === "End") next = tabs[tabs.length - 1];
        if (next) {
          event.preventDefault();
          select(next, true);
        }
      });
    });
  }

  function init() {
    var install = document.querySelector("[data-install-root]");
    var run = document.querySelector("[data-run]");
    if (install) initInstall(install);
    if (run) initRun(run, document.querySelector("[data-mode-note]"));
    document.querySelectorAll("[data-tabs]").forEach(initTabs);
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
