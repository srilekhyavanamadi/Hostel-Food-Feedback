let menuRows = [];
let feedbackRows = [];

async function init() {
    const s = await api(ROOT + 'api/session');
    if (!s.success) return;
    document.getElementById('who').textContent = '👤 ' + s.name;
    initTabs(function (t) {
        if (t === 'overview') loadStats();
        if (t === 'menu') loadMenu();
        if (t === 'feedback') loadFeedback();
        if (t === 'complaints') loadComplaints();
    });
    loadStats();
}

/* ---------------- OVERVIEW ---------------- */
async function loadStats() {
    const d = await api(ROOT + 'api/stats');
    if (!d.success) { document.getElementById('stats').innerHTML = '<div class="alert err" style="display:block">' + esc(d.message) + '</div>'; return; }
    const items = [
        ['👨‍🎓', d.students, 'Registered Students'],
        ['💬', d.feedbackCount, 'Feedback Received'],
        ['⭐', d.avgRating, 'Average Rating (out of 5)'],
        ['🟡', d.pending, 'Pending Complaints'],
        ['🔵', d.inProgress, 'In Progress'],
        ['🟢', d.resolved, 'Resolved']
    ];
    document.getElementById('stats').innerHTML = items.map(function (i) {
        return '<div class="card stat"><div style="font-size:26px">' + i[0] + '</div><div class="num">' + i[1] + '</div><div class="lbl">' + i[2] + '</div></div>';
    }).join('');

    const bars = document.getElementById('bars');
    if (!d.byMeal || d.byMeal.length === 0) { bars.innerHTML = '<div class="empty">No ratings submitted yet.</div>'; return; }
    bars.innerHTML = d.byMeal.map(function (m) {
        return '<div class="bar-row"><div class="name">' + esc(m.meal_type) + '</div><div class="bar-bg"><div class="bar" style="width:'
            + (m.avg_rating / 5 * 100) + '%"></div></div><div class="val">' + m.avg_rating + ' / 5 (' + m.cnt + ')</div></div>';
    }).join('');
}

/* ---------------- MENU MANAGEMENT ---------------- */
async function loadMenu() {
    const box = document.getElementById('menuTable');
    const d = await api(ROOT + 'api/menu');
    if (!d.success) { box.innerHTML = '<div class="empty">' + esc(d.message) + '</div>'; return; }
    menuRows = d.data;
    if (menuRows.length === 0) { box.innerHTML = '<div class="empty">No menu items. Add one above.</div>'; return; }
    box.innerHTML = '<table><tr><th>Day</th><th>Meal</th><th>Items</th><th>Actions</th></tr>'
        + menuRows.map(function (m, i) {
            return '<tr><td>' + esc(m.day_of_week) + '</td><td>' + esc(m.meal_type) + '</td><td>' + esc(m.item_name)
                + '</td><td><div class="row-actions"><button class="btn small" onclick="editMenu(' + i + ')">Edit</button>'
                + '<button class="btn small danger" onclick="deleteMenu(' + m.id + ')">Delete</button></div></td></tr>';
        }).join('') + '</table>';
}

function editMenu(i) {
    const m = menuRows[i];
    document.getElementById('mId').value = m.id;
    document.getElementById('mDay').value = m.day_of_week;
    document.getElementById('mMeal').value = m.meal_type;
    document.getElementById('mItems').value = m.item_name;
    document.getElementById('formTitle').textContent = 'Update Menu Item';
    document.getElementById('saveBtn').textContent = 'Update Menu';
    document.getElementById('cancelBtn').style.display = 'inline-block';
    window.scrollTo({top: 0, behavior: 'smooth'});
}

function resetMenuForm() {
    document.getElementById('mId').value = '';
    document.getElementById('mItems').value = '';
    document.getElementById('formTitle').textContent = 'Add Menu Item';
    document.getElementById('saveBtn').textContent = 'Add Menu';
    document.getElementById('cancelBtn').style.display = 'none';
}

async function saveMenu() {
    const id = document.getElementById('mId').value;
    const items = document.getElementById('mItems').value.trim();
    if (!items) return msg('mAlert', false, 'Please enter the menu items.');
    const d = await post(ROOT + 'api/menu', {
        action: id ? 'update' : 'add', id: id,
        day: document.getElementById('mDay').value, meal: document.getElementById('mMeal').value, items: items
    });
    msg('mAlert', d.success, d.message);
    if (d.success) { resetMenuForm(); loadMenu(); }
}

async function deleteMenu(id) {
    if (!confirm('Delete this menu item? Feedback given for it will also be removed.')) return;
    const d = await post(ROOT + 'api/menu', {action: 'delete', id: id});
    msg('mAlert', d.success, d.message);
    if (d.success) loadMenu();
}

/* ---------------- FEEDBACK ---------------- */
async function loadFeedback() {
    const d = await api(ROOT + 'api/feedback');
    if (!d.success) { document.getElementById('fbTable').innerHTML = '<div class="empty">' + esc(d.message) + '</div>'; return; }
    feedbackRows = d.data;
    renderFeedback();
}

function renderFeedback() {
    const f = document.getElementById('fMeal').value;
    const rows = feedbackRows.filter(function (r) { return !f || r.meal_type === f; });
    const box = document.getElementById('fbTable');
    if (rows.length === 0) { box.innerHTML = '<div class="empty">No feedback found.</div>'; return; }
    box.innerHTML = '<table><tr><th>Date</th><th>Student</th><th>Day</th><th>Meal</th><th>Items</th><th>Rating</th><th>Comments</th></tr>'
        + rows.map(function (r) {
            return '<tr><td>' + esc(r.fdate) + '</td><td>' + esc(r.full_name) + '<br><small>' + esc(r.roll_no) + '</small></td><td>'
                + esc(r.day_of_week) + '</td><td>' + esc(r.meal_type) + '</td><td>' + esc(r.item_name) + '</td><td>'
                + stars(r.rating) + '</td><td>' + esc(r.feedback_text) + '</td></tr>';
        }).join('') + '</table>';
}

/* ---------------- COMPLAINTS ---------------- */
async function loadComplaints() {
    const box = document.getElementById('cTable');
    const st = document.getElementById('cStatus').value;
    const d = await api(ROOT + 'api/complaints' + (st ? '?status=' + st : ''));
    if (!d.success) { box.innerHTML = '<div class="empty">' + esc(d.message) + '</div>'; return; }
    if (d.data.length === 0) { box.innerHTML = '<div class="empty">No complaints found.</div>'; return; }
    box.innerHTML = '<table><tr><th>#</th><th>Student</th><th>Category</th><th>Description</th><th>Raised</th><th>Status</th><th>Update</th></tr>'
        + d.data.map(function (c) {
            const opts = ['PENDING', 'IN_PROGRESS', 'RESOLVED'].map(function (s) {
                return '<option value="' + s + '"' + (s === c.status ? ' selected' : '') + '>' + s.replace('_', ' ') + '</option>';
            }).join('');
            return '<tr><td>' + c.id + '</td><td>' + (c.is_anonymous == 1 ? '🕵️ <b>Anonymous</b><br><small>identity hidden</small>' : esc(c.full_name) + '<br><small>' + esc(c.roll_no) + ' | Room ' + esc(c.room_no) + '</small>') + '</td><td>'
                + esc(c.category) + '</td><td>' + esc(c.description) + '</td><td>' + esc(c.created_on) + '</td><td>' + badge(c.status)
                + '</td><td><select id="st-' + c.id + '">' + opts + '</select><br>'
                + '<input id="rm-' + c.id + '" placeholder="Remarks" value="' + esc(c.admin_remarks) + '" style="margin-top:6px"><br>'
                + '<button class="btn small" style="margin-top:6px" onclick="updateComplaint(' + c.id + ')">Update</button></td></tr>';
        }).join('') + '</table>';
}

async function updateComplaint(id) {
    const d = await post(ROOT + 'api/complaints', {
        action: 'updateStatus', id: id,
        status: document.getElementById('st-' + id).value,
        remarks: document.getElementById('rm-' + id).value
    });
    msg('cAlert', d.success, d.message);
    if (d.success) loadComplaints();
}

init();
