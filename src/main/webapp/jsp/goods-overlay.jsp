<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!-- GOODS OVERLAY -->
<div id="goods-overlay" class="hidden">
    <div id="goods-panel">
        <div class="goods-header">
            <h2>QUẢN LÝ HÀNG HÓA CỬA HÀNG</h2>
            <button id="btn-close-goods" class="close-button">×</button>
        </div>

        <div class="tabs-container">
            <button class="tab-button active" data-tab="kho-hang">Kho hàng</button>
            <button class="tab-button" data-tab="mo-khoa">Mở khóa vật phẩm</button>
        </div>

        <div id="goods-content">
            <!-- TAB 1: KHO HÀNG -->
            <div id="tab-kho-hang" class="goods-tab">
                <div class="goods-table-header">
                    <div class="col-name">Tên vật phẩm</div>
                    <div class="col-price">Giá bán</div>
                    <div class="col-stock">Tồn kho</div>
                    <div class="col-input">Nhập/Trả hàng</div>
                </div>
                
                <div id="kho-hang-list">
                    <c:forEach var="item" items="${allItems}">
                        <c:if test="${unlockedItems.contains(item.tenSP)}">
                            <div class="goods-item-row" data-item="${item.tenSP}">
                                <div class="col-name">${item.tenSP}</div>
                                <div class="col-price">${item.giaBan}$</div>
                                <div class="col-stock">
                                    <span class="stock-value">
                                        <c:set var="stock" value="${inventory[item.tenSP]}" />
                                        <c:choose>
                                            <c:when test="${empty stock}">0</c:when>
                                            <c:otherwise>${stock}</c:otherwise>
                                        </c:choose>
                                    </span>
                                </div>
                                <div class="col-input">
                                    <input type="number" class="quantity-input" 
                                           data-item="${item.tenSP}" 
                                           value="0" min="-100" max="100">
                                </div>
                            </div>
                        </c:if>
                    </c:forEach>
                </div>
                
                <div class="tab-info">
                    <p><strong>Hướng dẫn:</strong> Nhập số lượng dương để nhập hàng, số lượng âm để trả hàng.</p>
                </div>
            </div>

            <!-- TAB 2: MỞ KHÓA VẬT PHẨM -->
            <div id="tab-mo-khoa" class="goods-tab hidden">
                <div id="mo-khoa-list">
                    <c:forEach var="item" items="${allItems}">
                        <c:if test="${!unlockedItems.contains(item.tenSP)}">
                            <div class="unlock-item-row">
                                <div class="unlock-item-name">${item.tenSP}</div>
                                <button class="btn-unlock" 
                                        data-item="${item.tenSP}"
                                        data-price="${item.giaMoKhoa}">
                                    Mở khóa - ${item.giaMoKhoa}$
                                </button>
                            </div>
                        </c:if>
                    </c:forEach>
                </div>
                
                <div class="unlock-info-box">
                    <h3 class="info-title">Thông tin mở khóa</h3>
                    <p>Mở khóa vật phẩm mới để có thể bán trong cửa hàng.</p>
                    <ul>
                        <li>Vật phẩm đã mở khóa sẽ hiển thị trong cửa hàng</li>
                        <li>Có thể mua/bán vật phẩm đã mở khóa</li>
                        <li>Chi phí mở khóa một lần duy nhất</li>
                    </ul>
                </div>
            </div>
        </div>

        <div class="goods-footer">
            <button id="btn-apply-goods" class="footer-action-button primary">Áp dụng thay đổi</button>
            <button id="btn-cancel-goods" class="footer-action-button secondary">Hủy</button>
        </div>
    </div>
</div>