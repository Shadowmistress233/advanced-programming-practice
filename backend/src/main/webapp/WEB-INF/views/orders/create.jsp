<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<%-- [UI-07] 发起交换：目标物品摘要 + 模式徽章 + 我的可换物品单选 + 留言 + 提交 --%>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="fw-bold mb-0" style="color: var(--cl-primary);">发起流转</h5>
    <a href="${pageContext.request.contextPath}/index" class="btn btn-sm btn-outline-secondary">返回闲置广场</a>
</div>

<div id="targetBox" class="cl-card p-4 mb-3">加载目标物品中...</div>

<div id="orderForm" class="cl-card p-4 d-none">
    <form id="createForm" onsubmit="return false;">
        <div class="mb-3">
            <label class="form-label fw-semibold">流转方式</label>
            <div id="modeText" class="form-control-plaintext py-0"></div>
        </div>

        <div id="offerItemBlock" class="mb-3 d-none">
            <label class="form-label fw-semibold">选择我的换出物品 <span class="text-danger">*</span></label>
            <div id="offerItemList" class="row g-2"></div>
            <div class="form-text">仅列出本人当前在售的物品；同一物品只能同时参与一个流转单。</div>
        </div>

        <div class="mb-3">
            <label for="message" class="form-label fw-semibold">留言（选填，≤ 200 字）</label>
            <textarea id="message" class="form-control" rows="3" maxlength="200"
                      placeholder="说明物品现状、可面交的时间地点等"></textarea>
        </div>

        <div class="alert alert-warning small mb-3">
            提交后目标物品与换出物品将立即被锁定，对方 24 小时内未接单将自动取消并解锁。
        </div>

        <button type="button" id="submitBtn" class="btn btn-cl-primary" onclick="submitOrder()">确认发起</button>
    </form>
</div>

<div id="emptyHint" class="text-center text-muted py-5 d-none"></div>

<script>
    const ITEM_ID = "${itemId}";
    let targetItem = null;
    let selectedOfferItemId = null;

    function renderTarget(d) {
        const isExchange = d.tradeMode === "exchange";
        document.getElementById("targetBox").innerHTML = '<div class="row g-3 align-items-center">'
            + '<div class="col-md-3">'
            + '<img class="img-fluid rounded border" style="max-height:160px;object-fit:contain;" src="'
            + CLApi.escapeHtml(CLApi.CTX + (d.coverUrl || "")) + '" alt="cover"></div>'
            + '<div class="col-md-9">'
            + '<div class="mb-2">'
            + (isExchange ? '<span class="badge badge-exchange me-2">以物易物</span>'
                : '<span class="badge badge-consign me-2">低价寄售 ¥' + CLApi.escapeHtml(d.price) + '</span>')
            + '<span class="badge bg-secondary">' + CLApi.escapeHtml(itemStatusText(d.status)) + '</span></div>'
            + '<h6 class="fw-bold mb-1">' + CLApi.escapeHtml(d.title) + '</h6>'
            + '<div class="small text-muted">发布者：' + CLApi.escapeHtml(d.ownerName)
            + ' ｜ 校区：' + CLApi.escapeHtml(d.campus)
            + ' ｜ 成色：' + CLApi.escapeHtml(d.conditionLevel) + '</div>'
            + (isExchange ? '<div class="small text-muted">期望换取：' + CLApi.escapeHtml(d.expectItem || "不限") + '</div>' : '')
            + '</div></div>';
    }

    function itemStatusText(status) {
        return ({ 0: "待审核", 1: "在售", 2: "锁定中", 3: "已完成", 4: "已下架" })[status] || "未知";
    }

    async function loadOfferItems() {
        const box = document.getElementById("offerItemList");
        let data;
        try {
            data = await CLApi.get("/api/items/mine?page=1&pageSize=50");
        } catch (err) {
            box.innerHTML = '<div class="text-danger small">在售物品加载失败：仅已认证学生账号可发起流转。</div>';
            return;
        }
        const candidates = (data.list || []).filter(function (it) { return it.status === 1; });
        if (candidates.length === 0) {
            box.innerHTML = '<div class="text-muted small">你当前没有在售物品，'
                + '<a href="' + CLApi.CTX + '/items/publish">先去发布一件</a>再发起以物易物。</div>';
            return;
        }
        box.innerHTML = "";
        candidates.forEach(function (it) {
            const col = document.createElement("div");
            col.className = "col-md-6";
            col.innerHTML = '<label class="border rounded p-2 d-flex gap-2 align-items-center w-100" style="cursor:pointer;">'
                + '<input type="radio" name="offerItem" value="' + it.id + '">'
                + '<span class="small">' + CLApi.escapeHtml(it.title)
                + ' <span class="text-muted">（' + (it.tradeMode === "exchange" ? "以物易物" : "寄售 ¥" + it.price)
                + '）</span></span></label>';
            box.appendChild(col);
        });
        box.querySelectorAll('input[name="offerItem"]').forEach(function (radio) {
            radio.addEventListener("change", function () {
                selectedOfferItemId = Number(radio.value);
            });
        });
    }

    async function submitOrder() {
        const isExchange = targetItem.tradeMode === "exchange";
        if (isExchange && !selectedOfferItemId) {
            CLApi.showToast("以物易物请先选择一件本人换出物品", "danger");
            return;
        }
        if (!window.confirm("确认发起流转？提交后相关物品将被锁定。")) {
            return;
        }
        const btn = document.getElementById("submitBtn");
        btn.disabled = true;
        try {
            const payload = {
                itemId: Number(ITEM_ID),
                tradeMode: targetItem.tradeMode,
                offerItemId: isExchange ? selectedOfferItemId : null,
                message: document.getElementById("message").value.trim()
            };
            const data = await CLApi.postJson("/api/orders", payload);
            CLApi.showToast("流转单 " + data.orderNo + " 已创建，等待对方确认", "success");
            setTimeout(function () {
                window.location.href = CLApi.CTX + "/orders/" + data.orderId;
            }, 700);
        } catch (err) {
            btn.disabled = false;
        }
    }

    document.addEventListener("DOMContentLoaded", async function () {
        const empty = document.getElementById("emptyHint");
        if (!ITEM_ID) {
            empty.classList.remove("d-none");
            empty.innerHTML = '未指定目标物品，请先在'
                + '<a href="' + CLApi.CTX + '/index">闲置广场</a>选择一件在售物品再发起流转。';
            document.getElementById("targetBox").classList.add("d-none");
            return;
        }
        try {
            targetItem = await CLApi.get("/api/items/" + ITEM_ID);
        } catch (err) {
            empty.classList.remove("d-none");
            empty.textContent = "目标物品不存在或当前不可交易。";
            document.getElementById("targetBox").classList.add("d-none");
            return;
        }
        renderTarget(targetItem);
        if (targetItem.owner) {
            empty.classList.remove("d-none");
            empty.textContent = "这是你自己发布的物品，不能向本人发起流转。";
            return;
        }
        if (targetItem.status !== 1) {
            empty.classList.remove("d-none");
            empty.textContent = "该物品当前不在售，无法发起流转。";
            return;
        }
        const isExchange = targetItem.tradeMode === "exchange";
        document.getElementById("modeText").textContent = isExchange
            ? "以物易物：需选择一件本人在售物品作为换出物品，双方当面互换"
            : "低价寄售：仅锁定目标物品，线下面交时结清款项";
        if (isExchange) {
            document.getElementById("offerItemBlock").classList.remove("d-none");
            await loadOfferItems();
        }
        document.getElementById("orderForm").classList.remove("d-none");
    });
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>