<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="cl-card p-3 mb-4">
    <div class="row g-2 align-items-center">
        <div class="col-md-4">
            <input type="text" id="filterKeyword" class="form-control" placeholder="搜索闲置物品标题或描述...">
        </div>
        <div class="col-md-2">
            <select id="filterCategory" class="form-select">
                <option value="">全部分类</option>
            </select>
        </div>
        <div class="col-md-2">
            <select id="filterCampus" class="form-select">
                <option value="">全部校区</option>
                <option value="本部">本部</option>
                <option value="新校区">新校区</option>
                <option value="南校区">南校区</option>
                <option value="铁道校区">铁道校区</option>
            </select>
        </div>
        <div class="col-md-2">
            <select id="filterMode" class="form-select">
                <option value="">全部方式</option>
                <option value="exchange">以物易物</option>
                <option value="consign">低价寄售</option>
            </select>
        </div>
        <div class="col-md-2">
            <button type="button" class="btn btn-cl-primary w-100" onclick="loadItems(1)">筛选</button>
        </div>
    </div>
</div>

<div id="itemGrid" class="row g-3"></div>
<div id="emptyHint" class="text-center text-muted py-5 d-none">暂无符合条件的在售闲置物品</div>

<script>
async function loadCategories() {
    const cats = await CLApi.get("/api/categories/tree");
    const select = document.getElementById("filterCategory");
    cats.forEach(function (c) {
        const opt = document.createElement("option");
        opt.value = c.id;
        opt.textContent = c.categoryName;
        select.appendChild(opt);
    });
}

async function loadItems(page) {
    const params = new URLSearchParams();
    params.set("page", page || 1);
    params.set("pageSize", 12);
    const kw = document.getElementById("filterKeyword").value.trim();
    const cat = document.getElementById("filterCategory").value;
    const campus = document.getElementById("filterCampus").value;
    const mode = document.getElementById("filterMode").value;
    if (kw) params.set("keyword", kw);
    if (cat) params.set("categoryId", cat);
    if (campus) params.set("campus", campus);
    if (mode) params.set("tradeMode", mode);

    const data = await CLApi.get("/api/items?" + params.toString());
    const grid = document.getElementById("itemGrid");
    const empty = document.getElementById("emptyHint");
    grid.innerHTML = "";
    if (!data || !data.list || data.list.length === 0) {
        empty.classList.remove("d-none");
        return;
    }
    empty.classList.add("d-none");
    data.list.forEach(function (item) {
        const isExchange = item.tradeMode === "exchange";
        const modeBadge = isExchange
            ? '<span class="badge badge-exchange">以物易物</span>'
            : '<span class="badge badge-consign">低价寄售 ¥' + CLApi.escapeHtml(item.price) + '</span>';
        const cover = item.coverUrl ? (CLApi.CTX + item.coverUrl) : "";
        const col = document.createElement("div");
        col.className = "col-md-4 col-lg-3";
        col.innerHTML = '<div class="cl-card h-100 d-flex flex-column">'
            + '<img class="cl-item-cover" src="' + CLApi.escapeHtml(cover) + '" alt="cover">'
            + '<div class="p-3 d-flex flex-column flex-grow-1">'
            + '<div class="d-flex justify-content-between align-items-center mb-2">'
            + modeBadge
            + '<span class="small text-muted">' + CLApi.escapeHtml(item.campus) + '</span></div>'
            + '<h6 class="fw-bold mb-1">' + CLApi.escapeHtml(item.title) + '</h6>'
            + '<div class="small text-muted mb-3">' + CLApi.escapeHtml(item.categoryName) + ' · ' + CLApi.escapeHtml(item.conditionLevel) + '</div>'
            + '<a class="btn btn-sm btn-outline-primary mt-auto" href="' + CLApi.CTX + '/items/' + item.id + '">查看详情</a>'
            + '</div></div>';
        grid.appendChild(col);
    });
}

document.addEventListener("DOMContentLoaded", function () {
    loadCategories();
    loadItems(1);
});
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
