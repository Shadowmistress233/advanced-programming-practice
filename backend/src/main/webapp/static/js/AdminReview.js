(() => {
    const $ = id => document.getElementById(id);
    const api = window.CLApi;
    const rows = $("rows"), actions = $("actions");
    let view = "items", page = 1, revision = 0;
    function button(title, run, parent = actions) {
        const b = document.createElement("button");
        b.className = "btn btn-sm btn-outline-primary";
        b.textContent = title;
        b.onclick = async () => {
            b.disabled = true;
            try { await run(); } catch (err) { api.showToast(err.message, "danger"); }
            finally { b.disabled = false; }
        };
        parent.append(b);
    }
    function row(label) {
        const line = document.createElement("div");
        line.className = "d-flex flex-wrap align-items-center gap-2 border-bottom py-2";
        const text = document.createElement("span");
        text.textContent = label;
        line.append(text);
        rows.append(line);
        return line;
    }
    function params(form) {
        const q = new URLSearchParams(new FormData(form));
        for (const key of [...q.keys()]) if (!q.get(key)) q.delete(key);
        q.set("page", page);
        return q;
    }
    async function audit(pass) {
        const ids = [...rows.querySelectorAll("input:checked")].map(input => Number(input.value));
        if (!ids.length) throw new Error("请先勾选待审物品");
        const reason = pass ? "" : prompt("请输入驳回原因");
        if (!pass && !reason?.trim()) return;
        if (!confirm("确认" + (pass ? "通过" : "驳回") + "所选的 " + ids.length + " 件物品？")) return;
        const result = await api.postJson("/api/admin/items/audit", { itemIds: ids, pass, reason });
        api.showToast("已审核 " + result.processedCount + " 件物品", "success");
        await load();
    }
    function renderReport(r) {
        const line = row("#" + r.reportId + " · " + r.reportType + " · " + r.reportContent
                + " · " + ["待处理", "已处置", "已驳回"][r.handleStatus]);
        if (r.handleStatus !== 0) return;
        const select = document.createElement("select");
        const choices = r.reportType === "积分申诉" ? ["回补积分", "转扣违约方"] : ["下架物品", "扣分", "限制发布", "停用账号"];
        for (const name of [...choices, "驳回"]) select.add(new Option(name, name));
        line.append(select);
        button("处置", async () => {
            const action = select.value;
            const remark = prompt("处置说明（驳回、转扣时必填）");
            if (remark === null || !confirm("确认对工单 #" + r.reportId + " 执行「" + action + "」？")) return;
            await api.postJson("/api/admin/reports/" + r.reportId + "/handle", {
                handleStatus: action === "驳回" ? 2 : 1, action, remark
            });
            await load();
        }, line);
    }
    function renderDict(type, list) {
        async function change(op, payload) {
            if (!confirm("确认修改此字典？")) return;
            await api.postJson("/api/admin/dicts/" + type, { op, payload });
            await load();
        }
        function askName(op, field, payload) {
            const name = prompt("请输入名称")?.trim();
            if (name) return change(op, { ...payload, [field]: name });
        }
        function category(c, depth) {
            const line = row((depth ? "↳ " : "") + c.categoryName);
            button("改名", () => askName("update", "categoryName", { id: c.id }), line);
            button("删除", () => change("delete", { id: c.id }), line);
            if (!depth) button("新增子类", () => askName("add", "categoryName", { parentId: c.id }), line);
            for (const child of c.children || []) category(child, true);
        }
        list.forEach((entry, index) => {
            if (type === "category") return category(entry, false);
            if (type === "condition") return row(entry);
            if (type === "pickup_point") {
                const line = row(entry);
                button("改名", () => askName("update", "name", { index }), line);
                button("移除", () => change("delete", { index }), line);
            } else {
                const line = row(entry.label + " · " + entry.delta + " 分");
                button("调整分值", () => {
                    const delta = prompt("新分值", entry.delta);
                    if (delta?.trim()) return change("update", { key: entry.key, delta });
                }, line);
            }
        });
        if (type === "category") button("新增一级分类", () => askName("add", "categoryName", {}));
        if (type === "pickup_point") button("新增自提点", () => askName("add", "name", {}));
    }
    async function load() {
        const current = ++revision;
        const type = $("dict-type").value;
        rows.textContent = "加载中…";
        actions.replaceChildren();
        try {
            const data = view === "dict" ? await api.postJson("/api/admin/dicts/" + type, { op: "list" })
                    : await api.get((view === "items" ? "/api/admin/items/pending?" : "/api/admin/reports?")
                        + params($(view === "items" ? "item-filter" : "report-filter")));
            if (current !== revision) return;
            rows.replaceChildren();
            if (view === "dict") return renderDict(type, data.list);
            for (const entry of data.list) {
                if (view === "reports") renderReport(entry);
                else {
                    const line = row("#" + entry.itemId + " · " + entry.title + " · " + entry.campus);
                    const box = document.createElement("input");
                    box.type = "checkbox";
                    box.value = entry.itemId;
                    box.setAttribute("aria-label", "选择 " + entry.title);
                    line.prepend(box);
                }
            }
            if (!data.list.length) rows.textContent = "暂无符合条件的记录";
            if (view === "items" && data.list.length) {
                button("通过所选", () => audit(true));
                button("驳回所选", () => audit(false));
            }
            if (page > 1) button("上一页", () => { page--; return load(); });
            if (page < data.pages) button("下一页", () => { page++; return load(); });
        } catch (err) {
            if (current === revision) rows.textContent = err.message;
        }
    }
    function selectView(selected) {
        view = selected;
        page = 1;
        for (const tab of $("review-tabs").querySelectorAll("button")) tab.classList.toggle("active", tab.dataset.view === view);
        $("item-filter").classList.toggle("d-none", view !== "items");
        $("report-filter").hidden = view !== "reports";
        $("dict-filter").hidden = view !== "dict";
        load();
    }
    for (const tab of $("review-tabs").querySelectorAll("button")) tab.onclick = () => selectView(tab.dataset.view);
    for (const form of [$("item-filter"), $("report-filter")]) {
        form.onsubmit = event => { event.preventDefault(); page = 1; load(); };
    }
    $("dict-type").onchange = load;
    load();
})();
