// 全局状态
let currentUser = null;
let allFoods = [];
let cartData = { items: [], total: 0, count: 0 };

// ========== 页面切换 ==========
function showPage(page) {
    if ((page === 'menu' || page === 'cart' || page === 'orders') && !currentUser) {
        showToast('请先登录后再使用点餐和购物车功能', 'error');
        document.querySelectorAll('.page').forEach(p => p.style.display = 'none');
        document.getElementById('page-auth').style.display = 'block';
        document.getElementById('navLinks').style.display = 'none';
        return;
    }

    document.querySelectorAll('.page').forEach(p => p.style.display = 'none');
    const pageEl = document.getElementById('page-' + page);
    if (pageEl) pageEl.style.display = 'block';

    document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
    const navLink = document.querySelector(`[onclick="showPage('${page}')"]`);
    if (navLink) navLink.classList.add('active');

    if (page === 'menu') loadFoods();
    if (page === 'cart') loadCart();
    if (page === 'orders') loadOrders();

    if (currentUser && page !== 'auth') {
        document.getElementById('page-auth').style.display = 'none';
    }
}

function switchTab(tab) {
    document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
    event.target.classList.add('active');
    if (tab === 'login') {
        document.getElementById('loginForm').style.display = 'block';
        document.getElementById('registerForm').style.display = 'none';
    } else {
        document.getElementById('loginForm').style.display = 'none';
        document.getElementById('registerForm').style.display = 'block';
    }
}

// ========== Toast 提示 ==========
function showToast(msg, type) {
    const toast = document.getElementById('toast');
    toast.textContent = msg;
    toast.className = 'toast ' + (type || '') + ' show';
    setTimeout(() => { toast.classList.remove('show'); }, 2500);
}

// ========== 登录 ==========
async function handleLogin(e) {
    e.preventDefault();
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value.trim();
    if (!username || !password) return;

    const resp = await fetch('/api/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: `username=${encodeURIComponent(username)}&password=${encodeURIComponent(password)}`
    });
    const data = await resp.json();
    if (data.success) {
        currentUser = { username: data.username, phone: data.phone, address: data.address };
        document.getElementById('displayName').textContent = currentUser.username;
        document.getElementById('userInfo').style.display = 'inline';
        document.getElementById('logoutBtn').style.display = 'inline-block';
        document.getElementById('navLinks').style.display = 'flex';
        showPage('home');
        showToast('登录成功！欢迎回来 🎉', 'success');
    } else {
        showToast('用户名或密码错误！', 'error');
    }
}

// ========== 注册 ==========
async function handleRegister(e) {
    e.preventDefault();
    const username = document.getElementById('regUsername').value.trim();
    const password = document.getElementById('regPassword').value.trim();
    const confirm = document.getElementById('regConfirm').value.trim();
    const phone = document.getElementById('regPhone').value.trim();
    const address = document.getElementById('regAddress').value.trim();

    if (!username || !password || !confirm || !phone || !address) {
        showToast('请填写所有字段！', 'error');
        return;
    }
    if (password.length < 6) {
        showToast('密码至少6位！', 'error');
        return;
    }
    if (password !== confirm) {
        showToast('两次密码不一致！', 'error');
        return;
    }

    const resp = await fetch('/api/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: `username=${encodeURIComponent(username)}&password=${encodeURIComponent(password)}&phone=${encodeURIComponent(phone)}&address=${encodeURIComponent(address)}`
    });
    const data = await resp.json();
    if (data.success) {
        showToast('注册成功！请登录', 'success');
        switchTab('login');
        document.getElementById('loginUsername').value = username;
    } else {
        showToast('用户名已存在！', 'error');
    }
}

// ========== 退出 ==========
async function logout() {
    await fetch('/api/logout', { method: 'POST' });
    currentUser = null;
    cartData = { items: [], total: 0, count: 0 };
    document.getElementById('userInfo').style.display = 'none';
    document.getElementById('logoutBtn').style.display = 'none';
    document.getElementById('navLinks').style.display = 'none';
    document.getElementById('cartBadge').style.display = 'none';
    showPage('auth');
    showToast('已退出登录');
}

// ========== 加载菜品 ==========
async function loadFoods() {
    if (allFoods.length === 0) {
        const resp = await fetch('/api/foods');
        allFoods = await resp.json();
        // 填充分类筛选
        const cats = [...new Set(allFoods.map(f => f.category))];
        const sel = document.getElementById('categoryFilter');
        sel.innerHTML = '<option value="">全部分类</option>' + cats.map(c => `<option value="${c}">${c}</option>`).join('');
    }
    renderFoods(allFoods);
}

function filterFoods() {
    const search = document.getElementById('searchInput').value.toLowerCase();
    const cat = document.getElementById('categoryFilter').value;
    let filtered = allFoods;
    if (cat) filtered = filtered.filter(f => f.category === cat);
    if (search) filtered = filtered.filter(f => f.name.includes(search) || f.description.includes(search));
    renderFoods(filtered);
}

function renderFoods(foods) {
    const emojis = ['🍜', '🍖', '🍗', '🐟', '🍕', '🥗', '🥩', '🍣', '🧋', '☕', '🍰', '🍍', '🌶️', '🥚', '🍓', '🍅'];
    const grid = document.getElementById('foodGrid');
    grid.innerHTML = foods.map((f, i) => `
        <div class="food-card" onclick="addToCartPrompt(${f.id}, '${f.name}')">
            <div class="food-card-img">${emojis[i % emojis.length]}</div>
            <div class="food-card-info">
                <div class="food-card-name">${f.name}</div>
                <div class="food-card-category">${f.category}</div>
                <div class="food-card-desc">${f.description}</div>
                <div class="food-card-bottom">
                    <span class="food-card-price">${f.price.toFixed(2)}</span>
                    <span class="btn btn-primary btn-sm">➕ 加入购物车</span>
                </div>
            </div>
        </div>
    `).join('');
    if (foods.length === 0) {
        grid.innerHTML = '<p class="empty-cart">没有找到相关菜品 😢</p>';
    }
}

// ========== 添加到购物车 ==========
async function addToCartPrompt(foodId, foodName) {
    if (!currentUser) {
        showToast('请先登录后再加入购物车', 'error');
        showPage('auth');
        return;
    }
    // 直接以数量1加入购物车，用户可在购物车中修改数量
    await addToCart(foodId, 1);
}

async function addToCart(foodId, quantity) {
    if (!currentUser) {
        showToast('请先登录后再加入购物车', 'error');
        return;
    }
    const resp = await fetch('/api/cart?user=' + encodeURIComponent(currentUser.username), {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: `foodId=${foodId}&quantity=${quantity}`
    });
    const data = await resp.json();
    if (data.success) {
        showToast('已加入购物车 ✅', 'success');
        loadCart();
    }
}

// ========== 加载购物车 ==========
async function loadCart() {
    if (!currentUser) {
        cartData = { items: [], total: 0, count: 0 };
        renderCart();
        updateCartBadge();
        return;
    }
    const resp = await fetch('/api/cart?user=' + encodeURIComponent(currentUser.username));
    cartData = await resp.json();
    renderCart();
    updateCartBadge();
}

function renderCart() {
    const content = document.getElementById('cartContent');
    const totalDiv = document.getElementById('cartTotal');

    if (!cartData.items || cartData.items.length === 0) {
        content.innerHTML = '<p class="empty-cart">购物车是空的 😴</p>';
        totalDiv.style.display = 'none';
        return;
    }

    content.innerHTML = cartData.items.map(item => `
        <div class="cart-item">
            <div class="cart-item-info">
                <div class="cart-item-name">${item.name}</div>
                <div class="cart-item-price">¥${item.price.toFixed(2)}/份</div>
            </div>
            <div class="cart-item-qty">
                <button class="qty-btn" onclick="updateQty(${item.id}, ${item.quantity - 1})">−</button>
                <span class="qty-display">${item.quantity}</span>
                <button class="qty-btn" onclick="updateQty(${item.id}, ${item.quantity + 1})">+</button>
            </div>
            <div class="cart-item-subtotal">¥${item.subtotal.toFixed(2)}</div>
            <button class="btn btn-danger btn-sm" onclick="removeFromCart(${item.id})">🗑️</button>
        </div>
    `).join('');

    totalDiv.style.display = 'block';
    const deliveryFee = cartData.total >= 50 ? 0 : 5;
    document.getElementById('deliveryFee').textContent = deliveryFee === 0 ? '🎉 免配送费' : `¥${deliveryFee.toFixed(2)}`;
    document.getElementById('finalTotal').textContent = `¥${(cartData.total + deliveryFee).toFixed(2)}`;
}

function updateCartBadge() {
    const badge = document.getElementById('cartBadge');
    if (cartData.count > 0) {
        badge.style.display = 'inline';
        badge.textContent = cartData.count;
    } else {
        badge.style.display = 'none';
    }
}

async function updateQty(foodId, quantity) {
    if (!currentUser) {
        showToast('请先登录后再修改购物车', 'error');
        return;
    }
    if (quantity <= 0) {
        await removeFromCart(foodId);
        return;
    }
    await fetch('/api/cart?user=' + encodeURIComponent(currentUser.username), {
        method: 'PUT',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: `foodId=${foodId}&quantity=${quantity}`
    });
    loadCart();
}

async function removeFromCart(foodId) {
    if (!currentUser) {
        showToast('请先登录后再修改购物车', 'error');
        return;
    }
    await fetch(`/api/cart?user=${encodeURIComponent(currentUser.username)}&foodId=${foodId}`, { method: 'DELETE' });
    showToast('已从购物车移除');
    loadCart();
}

// ========== 支付 ==========
function showPayModal() {
    document.getElementById('payModal').classList.add('show');
}

function closePayModal() {
    document.getElementById('payModal').classList.remove('show');
}

async function doPay(method) {
    if (!currentUser) {
        showToast('请先登录后再结算', 'error');
        return;
    }
    closePayModal();
    const deliveryFee = cartData.total >= 50 ? 0 : 5;
    const finalAmount = cartData.total + deliveryFee;
    const params = new URLSearchParams();
    params.append('username', currentUser.username);
    params.append('method', method);
    params.append('amount', finalAmount.toString());

    showToast('正在处理支付...', '');
    const resp = await fetch('/api/pay', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: params.toString()
    });
    const data = await resp.json();
    if (data.success) {
        showToast('支付成功！订单号: ' + data.orderId, 'success');
        cartData = { items: [], total: 0, count: 0 };
        updateCartBadge();
        renderCart();
        document.getElementById('cartTotal').style.display = 'none';
    } else {
        showToast('支付失败，请重试！', 'error');
    }
}

// ========== 订单 ==========
async function loadOrders() {
    if (!currentUser) {
        document.getElementById('ordersList').innerHTML = '<p class="empty-cart">请先登录后再查看订单</p>';
        return;
    }
    const resp = await fetch('/api/orders?user=' + encodeURIComponent(currentUser.username));
    const orders = await resp.json();
    const list = document.getElementById('ordersList');
    if (!orders || orders.length === 0) {
        list.innerHTML = '<p class="empty-cart">暂无订单记录</p>';
        return;
    }
    list.innerHTML = orders.reverse().map(o => `
        <div class="order-card">
            <div class="order-header">
                <span class="order-id">${o.orderId}</span>
                <span class="order-status">${o.status}</span>
            </div>
            <div class="order-total">¥${o.total.toFixed(2)}</div>
            <div style="display:flex;justify-content:space-between;margin-top:4px">
                <span style="color:#888;font-size:13px">${o.paymentMethod}</span>
                <span class="order-time">${o.time}</span>
            </div>
        </div>
    `).join('');
}

// ========== 初始化 ==========
document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('navLinks').style.display = 'none';
    showPage('auth');
});
