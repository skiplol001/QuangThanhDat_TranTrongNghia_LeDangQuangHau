<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- SHOP OVERLAY -->
<div id="shop-overlay" class="hidden">
    <div id="shop-panel">
        <div class="shop-header">
            <h2>CỬA HÀNG TIỆN LỢI</h2>
            <button id="btn-close-shop" class="close-button">×</button>
        </div>
        <div id="shop-content">
            <div id="item-list-container">
                <c:forEach items="${availableItems}" var="item">
                    <c:set var="itemStock" value="${inventory[item.tenSP]}" />
                    <c:set var="currentStock" value="${empty itemStock ? 0 : itemStock}" />
                    <c:set var="isUnlocked" value="${unlockedItems.contains(item.tenSP)}" />
                    
                    <div class="shop-item-row" data-item="${item.tenSP}" data-stock="${currentStock}" data-unlocked="${isUnlocked}">
                        <div class="item-info">
                            <span class="item-name">${item.tenSP}</span>
                            <span class="item-price"> - Giá: ${item.giaBan}$</span>
                            <span class="item-stock"> - Tồn kho: </span>
                            <span class="stock-value" data-item="${item.tenSP}" style="font-weight: bold; color: #D32F2F;">
                                ${currentStock}
                            </span>
                            <c:if test="${!isUnlocked}">
                                <span style="color: #ff9800; font-weight: bold; margin-left: 10px;">[CHƯA MỞ KHÓA]</span>
                            </c:if>
                        </div>
                        <button class="buy-button" 
                                data-item="${item.tenSP}" 
                                data-price="${item.giaBan}"
                                data-unlocked="${isUnlocked}"
                                <c:if test="${!isUnlocked}">disabled</c:if>>
                            <c:choose>
                                <c:when test="${!isUnlocked}">Chưa mở khóa</c:when>
                                <c:when test="${currentStock <= 0}">🛒 Đặt hàng</c:when>
                                <c:otherwise>🛒 Mua ngay</c:otherwise>
                            </c:choose>
                        </button>
                    </div>
                </c:forEach>
            </div>
        </div>
        <div id="shop-footer">
            <button id="btn-shop-macca">MẶC CẢ</button>
            <button id="btn-shop-tuido">TÚI ĐỒ (KHO HÀNG)</button>
            <button id="btn-shop-hanghoa">HÀNG HÓA</button>
        </div>
    </div>
</div>