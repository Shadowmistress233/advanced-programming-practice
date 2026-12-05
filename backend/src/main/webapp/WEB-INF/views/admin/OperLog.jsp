<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<section class="cl-card p-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 mb-0">操作日志</h1>
        <a href="${pageContext.request.contextPath}/admin/review" class="btn btn-outline-secondary btn-sm">后台审核</a>
    </div>
    <form id="log-filter" class="d-flex gap-3 align-items-end flex-wrap mb-3">
        <label class="form-label mb-0">操作账号<input name="userName" class="form-control" maxlength="30"></label>
        <label class="form-label mb-0">操作类型<input name="operType" class="form-control" maxlength="50"></label>
        <label class="form-label mb-0">开始时间<input name="startTime" type="datetime-local" step="1" class="form-control"></label>
        <label class="form-label mb-0">结束时间<input name="endTime" type="datetime-local" step="1" class="form-control"></label>
        <button type="submit" class="btn btn-outline-primary">查询</button>
    </form>
    <div class="table-responsive">
        <table class="table table-hover align-middle">
            <thead><tr><th>时间</th><th>操作账号</th><th>角色</th><th>操作类型</th><th>详情</th></tr></thead>
            <tbody id="log-list"></tbody>
        </table>
    </div>
    <p id="log-status" class="text-body-secondary" role="status"></p>
    <div class="d-flex gap-3 justify-content-end align-items-center">
        <button id="log-prev" type="button" class="btn btn-outline-secondary btn-sm" disabled>上一页</button>
        <span id="log-page"></span>
        <button id="log-next" type="button" class="btn btn-outline-secondary btn-sm" disabled>下一页</button>
    </div>
</section>
<aside class="offcanvas offcanvas-end" id="log-detail" tabindex="-1" aria-labelledby="log-detail-title">
    <div class="offcanvas-header">
        <h2 class="offcanvas-title h5" id="log-detail-title">日志详情</h2>
        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="关闭"></button>
    </div>
    <div class="offcanvas-body"><dl id="log-detail-fields"></dl></div>
</aside>
<script defer src="${pageContext.request.contextPath}/static/js/OperLog.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
