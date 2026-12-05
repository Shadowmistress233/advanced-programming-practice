<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<section class="cl-card p-4">
    <div class="d-flex flex-wrap gap-3 justify-content-between align-items-center mb-3">
        <h1 class="h4 mb-0">消息中心 <span id="notify-unread" class="badge bg-primary" aria-live="polite"></span></h1>
        <button id="notify-read-all" type="button" class="btn btn-outline-primary btn-sm" disabled>全部已读</button>
    </div>
    <form id="notify-filter" class="d-flex gap-3 flex-wrap align-items-end mb-3">
        <label class="form-label mb-0">消息分类
            <select name="notifyType" class="form-select">
                <option value="">全部</option><option value="order">流转</option><option value="audit">审核</option>
                <option value="credit">积分</option><option value="system">系统</option>
            </select>
        </label>
        <label class="form-label mb-0">阅读状态
            <select name="isRead" class="form-select">
                <option value="">全部</option><option value="0">未读</option><option value="1">已读</option>
            </select>
        </label>
        <button type="submit" class="btn btn-outline-secondary">筛选</button>
    </form>
    <div id="notify-list" class="list-group" aria-live="polite"></div>
    <div class="d-flex gap-3 justify-content-end align-items-center mt-3">
        <button id="notify-prev" type="button" class="btn btn-outline-secondary btn-sm" disabled>上一页</button>
        <span id="notify-page" aria-live="polite"></span>
        <button id="notify-next" type="button" class="btn btn-outline-secondary btn-sm" disabled>下一页</button>
    </div>
</section>
<script defer src="${pageContext.request.contextPath}/static/js/NotifyCenter.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
