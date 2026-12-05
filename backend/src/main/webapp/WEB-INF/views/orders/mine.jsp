<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<%-- 我的流转：[UI-08] 列表入口，按角色与状态筛选 --%>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="fw-bold mb-0" style="color: var(--cl-primary);">我的流转单</h5>
    <a href="${pageContext.request.contextPath}/index" class="btn btn-sm btn-outline-primary">去闲置广场看看</a>
</div>

<div class="cl-card p-3 mb-3">
    <div class="row g-2 align-items-center">
        <div class="col-md-4">
            <ul class="nav nav-pills" id="roleTabs">
                <li class="nav-item"><button class="nav-link active" data-role="">全部</button></li>
                <li class="nav-item"><button class="nav-link" data-role="from">我发起的</button></li>
                <li class="nav-item"><button class="nav-link" data-role="to">我收到的</button></li>
            </ul>
        </div>
        <div class="col-md-4">
            <select id="statusFilter" class="form-select">
                <option value="">全部状态</option>
                <option value="0">待确认</option>
                <option value="1">已确认</option>
                <option value="2">待面交</option>
                <option value="3">已完成</option>
                <option value="4">已取消</option>
                <option value="5">已违约</option>
            </select>
        </div>
        <div class="col-md-4">
            <button type="button" class="btn btn-cl-primary w-100" onclick="loadOrders(1)">筛选</button>
        </div>
    </div>
</div>

<div id="orderList" class="row g-3"></div>
<div id="emptyHint" class="text-center text-muted py-5 d-none">暂无符合条件的流转单</div>
<div id="pager" class="d-flex justify-content-center gap-2 mt-4"></div>

<script>
    let currentRole = "";

    const STATUS_BADGE = {
        0: "badge-pending", 1: "bg-primary", 2: "badge-consign",
        3: "badge-exchange", 4: "bg-secondary", 5: "badge-danger-soft"
    };
    const STATUS_TEXT = { 0: "待确认", 1: "已确认", 2: "待面交", 3: "已完成", 4: "已取消", 5: "已违约" };
    let totalPages = 0;

    async function loadOrders(page) {
        const params = new URLSearchParams();
        params.set("page", page || 1);
        params.set("pageSize", 12);
        if (currentRole) params.set("roleType", currentRole);
        const status = document.getElementById("statusFilter").value;
        if (status !== "") params.set("orderStatus", status);

        let data;
        try {
            data = await CLApi.get("/api/orders/mine?" + params.toString());
        } catch (err) {
            document.getElementById("orderList").innerHTML = "";
            document.getElementById("pager").innerHTML = "";
            document.getElementById("emptyHint").textContent = "流转单加载失败，请稍后重试。";
            document.getElementById("emptyHint").classList.remove("d-none");
            return;
        }
        const box = document.getElementById("orderList");
        const empty = document.getElementById("emptyHint");
        box.innerHTML = "";
        if (!data || !data.list || data.list.length === 0) {
            totalPages = data ? (data.pages || 0) : 0;
            empty.classList.remove("d-none");
            renderPager(data ? (data.pageNum || 1) : 1);
            return;
        }
        totalPages = data.pages || 0;
        empty.classList.add("d-none");
        data.list.forEach(function (o) {
            const canConfirm = (o.orderStatus === 0 && o.roleType === "to");
            const canCancel = (o.orderStatus === 0 || o.orderStatus === 1 || o.orderStatus === 2);
            const col = document.createElement("div");
            col.className = "col-md-6";
            col.innerHTML = '<div class="cl-card p-3 h-100 d-flex flex-column">'
                + '<div class="d-flex justify-content-between align-items-center mb-2">'
                + '<span class="badge ' + (STATUS_BADGE[o.orderStatus] || "bg-secondary") + '">'
                + CLApi.escapeHtml(STATUS_TEXT[o.orderStatus] || "未知") + '</span>'
                + '<span class="small text-muted">' + CLApi.escapeHtml(o.orderNo) + '</span></div>'
                + '<div class="small text-muted mb-1">'
                + (o.tradeMode === "exchange" ? "以物易物" : "低价寄售")
                + ' ｜ ' + (o.roleType === "from" ? "我发起" : "我收到") + '</div>'
                + '<div class="fw-semibold mb-1">目标物品：' + CLApi.escapeHtml(o.itemTitle) + '</div>'
                + (o.offerItemTitle ? '<div class="small text-muted mb-1">换出物品：'
                    + CLApi.escapeHtml(o.offerItemTitle) + '</div>' : '')
                + '<div class="small text-muted mb-3">对方：' + CLApi.escapeHtml(o.peerName || "未知")
                + ' ｜ 创建于 ' + CLApi.escapeHtml(o.createTime || "") + '</div>'
                + '<div class="mt-auto d-flex gap-2">'
                + '<a class="btn btn-sm btn-outline-primary" href="' + CLApi.CTX + '/orders/' + o.orderId + '">详情</a>'
                + (canConfirm ? '<button class="btn btn-sm btn-cl-primary" onclick="confirmOrder(' + o.orderId + ')">确认接单</button>' : '')
                + (canCancel ? '<button class="btn btn-sm btn-outline-danger" onclick="cancelOrder(' + o.orderId + ')">取消</button>' : '')
                + '</div></div>';
            box.appendChild(col);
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
            btn.addEventListener("click", function () { loadOrders(i); });
            pager.appendChild(btn);
        }
    }

    async function confirmOrder(orderId) {
        if (!window.confirm("确认接单？确认后请在 48 小时内与对方预约面交。")) return;
        try {
            await CLApi.postJson("/api/orders/" + orderId + "/confirm", {});
            CLApi.showToast("已确认接单", "success");
            loadOrders(1);
        } catch (err) {
            loadOrders(1);
        }
    }

    async function cancelOrder(orderId) {
        const reason = window.prompt("请输入取消原因（必填）：", "临时有事，暂不交易");
        if (reason === null) return;
        if (!reason.trim()) {
            CLApi.showToast("取消原因不能为空", "danger");
            return;
        }
        try {
            await CLApi.postJson("/api/orders/" + orderId + "/cancel", { closeReason: reason.trim() });
            CLApi.showToast("已取消并解锁物品", "success");
            loadOrders(1);
        } catch (err) {
            loadOrders(1);
        }
    }

    document.querySelectorAll("#roleTabs button").forEach(function (btn) {
        btn.addEventListener("click", function () {
            document.querySelectorAll("#roleTabs button").forEach(function (b) { b.classList.remove("active"); });
            btn.classList.add("active");
            currentRole = btn.getAttribute("data-role");
            loadOrders(1);
        });
    });

    document.addEventListener("DOMContentLoaded", function () { loadOrders(1); });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>