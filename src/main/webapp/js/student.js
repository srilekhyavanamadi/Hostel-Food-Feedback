const DAYS = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'];
const todayName = DAYS[(new Date().getDay() + 6) % 7];
let selDay = todayName;
let rating = 0;
let pendingMeal = null;

async function init() {
    const s = await api(ROOT + 'api/session');
    if (!s.success) return;
    document.getElementById('who').textContent = '👤 ' + s.name + ' (' + s.roll + ')';

    // day buttons
    const bar = document.getElementById('dayBar');
    bar.innerHTML = DAYS.map(function (d) {
        return '<button data-d="' + d + '" class="' + (d === selDay ? 'active' : '') + '">' + d + (d === todayName ? ' (Today)' : '') + '</button>';
    }).join('');
    bar.querySelectorAll('button').forEach(function (b) {
        b.onclick = function () {
            selDay = b.dataset.d;
            bar.querySelectorAll('button').forEach(function (x) { x.classList.toggle('active', x === b); });
            loadMenu();
        };
    });

    // feedback form
    const fbDay = document.getElementById('fbDay');
    fbDay.innerHTML = DAYS.map(function (d) { return '<option' + (d === todayName ? ' selected' : '') + '>' + d + '</option>'; }).join('');
    fbDay.onchange = function () { loadMealOptions(); };
    document.querySelectorAll('#rate span').forEach(function (sp) {
        sp.onclick = function () { setRating(Number(sp.dataset.v)); };
    });

    initTabs(async function (t) {
        if (t === 'menu') loadMenu();
        if (t === 'feedback') { await loadMealOptions(pendingMeal); pendingMeal = null; loadMyFeedback(); }
        if (t === 'complaint') loadMyComplaints();
    });
    loadMenu();
}

/* ---------------- MENU ---------------- */
async function loadMenu() {
    const grid = document.getElementById('menuGrid');
    grid.innerHTML = '<div class="empty">Loading...</div>';
    const d = await api(ROOT + 'api/menu?day=' + encodeURIComponent(selDay));
    if (!d.success) { grid.innerHTML = '<div class="alert err" style="display:block">' + esc(d.message) + '</div>'; return; }
    if (d.data.length === 0) { grid.innerHTML = '<div class="empty">No menu has been published for ' + selDay + ' yet.</div>'; return; }
    const icon = {Breakfast: '🌅', Lunch: '🍛', Snacks: '☕', Dinner: '🌙'};
    grid.innerHTML = d.data.map(function (m) {
        return '<div class="card meal"><div class="tag">' + esc(m.day_of_week) + '</div>'
            + '<h3>' + (icon[m.meal_type] || '') + ' ' + esc(m.meal_type) + '</h3>'
            + '<div class="items">' + esc(m.item_name) + '</div>'
            + '<button class="btn small" style="margin-top:10px" onclick="rateMeal(' + m.id + ')">⭐ Rate this meal</button></div>';
    }).join('');
}

function rateMeal(id) {
    pendingMeal = id;
    document.getElementById('fbDay').value = selDay;
    document.querySelector('[data-tab=feedback]').click();
}

/* ---------------- FEEDBACK ---------------- */
function setRating(v) {
    rating = v;
    document.querySelectorAll('#rate span').forEach(function (sp) {
        sp.classList.toggle('on', Number(sp.dataset.v) <= v);
    });
}

async function loadMealOptions(selectId) {
    const day = document.getElementById('fbDay').value;
    const sel = document.getElementById('fbMeal');
    const d = await api(ROOT + 'api/menu?day=' + encodeURIComponent(day));
    if (!d.success || d.data.length === 0) {
        sel.innerHTML = '<option value="">No menu for ' + day + '</option>';
        return;
    }
    sel.innerHTML = d.data.map(function (m) {
        return '<option value="' + m.id + '">' + esc(m.meal_type) + ' - ' + esc(m.item_name) + '</option>';
    }).join('');
    if (selectId) sel.value = selectId;
}

async function submitFeedback() {
    const menuId = document.getElementById('fbMeal').value;
    if (!menuId) return msg('fbAlert', false, 'Please select a meal.');
    if (rating === 0) return msg('fbAlert', false, 'Please give a star rating.');
    const d = await post(ROOT + 'api/feedback', {
        menuId: menuId, rating: rating, text: document.getElementById('fbText').value
    });
    msg('fbAlert', d.success, d.message);
    if (d.success) {
        document.getElementById('fbText').value = '';
        setRating(0);
        loadMyFeedback();
    }
}

async function loadMyFeedback() {
    const box = document.getElementById('myFeedback');
    const d = await api(ROOT + 'api/feedback');
    if (!d.success) { box.innerHTML = '<div class="empty">' + esc(d.message) + '</div>'; return; }
    if (d.data.length === 0) { box.innerHTML = '<div class="empty">You have not submitted any feedback yet.</div>'; return; }
    box.innerHTML = '<table><tr><th>Date</th><th>Day</th><th>Meal</th><th>Items</th><th>Rating</th><th>Comments</th></tr>'
        + d.data.map(function (f) {
            return '<tr><td>' + esc(f.fdate) + '</td><td>' + esc(f.day_of_week) + '</td><td>' + esc(f.meal_type)
                + '</td><td>' + esc(f.item_name) + '</td><td>' + stars(f.rating) + '</td><td>' + esc(f.feedback_text) + '</td></tr>';
        }).join('') + '</table>';
}

/* ---------------- COMPLAINTS ---------------- */
async function raiseComplaint() {
    const cat = document.getElementById('cmCat').value;
    const desc = document.getElementById('cmDesc').value;
    if (!cat) return msg('cmAlert', false, 'Please select a category.');
    if (desc.trim().length < 5) return msg('cmAlert', false, 'Please describe your complaint.');
    const anon = document.querySelector('input[name=cmWho]:checked').value === 'anon';
    const d = await post(ROOT + 'api/complaints', {category: cat, description: desc, anonymous: anon ? 'true' : 'false'});
    msg('cmAlert', d.success, d.message);
    if (d.success) {
        document.getElementById('cmDesc').value = '';
        document.getElementById('cmCat').value = '';
        loadMyComplaints();
    }
}

async function loadMyComplaints() {
    const box = document.getElementById('myComplaints');
    const d = await api(ROOT + 'api/complaints');
    if (!d.success) { box.innerHTML = '<div class="empty">' + esc(d.message) + '</div>'; return; }
    if (d.data.length === 0) { box.innerHTML = '<div class="empty">No complaints raised yet.</div>'; return; }
    box.innerHTML = '<table><tr><th>#</th><th>Category</th><th>Description</th><th>Submitted As</th><th>Status</th><th>Warden Remarks</th><th>Raised On</th></tr>'
        + d.data.map(function (c) {
            return '<tr><td>' + c.id + '</td><td>' + esc(c.category) + '</td><td>' + esc(c.description) + '</td><td>'
                + (c.is_anonymous == 1 ? '🕵️ Anonymous' : '👤 My name') + '</td><td>' + badge(c.status) + '</td><td>' + (c.admin_remarks ? esc(c.admin_remarks) : '-') + '</td><td>' + esc(c.created_on) + '</td></tr>';
        }).join('') + '</table>';
}

init();
