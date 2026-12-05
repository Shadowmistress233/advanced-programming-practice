<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div id="detailBox" class="cl-card p-4">加载中...</div>

<script>
const ITEM_ID = "${itemId}";
const STATUS_TEXT = { 0: "待审核", 1: "在售", 2: "锁定中", 3: "已完成", 4: "已下架" };

// [UI-04] -> [UI-07] 交接：非本人在售物品可发起流转；本人物品转向管理入口
function buildTradeActions(d) {
    if (d.owner) {
        return '<div class="mt-3"><a class="btn btn-outline-primary btn-sm" href="'
            + CLApi.CTX + '/items/mine">管理我的闲置</a></div>';
    }
    if (d.status !== 1) {
        return '<div class="mt-3 text-muted small">该物品当前不在售，暂不可发起流转。</div>';
    }
    const label = d.tradeMode === "exchange" ? "发起以物易物" : "发起低价寄售";
    return '<div class="mt-3 d-flex gap-2">'
        + '<a class="btn btn-cl-primary btn-sm" href="' + CLApi.CTX + '/orders/create?itemId=' + d.id + '">'
        + label + '</a>'
        + '<a class="btn btn-outline-secondary btn-sm" href="' + CLApi.CTX + '/skills">看看技能交换</a>'
        + '</div>';
}

document.addEventListener("DOMContentLoaded", async function () {
    const box = document.getElementById("detailBox");
    try {
        const d = await CLApi.get("/api/items/" + ITEM_ID);
        const imgsHtml = (d.images && d.images.length ? d.images : [d.coverUrl]).map(function (u) {
            return '<img src="' + CLApi.escapeHtml(CLApi.CTX + u) + '" class="img-fluid rounded border mb-2" style="max-height:360px;object-fit:contain;">';
        }).join("");
        const modeInfo = d.tradeMode === "exchange"
            ? '<span class="badge badge-exchange me-2">以物易物</span>期望换取：' + CLApi.escapeHtml(d.expectItem)
            : '<span class="badge badge-consign me-2">低价寄售</span>参考价：¥' + CLApi.escapeHtml(d.price) + '（线下面交结清）';
        box.innerHTML = '<div class="row g-4">'
            + '<div class="col-md-5">' + imgsHtml + '</div>'
            + '<div class="col-md-7">'
            + '<div class="d-flex align-items-center gap-2 mb-2">'
            + '<span class="badge bg-secondary">' + CLApi.escapeHtml(STATUS_TEXT[d.status] || "") + '</span>'
            + '<span class="text-muted small">浏览 ' + CLApi.escapeHtml(d.viewCount) + ' 次</span></div>'
            + '<h4 class="fw-bold mb-2">' + CLApi.escapeHtml(d.title) + '</h4>'
            + '<div class="mb-3">' + modeInfo + '</div>'
            + '<div class="small text-muted mb-3">分类：' + CLApi.escapeHtml(d.categoryName)
            + ' ｜ 成色：' + CLApi.escapeHtml(d.conditionLevel)
            + ' ｜ 校区：' + CLApi.escapeHtml(d.campus)
            + ' ｜ 建议自提点：' + CLApi.escapeHtml(d.tradePlace || "待双方约定") + '</div>'
            + '<p class="mb-4">' + CLApi.escapeHtml(d.description || "暂无详细描述") + '</p>'
            + '<div class="p-3 rounded bg-light small">'
            + '发布者：<strong>' + CLApi.escapeHtml(d.ownerName) + '</strong>'
            + '（' + CLApi.escapeHtml(d.ownerCollege || "校内认证用户") + '）｜ 诚信积分：<strong>'
            + CLApi.escapeHtml(d.ownerCreditScore) + '</strong>（' + CLApi.escapeHtml(d.ownerCreditLevel) + '）'
            + '</div>'
            + buildTradeActions(d)
            + '</div></div>';
    } catch (err) {
        box.innerHTML = '<div class="text-danger">物品不存在或当前不可查看。</div>';
    }
});
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
