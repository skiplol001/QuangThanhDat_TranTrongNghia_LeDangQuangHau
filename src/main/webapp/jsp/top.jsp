<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="top-panel">
    <div class="info-group">
        <span class="label">Tên:</span>
        <span id="player-name">${player.tenNguoiChoi}</span>
    </div>
    <div class="info-group">
        <span class="label">Thời gian:</span>
        <span id="game-time">00:00</span>
    </div>
    <div class="info-group">
        <span class="label">Tiền:</span>
        <span id="player-money">${player.tien}</span>
    </div>
    <button id="btn-setting">⚙️</button>
</div>