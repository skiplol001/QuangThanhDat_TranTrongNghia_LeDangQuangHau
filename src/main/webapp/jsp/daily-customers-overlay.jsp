<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="daily-customers-overlay" class="overlay hidden">
    <div id="daily-customers-panel" class="overlay-panel">
        <div class="daily-header">
            <h2>HỒ SƠ KHÁCH HÀNG TRONG NGÀY</h2>
            <button id="btn-close-daily-customers" class="close-button">×</button>
        </div>
        
        <div id="daily-customers-content">
            <div id="daily-customer-list">
                <c:choose>
                    <c:when test="${not empty customerProfiles}">
                        <c:forEach items="${customerProfiles}" var="customer" varStatus="status">
                            <div class="daily-customer-row clickable-customer" 
                                 data-customer-id="${customer.maKH}" 
                                 data-customer-name="${customer.ten}" 
                                 data-customer-gender="${customer.gioiTinh}" 
                                 data-customer-age="${customer.tuoi}"
                                 data-customer-avatar="${customer.avatarPath}"
                                 data-customer-ghost="${customer.laVong}">
                                <span class="customer-name-label">
                                    ${status.index + 1}. ${customer.ten} (${customer.gioiTinh} | ${customer.tuoi} tuổi)
                                    <c:if test="${customer.laVong}">👻</c:if>
                                </span>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="daily-customer-row" style="text-align: center; color: red; font-style: italic;">
                            ⚠️ Không tải được dữ liệu khách hàng. (Danh sách rỗng)
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
            <div class="daily-footer">
                <p>Nhấp vào tên khách hàng để xem thông tin chi tiết.</p>
            </div>
        </div>
    </div>
</div>