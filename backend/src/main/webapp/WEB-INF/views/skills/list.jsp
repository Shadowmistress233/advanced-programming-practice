<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<%-- [UI-10] 技能大厅：关键词/类型/熟练度筛选 + 技能卡片 + 发布入口 --%>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="fw-bold mb-0" style="color: var(--cl-primary);">技能交换大厅</h5>
    <a href="${pageContext.request.contextPath}/skills/publish" class="btn btn-cl-primary btn-sm">+ 发布技能</a>
</div>

<div class="cl-card p-3 mb-3">
    <div class="row g-2 align-items-center">
        <div class="col-md-4">
            <input type="text" id="filterKeyword" class="form-control" placeholder="搜索技能名称或期望交换内容...">
        </div>
        <div class="col-md-2">
            <select id="filterType" class="form-select">
                <option value="">全部类型</option>
                <option value="1">我能提供</option>
                <option value="2">我需要</option>
            </select>
        </div>
        <div class="col-md-2">
            <select id="filterLevel" class="form-select">
                <option value="">全部熟练度</option>
                <option value="入门">入门</option>
                <option value="熟练">熟练</option>
                <option value="精通">精通</option>
            </select>
        </div>
        <div class="col-md-2">
            <button type="button" class="btn btn-cl-primary w-100" onclick="loadSkills(1)">筛选</button>
        </div>
        <div class="col-md-2">
            <button type="button" class="btn btn-outline-secondary w-100" onclick="resetFilter()">重置</button>
        </div>
    </div>
</div>

<div id="skillGrid" class="row g-3"></div>
<div id="emptyHint" class="text-center text-muted py-5 d-none">
    暂无符合条件的技能，<a href="${pageContext.request.contextPath}/skills/publish">发布第一条技能</a>
</div>
<div id="pager" class="d-flex justify-content-center gap-2 mt-4"></div>

<script>
    let totalPages = 0;

    async function loadSkills(page) {
        const params = new URLSearchParams();
        params.set("page", page || 1);
        params.set("pageSize", 12);
        const kw = document.getElementById("filterKeyword").value.trim();
        const type = document.getElementById("filterType").value;
        const level = document.getElementById("filterLevel").value;
        if (kw) params.set("keyword", kw);
        if (type) params.set("skillType", type);
        if (level) params.set("level", level);

        const grid = document.getElementById("skillGrid");
        const empty = document.getElementById("emptyHint");
        let data;
        try {
            data = await CLApi.get("/api/skills?" + params.toString());
        } catch (err) {
            grid.innerHTML = "";
            empty.textContent = "技能加载失败，请稍后重试。";
            empty.classList.remove("d-none");
            return;
        }
        grid.innerHTML = "";
        totalPages = data.pages || 0;
        if (!data.list || data.list.length === 0) {
            empty.classList.remove("d-none");
            renderPager(data.pageNum || 1);
            return;
        }
        empty.classList.add("d-none");
        data.list.forEach(function (s) {
            const col = document.createElement("div");
            col.className = "col-md-4 col-lg-3";
            col.innerHTML = '<div class="cl-card p-3 h-100 d-flex flex-column">'
                + '<div class="d-flex justify-content-between align-items-center mb-2">'
                + '<span class="badge ' + (s.skillType === 1 ? "badge-exchange" : "badge-consign") + '">'
                + CLApi.escapeHtml(s.skillTypeText) + '</span>'
                + '<span class="small text-muted">' + CLApi.escapeHtml(s.level || "未标注") + '</span></div>'
                + '<h6 class="fw-bold mb-1">' + CLApi.escapeHtml(s.skillName) + '</h6>'
                + '<div class="small text-muted mb-2">期望：' + CLApi.escapeHtml(s.expectSkill || "不限") + '</div>'
                + '<div class="small text-muted mb-3">' + CLApi.escapeHtml(s.publisherName || "校内同学")
                + ' ｜ 信用 ' + CLApi.escapeHtml(s.publisherCreditScore) + '</div>'
                + '<a class="btn btn-sm btn-outline-primary mt-auto" href="' + CLApi.CTX + '/skills/' + s.skillId + '">查看详情</a>'
                + '</div>';
            grid.appendChild(col);
        });
        renderPager(data.pageNum || 1);
    }

    function renderPager(page) {
        const pager = document.getElementById("pager");
        pager.innerHTML = "";
        if (totalPages <= 1) return;
        for (let i = 1; i <= totalPages; i++) {
            const btn = document.createElement("button");
            btn.className = "btn btn-sm " + (i === page ? "btn-cl-primary" : "btn-outline-secondary");
            btn.textContent = String(i);
            btn.addEventListener("click", function () { loadSkills(i); });
            pager.appendChild(btn);
        }
    }

    function resetFilter() {
        document.getElementById("filterKeyword").value = "";
        document.getElementById("filterType").value = "";
        document.getElementById("filterLevel").value = "";
        loadSkills(1);
    }

    document.addEventListener("DOMContentLoaded", function () { loadSkills(1); });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>