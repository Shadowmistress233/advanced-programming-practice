(() => {
    const api = window.CLApi;
    const byId = id => document.getElementById(id);
    const filter = byId("notify-filter");
    const list = byId("notify-list");
    const readAll = byId("notify-read-all");
    const previous = byId("notify-prev");
    const next = byId("notify-next");
    const labels = { order: "流转", audit: "审核", credit: "积分", system: "系统" };
    let filters = new URLSearchParams();
    let page = 1;
    let request = 0;
    let unreadRequest = 0;
    let busy = false;
    let unreadCount = 0;

    function showUnread(count) {
        unreadCount = count;
        byId("notify-unread").textContent = count ? count + " 条未读" : "";
        const badge = byId("cl-unread-badge");
        if (badge) {
            badge.textContent = count;
            badge.classList.toggle("d-none", count === 0);
        }
        readAll.disabled = busy || count === 0;
    }

    async function refreshUnread() {
        const revision = ++unreadRequest;
        try {
            const response = await fetch(api.CTX + "/api/messages/unread-count", { credentials: "same-origin" });
            const result = await response.json();
            if (revision === unreadRequest && result.code === 0) showUnread(result.data.unreadCount);
        } catch (error) {
            // 轮询失败时保留上次成功读取的未读数。
        }
    }

    function render(message) {
        const container = document.createElement("details");
        container.className = "list-group-item" + (message.isRead === 0 ? " list-group-item-primary" : "");
        const title = document.createElement("summary");
        title.className = message.isRead === 0 ? "fw-semibold" : "";
        title.textContent = (message.isRead === 0 ? "未读 · " : "") + message.title;
        const meta = document.createElement("small");
        meta.className = "text-body-secondary";
        meta.textContent = (labels[message.notifyType] || "通知") + " · " + message.createTime;
        const content = document.createElement("p");
        content.className = "mb-1 mt-2 text-break";
        content.textContent = message.content || "";
        container.append(title, meta, content);
        container.addEventListener("toggle", async () => {
            if (!container.open || message.isRead !== 0 || busy) return;
            await markRead({ notifyId: message.id }, () => {
                message.isRead = 1;
                title.textContent = message.title;
                title.classList.remove("fw-semibold");
                container.classList.remove("list-group-item-primary");
                if (filters.get("isRead") === "0") {
                    if (container.open) {
                        container.addEventListener("toggle", () => {
                            if (!container.open && list.contains(container)) load();
                        }, { once: true });
                    } else if (list.contains(container)) {
                        return load();
                    }
                }
            });
        });
        list.append(container);
    }

    async function load() {
        const revision = ++request;
        const params = new URLSearchParams(filters);
        params.set("page", page);
        previous.disabled = next.disabled = true;
        try {
            const result = await api.get("/api/messages?" + params);
            if (revision !== request) return;
            page = result.pages ? result.pageNum : 1;
            list.replaceChildren();
            for (const message of result.list) render(message);
            if (result.list.length === 0) list.textContent = "暂无符合条件的消息";
            byId("notify-page").textContent = result.pages ? page + " / " + result.pages : "";
            previous.disabled = page <= 1;
            next.disabled = page >= result.pages;
        } catch (error) {
            if (revision === request) list.textContent = error.message;
        }
    }

    async function markRead(payload, updateList) {
        busy = true;
        readAll.disabled = true;
        ++unreadRequest;
        try {
            const result = await api.postJson("/api/messages/read", payload);
            ++unreadRequest;
            showUnread(result.unreadCount);
            await updateList();
        } catch (error) {
            list.insertAdjacentText("afterbegin", "未能更新阅读状态，请重新打开消息或重试。");
        } finally {
            busy = false;
            showUnread(unreadCount);
        }
    }

    filter.onsubmit = event => {
        event.preventDefault();
        filters = new URLSearchParams();
        for (const [key, value] of new FormData(filter)) if (value !== "") filters.set(key, value);
        page = 1;
        load();
    };
    readAll.onclick = () => markRead({ all: true }, load);
    previous.onclick = () => { page--; load(); };
    next.onclick = () => { page++; load(); };
    refreshUnread();
    window.setInterval(refreshUnread, 30000);
    load();
})();
