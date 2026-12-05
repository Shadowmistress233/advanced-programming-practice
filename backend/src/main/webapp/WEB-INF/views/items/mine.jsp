<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="fw-bold mb-0" style="color: var(--cl-primary);">我的闲置物品</h5>
    <a href="${pageContext.request.contextPath}/items/publish" class="btn btn-cl-primary btn-sm">+ 发布新闲置</a>
</div>

<ul class="nav nav-pills mb-3" id="statusTabs">
    <li class="nav-item"><button class="nav-link active" data-status="">全部</button></li>
    <li class="nav-item"><button class="nav-link" data-status="0">待审核</button></li>
    <li class="nav-item"><button class="nav-link" data-status="1">在售</button></li>
    <li class="nav-item"><button class="nav-link" data-status="2">锁定中</button></li>
    <li class="nav-item"><button class="nav-link" data-status="3">已完成</button></li>
    <li class="nav-item"><button class="nav-link" data-status="4">已下架</button></li>
</ul>

<div id="mineList" class="row g-3"></div>
<div id="mineEmpty" class="text-center text-muted py-5 d-none">
    还没有发布过闲置物品，<a href="${pageContext.request.contextPath}/items/publish">去发布第一件</a>
</div>

<script>
const STATUS_MAP = { 0: "待审核", 1: "在售", 2: "锁定中", 3: "已完成", 4: "已下架" };
let currentStatus = "";

async function loadMine(status) {
    currentStatus = status;
    const url = status === "" ? "/api/items/mine?page=1&pageSize=20" : "/api/items/mine?page=1&pageSize=20&status=" + status;
    const data = await CLApi.get(url);
    const box = document.getElementById("mineList");
    const empty = document.getElementById("mineEmpty");
    box.innerHTML = "";
    if (!data || !data.list || data.list.length === 0) {
        empty.classList.remove("d-none");
        return;
    }
    empty.classList.add("d-none");
    data.list.forEach(function (item) {
        const canOffShelf = (item.status === 0 || item.status === 1);
        const canDelete = (item.status === 0 || item.status === 1 || item.status === 4);
        const col = document.createElement("div");
        col.className = "col-md-6 col-lg-4";
        col.innerHTML = '<div class="cl-card p-3 h-100 d-flex flex-column">'
            + '<div class="d-flex justify-content-between mb-2">'
            + '<span class="badge bg-secondary">' + CLApi.escapeHtml(STATUS_MAP[item.status] || "未知") + '</span>'
            + '<span class="small text-muted">' + CLApi.escapeHtml(item.campus) + '</span></div>'
            + '<h6 class="fw-bold">' + CLApi.escapeHtml(item.title) + '</h6>'
            + '<div class="small text-muted mb-3">' + CLApi.escapeHtml(item.tradeMode === "exchange" ? ("期望：" + item.expectItem) : ("寄售价：¥" + item.price)) + '</div>'
            + '<div class="mt-auto d-flex gap-2">'
            + '<a class="btn btn-sm btn-outline-primary" href="' + CLApi.CTX + '/items/' + item.id + '">详情</a>'
            + (canOffShelf ? '<button class="btn btn-sm btn-outline-warning" onclick="changeItemState(' + item.id + ', \'offShelf\')">下架</button>' : '')
            + (canDelete ? '<button class="btn btn-sm btn-outline-danger" onclick="changeItemState(' + item.id + ', \'delete\')">删除</button>' : '')
            + '</div></div>';
        box.appendChild(col);
    });
}

async function changeItemState(id, action) {
    const label = action === "offShelf" ? "下架该物品" : "删除该物品";
    if (!window.confirm("确认要" + label + "吗？")) return;
    await CLApi.postJson("/api/items/" + id + "/state", { action: action });
    CLApi.showToast("操作成功", "success");
    loadMine(currentStatus);
}

document.querySelectorAll("#statusTabs button").forEach(function (btn) {
    btn.addEventListener("click", function () {
        document.querySelectorAll("#statusTabs button").forEach(function (b) { b.classList.remove("active"); });
        btn.classList.add("active");
        loadMine(btn.getAttribute("data-status"));
    });
});

document.addEventListener("DOMContentLoaded", function () { loadMine(""); });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
