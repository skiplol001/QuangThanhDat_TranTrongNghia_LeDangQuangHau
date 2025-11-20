<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="customer-info-overlay" class="hidden">
    <div id="customer-info-panel" class="info-panel">
        <div class="info-header">
            <h2>THÔNG TIN KHÁCH HÀNG HIỆN TẠI</h2>
            <button id="btn-close-customer-info" class="close-button">×</button>
        </div>

        <div id="customer-info-content" class="info-content">
            <!-- ĐỔI TÊN ID THÀNH current-customer- -->
            <div id="current-customer-avatar-box" class="current-avatar-box">
                <c:choose>
                    <c:when test="${not empty currentCustomer and currentCustomer.laVong}">
                        <div style="display: flex; flex-direction: column; justify-content: center; align-items: center; height: 100%; color: white;">
                            <span style="font-size: 3em;">👻</span>
                            <span style="font-size: 0.8em; margin-top: 10px; font-weight: bold;">KHÁCH VONG</span>
                            <span style="font-size: 0.7em; margin-top: 5px;">${currentCustomer.ten}</span>
                        </div>
                    </c:when>
                    <c:when test="${not empty currentCustomer}">
                        <div style="width: 100%; height: 100%; background-image: url('${currentCustomer.avatarPath}'); background-size: cover; background-position: center; background-repeat: no-repeat;"></div>
                    </c:when>
                    <c:otherwise>
                        <div style="display: flex; flex-direction: column; justify-content: center; align-items: center; height: 100%; color: #666; background: #f0f0f0;">
                            <span style="font-size: 2em;">👤</span>
                            <span style="font-size: 0.8em; margin-top: 10px;">Chưa có khách</span>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div id="current-customer-details" class="current-customer-details">
                <!-- ĐỔI TẤT CẢ ID THÀNH current-customer- -->
                <div class="info-row large">
                    <span class="info-label">Tên khách hàng:</span>
                    <span id="current-customer-name" class="info-value primary-value">
                        <c:choose>
                            <c:when test="${not empty currentCustomer}">
                                ${currentCustomer.ten}
                            </c:when>
                            <c:otherwise>
                                Chưa có khách
                            </c:otherwise>
                        </c:choose>
                    </span>
                </div>

                <div class="info-row">
                    <span class="info-label">Mã khách hàng:</span>
                    <span id="current-customer-id" class="info-value">
                        <c:choose>
                            <c:when test="${not empty currentCustomer}">
                                ${currentCustomer.maKH}
                            </c:when>
                            <c:otherwise>
                                ---
                            </c:otherwise>
                        </c:choose>
                    </span>
                </div>

                <div class="info-row half-width">
                    <span class="info-label">Giới tính:</span>
                    <span id="current-customer-gender" class="info-value">
                        <c:choose>
                            <c:when test="${not empty currentCustomer}">
                                ${currentCustomer.gioiTinh}
                            </c:when>
                            <c:otherwise>
                                ---
                            </c:otherwise>
                        </c:choose>
                    </span>
                </div>

                <div class="info-row half-width">
                    <span class="info-label">Tuổi:</span>
                    <span id="current-customer-age" class="info-value">
                        <c:choose>
                            <c:when test="${not empty currentCustomer}">
                                ${currentCustomer.tuoi} tuổi
                            </c:when>
                            <c:otherwise>
                                ---
                            </c:otherwise>
                        </c:choose>
                    </span>
                </div>

                <div class="info-row">
                    <span class="info-label">Trạng thái:</span>
                    <span class="info-value" id="current-customer-status">
                        <c:choose>
                            <c:when test="${not empty currentCustomer}">
                                <span style="color: #4ecdc4; font-weight: bold;">Đang phục vụ</span>
                            </c:when>
                            <c:otherwise>
                                <span style="color: #95a5a6;">Chưa tiếp nhận</span>
                            </c:otherwise>
                        </c:choose>
                    </span>
                </div>
            </div>
        </div>

        <div class="info-footer">
            <p>Thông tin khách hàng hiện tại đang được phục vụ.</p>
        </div>
    </div>
</div>