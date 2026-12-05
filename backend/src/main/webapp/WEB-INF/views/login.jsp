<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="row justify-content-center py-4">
    <div class="col-md-5">
        <div class="cl-card p-4">
            <h4 class="fw-bold mb-1" style="color: var(--cl-primary);">校园闲置互助流转平台</h4>
            <p class="text-muted small mb-4">中南大学校内实名认证流转 · 支持学生 / 公益社团 / 管理员登录</p>

            <c:if test="${param.disabled == '1'}">
                <div class="alert alert-danger py-2 small">您的账号已被管理员停用，当前会话已强制失效。</div>
            </c:if>

            <div class="btn-group w-100 mb-3" role="group" id="roleTabs">
                <button type="button" class="btn btn-outline-primary active" data-role="student">学生</button>
                <button type="button" class="btn btn-outline-primary" data-role="club">公益社团</button>
                <button type="button" class="btn btn-outline-primary" data-role="admin">管理员</button>
            </div>

            <form id="loginForm">
                <input type="hidden" id="roleInput" value="student">
                <div class="mb-3">
                    <label class="form-label small fw-semibold">登录账号</label>
                    <input type="text" id="username" class="form-control" placeholder="请输入账号（如 student01）" required minlength="3" maxlength="30">
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-semibold">登录密码</label>
                    <input type="password" id="password" class="form-control" placeholder="请输入密码（演示密码 123456）" required minlength="6" maxlength="20">
                </div>
                <button type="submit" class="btn btn-cl-primary w-100 py-2 fw-semibold">立即登录</button>
            </form>

            <div class="mt-4 p-3 rounded bg-light small text-muted">
                <div class="fw-semibold text-dark mb-1">预置演示账号（密码均为 <code>123456</code>）</div>
                <div>学生：<code>student01</code> / <code>student02</code></div>
                <div>公益社团：<code>club01</code>（绿源公益社） / <code>club02</code>（中南读书协会）</div>
                <div>管理员：<code>admin</code></div>
            </div>
        </div>
    </div>
</div>

<script>
document.querySelectorAll("#roleTabs button").forEach(function (btn) {
    btn.addEventListener("click", function () {
        document.querySelectorAll("#roleTabs button").forEach(function (b) { b.classList.remove("active"); });
        btn.classList.add("active");
        document.getElementById("roleInput").value = btn.getAttribute("data-role");
    });
});

document.getElementById("loginForm").addEventListener("submit", async function (e) {
    e.preventDefault();
    try {
        const data = await CLApi.postJson("/api/auth/login", {
            username: document.getElementById("username").value.trim(),
            password: document.getElementById("password").value,
            role: document.getElementById("roleInput").value
        });
        CLApi.showToast("登录成功，正在跳转...", "success");
        const target = (data && data.redirect) ? data.redirect : "/index";
        setTimeout(function () { window.location.href = CLApi.CTX + target; }, 350);
    } catch (err) {
        // 错误提示已由 CLApi.showToast 展示
    }
});
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
