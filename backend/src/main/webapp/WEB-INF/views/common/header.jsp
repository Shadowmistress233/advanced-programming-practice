<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${empty pageTitle ? '校园闲置互助流转平台 · Campus Loop' : pageTitle}"/></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/static/css/campus-loop.css" rel="stylesheet">
    <script>window.CL_CTX = "${pageContext.request.contextPath}";</script>
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark cl-navbar">
    <div class="container" style="max-width: 1240px;">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/index">Campus Loop · 校园闲置互助</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#clNav">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="clNav">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/index">闲置广场</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/skills">技能交换</a></li>
                <c:if test="${sessionScope.SESSION_LOGIN_USER.role == 'student'}">
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/items/publish">发布闲置</a></li>
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/items/mine">我的闲置</a></li>
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/orders/mine">我的流转</a></li>
                </c:if>
                <c:if test="${sessionScope.SESSION_LOGIN_USER.role == 'club'}">
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/club/donations">社团受捐台</a></li>
                </c:if>
                <c:if test="${sessionScope.SESSION_LOGIN_USER.role == 'admin'}">
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard">管理审核台</a></li>
                </c:if>
            </ul>
            <div class="d-flex align-items-center gap-3 text-white">
                <c:choose>
                    <c:when test="${not empty sessionScope.SESSION_LOGIN_USER}">
                        <span class="badge bg-light text-dark">
                            <c:out value="${sessionScope.SESSION_LOGIN_USER.realName}"/>
                            （<c:out value="${sessionScope.SESSION_LOGIN_USER.role}"/>）
                        </span>
                        <span class="position-relative">
                            消息
                            <span id="cl-unread-badge" class="badge rounded-pill bg-danger d-none">0</span>
                        </span>
                        <button type="button" class="btn btn-sm btn-outline-light" onclick="CLApi.logout()">退出</button>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-sm btn-light text-primary fw-semibold" href="${pageContext.request.contextPath}/login">登录</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</nav>
<div id="cl-toast-container" class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1080;"></div>
<main class="cl-container">
