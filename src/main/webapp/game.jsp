<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8"> 
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cửa Hàng</title>

        <style>
            <%@include file="style_game.css" %>
            
            /* ==================== LOADING SCREEN STYLES ==================== */
            #loading-screen {
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: #000;
                display: flex;
                justify-content: center;
                align-items: center;
                z-index: 9999;
                font-family: 'Arial', sans-serif;
            }
            
            .loading-container {
                position: relative;
                width: 100%;
                height: 100%;
                overflow: hidden;
            }
            
            .loading-video {
                position: absolute;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                object-fit: cover;
            }
            
            .loading-overlay {
                position: absolute;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(0, 0, 0, 0.6);
                display: flex;
                justify-content: center;
                align-items: center;
            }
            
            .loading-content {
                text-align: center;
                color: white;
                text-shadow: 2px 2px 4px rgba(0,0,0,0.8);
                max-width: 600px;
                padding: 20px;
            }
            
            .loading-logo h1 {
                font-size: 3em;
                margin-bottom: 10px;
                color: #ffd54f;
                text-shadow: 0 0 20px rgba(255, 213, 79, 0.8);
                animation: glow 2s ease-in-out infinite alternate;
            }
            
            .logo-subtitle {
                font-size: 1.2em;
                margin-bottom: 30px;
                color: #4ecdc4;
                opacity: 0.9;
            }
            
            .logo-decoration {
                font-size: 4em;
                margin-bottom: 30px;
                animation: bounce 2s infinite;
                display: block;
            }
            
            .loading-progress-container {
                margin: 30px auto;
                width: 100%;
                max-width: 400px;
            }
            
            .progress-info {
                display: flex;
                justify-content: space-between;
                margin-bottom: 10px;
                font-size: 0.9em;
                color: #ffd54f;
            }
            
            .loading-progress {
                background: rgba(255,255,255,0.2);
                border-radius: 10px;
                overflow: hidden;
                backdrop-filter: blur(10px);
                border: 1px solid rgba(255,255,255,0.3);
            }
            
            .progress-bar {
                height: 20px;
                width: 100%;
                background: rgba(0,0,0,0.3);
                border-radius: 10px;
                overflow: hidden;
            }
            
            .progress-fill {
                height: 100%;
                background: linear-gradient(90deg, #ff6b6b, #ffd54f, #4ecdc4);
                border-radius: 10px;
                width: 0%;
                transition: width 0.5s ease;
                position: relative;
                box-shadow: 0 0 10px rgba(78, 205, 196, 0.5);
            }
            
            .progress-fill::after {
                content: '';
                position: absolute;
                top: 0;
                left: 0;
                right: 0;
                bottom: 0;
                background: linear-gradient(90deg, transparent, rgba(255,255,255,0.6), transparent);
                animation: shimmer 1.5s infinite;
            }
            
            .loading-text {
                margin-top: 15px;
                font-size: 1.1em;
                color: #4ecdc4;
                font-weight: bold;
                min-height: 1.5em;
            }
            
            .loading-tips {
                margin-top: 25px;
                font-size: 0.95em;
                color: #ffd54f;
                background: rgba(255,255,255,0.1);
                padding: 15px;
                border-radius: 10px;
                backdrop-filter: blur(5px);
                border: 1px solid rgba(255,255,255,0.2);
            }
            
            .tips-title {
                font-size: 1em;
                margin-bottom: 10px;
                color: #4ecdc4;
                font-weight: bold;
            }
            
            .tip-item {
                margin: 8px 0;
                padding: 8px;
                background: rgba(255,255,255,0.1);
                border-radius: 6px;
                border-left: 3px solid #ffd54f;
                opacity: 0;
                animation: slideIn 0.5s ease forwards;
            }
            
            @keyframes glow {
                from { 
                    text-shadow: 0 0 10px rgba(255, 213, 79, 0.5),
                               0 0 20px rgba(255, 213, 79, 0.3);
                }
                to { 
                    text-shadow: 0 0 20px rgba(255, 213, 79, 0.8),
                               0 0 30px rgba(255, 213, 79, 0.5),
                               0 0 40px rgba(255, 213, 79, 0.3);
                }
            }
            
            @keyframes bounce {
                0%, 100% { transform: translateY(0) scale(1); }
                50% { transform: translateY(-10px) scale(1.1); }
            }
            
            @keyframes shimmer {
                0% { transform: translateX(-100%); }
                100% { transform: translateX(100%); }
            }
            
            @keyframes slideIn {
                from { 
                    opacity: 0;
                    transform: translateX(-20px);
                }
                to { 
                    opacity: 1;
                    transform: translateX(0);
                }
            }
            
            @keyframes fadeIn {
                from { opacity: 0; }
                to { opacity: 1; }
            }

            /* Responsive */
            @media (max-width: 768px) {
                .loading-logo h1 {
                    font-size: 2em;
                }
                .logo-decoration {
                    font-size: 3em;
                }
                .logo-subtitle {
                    font-size: 1em;
                }
                .loading-content {
                    padding: 15px;
                }
            }
        </style>

    </head>
    <body>
        <!-- ==================== LOADING SCREEN ==================== -->
        <div id="loading-screen">
            <div class="loading-container">
                <!-- Video Background -->
                <video id="loading-video" class="loading-video" autoplay muted loop playsinline>
                    <source src="${pageContext.request.contextPath}/video/loading.mp4" type="video/mp4">
                    <!-- Fallback nếu video không load được -->
                    Your browser does not support the video tag.
                </video>
                
                <!-- Overlay với nội dung loading -->
                <div class="loading-overlay">
                    <div class="loading-content">
                        <div class="loading-logo">
                            <div class="logo-decoration">🛒</div>
                            <h1>CỬA HÀNG</h1>
                            <div class="logo-subtitle">Khám phá thế giới kinh doanh đầy thú vị</div>
                        </div>
                        
                        <div class="loading-progress-container">
                            <div class="progress-info">
                                <span>Đang tải...</span>
                                <span id="progress-percent">0%</span>
                            </div>
                            <div class="loading-progress">
                                <div class="progress-bar">
                                    <div class="progress-fill" id="progress-fill"></div>
                                </div>
                            </div>
                            <div class="loading-text" id="loading-text">Bắt đầu khởi tạo game...</div>
                        </div>
                        
                        <div class="loading-tips">
                            <div class="tips-title">💡 Mẹo hay cho bạn:</div>
                            <div id="tips-container">
                                <!-- Tips sẽ được thêm bằng JavaScript -->
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div id="main-container" style="display: none;"> 
            
            <%@ include file="/jsp/top.jsp" %>
            <%@ include file="/jsp/content-panel.jsp" %>
            <%@ include file="/jsp/dialogue-box.jsp" %>
            
            <%-- Các overlay --%>
            <%@ include file="/jsp/shop-overlay.jsp" %>
            <%@ include file="/jsp/inventory-overlay.jsp" %>
            <%@ include file="/jsp/haggle-overlay.jsp" %>
            <%@ include file="/jsp/goods-overlay.jsp" %>
            <%@ include file="/jsp/customer-info-overlay.jsp" %>
            <%@ include file="/jsp/daily-customers-overlay.jsp" %>
            
            <%@ include file="/jsp/hidden-form.jsp" %>
            
        </div>

       <script>
        // ==================== LOADING SYSTEM ====================
        document.addEventListener('DOMContentLoaded', function() {
            const loadingScreen = document.getElementById('loading-screen');
            const mainContainer = document.getElementById('main-container');
            const progressFill = document.getElementById('progress-fill');
            const progressPercent = document.getElementById('progress-percent');
            const loadingText = document.getElementById('loading-text');
            const loadingVideo = document.getElementById('loading-video');
            const tipsContainer = document.getElementById('tips-container');

            // Danh sách các mẹo hay
            const gameTips = [
                "🎯 Mẹo: Bài toán thiên niên kỉ: 1+1=3!",
                "💰 Mẹo: Quản lý kho hàng thông minh - đừng để hết hàng khi khách cần!",
                "🛒 Mẹo: Furina de fontaine là vị khách đặc biệt!",
                "🤝 Mẹo: Mặc cả khéo léo có thể giúp bạn mua hàng với giá rẻ hơn!",
                "⭐ Mẹo: Phục vụ khách hàng bao lâu thì cũng như nhau vẫn chỉ tăng 5!",
                "📊 Mẹo: Ít ra game mỗi màn chỉ 5p không như Đại Thánh phải chờ 500 năm ở màn hình loading!",
                "🎁 Mẹo: Khách hàng đặc biệt có thể mang đến những cơ hội độc đáo!",
                "⚡ Mẹo: Chắc mình viết bừa mấy cái mẹo này sẽ không ai biết đâu!",
                "🔍 Mẹo: Kiểm tra inventory thường xuyên để biết mặt hàng nào bán chạy!",
                "🏆 Mẹo: Game sẽ phát triển dựa trên tác phẩm Chí Phèo của cố nhà văn Nam Cao!"
            ];

            let progress = 0;
            const totalSteps = 6;
            let currentStep = 0;
            
            // Danh sách các bước loading với mô tả chi tiết
            const loadingSteps = [
                { 
                    text: "Đang khởi tạo hệ thống game...", 
                    duration: 1200,
                    tip: "Hệ thống đang được thiết lập..."
                },
                { 
                    text: "Đang tải dữ liệu người chơi...", 
                    duration: 1000,
                    tip: "Tải thông tin tài khoản và tiến trình..."
                },
                { 
                    text: "Đang kết nối cửa hàng...", 
                    duration: 900,
                    tip: "Kết nối kho hàng và vật phẩm..."
                },
                { 
                    text: "Đang thiết lập khách hàng...", 
                    duration: 1100,
                    tip: "Tạo danh sách khách hàng ngẫu nhiên..."
                },
                { 
                    text: "Đang tải giao diện...", 
                    duration: 800,
                    tip: "Hoàn thiện giao diện người dùng..."
                },
                { 
                    text: "Sẵn sàng!",
                    duration: 600,
                    tip: "Mọi thứ đã sẵn sàng!"
                }
            ];

            // Hiển thị tip ngẫu nhiên
            function showRandomTip() {
                tipsContainer.innerHTML = '';
                const randomIndex = Math.floor(Math.random() * gameTips.length);
                const tipElement = document.createElement('div');
                tipElement.className = 'tip-item';
                tipElement.textContent = gameTips[randomIndex];
                tipElement.style.animationDelay = '0.3s';
                tipsContainer.appendChild(tipElement);
            }

            // Cập nhật progress bar
            function updateProgress() {
                currentStep++;
                progress = (currentStep / totalSteps) * 100;
                
                // Cập nhật UI
                progressFill.style.width = progress + '%';
                progressPercent.textContent = Math.round(progress) + '%';
                
                if (currentStep <= loadingSteps.length) {
                    const step = loadingSteps[currentStep - 1];
                    loadingText.textContent = step.text;
                    showRandomTip();
                    
                    // Hiệu ứng cho bước cuối
                    if (currentStep === totalSteps) {
                        progressFill.style.background = 'linear-gradient(90deg, #4ecdc4, #2ecc71)';
                        progressFill.style.boxShadow = '0 0 15px rgba(46, 204, 113, 0.7)';
                    }
                    
                    if (currentStep < totalSteps) {
                        setTimeout(updateProgress, step.duration);
                    } else {
                        // Hoàn thành loading
                        setTimeout(completeLoading, 800);
                    }
                }
            }

            // Hoàn thành loading
            function completeLoading() {
                loadingText.textContent = "Chào mừng đến với Tiệm Tạp Hóa Tiểu Lạc!";
                progressPercent.textContent = "100%";
                progressFill.style.width = '100%';
                
                // Hiệu ứng hoàn thành
                progressFill.style.background = 'linear-gradient(90deg, #2ecc71, #27ae60)';
                progressFill.style.boxShadow = '0 0 20px rgba(39, 174, 96, 0.8)';

                setTimeout(() => {
                    // Thêm hiệu ứng fade out
                    loadingScreen.style.opacity = '0';
                    loadingScreen.style.transition = 'opacity 0.8s ease';
                    
                    setTimeout(() => {
                        // Ẩn loading screen và hiện main container
                        loadingScreen.style.display = 'none';
                        mainContainer.style.display = 'block';
                        
                        // Dừng video
                        loadingVideo.pause();
                        
                        console.log('🎮 Game loading completed!');
                        
                    }, 800);
                    
                }, 1000);
            }

            // Xử lý sự kiện video
            loadingVideo.addEventListener('loadeddata', function() {
                console.log('✅ Loading video loaded successfully');
            });

            loadingVideo.addEventListener('error', function() {
                console.log('⚠️ Loading video error, continuing with fallback');
                // Vẫn tiếp tục loading bình thường
            });

            // Bắt đầu loading process
            setTimeout(() => {
                console.log('🚀 Starting game loading process...');
                showRandomTip();
                updateProgress();
            }, 500);

            // Auto-start fallback nếu có vấn đề
            setTimeout(() => {
                if (currentStep === 0) {
                    console.log('🔄 Starting fallback loading...');
                    showRandomTip();
                    updateProgress();
                }
            }, 3000);
        });
       </script>

       <script type="module" src="${pageContext.request.contextPath}/js/game-script.js"></script>

    </body>
</html>