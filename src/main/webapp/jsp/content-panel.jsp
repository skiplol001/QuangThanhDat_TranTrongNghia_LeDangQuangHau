<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="content-panel">
    <div id="shop-button-container">
        <button id="btn-shop">CỬA HÀNG TIỆN LỢI</button>
    </div>
    <div id="game-background">
        <button id="action-button">
            <c:choose>
                <c:when test="${empty currentCustomer}">
                    Nút hành động: Người chơi click vào để tiếp nhận vị khách này (chỉ có thể phục vụ mỗi khách một lần để tránh spam)
                </c:when>
                <c:otherwise>
                    Đang phục vụ: ${currentCustomer.ten}
                </c:otherwise>
            </c:choose>
        </button>
    </div>
    <div id="bottom-panel">
        <button id="btn-ttkh" class="customer-info-button">
            Thông tin KH
        </button>
        <div id="interaction-panel">
            <div id="spirit-container">
                <span id="spirit-label">Điểm Tinh Thần Hiện Tại</span>
                <div id="spirit-circle" style="--progress: ${player.diemTinhThan};">
                    <span id="spirit-value">${player.diemTinhThan}</span>
                </div>
            </div>
            <div id="action-buttons">
                <button id="btn-ban">BÁN</button>
                <button id="btn-khong">KHÔNG</button>
            </div>
        </div>
        <button id="btn-khtn" class="customer-info-button">
            KH Trong Ngày
        </button>
    </div>
</div>