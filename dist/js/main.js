(function () {
  'use strict';

  document.addEventListener('DOMContentLoaded', function () {

    // Mobile navigation toggle (public home)
    var toggle = document.getElementById('mobile-nav-toggle');
    var nav = document.getElementById('mobile-nav');
    if (toggle && nav) {
      toggle.addEventListener('click', function () {
        var isHidden = nav.hasAttribute('hidden');
        if (isHidden) {
          nav.removeAttribute('hidden');
          toggle.setAttribute('aria-expanded', 'true');
        } else {
          nav.setAttribute('hidden', '');
          toggle.setAttribute('aria-expanded', 'false');
        }
      });

      nav.querySelectorAll('a').forEach(function (link) {
        link.addEventListener('click', function () {
          nav.setAttribute('hidden', '');
          toggle.setAttribute('aria-expanded', 'false');
        });
      });
    }

    // Password visibility toggle (admin login)
    var pwToggle = document.getElementById('password-visibility-toggle');
    var pwInput = document.getElementById('admin-password');
    if (pwToggle && pwInput) {
      pwToggle.addEventListener('click', function () {
        var isPassword = pwInput.type === 'password';
        pwInput.type = isPassword ? 'text' : 'password';
        pwToggle.setAttribute('aria-label', isPassword ? 'Hide password' : 'Show password');
      });
    }

    // Contact form — opens user's email client via mailto:
    // Works identically on localhost:8080 and static GitHub Pages.
    var contactForm = document.getElementById('contact-form');
    if (contactForm) {
      var CONTACT_EMAIL = contactForm.getAttribute('data-contact-email') || 'johnmishaelperez@gmail.com';
      var statusEl = document.getElementById('contact-status');

      contactForm.addEventListener('submit', function (e) {
        e.preventDefault();

        var name = (document.getElementById('contact-name').value || '').trim();
        var email = (document.getElementById('contact-email').value || '').trim();
        var message = (document.getElementById('contact-message').value || '').trim();

        if (!name || !email || !message) {
          if (statusEl) {
            statusEl.textContent = 'Please fill in all fields.';
            statusEl.removeAttribute('hidden');
          }
          return;
        }

        var subject = encodeURIComponent('Portfolio Inquiry from ' + name);
        var body = encodeURIComponent(
          message + '\n\n---\nFrom: ' + name + '\nEmail: ' + email
        );

        if (statusEl) {
          statusEl.textContent = 'Opening your email client... If nothing opens, email ' + CONTACT_EMAIL + ' directly.';
          statusEl.removeAttribute('hidden');
        }

        window.location.href = 'mailto:' + CONTACT_EMAIL + '?subject=' + subject + '&body=' + body;
      });
    }

    // Confirmation dialogs for destructive forms (admin).
    // CSP-safe: no inline onsubmit handlers — forms opt in with data-confirm.
    document.addEventListener('submit', function (e) {
      var form = e.target;
      if (form && form.hasAttribute && form.hasAttribute('data-confirm')) {
        if (!window.confirm(form.getAttribute('data-confirm'))) {
          e.preventDefault();
        }
      }
    });

    // Live project card preview (admin project editor).
    // Mirrors the public homepage card without ever publishing anything.
    var projectForm = document.getElementById('project-form');
    var previewCard = document.getElementById('card-preview');
    if (projectForm && previewCard) {
      var pTitle = document.getElementById('preview-title');
      var pSummary = document.getElementById('preview-summary');
      var pCategory = document.getElementById('preview-category');
      var pTools = document.getElementById('preview-tools');
      var pLink = document.getElementById('preview-link');
      var pImageWrap = document.getElementById('preview-image-wrap');
      var pImage = document.getElementById('preview-image');
      var pPlaceholder = document.getElementById('preview-image-placeholder');
      var pUpdated = document.getElementById('preview-updated');

      var field = function (name) {
        return projectForm.querySelector('[name="' + name + '"]');
      };

      var valueOf = function (name) {
        var el = field(name);
        return el && el.value ? el.value.trim() : '';
      };

      var setText = function (el, value, fallback) {
        if (el) el.textContent = value || fallback;
      };

      var updatePreview = function () {
        setText(pTitle, valueOf('title'), 'Project title');
        setText(pSummary, valueOf('summary'), 'Project description will appear here.');
        setText(pCategory, valueOf('category'), 'GRC');
        setText(pLink, valueOf('driveUrl'), 'No Google Drive link yet');

        if (pTools) {
          while (pTools.firstChild) pTools.removeChild(pTools.firstChild);
          valueOf('tools').split(',').forEach(function (part) {
            var label = part.trim();
            if (!label) return;
            var chip = document.createElement('span');
            chip.className = 'font-mono text-label-sm text-on-surface-variant border border-outline px-2 py-0.5 rounded-sm';
            chip.textContent = label;
            pTools.appendChild(chip);
          });
        }

        var cover = valueOf('coverImage');
        if (cover) {
          if (pImage) pImage.setAttribute('src', cover);
          if (pImageWrap) pImageWrap.classList.remove('hidden');
          if (pPlaceholder) pPlaceholder.classList.add('hidden');
        } else {
          if (pImage) pImage.removeAttribute('src');
          if (pImageWrap) pImageWrap.classList.add('hidden');
          if (pPlaceholder) pPlaceholder.classList.remove('hidden');
        }

        if (pUpdated) {
          var today = new Date();
          var pad = function (n) { return (n < 10 ? '0' : '') + n; };
          pUpdated.textContent = 'UPDATED ' + today.getFullYear() + '-' + pad(today.getMonth() + 1) + '-' + pad(today.getDate());
        }
      };

      projectForm.addEventListener('input', updatePreview);
      projectForm.addEventListener('change', updatePreview);
      updatePreview();
    }
  });
})();