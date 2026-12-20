(function () {
  'use strict';

  // ---- Live preview helpers (Website Builder) ---------------------------

  function initAutoSave() {
    var form = document.getElementById('section-form');
    var status = document.getElementById('save-status');
    var iframe = document.getElementById('preview-frame');
    if (!form || !status) return;

    var endpoint = form.getAttribute('data-autosave-url');
    var timer = null;
    var saving = false;

    function setStatus(text, cls) {
      status.textContent = text;
      status.className = 'font-mono text-label-sm uppercase ' + (cls || 'text-on-surface-variant');
    }

    function showErrors(list) {
      // Re-query each time: undo/redo can replace the form's inner HTML.
      var box = document.getElementById('save-errors');
      if (!box) return;
      while (box.firstChild) box.removeChild(box.firstChild);
      if (!list || !list.length) {
        box.classList.add('hidden');
        return;
      }
      box.classList.remove('hidden');
      list.forEach(function (msg) {
        var li = document.createElement('li');
        li.textContent = msg;
        box.appendChild(li);
      });
    }

    function refreshPreview() {
      if (!iframe) return;
      try {
        iframe.contentWindow.location.reload();
      } catch (e) {
        iframe.src = iframe.src;
      }
    }

    function save() {
      if (saving || !endpoint) return;
      saving = true;
      timer = null;
      setStatus('Saving...', 'text-warning');
      var body = new URLSearchParams(new FormData(form)).toString();
      fetch(endpoint, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
          'Accept': 'application/json'
        },
        body: body
      }).then(function (r) { return r.json(); })
        .then(function (data) {
          saving = false;
          if (data && data.ok) {
            showErrors([]);
            setStatus('Draft saved ' + new Date().toLocaleTimeString(), 'text-success');
            refreshPreview();
          } else {
            showErrors(data && data.errors ? data.errors : ['Save failed.']);
            setStatus('Not saved — fix errors', 'text-error');
          }
        })
        .catch(function () {
          saving = false;
          setStatus('Auto-save failed — press Save Draft', 'text-error');
        });
    }

    function schedule() {
      setStatus('Unsaved changes...', 'text-warning');
      clearTimeout(timer);
      timer = setTimeout(save, 700);
    }

    form.addEventListener('input', function (e) {
      if (e.target.closest('[data-no-autosave]')) return;
      schedule();
    });
    form.addEventListener('change', function (e) {
      if (e.target.closest('[data-no-autosave]')) return;
      schedule();
    });
    form.addEventListener('submit', function () {
      clearTimeout(timer);
      timer = null;
    });
    window.addEventListener('beforeunload', function (e) {
      if (timer) {
        e.preventDefault();
        e.returnValue = '';
      }
    });
  }

  function initDeviceModes() {
    var wrap = document.getElementById('preview-wrap');
    if (!wrap) return;
    var buttons = document.querySelectorAll('[data-device]');
    buttons.forEach(function (btn) {
      btn.addEventListener('click', function () {
        buttons.forEach(function (b) {
          b.classList.remove('bg-surface-container', 'border-primary', 'text-primary');
          b.classList.add('border-outline');
        });
        btn.classList.add('bg-surface-container', 'border-primary', 'text-primary');
        btn.classList.remove('border-outline');
        wrap.classList.remove('preview-desktop', 'preview-tablet', 'preview-mobile');
        wrap.classList.add('preview-' + btn.getAttribute('data-device'));
      });
    });
  }

  // ---- Generic indexed-list row engine -----------------------------------
  // list:   <div data-list data-prefix="skills.groups" data-template="tpl-x">
  // row:    <div data-item-row> ... inputs with data-field="name" ... </div>
  // nested inside a row: <div data-list data-item-prefix="items" data-template="tpl-y">
  // add:    <button type="button" data-add-row> inside the list element
  // remove: <button type="button" data-remove-row> inside the row
  // move:   <button type="button" data-move-row="up|down"> inside the row (also
  //         works for scalar lists: an input with data-field="" is named with
  //         the row prefix itself, e.g. projects.projectOrder[0])

  function directRows(list) {
    return Array.prototype.filter.call(list.children, function (c) {
      return c.hasAttribute && c.hasAttribute('data-item-row');
    });
  }

  function renumber(list, parentPrefix) {
    directRows(list).forEach(function (row, i) {
      var prefix;
      if (list.hasAttribute('data-item-prefix')) {
        prefix = parentPrefix + '.' + list.getAttribute('data-item-prefix') + '[' + i + ']';
      } else {
        prefix = list.getAttribute('data-prefix') + '[' + i + ']';
      }
      row.setAttribute('data-full-prefix', prefix);
      row.querySelectorAll('[data-field]').forEach(function (el) {
        if (el.closest('[data-item-row]') !== row) return;
        var field = el.getAttribute('data-field');
        el.name = field ? prefix + '.' + field : prefix;
      });
      row.querySelectorAll('[data-list]').forEach(function (nested) {
        if (nested.closest('[data-item-row]') !== row) return;
        renumber(nested, prefix);
      });
    });
  }

  function topList(list) {
    var current = list;
    while (current.parentElement && current.parentElement.hasAttribute('data-item-row')) {
      var row = current.parentElement;
      if (!row.parentElement) break;
      current = row.parentElement;
    }
    return current;
  }

  function initLists() {
    document.addEventListener('click', function (e) {
      var mv = e.target.closest('[data-move-row]');
      if (mv) {
        var mrow = mv.closest('[data-item-row]');
        if (!mrow || !mrow.parentElement) return;
        var mparent = mrow.parentElement;
        var dir = mv.getAttribute('data-move-row');
        var sib = 'up' === dir ? mrow.previousElementSibling : mrow.nextElementSibling;
        if (!sib || !sib.hasAttribute('data-item-row')) return;
        if ('up' === dir) {
          mparent.insertBefore(mrow, sib);
        } else {
          mparent.insertBefore(sib, mrow);
        }
        renumber(topList(mparent), null);
        // Let the form's auto-save listeners know the order changed.
        mrow.dispatchEvent(new Event('input', { bubbles: true }));
        return;
      }
      var add = e.target.closest('[data-add-row]');
      if (add) {
        var list = add.closest('[data-list]');
        if (!list) return;
        var tpl = document.getElementById(list.getAttribute('data-template'));
        if (!tpl) return;
        var row = tpl.content.firstElementChild.cloneNode(true);
        list.appendChild(row);
        renumber(topList(list), null);
        list.dispatchEvent(new Event('input', { bubbles: true }));
        return;
      }
      var rem = e.target.closest('[data-remove-row]');
      if (rem) {
        var row = rem.closest('[data-item-row]');
        if (!row) return;
        var owner = row.parentElement;
        row.remove();
        if (owner) {
          renumber(topList(owner), null);
          owner.dispatchEvent(new Event('input', { bubbles: true }));
        }
      }
    });
  }

  // Color picker <-> hex text sync (Global Design page).
  function initColorSync() {
    var rows = document.querySelectorAll('[data-color-pair]');
    rows.forEach(function (picker) {
      var row = picker.parentElement;
      var hex = row ? row.querySelector('[data-color-hex]') : null;
      if (!hex) return;
      picker.addEventListener('input', function () {
        hex.value = picker.value.toUpperCase();
      });
      hex.addEventListener('change', function () {
        var v = hex.value.trim();
        if (/^#[0-9a-fA-F]{6}$/.test(v)) picker.value = v;
      });
    });
  }

  // ---- Undo / redo for the section form -----------------------------------
  // Snapshots the whole section form (fields, selects, checkboxes and list
  // rows) so text edits, add/remove row and row reordering can all be undone.
  function initUndoRedo() {
    var form = document.getElementById('section-form');
    if (!form) return;
    var undoBtn = document.querySelector('[data-undo]');
    var redoBtn = document.querySelector('[data-redo]');
    var undoStack = [];
    var redoStack = [];
    var timer = null;

    function snapshot() {
      var clone = form.cloneNode(true);
      var live = form.querySelectorAll('input, textarea, select');
      var copy = clone.querySelectorAll('input, textarea, select');
      for (var i = 0; i < live.length && i < copy.length; i++) {
        var l = live[i];
        var c = copy[i];
        if (l.tagName === 'SELECT') {
          for (var j = 0; j < l.options.length && j < c.options.length; j++) {
            if (l.options[j].selected) c.options[j].setAttribute('selected', '');
            else c.options[j].removeAttribute('selected');
          }
        } else if (l.type === 'checkbox' || l.type === 'radio') {
          if (l.checked) c.setAttribute('checked', '');
          else c.removeAttribute('checked');
        } else if (l.tagName === 'TEXTAREA') {
          c.textContent = l.value;
        } else {
          c.setAttribute('value', l.value);
        }
      }
      return clone.innerHTML;
    }

    function refreshButtons() {
      if (undoBtn) undoBtn.disabled = undoStack.length <= 1;
      if (redoBtn) redoBtn.disabled = redoStack.length === 0;
    }

    function capture() {
      var snap = snapshot();
      if (undoStack.length && undoStack[undoStack.length - 1] === snap) return;
      undoStack.push(snap);
      if (undoStack.length > 50) undoStack.shift();
      redoStack = [];
      refreshButtons();
    }

    function scheduleCapture() {
      clearTimeout(timer);
      timer = setTimeout(capture, 450);
    }

    function apply(snap) {
      form.innerHTML = snap;
      // Let auto-save and the live preview pick up the restored state.
      form.dispatchEvent(new Event('input', { bubbles: true }));
    }

    function undo() {
      if (undoStack.length <= 1) return;
      clearTimeout(timer);
      redoStack.push(undoStack.pop());
      apply(undoStack[undoStack.length - 1]);
      refreshButtons();
    }

    function redo() {
      if (!redoStack.length) return;
      clearTimeout(timer);
      var snap = redoStack.pop();
      undoStack.push(snap);
      apply(snap);
      refreshButtons();
    }

    form.addEventListener('input', scheduleCapture);
    form.addEventListener('change', scheduleCapture);
    if (undoBtn) undoBtn.addEventListener('click', undo);
    if (redoBtn) redoBtn.addEventListener('click', redo);
    document.addEventListener('keydown', function (e) {
      var t = e.target;
      var inField = t && (t.tagName === 'INPUT' || t.tagName === 'TEXTAREA'
        || t.tagName === 'SELECT' || t.isContentEditable);
      if (inField || !(e.ctrlKey || e.metaKey) || e.altKey) return;
      var key = (e.key || '').toLowerCase();
      if (key === 'z') {
        e.preventDefault();
        if (e.shiftKey) redo(); else undo();
      } else if (key === 'y') {
        e.preventDefault();
        redo();
      }
    });
    capture();
    refreshButtons();
  }

  document.addEventListener('DOMContentLoaded', function () {
    initAutoSave();
    initDeviceModes();
    initLists();
    initColorSync();
    initUndoRedo();
  });
})();
