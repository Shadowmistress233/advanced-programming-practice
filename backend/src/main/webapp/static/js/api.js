/**
 * 11 组统一前端 Ajax 请求器与通用提示工具
 * - 自动拼接 Context Path（由 header.jsp 注入 window.CL_CTX）
 * - 自动识别 code === 1002（未登录）或 1005（已停用）并跳转登录页
 */
(function (window) {
    const CTX = window.CL_CTX || "";

    function escapeHtml(str) {
        if (str === null || str === undefined) return "";
        return String(str)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    }

    function showToast(message, type) {
        const container = document.getElementById("cl-toast-container");
        if (!container) {
            alert(message);
            return;
        }
        const bgClass = type === "danger" ? "text-bg-danger"
            : (type === "success" ? "text-bg-success" : "text-bg-primary");
        const el = document.createElement("div");
        el.className = "toast align-items-center " + bgClass + " border-0 show mb-2";
        el.setAttribute("role", "alert");
        el.innerHTML = '<div class="d-flex"><div class="toast-body">' + escapeHtml(message)
            + '</div><button type="button" class="btn-close btn-close-white me-2 m-auto" aria-label="Close"></button></div>';
        el.querySelector(".btn-close").addEventListener("click", function () { el.remove(); });
        container.appendChild(el);
        setTimeout(function () { el.remove(); }, 3500);
    }

    async function request(path, options) {
        const opts = Object.assign({ credentials: "same-origin" }, options || {});
        const resp = await fetch(CTX + path, opts);
        const json = await resp.json();
        if (json.code === 1002) {
            showToast(json.msg || "请先登录", "danger");
            setTimeout(function () { window.location.href = CTX + "/login"; }, 600);
            throw new Error(json.msg || "请先登录");
        }
        if (json.code === 1005) {
            showToast(json.msg || "账号已被停用", "danger");
            setTimeout(function () { window.location.href = CTX + "/login?disabled=1"; }, 800);
            throw new Error(json.msg || "账号已被停用");
        }
        if (json.code !== 0) {
            showToast(json.msg || "操作失败", "danger");
            throw new Error(json.msg || "操作失败");
        }
        return json.data;
    }

    function get(path) {
        return request(path, { method: "GET" });
    }

    function postJson(path, body) {
        return request(path, {
            method: "POST",
            headers: { "Content-Type": "application/json;charset=UTF-8" },
            body: JSON.stringify(body || {})
        });
    }

    function postForm(path, formData) {
        return request(path, {
            method: "POST",
            body: formData
        });
    }

    async function logout() {
        if (!window.confirm("确认退出当前登录账号吗？")) return;
        await postJson("/api/auth/logout", {});
        window.location.href = CTX + "/login";
    }

    function setUnreadBadge(count) {
        const badge = document.getElementById("cl-unread-badge");
        if (!badge) return;
        if (count > 0) {
            badge.textContent = count;
            badge.classList.remove("d-none");
        } else {
            badge.classList.add("d-none");
        }
    }

    async function fetchUnreadCount() {
        try {
            const resp = await fetch(CTX + "/api/messages/unread-count", { credentials: "same-origin" });
            const json = await resp.json();
            if (json.code === 0 && json.data) {
                return json.data.unreadCount || 0;
            }
            if (json.code === 1002 || json.code === 1005) {
                return 0;
            }
            return null;
        } catch (e) {
            // 静默忽略未登录或网络抖动
            return null;
        }
    }

    async function refreshUnreadBadge() {
        if (!document.getElementById("cl-unread-badge")) return null;
        const count = await fetchUnreadCount();
        if (count !== null) {
            setUnreadBadge(count);
        }
        return count;
    }

    window.CLApi = {
        CTX: CTX,
        escapeHtml: escapeHtml,
        showToast: showToast,
        get: get,
        postJson: postJson,
        postForm: postForm,
        logout: logout,
        setUnreadBadge: setUnreadBadge,
        fetchUnreadCount: fetchUnreadCount,
        refreshUnreadBadge: refreshUnreadBadge
    };

    document.addEventListener("DOMContentLoaded", function () {
        if (!document.getElementById("notify-unread")) {
            refreshUnreadBadge();
        }
    });
})(window);
