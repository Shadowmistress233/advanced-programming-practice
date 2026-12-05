(() => {
    const api = window.CLApi;
    const byId = id => document.getElementById(id);
    const filter = byId("log-filter");
    const rows = byId("log-list");
    const status = byId("log-status");
    const previous = byId("log-prev");
    const next = byId("log-next");
    let page = 1;
    let query = new URLSearchParams();
    let version = 0;

    function display(value) {
        return value == null || value === "" ? "—" : value;
    }

    function detail(log) {
        const fields = byId("log-detail-fields");
        fields.replaceChildren();
        for (const [label, value] of [
            ["编号", log.logId], ["时间", log.operTime], ["操作账号", log.userName],
            ["角色", log.role], ["操作类型", log.operType], ["客户端 IP", log.ipAddress],
            ["脱敏摘要", log.operDesc]
        ]) {
            const title = document.createElement("dt");
            const description = document.createElement("dd");
            title.textContent = label;
            description.className = "text-break";
            description.textContent = display(value);
            fields.append(title, description);
        }
    }

    function render(log) {
        const row = rows.insertRow();
        for (const value of [log.operTime, log.userName, log.role, log.operType]) {
            row.insertCell().textContent = display(value);
        }
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = "查看";
        button.className = "btn btn-sm btn-outline-primary";
        button.setAttribute("aria-label", "查看日志 " + log.logId);
        button.dataset.bsToggle = "offcanvas";
        button.dataset.bsTarget = "#log-detail";
        button.onclick = () => detail(log);
        row.insertCell().append(button);
    }

    async function load() {
        const current = ++version;
        query.set("page", page);
        previous.disabled = next.disabled = true;
        status.textContent = "正在加载…";
        rows.replaceChildren();
        byId("log-page").textContent = "";
        try {
            const result = await api.get("/api/admin/audit-logs?" + query);
            if (current !== version) return;
            page = result.pages ? result.pageNum : 1;
            for (const log of result.list) render(log);
            status.textContent = result.total ? "共 " + result.total + " 条" : "暂无匹配的日志";
            byId("log-page").textContent = result.pages ? page + " / " + result.pages : "";
            previous.disabled = page <= 1;
            next.disabled = page >= result.pages;
        } catch (error) {
            if (current === version) status.textContent = error.message;
        }
    }

    filter.onsubmit = event => {
        event.preventDefault();
        query = new URLSearchParams();
        for (const [key, value] of new FormData(filter)) if (value.trim()) query.set(key, value.trim());
        page = 1;
        load();
    };
    previous.onclick = () => { page--; load(); };
    next.onclick = () => { page++; load(); };
    load();
})();
