<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="haggle-overlay" class="hidden">
    <div id="haggle-panel">
        <div class="haggle-header">
            <h2>MẶC CẢ VỚI CHỦ CỬA HÀNG</h2>
            <button id="btn-close-haggle" class="close-button">×</button>
        </div>

        <div id="haggle-content">

            <div id="haggle-selection-list">
                <p class="selection-title">Chọn vật phẩm để mặc cả:</p>
                <div id="haggle-item-selection-list">
                    <c:forEach items="${availableItems}" var="item">
                        <button class="haggle-select-item" data-item="${item.tenSP}" data-price="${item.giaBan}" data-max-discount-percent="50">
                            ${item.tenSP} - Giá: ${item.giaBan}$
                        </button>
                    </c:forEach>
                </div>
            </div>

            <div id="haggle-detail-panel" class="hidden">
                <div id="haggle-item-info">
                    <h3 id="current-haggle-item-name"></h3>
                    <p>Giá gốc: <span id="original-price"></span> | Giảm tối đa: <span id="max-discount-value"></span></p>
                </div>

                <div id="haggle-form">
                    <div class="input-group">
                        <label for="input-discount-money">Số tiền giảm ($):</label>
                        <input type="number" id="input-discount-money" value="0" min="0">
                    </div>
                    <div class="input-group slider-group">
                        <label>Phần trăm giảm:</label>
                        <input type="range" id="input-discount-percent-slider" min="0" max="100" value="0">
                        <span id="display-discount-percent">0%</span>
                    </div>
                </div>

                <div class="result-info">
                    <p>Tỷ lệ thành công: <span id="success-rate">50%</span></p>
                    <p>Giá mới: <span id="new-price"></span></p>
                </div>
            </div>
        </div>

        <div id="haggle-footer">
            <button id="btn-back-haggle" class="hidden">QUAY LẠI</button>
            <button id="btn-confirm-haggle">ĐỒNG Ý MẶC CẢ</button>
            <button id="btn-cancel-haggle">HỦY</button>
        </div>
    </div>
</div>