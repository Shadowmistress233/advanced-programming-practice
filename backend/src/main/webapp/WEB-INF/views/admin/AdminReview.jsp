<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h4 mb-0">后台审核</h1>
    <a href="${pageContext.request.contextPath}/admin/audit-logs" class="btn btn-outline-secondary btn-sm">操作日志</a>
</div>
<div id="review-tabs" class="nav nav-pills mb-3" aria-label="审核工作区">
    <button type="button" class="nav-link active" data-view="items">物品审核</button>
    <button type="button" class="nav-link" data-view="reports">举报与申诉</button>
    <button type="button" class="nav-link" data-view="dict">字典管理</button>
</div>
<section class="cl-card p-3">
    <form id="item-filter" class="d-flex gap-2 align-items-center flex-wrap">
        <label>校区 <input name="campus" size="12"></label>
        <label>分类编号 <input name="categoryId" type="number" min="1" style="width:6em"></label>
        <button class="btn btn-outline-primary btn-sm">筛选</button>
    </form>
    <form id="report-filter" hidden>
        <label>状态 <select name="handleStatus"><option value="">全部</option><option value="0">待处理</option><option value="1">已处置</option><option value="2">已驳回</option></select></label>
        <label>类型 <select name="reportType"><option value="">全部</option><option>虚假描述</option><option>违禁物品</option><option>恶意爽约</option><option>骚扰辱骂</option><option>积分申诉</option></select></label>
        <button class="btn btn-outline-primary btn-sm">筛选</button>
    </form>
    <div id="dict-filter" hidden><label>字典 <select id="dict-type"><option value="category">物品分类</option><option value="condition">成色</option><option value="pickup_point">自提点</option><option value="credit_rule">积分规则</option></select></label></div>
    <div id="rows" class="my-3" aria-live="polite"></div>
    <div id="actions" class="d-flex align-items-center gap-2 flex-wrap"></div>
</section>
<script defer src="${pageContext.request.contextPath}/static/js/AdminReview.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
