/* shared helpers for all pages. Each page sets  var ROOT = '' or '../'  before loading this file */
var ROOT = window.ROOT || '';

function esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
        return {'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c];
    });
}

async function api(url, opts, noRedirect) {
    let r, d;
    try {
        r = await fetch(url, opts);
    } catch (e) {
        return {success: false, message: 'Cannot reach the server. Is Tomcat running?'};
    }
    try {
        d = await r.json();
    } catch (e) {
        d = {success: false, message: 'Server error (' + r.status + ')'};
    }
    if (r.status === 401 && !noRedirect) {
        location.href = ROOT + 'index.html?msg=login';
    }
    return d;
}

function post(url, obj, noRedirect) {
    return api(url, {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: new URLSearchParams(obj)
    }, noRedirect);
}

function msg(id, ok, text) {
    const el = document.getElementById(id);
    if (!el) return;
    el.className = 'alert ' + (ok ? 'ok' : 'err');
    el.textContent = text;
    el.style.display = 'block';
    if (ok) setTimeout(function () { el.style.display = 'none'; }, 5000);
}

function stars(n) {
    n = Number(n) || 0;
    return '<span class="stars">' + '★'.repeat(n) + '☆'.repeat(5 - n) + '</span>';
}

function badge(status) {
    const m = {PENDING: 'Pending', IN_PROGRESS: 'In Progress', RESOLVED: 'Resolved'};
    return '<span class="badge ' + String(status).toLowerCase() + '">' + (m[status] || esc(status)) + '</span>';
}

async function logout() {
    await api(ROOT + 'api/logout', {method: 'POST'}, true);
    location.href = ROOT + 'index.html?msg=logout';
}

function initTabs(cb) {
    const btns = document.querySelectorAll('.tabs button');
    btns.forEach(function (b) {
        b.onclick = function () {
            btns.forEach(function (x) { x.classList.remove('active'); });
            b.classList.add('active');
            document.querySelectorAll('.tab').forEach(function (t) {
                t.style.display = (t.id === 'tab-' + b.dataset.tab) ? 'block' : 'none';
            });
            if (cb) cb(b.dataset.tab);
        };
    });
}

/* prevents seeing a cached page with the Back button after logout */
window.addEventListener('pageshow', function (e) { if (e.persisted) location.reload(); });
