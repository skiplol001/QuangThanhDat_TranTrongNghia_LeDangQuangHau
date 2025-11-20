<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!-- Level Summary Overlay - ĐƠN GIẢN -->
<div id="level-summary-overlay" class="hidden">
    <div class="level-summary-container" style="max-width: 400px;">
        <h1 class="level-summary-title">🎯 Tổng Kết</h1>
        
        <div class="level-summary-stats" style="grid-template-columns: 1fr; gap: 15px;">
            <div class="level-summary-stat">
                <span class="level-summary-value" id="summary-current-money">0$</span>
                <span class="level-summary-label">Tiền hiện tại</span>
            </div>
            
            <div class="level-summary-stat">
                <span class="level-summary-value" id="summary-total-revenue">0$</span>
                <span class="level-summary-label">Doanh thu</span>
            </div>
            
            <div class="level-summary-stat">
                <span class="level-summary-value" id="summary-customers-served">0</span>
                <span class="level-summary-label">Khách phục vụ</span>
            </div>
        </div>
        
        <div class="level-summary-countdown" style="margin-top: 30px;">
            Tự động tiếp tục sau <span id="countdown-timer">5</span> giây...
        </div>
    </div>
</div>

<style>
/* Level Summary Styles - Đơn giản */
#level-summary-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.95);
    display: none;
    justify-content: center;
    align-items: center;
    z-index: 10000;
    backdrop-filter: blur(10px);
}

#level-summary-overlay:not(.hidden) {
    display: flex;
}

.level-summary-container {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 30px;
    border-radius: 15px;
    color: white;
    text-align: center;
    box-shadow: 0 20px 40px rgba(0,0,0,0.5);
    border: 3px solid #ffd54f;
}

.level-summary-title {
    font-size: 2em;
    margin-bottom: 25px;
    color: #ffd54f;
    text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
}

.level-summary-stats {
    display: grid;
    gap: 15px;
    margin-bottom: 20px;
}

.level-summary-stat {
    background: rgba(255, 255, 255, 0.2);
    padding: 15px;
    border-radius: 10px;
    border: 2px solid rgba(255, 255, 255, 0.3);
}

.level-summary-value {
    font-size: 1.8em;
    font-weight: bold;
    color: #4fc3f7;
    display: block;
}

.level-summary-label {
    font-size: 0.9em;
    opacity: 0.9;
    margin-top: 5px;
}

.level-summary-countdown {
    margin-top: 20px;
    font-size: 1em;
    opacity: 0.8;
}
</style>