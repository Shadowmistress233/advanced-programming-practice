<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<%-- [UI-08] 流转单详情：状态步骤条 + 双方物品 + 动态操作按钮 --%>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="fw-bold mb-0" style="color: var(--cl-primary);">流转单详情</h5>
    <a href="${pageContext.request.contextPath}/orders/mine" class="btn btn-sm btn-outline-secondary">返回我的流转</a>
</div>

<div id="detailBox" class="cl-card p-4">加载中...</div>

<script>
    const ORDER_ID = "${orderId}";

    const STATUS_TEXT = { 0: "待确认", 1: "已确认", 2: "待面交", 3: "已完成", 4: "已取消", 5: "已违约" };
    const STATUS_BADGE = {
        0: "badge-pending", 1: "bg-primary", 2: "badge-consign",
        3: "badge-exchange", 4: "bg-secondary", 5: "badge-danger-soft"
    };

    function stepHtml(steps) {
        return '<div class="d-flex justify-content-between my-3">' + steps.map(function (s) {
            const cls = s.state === "current" ? "text-white bg-primary"
                : (s.state === "done" ? "text-white bg-success"
                    : (s.state === "skipped" ? "text-white bg-secondary" : "text-muted bg-light border"));
            return '<div class="text-center flex-fill"><span class="badge ' + cls + '">'
                + CLApi.escapeHtml(s.label) + '</span></div>';
        }).join("") + '</div>';
    }

    function itemCard(title, it) {
        if (!it) return "";
        return '<div class="col-md-6"><div class="border rounded p-3 h-100">'
            + '<div class="small text-muted mb-2">' + CLApi.escapeHtml(title) + '</div>'
            + '<div class="fw-semibold mb-1">' + CLApi.escapeHtml(it.title) + '</div>'
            + '<div class="small text-muted">'
            + (it.tradeMode === "exchange" ? "以物易物" : "寄售 ¥" + CLApi.escapeHtml(it.price))
            + ' ｜ ' + CLApi.escapeHtml(it.campus || "")
            + ' ｜ 状态：' + CLApi.escapeHtml(itemStatusText(it.status)) + '</div>'
            + '<div class="small text-muted">所有人：' + CLApi.escapeHtml(it.ownerName || "") + '</div>'
            + '</div></div>';
    }

    function itemStatusText(status) {
        return ({ 0: "待审核", 1: "在售", 2: "锁定中", 3: "已完成", 4: "已下架" })[status] || "未知";
    }

    function actionHtml(d) {
        const actions = d.allowedActions || [];
        let html = "";
        if (actions.indexOf("confirm") >= 0) {
            html += '<button class="btn btn-cl-primary me-2" onclick="confirmOrder()">确认接单</button>';
        }
        if (actions.indexOf("cancel") >= 0) {
            html += '<button class="btn btn-outline-danger me-2" onclick="cancelOrder()">取消流转</button>';
        }
        if (d.orderStatus === 1) {
            html += '<span class="text-muted small">已确认接单，请在 48 小时内预约面交（预约与扫码核销由模块 05 处理）。</span>';
        }
        if (d.orderStatus === 2) {
            html += '<span class="text-muted small">已预约面交：'
                + CLApi.escapeHtml(d.appointTime || "") + ' ｜ ' + CLApi.escapeHtml(d.appointPlace || "")
                + '，请按约定当面核销。</span>';
        }
        if (d.orderStatus === 3) {
            html += '<span class="text-success small">交易已完成，可在个人中心参与互评。</span>';
        }
        if (d.orderStatus === 4 || d.orderStatus === 5) {
            html += '<span class="text-danger small">该流转单已关闭：'
                + CLApi.escapeHtml(d.closeReason || STATUS_TEXT[d.orderStatus]) + '</span>';
        }
        return html;
    }

    async function loadDetail() {
        const box = document.getElementById("detailBox");
        try {
            const d = await CLApi.get("/api/orders/" + ORDER_ID);
            box.innerHTML = '<div class="d-flex justify-content-between align-items-center">'
                + '<div><span class="badge ' + (STATUS_BADGE[d.orderStatus] || "bg-secondary") + ' me-2">'
                + CLApi.escapeHtml(d.orderStatusText) + '</span>'
                + '<span class="text-muted small">单号 ' + CLApi.escapeHtml(d.orderNo) + '</span></div>'
                + '<div class="small text-muted">'
                + (d.roleType === "from" ? "我发起" : "我收到") + ' ｜ '
                + CLApi.escapeHtml(d.tradeModeText) + '</div></div>'
                + stepHtml(d.steps || [])
                + '<div class="row g-3 mb-3">'
                + itemCard("目标物品", d.item)
                + itemCard("换出物品", d.offerItem)
                + '</div>'
                + '<div class="row g-2 small text-muted mb-3">'
                + '<div class="col-md-6">发起方：' + CLApi.escapeHtml(d.fromUserName || "") + '</div>'
                + '<div class="col-md-6">物品所有者：' + CLApi.escapeHtml(d.toUserName || "") + '</div>'
                + '<div class="col-md-6">创建时间：' + CLApi.escapeHtml(d.createTime || "") + '</div>'
                + '<div class="col-md-6">接单时间：' + CLApi.escapeHtml(d.confirmTime || "—") + '</div>'
                + '</div>'
                + '<div class="pt-2 border-top">' + actionHtml(d) + '</div>';
        } catch (err) {
            box.innerHTML = '<div class="text-danger">无权查看该流转单，或单据不存在。</div>';
        }
    }

    async function confirmOrder() {
        if (!window.confirm("确认接单？确认后请在 48 小时内与对方预约面交。")) return;
        try {
            await CLApi.postJson("/api/orders/" + ORDER_ID + "/confirm", {});
            CLApi.showToast("已确认接单", "success");
            loadDetail();
        } catch (err) {
            loadDetail();
        }
    }

    async function cancelOrder() {
        const reason = window.prompt("请输入取消原因（必填）：", "临时有事，暂不交易");
        if (reason === null) return;
        if (!reason.trim()) {
            CLApi.showToast("取消原因不能为空", "danger");
            return;
        }
        try {
            await CLApi.postJson("/api/orders/" + ORDER_ID + "/cancel", { closeReason: reason.trim() });
            CLApi.showToast("已取消并解锁物品", "success");
            loadDetail();
        } catch (err) {
            loadDetail();
        }
    }

    document.addEventListener("DOMContentLoaded", loadDetail);
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>