<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="inventory-overlay" class="hidden">
    <div id="inventory-panel">
        <div class="inventory-header">
            <h2>KHO HÀNG (TÚI ĐỒ)</h2>
            <button id="btn-close-inventory" class="close-button">×</button>
        </div>

        <div id="inventory-content">
            <div id="inventory-list-container">
                <c:forEach items="${inventory}" var="item">
                    <c:if test="${item.value > 0}">
                        <div class="inventory-item-row" data-item="${item.key}" data-quantity="${item.value}">
                            <div class="item-info">
                                <span>${item.key} - Số lượng: ${item.value}</span>
                                <p class="item-description">Hàng tồn kho hiện tại.</p>
                            </div>
                            <div class="inventory-actions">
                                <button class="action-button sell-button" data-action="sell">Bán Lại</button>
                                <button class="action-button inspect-button" data-action="inspect">Kiểm tra</button>
                            </div>
                        </div>
                    </c:if>
                </c:forEach>

                <div class="inventory-item-row" data-item="Giấy phép kinh doanh" data-quantity="1">
                    <div class="item-info">
                        <span>Giấy phép kinh doanh - Số lượng: 1</span>
                        <p class="item-description">Chứng nhận cửa hàng hoạt động hợp pháp.</p>
                    </div>
                    <div class="inventory-actions">
                        <button class="action-button inspect-button" data-action="inspect">Kiểm tra</button>
                    </div>
                </div>
            </div>
        </div>

        <div id="inventory-footer">
            <p style="color: #4A148C; font-weight: bold; margin: 0;">Quản lý kho hàng và công cụ</p>
        </div>
    </div>
</div>