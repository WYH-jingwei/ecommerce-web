/**
 * 公共工具库 — API 请求 / 认证 / 渲染
 */
const api = {

    /** GET 请求，自动解析 Result {code, msg, data} */
    async get(url) {
        const resp = await fetch(url);
        if (!resp.ok) throw new Error('HTTP ' + resp.status);
        const json = await resp.json();
        if (json.code !== 0) throw new Error(json.msg || '接口异常');
        return json.data;
    },

    /** POST 请求 (表单格式) */
    async post(url, body) {
        const form = new URLSearchParams(body);
        const resp = await fetch(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: form.toString()
        });
        if (!resp.ok) throw new Error('HTTP ' + resp.status);
        return resp.json(); // 返回完整 Result（让调用方判断 code）
    },

    /** 分页 GET */
    async getPage(url, page, size) {
        return this.get(url + '?page=' + page + '&size=' + size);
    },

    ping() { return this.get('/api/ping').then(()=>true).catch(()=>false); }
};

/* ======== 登录/登出 ======== */
const Auth = {
    KEY: 'ecom_user',
    save(user) { sessionStorage.setItem(this.KEY, JSON.stringify(user)); },
    get()  { try { return JSON.parse(sessionStorage.getItem(this.KEY)); } catch(e) { return null; } },
    clear() { sessionStorage.removeItem(this.KEY); },
    loggedIn() { return !!this.get(); },
    role()    { const u = this.get(); return u ? u.role : null; },
    greet()   { const u = this.get(); return u ? u.displayName || u.username : null; }
};

/* ======== 登录拦截 ======== */
function requireAuth() {
    if (!Auth.loggedIn()) {
        location.href = 'login.html';
        return false;
    }
    // 在侧边栏显示用户名
    const el = document.getElementById('userGreet');
    if (el) el.textContent = Auth.greet() || '';
    return true;
}

/* ======== 表格渲染 ======== */
function renderTable(tbodyId, list, rowFn) {
    const tbody = document.getElementById(tbodyId);
    if (!tbody) return;
    if (!list || list.length === 0) {
        tbody.innerHTML = '<tr><td colspan="99" class="text-center py-4 text-secondary">暂无数据</td></tr>';
        return;
    }
    tbody.innerHTML = list.map(rowFn).join('');
}

/* ======== 分页控件（简洁版：第1页 … 第N页） ======== */
function renderPagination(containerId, info, onPage) {
    const c = document.getElementById(containerId);
    if (!c) return;
    const { page, totalPages, total } = info;
    if (totalPages <= 1) { c.innerHTML = ''; return; }

    function btn(p, label, cls) {
        const active = p === page ? 'btn-primary' : 'btn-outline-secondary';
        const disabled = p < 1 || p > totalPages ? 'disabled' : '';
        return '<button class="btn btn-sm ' + (cls || active) + '" ' + disabled + ' data-p="' + p + '">' + (label || p) + '</button>';
    }

    let h = btn(page - 1, '上一页');
    h += '<span class="text-secondary small mx-2">第 ' + page + ' / ' + totalPages + ' 页（共 ' + total.toLocaleString() + ' 条）</span>';
    h += btn(page + 1, '下一页');

    c.innerHTML = h;
    c.querySelectorAll('button[data-p]').forEach(b => {
        b.addEventListener('click', function() {
            const p = parseInt(this.dataset.p);
            if (p && onPage) onPage(p);
        });
    });
}

/* ======== Toast ======== */
function toast(msg, type) {
    type = type || 'danger';
    const bg = { success: '#198754', danger: '#dc3545', warning: '#fd7e14', info: '#0dcaf0' }[type] || '#dc3545';
    const el = document.createElement('div');
    el.style.cssText = 'position:fixed;top:20px;right:20px;z-index:9999;padding:12px 22px;border-radius:10px;color:#fff;font-size:14px;background:' + bg + ';box-shadow:0 8px 24px rgba(0,0,0,.3);animation:toastIn .3s ease;';
    el.textContent = msg;
    document.body.appendChild(el);
    setTimeout(() => { el.style.opacity = '0'; el.style.transition = 'opacity .3s'; setTimeout(() => el.remove(), 300); }, 3000);
}

/* ======== 侧边栏当前页高亮 ======== */
function setActiveNav(id) {
    const a = document.getElementById(id);
    if (a) a.classList.add('active');
}
