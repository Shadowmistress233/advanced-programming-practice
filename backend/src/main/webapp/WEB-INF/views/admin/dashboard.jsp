<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<div class="cl-card p-4">
    <h5 class="fw-bold mb-2" style="color: var(--cl-primary);">平台管理与审核工作台</h5>
    <p class="text-muted small mb-0">
        当前登录管理员：<strong><c:out value="${sessionScope.SESSION_LOGIN_USER.realName}"/></strong>。
        本工作台页面骨架已就绪，将由模块 12（后台审核与违规处置）与模块 11（统计分析看板）接入待审物品队列、举报处置与运营数据。
    </p>
</div>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
