<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<div class="cl-card p-4">
    <h5 class="fw-bold mb-2" style="color: var(--cl-purple);">公益社团受捐与电子凭证工作台</h5>
    <p class="text-muted small mb-0">
        当前登录社团：<strong><c:out value="${sessionScope.SESSION_LOGIN_USER.realName}"/></strong>。
        本工作台页面骨架已就绪，将由模块 06（闲置快捐通道）接入捐赠审核队列、PDF 凭证生成与台账导出。
    </p>
</div>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
