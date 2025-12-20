<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Crowdfunding Platform</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="container nav-content">
            <a href="${pageContext.request.contextPath}/dashboard" style="font-size: 1.5rem; font-weight: bold; text-decoration: none; color: #3b82f6;">
                CrowdFund
            </a>
            <div class="nav-links">
                <c:if test="${not empty sessionScope.user}">
                    <span>Welcome, ${sessionScope.user.name}</span>
                    <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
                    <a href="${pageContext.request.contextPath}/auth?action=logout">Logout</a>
                </c:if>
            </div>
        </div>
    </nav>
    <div class="container">
        <c:if test="${not empty error}">
            <div class="card" style="background-color: #fee2e2; color: #b91c1c; border: 1px solid #fecaca;">
                ${error}
            </div>
        </c:if>
        <c:if test="${not empty message}">
            <div class="card" style="background-color: #dcfce7; color: #15803d; border: 1px solid #bbf7d0;">
                ${message}
            </div>
        </c:if>
