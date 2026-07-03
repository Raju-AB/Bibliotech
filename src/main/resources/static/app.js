// ═══════════════════════════════════════════════════════════════════════════
// Bibliotech — Frontend Application with JWT Auth & Role-Based UI
// ═══════════════════════════════════════════════════════════════════════════
const API = { BOOKS: '/books', AUTH: '/auth', BORROW: '/issue-book', USERS: '/users', CATEGORIES: '/categories', AUTHORS: '/authors' };
let allBooks = [];
let currentBookPage = 0;
let totalBookPages = 1;
let allCategories = [];
let allAuthors = [];
let currentRole = null;
let authToken = null;

// ── Auth ───────────────────────────────────────────────────────────────────
function getAuth() {
    authToken = localStorage.getItem('jwt_token');
    const username = localStorage.getItem('jwt_username');
    const role = localStorage.getItem('jwt_role');
    if (authToken && username && role) { currentRole = role; return { token: authToken, username, role }; }
    return null;
}
function saveAuth(token, username, role) {
    localStorage.setItem('jwt_token', token); localStorage.setItem('jwt_username', username); localStorage.setItem('jwt_role', role);
    authToken = token; currentRole = role;
}
function clearAuth() {
    localStorage.removeItem('jwt_token'); localStorage.removeItem('jwt_username'); localStorage.removeItem('jwt_role');
    authToken = null; currentRole = null;
}
function authHeaders() { return { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + (authToken || '') }; }
async function authFetch(url, opts = {}) {
    opts.headers = { ...authHeaders(), ...opts.headers };
    let res = await fetch(url, opts);
    if (res.status === 401 || res.status === 403) { showToast('Session expired. Please login again.', 'error'); clearAuth(); showAuthPage(); throw new Error('Unauthorized'); }
    
    // Intercept Global Response Format
    const contentType = res.headers.get("content-type");
    if (contentType && contentType.indexOf("application/json") !== -1) {
        const rawJson = await res.json();
        if (rawJson.status && rawJson.data !== undefined) {
            // Return a mocked Response with unwrapped data
            const unwrappedData = typeof rawJson.data === 'string' ? rawJson.data : JSON.stringify(rawJson.data);
            res = new Response(unwrappedData, {
                status: res.status,
                statusText: res.statusText,
                headers: res.headers
            });
        } else {
            // Not wrapped
            res = new Response(JSON.stringify(rawJson), {
                status: res.status,
                statusText: res.statusText,
                headers: res.headers
            });
        }
    }
    return res;
}

// ── Init ───────────────────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    const auth = getAuth();
    if (auth) showMainApp(auth.username, auth.role); else showAuthPage();
    setupEventListeners();
});

function showAuthPage() { document.getElementById('auth-page').classList.remove('hidden'); document.getElementById('main-app').classList.add('hidden'); }
function showMainApp(username, role) {
    document.getElementById('auth-page').classList.add('hidden');
    document.getElementById('main-app').classList.remove('hidden');
    currentRole = role;
    document.getElementById('user-name').textContent = username;
    document.getElementById('user-avatar').textContent = username.charAt(0).toUpperCase();
    const badge = document.getElementById('user-role-badge');
    badge.textContent = role; badge.className = 'user-role-badge role-' + role.toLowerCase();
    applyRolePermissions(role);
    fetchAllCategories();
    fetchAllAuthors();
    fetchBooks();
    switchTab('books');
}

function applyRolePermissions(role) {
    const el = id => document.getElementById(id);
    el('admin-book-actions').style.display = 'none';
    el('tab-categories').style.display = 'none';
    el('tab-borrow').style.display = 'none';
    el('tab-users').style.display = 'none';
    el('librarian-borrow-section').style.display = 'none';
    el('student-borrow-section').style.display = 'none';
    if (role === 'ADMIN') { el('admin-book-actions').style.display = 'flex'; el('tab-categories').style.display = 'flex'; el('tab-users').style.display = 'flex'; el('tab-borrow').style.display = 'flex'; el('librarian-borrow-section').style.display = 'block'; el('student-borrow-section').style.display = 'block'; }
    else if (role === 'LIBRARIAN') { el('tab-borrow').style.display = 'flex'; el('librarian-borrow-section').style.display = 'block'; }
    else if (role === 'STUDENT') { el('tab-borrow').style.display = 'flex'; el('student-borrow-section').style.display = 'block'; }
}

// ── Tabs ───────────────────────────────────────────────────────────────────
function switchTab(name) {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));
    const btn = document.querySelector(`.tab-btn[data-tab="${name}"]`); if (btn) btn.classList.add('active');
    const ct = document.getElementById('tab-content-' + name); if (ct) ct.classList.add('active');
    if (name === 'borrow' && currentRole === 'STUDENT') fetchBorrowHistory();
    if (name === 'users') fetchAllUsers();
    if (name === 'categories') fetchAllCategories();
    if (name === 'authors') fetchAllAuthors();
}

// ── Events ─────────────────────────────────────────────────────────────────
function setupEventListeners() {
    document.getElementById('login-form').addEventListener('submit', handleLogin);
    document.getElementById('register-form').addEventListener('submit', handleRegister);
    document.getElementById('show-register').addEventListener('click', e => { e.preventDefault(); document.getElementById('login-section').classList.add('hidden'); document.getElementById('register-section').classList.remove('hidden'); });
    document.getElementById('show-login').addEventListener('click', e => { e.preventDefault(); document.getElementById('register-section').classList.add('hidden'); document.getElementById('login-section').classList.remove('hidden'); });
    document.getElementById('btn-logout').addEventListener('click', () => { clearAuth(); showAuthPage(); showToast('Logged out.', 'success'); });
    document.querySelectorAll('.tab-btn').forEach(b => b.addEventListener('click', () => switchTab(b.dataset.tab)));
    document.getElementById('search-input').addEventListener('input', () => renderBooks());
    document.getElementById('sort-select').addEventListener('change', () => renderBooks());
    document.getElementById('btn-open-add-modal').addEventListener('click', () => openBookModal());
    document.getElementById('btn-close-modal').addEventListener('click', closeBookModal);
    document.getElementById('btn-cancel').addEventListener('click', closeBookModal);
    document.getElementById('book-form').addEventListener('submit', handleBookFormSubmit);
    document.getElementById('btn-delete-all').addEventListener('click', () => document.getElementById('confirm-modal').classList.remove('hidden'));
    document.getElementById('btn-confirm-cancel').addEventListener('click', () => document.getElementById('confirm-modal').classList.add('hidden'));
    document.getElementById('btn-confirm-delete').addEventListener('click', handleDeleteAll);
    document.getElementById('btn-close-detail').addEventListener('click', () => document.getElementById('detail-modal').classList.add('hidden'));
    window.addEventListener('click', e => { if (e.target.id === 'book-modal') closeBookModal(); if (e.target.id === 'confirm-modal') document.getElementById('confirm-modal').classList.add('hidden'); if (e.target.id === 'detail-modal') document.getElementById('detail-modal').classList.add('hidden'); });
    document.getElementById('issue-form').addEventListener('submit', handleIssueBook);
    document.getElementById('return-form').addEventListener('submit', handleReturnBook);
    document.getElementById('btn-refresh-history').addEventListener('click', fetchBorrowHistory);
    document.getElementById('add-user-form').addEventListener('submit', handleAddUser);
    document.getElementById('btn-refresh-users').addEventListener('click', fetchAllUsers);
    document.getElementById('add-category-form').addEventListener('submit', handleAddCategory);
    document.getElementById('btn-refresh-categories').addEventListener('click', fetchAllCategories);
    document.getElementById('add-author-form').addEventListener('submit', handleAddAuthor);
    document.getElementById('btn-refresh-authors').addEventListener('click', fetchAllAuthors);
    
    const btnPrev = document.getElementById('btn-prev-page');
    if (btnPrev) btnPrev.addEventListener('click', () => changePage(-1));
    const btnNext = document.getElementById('btn-next-page');
    if (btnNext) btnNext.addEventListener('click', () => changePage(1));
    
    document.getElementById('input-image-file').addEventListener('change', handleImageUpload);
}

// ═══ AUTH ═══════════════════════════════════════════════════════════════════
async function handleLogin(e) {
    e.preventDefault();
    const u = document.getElementById('login-username').value.trim(), p = document.getElementById('login-password').value;
    if (!u || !p) { if (!u) showFieldError(document.getElementById('login-username'), 'Required'); if (!p) showFieldError(document.getElementById('login-password'), 'Required'); return; }
    const btn = document.getElementById('btn-login'); btn.disabled = true; btn.textContent = 'Signing in...';
    try {
        const res = await fetch(API.AUTH + '/login', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: u, password: p }) });
        if (res.ok) { let d = await res.json(); if (d.data) d = d.data; saveAuth(d.token, d.username, d.role); showToast(`Welcome, ${d.username}!`, 'success'); showMainApp(d.username, d.role); }
        else { let err = await res.text(); try { const pErr = JSON.parse(err); if (pErr.message) err = pErr.message; } catch(e){} showToast(err || 'Invalid credentials.', 'error'); }
    } catch { showToast('Connection failed.', 'error'); }
    finally { btn.disabled = false; btn.textContent = 'Sign In'; }
}

async function handleRegister(e) {
    e.preventDefault();
    const u = document.getElementById('reg-username').value.trim(), p = document.getElementById('reg-password').value, r = document.getElementById('reg-role').value;
    if (!u || u.length < 3) { showFieldError(document.getElementById('reg-username'), 'Min 3 chars'); return; }
    if (!p || p.length < 6) { showFieldError(document.getElementById('reg-password'), 'Min 6 chars'); return; }
    const btn = document.getElementById('btn-register'); btn.disabled = true; btn.textContent = 'Creating...';
    try {
        const res = await fetch(API.AUTH + '/register', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: u, password: p, role: r }) });
        let msg = await res.text();
        try { const pMsg = JSON.parse(msg); if (pMsg.message && pMsg.message !== 'Success') msg = pMsg.message; else if (pMsg.data && typeof pMsg.data === 'string') msg = pMsg.data; } catch(e){}
        if (res.ok || res.status === 201) { showToast(msg || 'Registered! Please login.', 'success'); document.getElementById('register-section').classList.add('hidden'); document.getElementById('login-section').classList.remove('hidden'); document.getElementById('register-form').reset(); }
        else showToast(msg || 'Registration failed.', 'error');
    } catch { showToast('Connection failed.', 'error'); }
    finally { btn.disabled = false; btn.textContent = 'Create Account'; }
}

async function handleImageUpload(e) {
    const file = e.target.files[0];
    if (!file) return;
    const formData = new FormData();
    formData.append('file', file);
    try {
        const res = await fetch(API.BOOKS + '/upload-image', {
            method: 'POST',
            headers: { 'Authorization': 'Bearer ' + (authToken || '') },
            body: formData
        });
        if (res.ok) {
            let url = await res.text();
            try { const pUrl = JSON.parse(url); if (pUrl.data) url = pUrl.data; } catch(e){}
            document.getElementById('input-image').value = url;
            const prev = document.getElementById('image-preview');
            prev.src = url;
            prev.style.display = 'block';
            showToast('Image uploaded successfully', 'success');
        } else {
            showToast('Failed to upload image', 'error');
        }
    } catch (err) {
        showToast('Upload error', 'error');
    }
}

// ═══ BOOKS ══════════════════════════════════════════════════════════════════
async function fetchBooks() {
    showSkeletons();
    try {
        const sort = document.getElementById('sort-select').value;
        const res = await authFetch(`${API.BOOKS}?page=${currentBookPage}&size=20&sort=${sort}`);
        if (!res.ok) throw new Error('Failed');
        const data = await res.json(); 
        allBooks = data.content || [];
        totalBookPages = data.totalPages || 1;
        updatePaginationUI();
        renderBooks();
    } catch (err) { if (err.message !== 'Unauthorized') { showToast('Error loading books.', 'error'); document.getElementById('books-grid').innerHTML = ''; document.getElementById('empty-state').classList.remove('hidden'); } }
}

function showSkeletons() {
    document.getElementById('empty-state').classList.add('hidden');
    document.getElementById('books-grid').innerHTML = '<div class="skeleton-card"></div><div class="skeleton-card"></div><div class="skeleton-card"></div>';
}

function updatePaginationUI() {
    const pageInfo = document.getElementById('page-info');
    if (pageInfo) pageInfo.textContent = `Page ${currentBookPage + 1} of ${totalBookPages}`;
    const prevBtn = document.getElementById('btn-prev-page');
    if (prevBtn) prevBtn.disabled = currentBookPage === 0;
    const nextBtn = document.getElementById('btn-next-page');
    if (nextBtn) nextBtn.disabled = currentBookPage >= totalBookPages - 1;
}

function changePage(delta) {
    const newPage = currentBookPage + delta;
    if (newPage >= 0 && newPage < totalBookPages) {
        currentBookPage = newPage;
        fetchBooks();
    }
}

function renderBooks() {
    const q = document.getElementById('search-input').value.toLowerCase().trim();
    let filtered = allBooks.filter(b => [b.title, (b.author ? b.author.name : ''), b.publisher, (b.category ? b.category.name : ''), b.isbn, b.language].some(f => f && f.toLowerCase().includes(q)));
    updateStats(filtered);
    const grid = document.getElementById('books-grid'), empty = document.getElementById('empty-state');
    if (filtered.length === 0) { grid.innerHTML = ''; empty.classList.remove('hidden'); return; }
    empty.classList.add('hidden');
    const isAdmin = currentRole === 'ADMIN';
    grid.innerHTML = filtered.map(b => {
        const statusClass = (b.status || 'AVAILABLE').toLowerCase().replace('_', '-');
        const catName = b.category ? b.category.name : 'Uncategorized';
        const imgStyle = b.imageUrl ? `background-image: url('${b.imageUrl}'); background-size: cover; background-position: center; min-height: 200px; border-bottom: 1px solid var(--border-color);` : 'display: none;';
        return `
        <div class="book-card" data-id="${b.id}" onclick="viewBookDetail(${b.id})">
            ${b.imageUrl ? `<div style="${imgStyle}"></div>` : ''}
            <div class="card-top" style="${b.imageUrl ? 'padding-top: 15px;' : ''}">
                <div class="card-tags">
                    <span class="book-tag">${esc(catName)}</span>
                    <span class="book-status status-${statusClass}">${esc(b.status || 'AVAILABLE')}</span>
                </div>
                <h2 class="book-title" title="${esc(b.title)}">${esc(b.title)}</h2>
                <span class="book-author">by ${esc(b.author ? b.author.name : 'Unknown')}</span>
            </div>
            <div class="card-bottom">
                <div class="card-meta">
                    <span class="meta-item">${b.publicationYear || '—'}</span>
                    <span class="meta-sep">·</span>
                    <span class="meta-item">${b.availableCopies}/${b.totalCopies} avail</span>
                    ${b.language ? `<span class="meta-sep">·</span><span class="meta-item">${esc(b.language)}</span>` : ''}
                </div>
                ${isAdmin ? `<div class="card-actions" onclick="event.stopPropagation()">
                    <button class="btn-icon btn-edit" onclick="editBook(${b.id})" title="Edit"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 20h9"/><path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4Z"/></svg></button>
                    <button class="btn-icon btn-delete" onclick="deleteBook(${b.id})" title="Delete"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/></svg></button>
                </div>` : ''}
            </div>
        </div>`;
    }).join('');
}

function updateStats(books) {
    document.getElementById('stat-total-books').textContent = books.length;
    document.getElementById('stat-available').textContent = books.reduce((s, b) => s + (b.availableCopies || 0), 0);
    const cats = new Set(books.map(b => b.category ? b.category.name : 'Uncategorized'));
    document.getElementById('stat-categories').textContent = cats.size;
}

// Book Detail View
function viewBookDetail(id) {
    const b = allBooks.find(x => x.id === id); if (!b) return;
    const catName = b.category ? b.category.name : '—';
    document.getElementById('detail-title').textContent = b.title;
    document.getElementById('detail-body').innerHTML = `
        <div class="detail-grid">
            <div class="detail-row"><span class="detail-label">ISBN</span><span>${esc(b.isbn || '—')}</span></div>
            <div class="detail-row"><span class="detail-label">Author</span><span>${esc(b.author ? b.author.name : '—')}</span></div>
            <div class="detail-row"><span class="detail-label">Category</span><span>${esc(catName)}</span></div>
            <div class="detail-row"><span class="detail-label">Publisher</span><span>${esc(b.publisher || '—')}</span></div>
            <div class="detail-row"><span class="detail-label">Language</span><span>${esc(b.language || '—')}</span></div>
            <div class="detail-row"><span class="detail-label">Edition</span><span>${esc(b.edition || '—')}</span></div>
            <div class="detail-row"><span class="detail-label">Publication Year</span><span>${b.publicationYear || '—'}</span></div>
            <div class="detail-row"><span class="detail-label">Price</span><span>₹${b.price || 0}</span></div>
            <div class="detail-row"><span class="detail-label">Total Copies</span><span>${b.totalCopies}</span></div>
            <div class="detail-row"><span class="detail-label">Available Copies</span><span>${b.availableCopies}</span></div>
            <div class="detail-row"><span class="detail-label">Shelf Location</span><span>${esc(b.shelfLocation || '—')}</span></div>
            <div class="detail-row"><span class="detail-label">Status</span><span class="book-status status-${(b.status||'available').toLowerCase().replace('_','-')}">${esc(b.status || 'AVAILABLE')}</span></div>
            ${b.description ? `<div class="detail-row detail-full"><span class="detail-label">Description</span><p class="detail-desc">${esc(b.description)}</p></div>` : ''}
        </div>`;
    document.getElementById('detail-modal').classList.remove('hidden');
}

// Book Modal
function openBookModal(book = null) {
    document.querySelectorAll('.modal-form .form-group').forEach(el => el.classList.remove('invalid'));
    document.getElementById('book-form').reset();
    
    // Populate Categories Dropdown
    const catSelect = document.getElementById('input-category');
    catSelect.innerHTML = '<option value="">Select a Category...</option>' + 
        allCategories.map(c => `<option value="${c.id}">${esc(c.name)}</option>`).join('');

    // Populate Authors Dropdown
    const authorSelect = document.getElementById('input-author');
    authorSelect.innerHTML = '<option value="">Select an Author...</option>' + 
        allAuthors.map(a => `<option value="${a.id}">${esc(a.name)}</option>`).join('');

    document.getElementById('input-year').value = '';
    document.getElementById('input-price').value = '';
    document.getElementById('input-total').value = '1';
    document.getElementById('input-available').value = '1';
    document.getElementById('input-status').value = 'AVAILABLE';
    document.getElementById('input-image-file').value = '';
    const imgPreview = document.getElementById('image-preview');
    imgPreview.src = '';
    imgPreview.style.display = 'none';
    
    if (book) {
        document.getElementById('modal-title').textContent = 'Edit Book';
        document.getElementById('book-id').value = book.id;
        document.getElementById('input-title').value = book.title || '';
        document.getElementById('input-isbn').value = book.isbn || '';
        document.getElementById('input-author').value = book.author ? book.author.id : '';
        document.getElementById('input-category').value = book.category ? book.category.id : '';
        document.getElementById('input-publisher').value = book.publisher || '';
        document.getElementById('input-language').value = book.language || 'English';
        document.getElementById('input-edition').value = book.edition || '';
        document.getElementById('input-year').value = book.publicationYear || '';
        document.getElementById('input-price').value = book.price || 0;
        document.getElementById('input-total').value = book.totalCopies || 1;
        document.getElementById('input-available').value = book.availableCopies || 1;
        document.getElementById('input-shelf').value = book.shelfLocation || '';
        document.getElementById('input-status').value = book.status || 'AVAILABLE';
        document.getElementById('input-image').value = book.imageUrl || '';
        if (book.imageUrl) {
            imgPreview.src = book.imageUrl;
            imgPreview.style.display = 'block';
        }
        document.getElementById('input-description').value = book.description || '';
    } else {
        document.getElementById('modal-title').textContent = 'Add a Book';
        document.getElementById('book-id').value = '';
    }
    document.getElementById('book-modal').classList.remove('hidden');
}
function closeBookModal() { document.getElementById('book-modal').classList.add('hidden'); }
function editBook(id) { const b = allBooks.find(x => x.id === id); if (b) openBookModal(b); }

async function handleBookFormSubmit(e) {
    e.preventDefault();
    const title = document.getElementById('input-title'), authorSelect = document.getElementById('input-author');
    let valid = true;
    if (!title.value.trim()) { showFieldError(title, 'Title required'); valid = false; }
    if (!authorSelect.value) { showFieldError(authorSelect, 'Author required'); valid = false; }
    if (!valid) return;
    
    const catId = document.getElementById('input-category').value;
    
    const data = {
        title: title.value.trim(),
        isbn: document.getElementById('input-isbn').value.trim() || null,
        author: authorSelect.value ? { id: parseInt(authorSelect.value) } : null,
        category: catId ? { id: parseInt(catId) } : null,
        publisher: document.getElementById('input-publisher').value.trim() || null,
        language: document.getElementById('input-language').value.trim() || null,
        edition: document.getElementById('input-edition').value.trim() || null,
        publicationYear: parseInt(document.getElementById('input-year').value) || 0,
        price: parseFloat(document.getElementById('input-price').value) || 0,
        totalCopies: parseInt(document.getElementById('input-total').value) || 1,
        availableCopies: parseInt(document.getElementById('input-available').value) || 1,
        shelfLocation: document.getElementById('input-shelf').value.trim() || null,
        status: document.getElementById('input-status').value,
        imageUrl: document.getElementById('input-image').value.trim() || null,
        description: document.getElementById('input-description').value.trim() || null
    };
    const id = document.getElementById('book-id').value;
    const isEdit = id !== '';
    try {
        const res = await authFetch(isEdit ? `${API.BOOKS}/${id}` : API.BOOKS, { method: isEdit ? 'PUT' : 'POST', body: JSON.stringify(data) });
        if (res.ok) { showToast(await res.text() || (isEdit ? 'Updated!' : 'Added!'), 'success'); closeBookModal(); fetchBooks(); }
        else if (res.status === 400) { const errs = await res.json(); Object.keys(errs).forEach(f => { const el = document.getElementById('input-' + f); if (el) showFieldError(el, errs[f]); }); }
        else showToast(await res.text() || 'Error.', 'error');
    } catch (err) { if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error'); }
}

async function deleteBook(id) {
    if (!confirm('Delete this book?')) return;
    try { const res = await authFetch(`${API.BOOKS}/${id}`, { method: 'DELETE' }); showToast(res.ok ? await res.text() : 'Failed.', res.ok ? 'success' : 'error'); if (res.ok) fetchBooks(); }
    catch (err) { if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error'); }
}

async function handleDeleteAll() {
    document.getElementById('confirm-modal').classList.add('hidden');
    try { const res = await authFetch(API.BOOKS + '/deleteAll', { method: 'DELETE' }); showToast(res.ok ? await res.text() : 'Failed.', res.ok ? 'success' : 'error'); if (res.ok) fetchBooks(); }
    catch (err) { if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error'); }
}

// ═══ BORROW ════════════════════════════════════════════════════════════════
async function handleIssueBook(e) {
    e.preventDefault();
    const bk = document.getElementById('issue-book-id').value, st = document.getElementById('issue-student-id').value;
    if (!bk || !st) { showToast('Both IDs required.', 'error'); return; }
    try { const res = await authFetch(`${API.BORROW}/issue?bookId=${bk}&userId=${st}`, { method: 'POST' }); showToast(await res.text(), res.ok ? 'success' : 'error'); if (res.ok) { document.getElementById('issue-form').reset(); fetchBooks(); } }
    catch (err) { if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error'); }
}
async function handleReturnBook(e) {
    e.preventDefault();
    const rid = document.getElementById('return-record-id').value;
    if (!rid) { showToast('Record ID required.', 'error'); return; }
    try { const res = await authFetch(`${API.BORROW}/return/${rid}`, { method: 'POST' }); showToast(await res.text(), res.ok ? 'success' : 'error'); if (res.ok) { document.getElementById('return-form').reset(); fetchBooks(); } }
    catch (err) { if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error'); }
}
async function fetchBorrowHistory() {
    const tbody = document.getElementById('borrow-history-body');
    tbody.innerHTML = '<tr><td colspan="6" class="table-empty">Loading...</td></tr>';
    try {
        const res = await authFetch(API.BORROW + '/history'); if (!res.ok) throw new Error();
        const recs = await res.json();
        tbody.innerHTML = recs.length === 0 ? '<tr><td colspan="7" class="table-empty">No history found.</td></tr>' :
            recs.map(r => `<tr><td>${r.id}</td><td>${esc(r.book ? r.book.title : 'N/A')}</td><td>${r.issueDate || '-'}</td><td>${r.dueDate || '-'}</td><td>${r.returnDate || '-'}</td><td>${r.fine > 0 ? '₹' + r.fine : '₹0'}</td><td><span class="status-badge status-${(r.status||'').toLowerCase()}">${r.status}</span></td></tr>`).join('');
    } catch (err) { if (err.message !== 'Unauthorized') tbody.innerHTML = '<tr><td colspan="6" class="table-empty">Failed to load.</td></tr>'; }
}

// ═══ USERS ═════════════════════════════════════════════════════════════════
async function fetchAllUsers() {
    const tbody = document.getElementById('users-table-body');
    tbody.innerHTML = '<tr><td colspan="3" class="table-empty">Loading...</td></tr>';
    try {
        const res = await authFetch(API.USERS + '/all'); if (!res.ok) throw new Error();
        const users = await res.json();
        tbody.innerHTML = users.length === 0 ? '<tr><td colspan="3" class="table-empty">No users.</td></tr>' :
            users.map(u => `<tr><td>${u.id}</td><td>${esc(u.username || u.name || '')}</td><td><span class="role-badge role-${(u.role||'').toLowerCase()}">${u.role}</span></td></tr>`).join('');
    } catch (err) { if (err.message !== 'Unauthorized') tbody.innerHTML = '<tr><td colspan="3" class="table-empty">Failed to load.</td></tr>'; }
}
async function handleAddUser(e) {
    e.preventDefault();
    const u = document.getElementById('new-user-username').value.trim(), p = document.getElementById('new-user-password').value, r = document.getElementById('new-user-role').value;
    if (!u || u.length < 3) { showToast('Username min 3 chars.', 'error'); return; }
    if (!p || p.length < 6) { showToast('Password min 6 chars.', 'error'); return; }
    try { const res = await authFetch(API.USERS, { method: 'POST', body: JSON.stringify({ username: u, password: p, role: r }) }); showToast(await res.text(), res.ok ? 'success' : 'error'); if (res.ok) { document.getElementById('add-user-form').reset(); fetchAllUsers(); } }
    catch (err) { if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error'); }
}

// ═══ CATEGORIES ════════════════════════════════════════════════════════════
async function fetchAllCategories() {
    const tbody = document.getElementById('categories-table-body');
    if (tbody) tbody.innerHTML = '<tr><td colspan="3" class="table-empty">Loading...</td></tr>';
    try {
        const res = await authFetch(API.CATEGORIES + '/all');
        if (!res.ok) throw new Error();
        allCategories = await res.json();
        if (tbody) {
            tbody.innerHTML = allCategories.length === 0 ? '<tr><td colspan="3" class="table-empty">No categories found.</td></tr>' :
                allCategories.map(c => `<tr><td>${c.id}</td><td>${esc(c.name)}</td><td>
                    <button class="btn-icon btn-delete" onclick="deleteCategory(${c.id})" title="Delete"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/></svg></button>
                </td></tr>`).join('');
        }
    } catch (err) { if (err.message !== 'Unauthorized' && tbody) tbody.innerHTML = '<tr><td colspan="3" class="table-empty">Failed to load.</td></tr>'; }
}

async function handleAddCategory(e) {
    e.preventDefault();
    const nameInput = document.getElementById('new-category-name');
    const name = nameInput.value.trim();
    if (!name) { showToast('Category name is required.', 'error'); return; }
    
    try {
        const res = await authFetch(API.CATEGORIES, { method: 'POST', body: JSON.stringify({ name }) });
        if (res.ok) {
            showToast('Category added successfully!', 'success');
            document.getElementById('add-category-form').reset();
            fetchAllCategories();
        } else {
            const errorMsg = await res.text();
            showToast(errorMsg || 'Failed to add category.', 'error');
        }
    } catch (err) {
        if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error');
    }
}

async function deleteCategory(id) {
    if (!confirm('Are you sure you want to delete this category?')) return;
    try {
        const res = await authFetch(`${API.CATEGORIES}/${id}`, { method: 'DELETE' });
        if (res.ok) {
            showToast(await res.text(), 'success');
            fetchAllCategories();
            fetchBooks(); // Refresh books in case category deletion affects them
        } else {
            const msg = await res.text();
            showToast(msg || 'Failed to delete category.', 'error');
        }
    } catch (err) {
        if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error');
    }
}

// ═══ AUTHORS ═══════════════════════════════════════════════════════════════
async function fetchAllAuthors() {
    const tbody = document.getElementById('authors-table-body');
    if (tbody) tbody.innerHTML = '<tr><td colspan="4" class="table-empty">Loading...</td></tr>';
    try {
        const res = await authFetch(API.AUTHORS + '/all');
        if (!res.ok) throw new Error();
        allAuthors = await res.json();
        if (tbody) {
            tbody.innerHTML = allAuthors.length === 0 ? '<tr><td colspan="4" class="table-empty">No authors found.</td></tr>' :
                allAuthors.map(a => `<tr><td>${a.id}</td><td>${esc(a.name)}</td><td>${esc(a.country || '-')}</td><td>
                    <button class="btn-icon btn-delete" onclick="deleteAuthor(${a.id})" title="Delete"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="16" height="16"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/></svg></button>
                </td></tr>`).join('');
        }
    } catch (err) { if (err.message !== 'Unauthorized' && tbody) tbody.innerHTML = '<tr><td colspan="4" class="table-empty">Failed to load.</td></tr>'; }
}

async function handleAddAuthor(e) {
    e.preventDefault();
    const name = document.getElementById('new-author-name').value.trim();
    if (!name) { showToast('Author name is required.', 'error'); return; }
    
    const email = document.getElementById('new-author-email').value.trim();
    const country = document.getElementById('new-author-country').value.trim();
    const biography = document.getElementById('new-author-bio').value.trim();

    try {
        const res = await authFetch(API.AUTHORS, { 
            method: 'POST', 
            body: JSON.stringify({ name, email, country, biography }) 
        });
        if (res.ok) {
            showToast('Author added successfully!', 'success');
            document.getElementById('add-author-form').reset();
            fetchAllAuthors();
        } else {
            const errorMsg = await res.text();
            showToast(errorMsg || 'Failed to add author.', 'error');
        }
    } catch (err) {
        if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error');
    }
}

async function deleteAuthor(id) {
    if (!confirm('Are you sure you want to delete this author?')) return;
    try {
        const res = await authFetch(`${API.AUTHORS}/${id}`, { method: 'DELETE' });
        if (res.ok) {
            showToast(await res.text(), 'success');
            fetchAllAuthors();
            fetchBooks(); // Refresh books in case author deletion affects them
        } else {
            const msg = await res.text();
            showToast(msg || 'Failed to delete author.', 'error');
        }
    } catch (err) {
        if (err.message !== 'Unauthorized') showToast('Connection failed.', 'error');
    }
}

// ═══ UTILITIES ═════════════════════════════════════════════════════════════
function showFieldError(el, msg) { el.parentElement.classList.add('invalid'); const s = el.parentElement.querySelector('.error-msg'); if (s) s.textContent = msg; }
function showToast(message, type = 'success') {
    const c = document.getElementById('toast-container'), t = document.createElement('div');
    t.className = `toast toast-${type}`;
    const icon = type === 'success' ? '<svg class="toast-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>'
        : '<svg class="toast-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" x2="12" y1="8" y2="12"/><line x1="12" x2="12.01" y1="16" y2="16"/></svg>';
    t.innerHTML = `${icon}<span class="toast-message">${esc(message)}</span>`;
    c.appendChild(t);
    setTimeout(() => { t.style.animation = 'toast-slide 0.3s ease-in reverse'; setTimeout(() => t.remove(), 280); }, 4000);
}
function esc(s) { if (!s) return ''; return String(s).replace(/[&<>'"]/g, t => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;' }[t] || t)); }
