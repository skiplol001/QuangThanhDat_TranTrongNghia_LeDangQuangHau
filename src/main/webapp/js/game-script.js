// ==================== BIẾN TOÀN CỤC ====================
let submitAction;
let canBuy = true;
let currentHaggleItem = null;
let currentHagglePrice = 0;
let isServingCustomer = false;
let currentCustomer = null;
let isViewingDailyCustomer = false;

// Biến mới cho hệ thống tổng kết level
let gameTimerInterval;
let currentLevelMinutes = 0;
let countdownTimer;
let countdownSeconds = 5; // GIẢM XUỐNG 5 GIÂY
let levelCompleted = false;

// ==================== LOADING SYSTEM ====================
class LoadingSystem {
    constructor() {
        this.loadingScreen = document.getElementById('loading-screen');
        
        // Kiểm tra xem loading screen có tồn tại không
        if (!this.loadingScreen) {
            console.log('Loading screen not found, initializing game directly');
            this.initializeGame();
            return;
        }
        
        this.mainContainer = document.getElementById('main-container');
        this.progressFill = document.getElementById('progress-fill');
        this.loadingText = document.getElementById('loading-text');
        this.loadingVideo = document.getElementById('loading-video');
        this.tipItems = document.querySelectorAll('.tip-item');
        
        this.progress = 0;
        this.totalSteps = 8;
        this.currentStep = 0;
        
        this.loadingSteps = [
            { text: "Đang khởi tạo game...", duration: 800 },
            { text: "Đang tải dữ liệu người chơi...", duration: 1000 },
            { text: "Đang tải cửa hàng...", duration: 900 },
            { text: "Đang tải kho hàng...", duration: 800 },
            { text: "Đang kết nối khách hàng...", duration: 1100 },
            { text: "Đang thiết lập hệ thống...", duration: 950 },
            { text: "Đang hoàn tất...", duration: 700 },
            { text: "Sẵn sàng!", duration: 500 }
        ];
    }
    
    init() {
        // Nếu không có loading screen, khởi tạo game trực tiếp
        if (!this.loadingScreen) {
            this.initializeGame();
            return;
        }
        
        this.setupEventListeners();
        this.startLoading();
    }
    
    setupEventListeners() {
        // Kiểm tra tồn tại trước khi thêm event listener
        if (this.loadingVideo) {
            this.loadingVideo.addEventListener('error', () => {
                console.log('Video loading failed, using fallback animation');
                this.handleVideoError();
            });
            
            this.loadingVideo.addEventListener('canplay', () => {
                console.log('Loading video ready');
            });
        }
    }
    
    startLoading() {
        this.showRandomTip();
        setTimeout(() => this.updateProgress(), 500);
    }
    
    showRandomTip() {
        // Kiểm tra xem tipItems có tồn tại và không rỗng
        if (!this.tipItems || this.tipItems.length === 0) {
            console.log('No tip items found');
            return;
        }
        
        try {
            this.tipItems.forEach(item => {
                if (item && item.style) {
                    item.style.display = 'none';
                }
            });
            
            const randomIndex = Math.floor(Math.random() * this.tipItems.length);
            const selectedTip = this.tipItems[randomIndex];
            
            if (selectedTip && selectedTip.style) {
                selectedTip.style.display = 'block';
                selectedTip.style.animationDelay = '0.5s';
            }
        } catch (error) {
            console.log('Error showing random tip:', error);
        }
    }
    
    updateProgress() {
        this.currentStep++;
        this.progress = (this.currentStep / this.totalSteps) * 100;
        
        // Kiểm tra tồn tại trước khi cập nhật
        if (this.progressFill) {
            this.progressFill.style.width = this.progress + '%';
        }
        
        if (this.currentStep <= this.loadingSteps.length) {
            const step = this.loadingSteps[this.currentStep - 1];
            
            if (this.loadingText) {
                this.loadingText.textContent = step.text;
            }
            
            this.showRandomTip();
            
            if (this.currentStep < this.totalSteps) {
                setTimeout(() => this.updateProgress(), step.duration);
            } else {
                setTimeout(() => this.completeLoading(), 500);
            }
        }
    }
    
    completeLoading() {
        if (this.loadingText) {
            this.loadingText.textContent = "Chào mừng đến với Tiệm Tạp Hóa Tiểu Lạc!";
        }
        
        if (this.progressFill) {
            this.progressFill.style.width = '100%';
            this.progressFill.style.background = 'linear-gradient(90deg, #4ecdc4, #44a08d)';
        }
        
        setTimeout(() => {
            if (this.loadingScreen) {
                this.loadingScreen.style.opacity = '0';
                this.loadingScreen.style.pointerEvents = 'none';
            }
            
            if (this.mainContainer) {
                this.mainContainer.style.display = 'block';
            }
            
            if (this.loadingVideo) {
                this.loadingVideo.pause();
            }
            
            // Khởi tạo game sau khi loading hoàn tất
            this.initializeGame();
            
            setTimeout(() => {
                if (this.loadingScreen && this.loadingScreen.parentNode) {
                    this.loadingScreen.parentNode.removeChild(this.loadingScreen);
                }
            }, 500);
        }, 1000);
    }
    
    handleVideoError() {
        // Fallback animation khi video lỗi
        const fallbackHTML = `
            <div class="video-fallback">
                <div class="fallback-animation">
                    <div class="spinner"></div>
                    <p>Đang tải game...</p>
                </div>
            </div>
        `;
        
        if (this.loadingVideo) {
            this.loadingVideo.insertAdjacentHTML('afterend', fallbackHTML);
        }
    }
    
    initializeGame() {
        // Khởi tạo tất cả các hệ thống game
        try {
            checkForServerErrors();
            initSubmitAction();
            initMainEventListeners();
            initAllOverlays();
            initShopItems();
            initCustomerAvatarSystem();
            loadCurrentCustomerStatus();
            initGameTimer();
            initLevelSummaryOverlay();
            
            console.log('🎮 Game initialized successfully!');
        } catch (error) {
            console.error('Error initializing game:', error);
        }
    }
}


// ==================== INITIALIZATION ====================
document.addEventListener('DOMContentLoaded', function () {
    // Khởi động hệ thống loading
    try {
        const loadingSystem = new LoadingSystem();
        loadingSystem.init();
    } catch (error) {
        console.error('Error initializing loading system:', error);
        // Fallback: khởi tạo game trực tiếp nếu loading system lỗi
        initializeGameDirectly();
    }
});
// ==================== LEVEL SUMMARY OVERLAY INIT - ĐÃ SỬA ====================
function initLevelSummaryOverlay() {
    // Đảm bảo overlay tổng kết tồn tại trong DOM
    if (!document.getElementById('level-summary-overlay')) {
        const overlayHTML = `
            <div id="level-summary-overlay" class="hidden">
                <div class="level-summary-container">
                    <h1 class="level-summary-title">🎯 Tổng Kết Màn Chơi</h1>
                    
                    <div class="level-summary-stats-simple">
                        <div class="summary-stat-item">
                            <span class="summary-stat-label">Tiền hiện tại:</span>
                            <span class="summary-stat-value" id="summary-current-money">0$</span>
                        </div>
                        <div class="summary-stat-item">
                            <span class="summary-stat-label">Tổng doanh thu:</span>
                            <span class="summary-stat-value" id="summary-total-revenue">0$</span>
                        </div>
                        <div class="summary-stat-item">
                            <span class="summary-stat-label">Số khách phục vụ:</span>
                            <span class="summary-stat-value" id="summary-customers-served">0</span>
                        </div>
                    </div>
                    
                    <div class="level-summary-countdown">
                        Tự động tiếp tục sau: <span id="countdown-timer">5</span> giây
                    </div>
                </div>
            </div>
        `;
        document.body.insertAdjacentHTML('beforeend', overlayHTML);
        
        // Thêm CSS cho overlay mới
        const style = document.createElement('style');
        style.textContent = `
            #level-summary-overlay {
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(0, 0, 0, 0.9);
                display: flex;
                justify-content: center;
                align-items: center;
                z-index: 10000;
                backdrop-filter: blur(10px);
            }
            
            .level-summary-container {
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                padding: 30px;
                border-radius: 15px;
                color: white;
                text-align: center;
                max-width: 500px;
                width: 90%;
                box-shadow: 0 20px 40px rgba(0,0,0,0.3);
                border: 3px solid gold;
            }
            
            .level-summary-title {
                font-size: 2em;
                margin-bottom: 20px;
                color: #ffd54f;
                text-shadow: 2px 2px 4px rgba(0,0,0,0.5);
            }
            
            .level-summary-stats-simple {
                background: rgba(255,255,255,0.1);
                padding: 20px;
                border-radius: 10px;
                margin: 20px 0;
                backdrop-filter: blur(10px);
            }
            
            .summary-stat-item {
                display: flex;
                justify-content: space-between;
                align-items: center;
                margin: 15px 0;
                padding: 10px;
                background: rgba(255,255,255,0.1);
                border-radius: 8px;
            }
            
            .summary-stat-label {
                font-weight: bold;
                color: #ffd54f;
            }
            
            .summary-stat-value {
                font-size: 1.2em;
                font-weight: bold;
                color: #4ecdc4;
            }
            
            .level-summary-countdown {
                margin-top: 20px;
                font-size: 1.1em;
                color: #ffd54f;
                font-weight: bold;
            }
            
            #countdown-timer {
                color: #e74c3c;
                font-size: 1.3em;
            }
        `;
        document.head.appendChild(style);
    }
}

// ==================== GAME TIMER SYSTEM ====================
function initGameTimer() {
    startGameTimer();
    setInterval(checkLevelCompletion, 2000);
}

function startGameTimer() {
    if (gameTimerInterval) {
        clearInterval(gameTimerInterval);
    }
    
    gameTimerInterval = setInterval(updateGameTimer, 1000);
}

function updateGameTimer() {
    if (levelCompleted) return;
    
    fetch('game-timer')
        .then(response => response.json())
        .then(data => {
            const timeElement = document.getElementById('game-time');
            if (timeElement) {
                timeElement.textContent = data.timeDisplay;
            }
            currentLevelMinutes = data.minutesElapsed;
        })
        .catch(error => {
            console.error('Lỗi cập nhật thời gian:', error);
        });
}

function checkLevelCompletion() {
    if (levelCompleted) return;
    
    fetch('game-timer')
        .then(response => response.json())
        .then(data => {
            if (data.levelCompleted && !levelCompleted) {
                levelCompleted = true;
                endCurrentLevel();
            }
        })
        .catch(error => {
            console.error('Lỗi kiểm tra màn chơi:', error);
        });
}

function endCurrentLevel() {
    console.log('🎯 Kết thúc màn chơi! Hiển thị tổng kết...');
    
    clearInterval(gameTimerInterval);
    
    fetch('get-level-summary')
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                window.currentLevelData = data.levelStats;
                showLevelSummary(data.levelStats);
            } else {
                console.warn('Không lấy được dữ liệu tổng kết, sử dụng dữ liệu mặc định');
                showLevelSummary({
                    currentMoney: 1000,
                    totalRevenue: 1500,
                    totalCustomersServed: 25
                });
            }
        })
        .catch(error => {
            console.error('Lỗi lấy dữ liệu tổng kết:', error);
            showLevelSummary({
                currentMoney: 1000,
                totalRevenue: 1500,
                totalCustomersServed: 25
            });
        });
}

// ==================== LEVEL SUMMARY SYSTEM - ĐÃ FIX ====================
function showLevelSummary(levelData) {
    console.log('📊 Hiển thị tổng kết màn chơi:', levelData);
    
    // Cập nhật dữ liệu tổng kết
    updateSummaryData(levelData);
    
    // Hiển thị overlay
    const overlay = document.getElementById('level-summary-overlay');
    if (overlay) {
        overlay.classList.remove('hidden');
        console.log('✅ Đã hiển thị overlay tổng kết');
    } else {
        console.error('❌ Không tìm thấy overlay tổng kết!');
        return;
    }
    
    // Bắt đầu đếm ngược 5 giây
    startAutoCloseCountdown();
    
    // Vô hiệu hóa các tương tác game khác
    disableGameInteractions();
}

function updateSummaryData(levelData) {
    // Cập nhật các giá trị thống kê - CHỈ 3 THÔNG TIN
    const elements = {
        'summary-current-money': (levelData.currentMoney || 0) + '$',
        'summary-total-revenue': (levelData.totalRevenue || 0) + '$',
        'summary-customers-served': levelData.totalCustomersServed || 0
    };

    Object.entries(elements).forEach(([id, value]) => {
        const element = document.getElementById(id);
        if (element) {
            element.textContent = value;
        } else {
            console.warn(`⚠️ Không tìm thấy element: ${id}`);
        }
    });
}

function startAutoCloseCountdown() {
    let secondsLeft = 5;
    const countdownElement = document.getElementById('countdown-timer');
    
    // Cập nhật ngay lần đầu
    if (countdownElement) {
        countdownElement.textContent = secondsLeft;
    }
    
    const countdownInterval = setInterval(() => {
        secondsLeft--;
        
        if (countdownElement) {
            countdownElement.textContent = secondsLeft;
        }
        
        if (secondsLeft <= 0) {
            clearInterval(countdownInterval);
            continueToNextLevel();
        }
    }, 1000);
}

function continueToNextLevel() {
    console.log('🔄 Tiếp tục màn chơi mới...');
    
    hideLevelSummary();
    
    // Reset biến trạng thái
    levelCompleted = false;
    
    // Gọi API để reset level và tiếp tục
    safeFetch('reset-level', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        }
    })
    .then(data => {
        if (data.success) {
            console.log('✅ Reset level thành công');
        } else {
            console.warn('⚠️ Reset level thất bại:', data.message);
        }
        
        // Reset game state
        resetGameForNewLevel();
        
        // Khởi động lại timer game
        startGameTimer();
    })
    .catch(error => {
        console.error('❌ Lỗi reset level:', error);
        // Fallback: reset manually
        resetGameForNewLevel();
        startGameTimer();
    });
}

function hideLevelSummary() {
    const overlay = document.getElementById('level-summary-overlay');
    if (overlay) {
        overlay.classList.add('hidden');
        console.log('✅ Đã ẩn overlay tổng kết');
    }
    
    // Kích hoạt lại các tương tác game
    enableGameInteractions();
}

function disableGameInteractions() {
    // Vô hiệu hóa các nút chính trong game
    const elementsToDisable = [
        '#action-button',
        '#btn-ban',
        '#btn-khong',
        '#btn-shop',
        '#btn-ttkh',
        '#btn-khtn',
        '#btn-setting'
    ];
    
    elementsToDisable.forEach(selector => {
        const element = document.querySelector(selector);
        if (element) {
            element.style.pointerEvents = 'none';
            element.style.opacity = '0.5';
        }
    });
}

function enableGameInteractions() {
    // Kích hoạt lại các nút chính trong game
    const elementsToEnable = [
        '#action-button',
        '#btn-ban',
        '#btn-khong',
        '#btn-shop',
        '#btn-ttkh',
        '#btn-khtn',
        '#btn-setting'
    ];
    
    elementsToEnable.forEach(selector => {
        const element = document.querySelector(selector);
        if (element) {
            element.style.pointerEvents = 'auto';
            element.style.opacity = '1';
        }
    });
}

function resetGameForNewLevel() {
    console.log('🔄 Reset game cho màn chơi mới');
    
    // Reset các trạng thái game
    currentCustomer = null;
    isServingCustomer = false;
    
    // Reset UI
    updateActionButton(null, false);
    resetCustomerInfo();
    
    // Reload dữ liệu người chơi
    reloadPlayerData();
}

// ==================== SAFE FETCH HELPER ====================
function safeFetch(url, options = {}) {
    return fetch(url, options)
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return response.json();
        });
}

// ==================== LOAD CURRENT CUSTOMER STATUS ====================
async function loadCurrentCustomerStatus() {
    try {
        const response = await fetch('get-current-customer');
        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const data = await response.json();
        
        if (data.success && data.customer) {
            currentCustomer = data.customer;
            updateCustomerInfo(currentCustomer);
            updateActionButton(currentCustomer, true);
        } else {
            updateActionButton(null, false);
            resetCustomerInfo();
        }
    } catch (error) {
        updateActionButton(null, false);
        resetCustomerInfo();
    }
}

// ==================== CORE FUNCTIONS ====================
function initSubmitAction() {
    submitAction = function (action, itemName = '') {
        const formAction = document.getElementById('form-action');
        const formItem = document.getElementById('form-item');
        const actionForm = document.getElementById('action-form');

        if (formAction && formItem && actionForm) {
            formAction.value = action;
            formItem.value = itemName;
            setLoadingState(true);
            actionForm.submit();
        }
    };
}

function setLoadingState(isLoading) {
    const mainContainer = document.getElementById('main-container');
    if (mainContainer) {
        mainContainer.style.opacity = isLoading ? '0.7' : '1';
        mainContainer.style.pointerEvents = isLoading ? 'none' : 'auto';
    }
}

// ==================== CUSTOMER AVATAR SYSTEM ====================
function initCustomerAvatarSystem() {
    const actionButton = document.getElementById('action-button');
    if (actionButton) {
        actionButton.addEventListener('click', handleActionButtonClick);
    }
}

async function handleActionButtonClick() {
    if (isServingCustomer && currentCustomer) {
        showCustomerAvatarOverlay(currentCustomer);
        showMessage('info', 'Đang phục vụ khách hàng: ' + currentCustomer.ten);
        return;
    }

    try {
        const response = await fetch('next-customer', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
            }
        });

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const data = await response.json();

        if (data.success) {
            showMessage('success', data.message);
            
            currentCustomer = data.customer;
            updateCustomerInfo(currentCustomer);
            updateDialogueBox(currentCustomer);
            updateActionButton(currentCustomer, true);
            showCustomerAvatarOverlay(currentCustomer);
            await reloadPlayerData();
            
        } else {
            showMessage('error', data.message);
        }
    } catch (error) {
        showMessage('error', 'Lỗi kết nối server');
    }
}

function updateActionButton(customer, isDisabled = false) {
    const actionButton = document.getElementById('action-button');
    if (actionButton) {
        if (isDisabled && customer) {
            const avatarPath = getCustomerAvatarPath(customer);
            
            actionButton.innerHTML = `
                <div class="customer-avatar-button">
                    <img src="${avatarPath}" alt="${customer.ten}" class="customer-avatar-img">
                    <div class="customer-avatar-overlay">
                        <div>Đang phục vụ:</div>
                        <div class="customer-name-highlight">${customer.ten}</div>
                    </div>
                </div>
            `;
            
            actionButton.style.background = 'none';
            actionButton.style.border = '2px solid gold';
            actionButton.style.cursor = 'pointer';
            actionButton.style.padding = '0';
            actionButton.style.zIndex = '2';
            isServingCustomer = true;
            
        } else {
            actionButton.innerHTML = `
                <div class="button-content">
                    <span class="new-customer-text">Tiếp nhận</span>
                    <span class="customer-name-highlight">KHÁCH HÀNG MỚI</span>
                </div>
            `;
            actionButton.style.background = 'linear-gradient(135deg, #667eea, #764ba2)';
            actionButton.style.border = '2px solid #fff';
            actionButton.style.cursor = 'pointer';
            actionButton.style.padding = '10px';
            actionButton.style.zIndex = '2';
            isServingCustomer = false;
            currentCustomer = null;
        }
    }
}

function getCustomerAvatarPath(customer) {
    const genderCode = customer.gioiTinh === 'Nam' ? '1' : '0';
    
    let customerNumber = 1;
    if (customer.maKH && customer.maKH.startsWith('KH')) {
        const num = parseInt(customer.maKH.substring(2));
        if (!isNaN(num)) {
            customerNumber = (num % 5) + 1;
        }
    } else if (customer.maKH && customer.maKH.startsWith('V')) {
        const num = parseInt(customer.maKH.substring(1));
        if (!isNaN(num)) {
            customerNumber = (num % 5) + 1;
        }
    }
    
    return `images/KH/${customerNumber}_${genderCode}.png`;
}

// ==================== CUSTOMER INFO FUNCTIONS ====================
function updateCustomerInfo(customer) {
    const nameElement = document.getElementById('current-customer-name');
    const idElement = document.getElementById('current-customer-id');
    const genderElement = document.getElementById('current-customer-gender');
    const ageElement = document.getElementById('current-customer-age');
    const statusElement = document.getElementById('current-customer-status');
    
    if (nameElement) nameElement.textContent = customer.ten;
    if (idElement) idElement.textContent = customer.maKH;
    if (genderElement) genderElement.textContent = customer.gioiTinh;
    if (ageElement) ageElement.textContent = customer.tuoi + ' tuổi';
    
    if (statusElement) {
        if (customer.laVong) {
            statusElement.innerHTML = '<span style="color: #ff6b6b; font-weight: bold;">⚠️ KHÁCH ĐẶC BIỆT</span>';
        } else {
            statusElement.innerHTML = '<span style="color: #4ecdc4; font-weight: bold;">Đang phục vụ</span>';
        }
    }
    
    updateCustomerInfoAvatar(customer);
    updateDialogueBox(customer);
}

function updateCustomerInfoAvatar(customer) {
    const avatarBox = document.getElementById('current-customer-avatar-box');
    if (!avatarBox) return;
    
    avatarBox.innerHTML = '';
    avatarBox.style.backgroundImage = '';
    avatarBox.style.backgroundColor = '';
    
    const avatarPath = getCustomerAvatarPath(customer);
    
    const img = new Image();
    img.onload = function() {
        avatarBox.style.backgroundImage = `url('${avatarPath}')`;
        avatarBox.style.backgroundSize = 'cover';
        avatarBox.style.backgroundPosition = 'center';
        avatarBox.classList.add('image-avatar');
    };
    img.onerror = function() {
        setupInfoFallbackAvatar(avatarBox, customer);
    };
    img.src = avatarPath;
}

function setupInfoFallbackAvatar(avatarBox, customer) {
    avatarBox.innerHTML = `
        <div class="default-avatar-content">
            <span class="gender-icon">${customer.gioiTinh === 'Nam' ? '♂' : '♀'}</span>
            <span class="customer-name">${customer.ten}</span>
        </div>
    `;
}

function updateDialogueBox(customer) {
    const dialogueText = document.getElementById('dialogue-text');
    const characterName = document.getElementById('character-name');
    
    if (dialogueText && characterName) {
        characterName.textContent = customer.ten;
        
        let message = 'Xin chào! Tôi muốn mua: ';
        
        if (customer.yeuCau) {
            message = customer.yeuCau;
        } else if (customer.vatPhamYeuCau) {
            const items = Object.entries(customer.vatPhamYeuCau);
            if (items.length > 0) {
                items.forEach(([itemName, quantity], index) => {
                    message += `${quantity} ${itemName}`;
                    if (index < items.length - 1) {
                        message += ', ';
                    }
                });
            } else {
                message = 'Xin chào! Tôi muốn mua một vài món đồ...';
            }
        } else {
            message = 'Xin chào! Tôi muốn mua một vài món đồ...';
        }
        
        if (customer.laVong && customer.tuoi > 100) {
            message = 'Chào cháu... ' + message;
        }
        
        dialogueText.textContent = message;
        updateSellButtonState(customer);
    }
}

function updateSellButtonState(customer) {
    const sellButton = document.getElementById('btn-ban');
    if (!sellButton) return;

    sellButton.disabled = false;
    sellButton.innerHTML = 'Bán';
    sellButton.title = 'Bán hàng cho khách (nhận thêm 50 bonus)';
}

// ==================== CUSTOMER AVATAR OVERLAY ====================
function showCustomerAvatarOverlay(customer) {
    let avatarOverlay = document.getElementById('customer-avatar-overlay');
    if (!avatarOverlay) {
        avatarOverlay = document.createElement('div');
        avatarOverlay.id = 'customer-avatar-overlay';
        avatarOverlay.style.cssText = `
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.85);
            display: flex;
            justify-content: center;
            align-items: center;
            z-index: 10000;
            opacity: 0;
            transition: opacity 0.3s ease;
            backdrop-filter: blur(3px);
        `;
        document.body.appendChild(avatarOverlay);
        
        avatarOverlay.addEventListener('click', function(e) {
            if (e.target === avatarOverlay) {
                hideCustomerAvatarOverlay();
            }
        });
    }
    
    avatarOverlay.innerHTML = '';
    
    const avatarContainer = document.createElement('div');
    avatarContainer.style.cssText = `
        position: relative;
        width: 80vw;
        height: 80vh;
        max-width: 600px;
        max-height: 600px;
        background: transparent;
        border: none;
        box-shadow: none;
        overflow: hidden;
        transform: scale(0.8);
        transition: transform 0.3s ease;
        display: flex;
        justify-content: center;
        align-items: center;
    `;
    
    const customerImage = document.createElement('div');
    customerImage.style.cssText = `
        width: 100%;
        height: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
        background: transparent;
    `;
    
    const avatarPath = getCustomerAvatarPath(customer);
    const img = new Image();
    img.onload = function() {
        customerImage.innerHTML = '';
        customerImage.style.backgroundImage = `url('${avatarPath}')`;
        customerImage.style.backgroundSize = 'contain';
        customerImage.style.backgroundPosition = 'center';
        customerImage.style.backgroundRepeat = 'no-repeat';
        customerImage.style.width = '100%';
        customerImage.style.height = '100%';
    };
    img.onerror = function() {
        customerImage.innerHTML = `
            <div style="display: flex; flex-direction: column; justify-content: center; align-items: center; width: 100%; height: 100%; background: rgba(52, 152, 219, 0.1); color: white; border-radius: 10px;">
                <span style="font-size: 4em;">${customer.gioiTinh === 'Nam' ? '♂' : '♀'}</span>
                <span style="font-size: 1.5em; margin-top: 20px; font-weight: bold; text-shadow: 2px 2px 4px rgba(0,0,0,0.5);">${customer.ten}</span>
            </div>
        `;
    };
    img.src = avatarPath;
    
    const closeButton = document.createElement('button');
    closeButton.textContent = 'BẮT ĐẦU PHỤC VỤ';
    closeButton.style.cssText = `
        position: absolute;
        bottom: 30px;
        left: 50%;
        transform: translateX(-50%);
        background: linear-gradient(135deg, #27ae60, #2ecc71);
        color: white;
        border: none;
        padding: 15px 30px;
        border-radius: 30px;
        font-weight: bold;
        cursor: pointer;
        font-size: 1.1em;
        box-shadow: 0 8px 25px rgba(0,0,0,0.4);
        transition: all 0.3s ease;
        z-index: 10001;
        min-width: 200px;
    `;
    
    closeButton.addEventListener('mouseenter', function() {
        this.style.transform = 'translateX(-50%) scale(1.05)';
        this.style.background = 'linear-gradient(135deg, #e74c3c, #c0392b)';
        this.style.boxShadow = '0 12px 30px rgba(231, 76, 60, 0.4)';
    });
    
    closeButton.addEventListener('mouseleave', function() {
        this.style.transform = 'translateX(-50%) scale(1)';
        this.style.background = 'linear-gradient(135deg, #27ae60, #2ecc71)';
        this.style.boxShadow = '0 8px 25px rgba(0,0,0,0.4)';
    });
    
    closeButton.addEventListener('click', function() {
        if (currentCustomer) {
            updateDialogueBox(currentCustomer);
        }
        hideCustomerAvatarOverlay();
    });
    
    const customerInfo = document.createElement('div');
    customerInfo.style.cssText = `
        position: absolute;
        top: 20px;
        left: 20px;
        background: rgba(0, 0, 0, 0.7);
        color: white;
        padding: 15px 20px;
        border-radius: 10px;
        backdrop-filter: blur(10px);
        border-left: 4px solid #f1c40f;
        max-width: 300px;
    `;
    
    customerInfo.innerHTML = `
        <h3 style="margin: 0 0 8px 0; color: #f1c40f; font-size: 1.3em;">${customer.ten}</h3>
        <p style="margin: 4px 0; font-size: 0.9em;"><strong>Mã:</strong> ${customer.maKH}</p>
        <p style="margin: 4px 0; font-size: 0.9em;"><strong>Giới tính:</strong> ${customer.gioiTinh}</p>
        <p style="margin: 4px 0; font-size: 0.9em;"><strong>Tuổi:</strong> ${customer.tuoi}</p>
    `;
    
    avatarContainer.appendChild(customerImage);
    avatarContainer.appendChild(customerInfo);
    avatarContainer.appendChild(closeButton);
    avatarOverlay.appendChild(avatarContainer);
    
    setTimeout(() => {
        avatarOverlay.style.opacity = '1';
        avatarContainer.style.transform = 'scale(1)';
    }, 10);
    
    const autoCloseTimeout = setTimeout(() => {
        if (currentCustomer) {
            updateDialogueBox(currentCustomer);
        }
        hideCustomerAvatarOverlay();
    }, 5000);
    
    avatarOverlay.setAttribute('data-timeout-id', autoCloseTimeout);
}

function hideCustomerAvatarOverlay() {
    const avatarOverlay = document.getElementById('customer-avatar-overlay');
    if (avatarOverlay) {
        const timeoutId = avatarOverlay.getAttribute('data-timeout-id');
        if (timeoutId) {
            clearTimeout(parseInt(timeoutId));
        }
        
        avatarOverlay.style.opacity = '0';
        setTimeout(() => {
            if (document.body.contains(avatarOverlay)) {
                document.body.removeChild(avatarOverlay);
            }
        }, 300);
    }
}

// ==================== XỬ LÝ BÁN/TỪ CHỐI KHÁCH HÀNG ====================
async function handleSellToCustomer() {
    if (!currentCustomer) {
        showMessage('error', 'Không có khách hàng nào để bán');
        return;
    }

    try {
        showMessage('info', 'Đang kiểm tra vật phẩm...');
        
        const formData = new URLSearchParams();
        formData.append('customerId', currentCustomer.maKH);
        
        const response = await fetch('sell-to-customer', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
            },
            body: formData
        });

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const data = await response.json();

        if (data.success) {
            showMessage('success', data.message || 'Bán hàng thành công! +50 bonus!');
            
            // Cập nhật tiền người chơi
            if (data.newMoney !== undefined) {
                updatePlayerMoney(data.newMoney);
            }
            
            // Cập nhật stock vật phẩm nếu có
            if (data.updatedItems) {
                data.updatedItems.forEach(item => {
                    updateShopStock(item.itemName, item.newStock);
                    updateInventoryStock(item.itemName, item.newStock);
                });
            }
            
            currentCustomer = null;
            updateActionButton(null, false);
            resetCustomerInfo();
            await reloadPlayerData();
            
        } else {
            showMessage('error', data.message || 'Không thể bán hàng: Vật phẩm không đủ');
        }
    } catch (error) {
        showMessage('error', 'Lỗi kết nối server');
    }
}

async function handleRejectCustomer() {
    if (!currentCustomer) {
        showMessage('error', 'Không có khách hàng nào để từ chối');
        return;
    }

    try {
        showMessage('info', 'Đang từ chối khách hàng...');
        
        const response = await fetch('reject-customer', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
            },
            body: `customerId=${encodeURIComponent(currentCustomer.maKH)}`
        });

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const data = await response.json();

        if (data.success) {
            showMessage('success', data.message || 'Đã từ chối khách hàng');
            
            currentCustomer = null;
            updateActionButton(null, false);
            resetCustomerInfo();
            await reloadPlayerData();
            
        } else {
            showMessage('error', data.message || 'Từ chối thất bại');
        }
    } catch (error) {
        showMessage('error', 'Lỗi kết nối server');
    }
}

function resetCustomerInfo() {
    const nameElement = document.getElementById('current-customer-name');
    const idElement = document.getElementById('current-customer-id');
    const genderElement = document.getElementById('current-customer-gender');
    const ageElement = document.getElementById('current-customer-age');
    const statusElement = document.getElementById('current-customer-status');
    const dialogueText = document.getElementById('dialogue-text');
    const characterName = document.getElementById('character-name');
    const avatarBox = document.getElementById('current-customer-avatar-box');
    
    if (nameElement) nameElement.textContent = 'Chưa có khách';
    if (idElement) idElement.textContent = '---';
    if (genderElement) genderElement.textContent = '---';
    if (ageElement) ageElement.textContent = '---';
    if (statusElement) statusElement.innerHTML = '<span style="color: #95a5a6;">Chưa tiếp nhận</span>';
    if (dialogueText) dialogueText.textContent = 'Chào bạn! Hãy tiếp nhận khách hàng mới...';
    if (characterName) characterName.textContent = 'Tiểu Lạc';
    
    if (avatarBox) {
        avatarBox.innerHTML = '';
        avatarBox.style.backgroundImage = '';
        avatarBox.className = '';
        avatarBox.classList.add('no-customer');
        avatarBox.innerHTML = `
            <div class="no-customer-avatar">
                <span class="no-customer-icon">👤</span>
                <span class="no-customer-text">Chưa có khách</span>
            </div>
        `;
    }
}

// ==================== EVENT LISTENERS ====================
function initMainEventListeners() {
    const elements = {
        'btn-ban': () => handleSellToCustomer(),
        'btn-khong': () => handleRejectCustomer(),
        'btn-shop': () => showOverlay('shop-overlay'),
        'btn-ttkh': () => showOverlay('customer-info-overlay'),
        'btn-khtn': () => showOverlay('daily-customers-overlay'),
        'btn-setting': () => showSettingsOverlay()
    };

    Object.entries(elements).forEach(([id, handler]) => {
        const element = document.getElementById(id);
        if (element) element.addEventListener('click', handler);
    });

    document.querySelectorAll('.buy-button').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.preventDefault();
            handleBuyItem(btn.getAttribute('data-item'), btn);
        });
    });

    initDailyCustomersEventListeners();
}

// ==================== SETTINGS OVERLAY ====================
function showSettingsOverlay() {
    let settingsOverlay = document.getElementById('settings-overlay');
    if (!settingsOverlay) {
        settingsOverlay = document.createElement('div');
        settingsOverlay.id = 'settings-overlay';
        settingsOverlay.style.cssText = `
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.8);
            display: flex;
            justify-content: center;
            align-items: center;
            z-index: 10000;
            backdrop-filter: blur(5px);
        `;
        
        settingsOverlay.innerHTML = `
            <div style="background: linear-gradient(135deg, #667eea, #764ba2); 
                       padding: 30px; 
                       border-radius: 15px; 
                       color: white;
                       max-width: 400px;
                       width: 90%;
                       text-align: center;
                       box-shadow: 0 15px 35px rgba(0,0,0,0.3);">
                <h2 style="margin-bottom: 20px; color: #ffd54f;">⚙️ CÀI ĐẶT</h2>
                
                <div style="margin: 20px 0;">
                    <button onclick="resetGameProgress()" 
                            style="background: #e74c3c; 
                                   color: white; 
                                   border: none; 
                                   padding: 12px 20px; 
                                   border-radius: 8px; 
                                   cursor: pointer;
                                   margin: 5px;
                                   width: 100%;
                                   font-weight: bold;">
                        🔄 Reset Game
                    </button>
                    
                    <button onclick="showGameStats()" 
                            style="background: #3498db; 
                                   color: white; 
                                   border: none; 
                                   padding: 12px 20px; 
                                   border-radius: 8px; 
                                   cursor: pointer;
                                   margin: 5px;
                                   width: 100%;
                                   font-weight: bold;">
                        📊 Thống Kê
                    </button>
                    
                    <button onclick="toggleSound()" 
                            style="background: #27ae60; 
                                   color: white; 
                                   border: none; 
                                   padding: 12px 20px; 
                                   border-radius: 8px; 
                                   cursor: pointer;
                                   margin: 5px;
                                   width: 100%;
                                   font-weight: bold;">
                        🔊 Âm Thanh
                    </button>
                </div>
                
                <h2> ấn bên ngoài hộp thoại để đóng </h2>
            </div>
        `;
        
        document.body.appendChild(settingsOverlay);
        
        // Đóng overlay khi click bên ngoài
        settingsOverlay.addEventListener('click', function(e) {
            if (e.target === settingsOverlay) {
                hideSettingsOverlay();
            }
        });
    }
    
    settingsOverlay.style.display = 'flex';
}

function hideSettingsOverlay() {
    const settingsOverlay = document.getElementById('settings-overlay');
    if (settingsOverlay) {
        settingsOverlay.style.display = 'none';
    }
}

function resetGameProgress() {
    if (confirm('Bạn có chắc muốn reset toàn bộ tiến trình game? Hành động này không thể hoàn tác!')) {
        fetch('reset-game', {
            method: 'POST'
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                showMessage('success', 'Đã reset game thành công!');
                setTimeout(() => {
                    window.location.reload();
                }, 2000);
            }
        })
        .catch(error => {
            showMessage('error', 'Lỗi reset game');
        });
    }
    hideSettingsOverlay();
}

function showGameStats() {
    alert('Thống kê game sẽ hiển thị ở đây...');
}

function toggleSound() {
    showMessage('info', 'Tính năng âm thanh đang được phát triển');
}

// ==================== DAILY CUSTOMERS FUNCTIONS ====================
function initDailyCustomersEventListeners() {
    document.addEventListener('click', function(e) {
        if (e.target.closest('.daily-customer-row')) {
            const customerRow = e.target.closest('.daily-customer-row');
            if (customerRow.classList.contains('clickable-customer')) {
                const customerName = customerRow.getAttribute('data-customer-name');
                const customerId = customerRow.getAttribute('data-customer-id');
                const customerGender = customerRow.getAttribute('data-customer-gender');
                const customerAge = customerRow.getAttribute('data-customer-age');
                const customerAvatar = customerRow.getAttribute('data-customer-avatar');
                const isGhost = customerRow.getAttribute('data-customer-ghost') === 'true';
                
                showDailyCustomerDetail(customerName, customerId, customerGender, customerAge, customerAvatar, isGhost);
            }
        }
    });
}

function showDailyCustomerDetail(customerName, customerId, customerGender, customerAge, customerAvatar, isGhost) {
    const dailyCustomersOverlay = document.getElementById('daily-customers-overlay');
    if (dailyCustomersOverlay) dailyCustomersOverlay.classList.add('hidden');

    updateDailyCustomerView(customerName, customerId, customerGender, customerAge, customerAvatar, isGhost);
    
    const customerInfoOverlay = document.getElementById('customer-info-overlay');
    if (customerInfoOverlay) customerInfoOverlay.classList.remove('hidden');
}

function updateDailyCustomerView(customerName, customerId, customerGender, customerAge, customerAvatar, isGhost) {
    const nameElement = document.getElementById('current-customer-name');
    const idElement = document.getElementById('current-customer-id');
    const genderElement = document.getElementById('current-customer-gender');
    const ageElement = document.getElementById('current-customer-age');
    const statusElement = document.getElementById('current-customer-status');
    const avatarBox = document.getElementById('current-customer-avatar-box');

    if (nameElement) nameElement.textContent = customerName || 'Không có thông tin';
    if (idElement) idElement.textContent = customerId || 'Không có mã';
    if (genderElement) genderElement.textContent = customerGender || 'Không xác định';
    if (ageElement) ageElement.textContent = customerAge ? customerAge + ' tuổi' : 'Không xác định';
    if (statusElement) statusElement.innerHTML = '<span style="color: #ff9800; font-weight: bold;">Đang xem thông tin</span>';
    
    if (avatarBox) {
        avatarBox.innerHTML = '';
        avatarBox.style.backgroundImage = '';
        avatarBox.style.backgroundColor = '';
        
        const genderCode = customerGender === 'Nam' ? '1' : '0';
        let customerNumber = 1;
        if (customerId && customerId.startsWith('KH')) {
            const num = parseInt(customerId.substring(2));
            if (!isNaN(num)) {
                customerNumber = (num % 5) + 1;
            }
        }
        const avatarPath = `images/KH/${customerNumber}_${genderCode}.png`;
        avatarBox.style.backgroundImage = `url('${avatarPath}')`;
        avatarBox.style.backgroundSize = 'cover';
        avatarBox.style.backgroundPosition = 'center';
    }
}

// ==================== OVERLAY MANAGEMENT ====================
function initAllOverlays() {
    initShopOverlay();
    initInventoryOverlay();
    initHaggleOverlay();
    initGoodsOverlay();
    initCustomerInfoOverlay();
    initDailyCustomersOverlay();
}

window.hideAllOverlays = function () {
    const overlays = [
        'shop-overlay', 'inventory-overlay', 'haggle-overlay',
        'goods-overlay', 'customer-info-overlay', 'daily-customers-overlay'
    ];
    overlays.forEach(id => {
        const overlay = document.getElementById(id);
        if (overlay) overlay.classList.add('hidden');
    });
};

function showOverlay(overlayId) {
    hideAllOverlays();
    const overlay = document.getElementById(overlayId);
    if (overlay) overlay.classList.remove('hidden');
}

// ==================== SHOP OVERLAY ====================
function initShopOverlay() {
    const overlay = document.getElementById('shop-overlay');
    if (!overlay) return;

    const buttons = {
        'btn-close-shop': () => overlay.classList.add('hidden'),
        'btn-shop-tuido': () => showOverlay('inventory-overlay'),
        'btn-shop-macca': () => { showOverlay('haggle-overlay'); showHaggleSelection(); },
        'btn-shop-hanghoa': () => showOverlay('goods-overlay')
    };

    Object.entries(buttons).forEach(([id, handler]) => {
        const element = document.getElementById(id);
        if (element) element.addEventListener('click', handler);
    });
}

// ==================== HAGGLE SYSTEM ====================
function initHaggleOverlay() {
    const overlay = document.getElementById('haggle-overlay');
    if (!overlay) return;

    const buttons = {
        'btn-close-haggle': () => overlay.classList.add('hidden'),
        'btn-cancel-haggle': () => overlay.classList.add('hidden'),
        'btn-back-haggle': () => showHaggleSelection(),
        'btn-confirm-haggle': () => handleConfirmHaggle()
    };

    Object.entries(buttons).forEach(([id, handler]) => {
        const element = document.getElementById(id);
        if (element) element.addEventListener('click', handler);
    });

    document.querySelectorAll('.haggle-select-item').forEach(btn => {
        btn.addEventListener('click', function() {
            const itemName = this.getAttribute('data-item');
            const itemPrice = parseFloat(this.getAttribute('data-price'));
            showHaggleDetail(itemName, itemPrice);
        });
    });

    initHaggleInputListeners();
}

function initHaggleInputListeners() {
    const moneyInput = document.getElementById('input-discount-money');
    const percentSlider = document.getElementById('input-discount-percent-slider');

    if (moneyInput && percentSlider) {
        moneyInput.addEventListener('input', updateHaggleFromMoneyInput);
        percentSlider.addEventListener('input', updateHaggleFromPercentSlider);
    }
}

function showHaggleSelection() {
    toggleHaggleElements('haggle-selection-list', 'haggle-detail-panel', 'btn-back-haggle');
}

function showHaggleDetail(itemName, itemPrice) {
    currentHaggleItem = itemName;
    currentHagglePrice = itemPrice;

    updateHaggleDisplay(itemName, itemPrice);
    toggleHaggleElements('haggle-detail-panel', 'haggle-selection-list', 'btn-back-haggle');
    resetHaggleForm();
    updateHaggleInputs();
}

function toggleHaggleElements(showId, hideId, backButtonId) {
    [showId, hideId, backButtonId].forEach(id => {
        const element = document.getElementById(id);
        if (element) element.classList.toggle('hidden', id !== showId && id !== backButtonId);
    });
}

function updateHaggleDisplay(itemName, itemPrice) {
    const elements = {
        'current-haggle-item-name': itemName,
        'original-price': itemPrice + '$',
        'max-discount-value': '50%'
    };

    Object.entries(elements).forEach(([id, value]) => {
        const element = document.getElementById(id);
        if (element) element.textContent = value;
    });
}

function resetHaggleForm() {
    ['input-discount-money', 'input-discount-percent-slider'].forEach(id => {
        const element = document.getElementById(id);
        if (element) element.value = 0;
    });

    const percentDisplay = document.getElementById('display-discount-percent');
    if (percentDisplay) percentDisplay.textContent = '0%';
}

function updateHaggleInputs() {
    updateHaggleResult();
}

function updateHaggleFromMoneyInput() {
    const moneyInput = document.getElementById('input-discount-money');
    const percentSlider = document.getElementById('input-discount-percent-slider');
    const percentDisplay = document.getElementById('display-discount-percent');

    if (!moneyInput || !percentSlider || !percentDisplay) return;

    const discountMoney = parseFloat(moneyInput.value) || 0;
    const discountPercent = (discountMoney / currentHagglePrice) * 100;

    percentSlider.value = Math.min(discountPercent, 100);
    percentDisplay.textContent = Math.round(discountPercent) + '%';
    updateHaggleResult();
}

function updateHaggleFromPercentSlider() {
    const moneyInput = document.getElementById('input-discount-money');
    const percentSlider = document.getElementById('input-discount-percent-slider');
    const percentDisplay = document.getElementById('display-discount-percent');

    if (!moneyInput || !percentSlider || !percentDisplay) return;

    const discountPercent = parseFloat(percentSlider.value);
    const discountMoney = (currentHagglePrice * discountPercent) / 100;
    moneyInput.value = Math.round(discountMoney);
    percentDisplay.textContent = discountPercent + '%';
    updateHaggleResult();
}

function updateHaggleResult() {
    const moneyInput = document.getElementById('input-discount-money');
    const newPriceElement = document.getElementById('new-price');
    const successRateElement = document.getElementById('success-rate');

    if (moneyInput && newPriceElement && successRateElement) {
        const discountMoney = parseFloat(moneyInput.value) || 0;
        const newPrice = currentHagglePrice - discountMoney;
        const maxDiscount = currentHagglePrice * 0.5;
        const successRate = Math.max(10, 100 - (discountMoney / maxDiscount) * 100);

        newPriceElement.textContent = newPrice + '$';
        successRateElement.textContent = Math.round(successRate) + '%';
    }
}

// ==================== BUY/SELL SYSTEM ====================
async function handleBuyItem(itemName, buttonElement) {
    if (!canBuy) {
        showMessage('warning', 'Đang xử lý giao dịch trước, vui lòng chờ...');
        return;
    }

    const isUnlocked = buttonElement.getAttribute('data-unlocked') === 'true';
    
    if (!isUnlocked) {
        showMessage('error', 'Vật phẩm chưa được mở khóa. Vui lòng mở khóa trước khi mua.');
        return;
    }

    canBuy = false;
    const originalState = saveButtonState(buttonElement);
    setButtonLoading(buttonElement, true);

    const unlockTimeout = setTimeout(() => {
        if (!canBuy) {
            canBuy = true;
            restoreButtonState(buttonElement, originalState);
            setButtonLoading(buttonElement, false);
            showMessage('warning', 'Giao dịch timeout, vui lòng thử lại');
        }
    }, 8000);

    try {
        const isUnlockedServer = await checkIfItemUnlocked(itemName);
        
        if (!isUnlockedServer) {
            showMessage('error', 'Vật phẩm chưa được mở khóa. Vui lòng mở khóa trước khi mua.');
            clearTimeout(unlockTimeout);
            canBuy = true;
            return;
        }

        const formData = new URLSearchParams();
        formData.append('itemName', itemName);

        const response = await fetch('buy-item', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
            },
            body: formData
        });

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const data = await response.json();

        if (data.success) {
            showMessage('success', data.message || `Mua thành công ${itemName}!`);
            addPurchaseEffect(buttonElement);

            if (data.newMoney !== undefined) updatePlayerMoney(data.newMoney);
            if (data.newStock !== undefined) {
                updateShopStock(itemName, data.newStock);
                updateInventoryStock(itemName, data.newStock);
            }

            await reloadPlayerData();

        } else {
            showMessage('error', data.message || 'Mua hàng thất bại');
        }
    } catch (error) {
        showMessage('error', 'Lỗi kết nối server');
    } finally {
        clearTimeout(unlockTimeout);
        setTimeout(() => {
            canBuy = true;
            restoreButtonState(buttonElement, originalState);
            setButtonLoading(buttonElement, false);
        }, 500);
    }
}

async function checkIfItemUnlocked(itemName) {
    try {
        const response = await fetch('check-item-unlocked?itemName=' + encodeURIComponent(itemName));
        
        if (!response.ok) {
            return false;
        }
        
        const data = await response.json();
        return data.unlocked;
    } catch (error) {
        return false;
    }
}

async function handleSellItem(itemName, quantity = 1) {
    try {
        const formData = new URLSearchParams();
        formData.append('itemName', itemName);
        formData.append('quantity', quantity.toString());

        const response = await fetch('sell-item', {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
            body: formData
        });

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const data = await response.json();

        if (data.success) {
            showMessage('success', data.message);

            if (data.newMoney !== undefined) updatePlayerMoney(data.newMoney);
            if (data.itemName && data.newStock !== undefined) {
                updateShopStock(data.itemName, data.newStock);
                updateInventoryStock(data.itemName, data.newStock);
            }

            await reloadPlayerData();

        } else {
            showMessage('error', data.message);
        }
    } catch (error) {
        showMessage('error', 'Lỗi kết nối server');
    }
}

async function handleConfirmHaggle() {
    const moneyInput = document.getElementById('input-discount-money');

    if (!moneyInput || !currentHaggleItem || !currentHagglePrice) {
        showMessage('error', 'Vui lòng chọn vật phẩm và nhập số tiền giảm');
        return;
    }

    const discountAmount = parseFloat(moneyInput.value) || 0;
    if (discountAmount <= 0) {
        showMessage('error', 'Vui lòng nhập số tiền giảm hợp lệ');
        return;
    }

    if (!canBuy) {
        showMessage('warning', 'Đang xử lý giao dịch khác, vui lòng chờ...');
        return;
    }

    canBuy = false;
    const confirmButton = document.getElementById('btn-confirm-haggle');
    const originalState = confirmButton ? saveButtonState(confirmButton) : null;
    
    if (confirmButton) {
        setButtonLoading(confirmButton, true);
    }

    const unlockTimeout = setTimeout(() => {
        if (!canBuy) {
            canBuy = true;
            if (confirmButton) {
                restoreButtonState(confirmButton, originalState);
                setButtonLoading(confirmButton, false);
            }
        }
    }, 8000);

    try {
        const isUnlocked = await checkIfItemUnlocked(currentHaggleItem);
        
        if (!isUnlocked) {
            showMessage('error', 'Vật phẩm chưa được mở khóa. Vui lòng mở khóa trước khi mặc cả.');
            clearTimeout(unlockTimeout);
            canBuy = true;
            return;
        }

        const formData = new URLSearchParams();
        formData.append('itemName', currentHaggleItem);
        formData.append('discountAmount', discountAmount.toString());

        const response = await fetch('haggle-item', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'
            },
            body: formData
        });

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const data = await response.json();

        if (data.success) {
            showMessage('success', data.message);

            if (data.newMoney !== undefined) updatePlayerMoney(data.newMoney);
            if (data.newStock !== undefined) {
                updateShopStock(currentHaggleItem, data.newStock);
                updateInventoryStock(currentHaggleItem, data.newStock);
            }

            await reloadPlayerData();

            setTimeout(() => {
                const haggleOverlay = document.getElementById('haggle-overlay');
                if (haggleOverlay) haggleOverlay.classList.add('hidden');
                showHaggleSelection();
            }, 2000);

        } else {
            showMessage('error', data.message);
        }
    } catch (error) {
        showMessage('error', 'Lỗi kết nối server');
    } finally {
        clearTimeout(unlockTimeout);
        setTimeout(() => {
            canBuy = true;
            if (confirmButton) {
                restoreButtonState(confirmButton, originalState);
                setButtonLoading(confirmButton, false);
            }
        }, 500);
    }
}

// ==================== VALIDATION & UI UPDATES ====================
function updateShopStock(itemName, newStock) {
    let updated = false;

    document.querySelectorAll('.shop-item-row').forEach(row => {
        const rowItemName = row.getAttribute('data-item');
        if (rowItemName === itemName) {
            row.setAttribute('data-stock', newStock);

            const stockValue = row.querySelector('.stock-value');
            const buyButton = row.querySelector('.buy-button');

            if (stockValue) {
                stockValue.textContent = newStock;
                stockValue.className = 'stock-value ' + 
                    (newStock <= 0 ? 'no-stock' : newStock <= 3 ? 'low-stock' : 'in-stock');
            }

            if (buyButton) {
                buyButton.disabled = false;
                
                if (newStock <= 0) {
                    buyButton.textContent = '🛒 Đặt hàng';
                    buyButton.classList.add('order-button');
                } else {
                    buyButton.textContent = '🛒 Mua ngay';
                    buyButton.classList.remove('order-button');
                }
            }

            updated = true;
        }
    });

    if (updated) {
        console.log(`✅ Đã cập nhật stock ${itemName}: ${newStock}`);
    }
}

function updatePlayerMoney(newMoney) {
    const moneyElement = document.getElementById('player-money');
    if (moneyElement) {
        moneyElement.textContent = newMoney.toLocaleString() + '$';
        moneyElement.classList.add('money-updated');
        setTimeout(() => moneyElement.classList.remove('money-updated'), 1000);
    }
}

function updateInventoryStock(itemName, newStock) {
    let foundInInventory = false;

    document.querySelectorAll('.inventory-item-row').forEach(row => {
        const rowItemName = row.getAttribute('data-item');
        if (rowItemName === itemName) {
            const itemInfo = row.querySelector('.item-info span');
            if (itemInfo) {
                itemInfo.textContent = `${itemName} - Số lượng: ${newStock}`;
                row.setAttribute('data-quantity', newStock);

                if (newStock <= 0) {
                    row.style.display = 'none';
                } else {
                    row.style.display = 'flex';
                    row.classList.add('updated');
                    setTimeout(() => row.classList.remove('updated'), 500);
                }
                foundInInventory = true;
            }
        }
    });

    if (!foundInInventory && newStock > 0) {
        addNewItemToInventory(itemName, newStock);
    }
}

// ==================== UTILITY FUNCTIONS ====================
function setButtonLoading(button, isLoading) {
    if (!button) return;
    
    if (isLoading) {
        button.disabled = true;
        button.style.opacity = '0.6';
        button.style.cursor = 'not-allowed';
        button.innerHTML = '⏳ Đang xử lý...';
    } else {
        button.disabled = false;
        button.style.opacity = '1';
        button.style.cursor = 'pointer';
        const originalText = button.getAttribute('data-original-text');
        if (originalText) {
            button.innerHTML = originalText;
        }
    }
}

function saveButtonState(button) {
    if (!button) return null;
    
    if (!button.getAttribute('data-original-text')) {
        button.setAttribute('data-original-text', button.innerHTML);
    }
    
    return {
        text: button.innerHTML,
        disabled: button.disabled,
        opacity: button.style.opacity,
        cursor: button.style.cursor
    };
}

function restoreButtonState(button, state) {
    if (!button || !state) return;
    
    button.disabled = state.disabled;
    button.innerHTML = state.text;
    button.style.opacity = state.opacity;
    button.style.cursor = state.cursor;
}

function addPurchaseEffect(element) {
    element.style.transition = 'all 0.3s ease';
    element.style.backgroundColor = '#4CAF50';
    element.style.color = 'white';
    setTimeout(() => {
        element.style.backgroundColor = '';
        element.style.color = '';
    }, 500);
}

function showMessage(type, message) {
    document.querySelectorAll('.flash-message').forEach(msg => msg.remove());

    const messageDiv = document.createElement('div');
    messageDiv.className = `flash-message ${type}`;

    const config = {
        success: { bg: '#27ae60', icon: '✅' },
        error: { bg: '#e74c3c', icon: '❌' },
        warning: { bg: '#f39c12', icon: '⚠️' }
    }[type] || { bg: '#3498db', icon: 'ℹ️' };

    messageDiv.style.cssText = `
        position: fixed; top: 20px; right: 20px; padding: 15px 20px;
        border-radius: 8px; color: white; font-weight: bold; z-index: 2000;
        background: linear-gradient(135deg, ${config.bg} 0%, ${config.bg}99 100%);
        max-width: 400px; border: 2px solid white;
        box-shadow: 0 8px 25px rgba(0,0,0,0.3);
        animation: slideIn 0.3s ease-out;
        backdrop-filter: blur(10px);
    `;

    messageDiv.innerHTML = `
        <div style="display: flex; align-items: center; gap: 10px;">
            <span style="font-size: 18px;">${config.icon}</span>
            <span>${message}</span>
        </div>
    `;

    document.body.appendChild(messageDiv);

    setTimeout(() => {
        if (document.body.contains(messageDiv)) {
            messageDiv.style.animation = 'slideOut 0.3s ease-in';
            setTimeout(() => messageDiv.remove(), 300);
        }
    }, 5000);

    addMessageStyles();
}

function addMessageStyles() {
    if (!document.querySelector('#message-styles')) {
        const style = document.createElement('style');
        style.id = 'message-styles';
        style.textContent = `
            @keyframes slideIn { from { transform: translateX(100%); opacity: 0; } to { transform: translateX(0); opacity: 1; } }
            @keyframes slideOut { from { transform: translateX(0); opacity: 1; } to { transform: translateX(100%); opacity: 0; } }
        `;
        document.head.appendChild(style);
    }
}

function checkForServerErrors() {
    const urlParams = new URLSearchParams(window.location.search);
    const error = urlParams.get('error');
    if (error) showMessage('error', 'Lỗi server: ' + error);
}

// ==================== INITIALIZATION HELPERS ====================
function initShopItems() {
    document.querySelectorAll('.shop-item-row').forEach(row => {
        const itemName = row.getAttribute('data-item');
        const isUnlocked = row.getAttribute('data-unlocked') === 'true';
        const stock = parseInt(row.getAttribute('data-stock')) || 0;
        
        const stockElement = row.querySelector('.stock-value');
        const buyButton = row.querySelector('.buy-button');
        
        if (stockElement && buyButton) {
            stockElement.textContent = stock;
            
            if (!isUnlocked) {
                row.style.opacity = '0.7';
                row.style.backgroundColor = '#f5f5f5';
                buyButton.disabled = true;
                buyButton.style.backgroundColor = '#ccc';
                buyButton.style.color = '#666';
                buyButton.style.cursor = 'not-allowed';
                buyButton.textContent = 'Chưa mở khóa';
            } else {
                buyButton.disabled = false;
                buyButton.style.cursor = 'pointer';
                
                if (stock <= 0) {
                    buyButton.textContent = '🛒 Đặt hàng';
                    buyButton.classList.add('order-button');
                } else {
                    buyButton.textContent = '🛒 Mua ngay';
                    buyButton.classList.remove('order-button');
                }
            }
        }
    });
}

function initInventoryOverlay() {
    const overlay = document.getElementById('inventory-overlay');
    if (!overlay) return;

    const btnCloseInventory = document.getElementById('btn-close-inventory');
    if (btnCloseInventory) {
        btnCloseInventory.addEventListener('click', () => hideAllOverlays());
    }
    initInventoryEventListeners();
}

function initInventoryEventListeners() {
    document.querySelectorAll('.inventory-actions .action-button').forEach(btn => {
        btn.addEventListener('click', function() {
            const action = this.getAttribute('data-action');
            const itemRow = this.closest('.inventory-item-row');
            const itemName = itemRow.getAttribute('data-item') || 
                           itemRow.querySelector('.item-info span').textContent.split(' - ')[0];
            const quantity = parseInt(itemRow.getAttribute('data-quantity')) || 1;

            if (action === 'sell') {
                handleSellWithQuantity(itemName, quantity);
            } else if (action === 'inspect') {
                handleInspectItem(itemName);
            }
        });
    });
}

function handleSellWithQuantity(itemName, maxQuantity) {
    if (maxQuantity === 1) {
        handleSellItem(itemName, 1);
        return;
    }

    const quantity = prompt(`Bán bao nhiêu ${itemName}? (Tối đa: ${maxQuantity})`, "1");
    if (quantity === null) return;

    const sellQuantity = parseInt(quantity);
    if (isNaN(sellQuantity) || sellQuantity <= 0) {
        showMessage('error', 'Số lượng không hợp lệ');
        return;
    }

    if (sellQuantity > maxQuantity) {
        showMessage('error', `Chỉ có ${maxQuantity} ${itemName} trong kho`);
        return;
    }

    handleSellItem(itemName, sellQuantity);
}

function handleInspectItem(itemName) {
    alert(`Thông tin vật phẩm: ${itemName}\n\nChi tiết vật phẩm sẽ hiển thị ở đây.`);
}

function addNewItemToInventory(itemName, quantity) {
    const container = document.querySelector('#inventory-list-container');
    if (!container) return;

    const newItemHTML = `
        <div class="inventory-item-row" data-item="${itemName}" data-quantity="${quantity}">
            <div class="item-info">
                <span>${itemName} - Số lượng: ${quantity}</span>
                <p class="item-description">Hàng tồn kho hiện tại.</p>
            </div>
            <div class="inventory-actions">
                <button class="action-button sell-button" data-action="sell">Bán Lại</button>
                <button class="action-button inspect-button" data-action="inspect">Kiểm tra</button>
            </div>
        </div>
    `;

    container.insertAdjacentHTML('afterbegin', newItemHTML);
    initInventoryEventListeners();

    const newRow = container.querySelector(`[data-item="${itemName}"]`);
    if (newRow) {
        newRow.classList.add('new-item');
        setTimeout(() => newRow.classList.remove('new-item'), 1000);
    }
}

// ==================== GOODS OVERLAY ====================
function initGoodsOverlay() {
    const goodsOverlay = document.getElementById('goods-overlay');
    if (!goodsOverlay) return;

    const buttons = {
        'btn-close-goods': () => goodsOverlay.classList.add('hidden'),
        'btn-cancel-goods': () => goodsOverlay.classList.add('hidden'),
        'btn-apply-goods': () => applyGoodsChanges()
    };

    Object.entries(buttons).forEach(([id, handler]) => {
        const element = document.getElementById(id);
        if (element) element.addEventListener('click', handler);
    });

    document.querySelectorAll('.tab-button').forEach(btn => {
        btn.addEventListener('click', function() {
            const tabName = this.getAttribute('data-tab');
            switchGoodsTab(tabName);
        });
    });

    document.addEventListener('click', function(e) {
        if (e.target.classList.contains('btn-unlock')) {
            const itemName = e.target.getAttribute('data-item');
            const unlockPrice = parseInt(e.target.getAttribute('data-price'));
            handleUnlockItem(itemName, unlockPrice, e.target);
        }
    });

    document.addEventListener('input', function(e) {
        if (e.target.classList.contains('quantity-input')) {
            validateQuantityInput(e.target);
        }
    });
}

function switchGoodsTab(tabName) {
    document.querySelectorAll('.goods-tab').forEach(tab => {
        tab.classList.add('hidden');
    });
    
    document.querySelectorAll('.tab-button').forEach(btn => {
        btn.classList.remove('active');
    });
    
    const targetTab = document.getElementById('tab-' + tabName);
    const activeButton = document.querySelector(`[data-tab="${tabName}"]`);
    
    if (targetTab) {
        targetTab.classList.remove('hidden');
    }
    if (activeButton) {
        activeButton.classList.add('active');
    }
}

function validateQuantityInput(input) {
    const max = parseInt(input.getAttribute('max'));
    const min = parseInt(input.getAttribute('min'));
    let value = parseInt(input.value) || 0;
    
    if (value > max) {
        input.value = max;
    } else if (value < min) {
        input.value = min;
    }
}

function applyGoodsChanges() {
    const inputs = document.querySelectorAll('.quantity-input');
    let hasChanges = false;
    
    inputs.forEach(input => {
        const quantity = parseInt(input.value) || 0;
        if (quantity !== 0) {
            hasChanges = true;
            const itemName = input.getAttribute('data-item');
        }
    });
    
    if (hasChanges) {
        showMessage('info', 'Đã áp dụng thay đổi vào kho hàng');
    } else {
        showMessage('info', 'Không có thay đổi nào để áp dụng');
    }
    
    document.getElementById('goods-overlay').classList.add('hidden');
}

// ==================== UNLOCK ITEM FUNCTION ====================
async function handleUnlockItem(itemName, unlockPrice, buttonElement) {
    if (!canBuy) {
        showMessage('warning', 'Đang xử lý giao dịch khác, vui lòng chờ...');
        return;
    }

    const currentMoney = parseInt(document.getElementById('player-money').textContent.replace(/[^\d]/g, ''));
    if (currentMoney < unlockPrice) {
        showMessage('error', 'Không đủ tiền để mở khóa!');
        return;
    }

    canBuy = false;
    const originalState = saveButtonState(buttonElement);
    setButtonLoading(buttonElement, true);

    const unlockTimeout = setTimeout(() => {
        if (!canBuy) {
            canBuy = true;
            restoreButtonState(buttonElement, originalState);
            setButtonLoading(buttonElement, false);
        }
    }, 8000);

    try {
        const formData = new URLSearchParams();
        formData.append('itemName', itemName);

        const response = await fetch('game', {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
            body: 'action=unlock-item&' + formData.toString()
        });

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const data = await response.json();

        if (data.success) {
            showMessage('success', data.message);
            addPurchaseEffect(buttonElement);
            
            if (data.newMoney !== undefined) updatePlayerMoney(data.newMoney);
            
            buttonElement.closest('.unlock-item-row').remove();
            
            await reloadPlayerData();
            
        } else {
            showMessage('error', data.message);
        }
    } catch (error) {
        showMessage('error', 'Lỗi kết nối server');
    } finally {
        clearTimeout(unlockTimeout);
        setTimeout(() => {
            canBuy = true;
            restoreButtonState(buttonElement, originalState);
            setButtonLoading(buttonElement, false);
        }, 500);
    }
}

// ==================== OTHER OVERLAYS ====================
function initCustomerInfoOverlay() {
    const customerInfoOverlay = document.getElementById('customer-info-overlay');
    if (!customerInfoOverlay) return;

    const btnCloseCustomerInfo = document.getElementById('btn-close-customer-info');
    if (btnCloseCustomerInfo) {
        btnCloseCustomerInfo.addEventListener('click', function() {
            customerInfoOverlay.classList.add('hidden');
            isViewingDailyCustomer = false;
            
            if (currentCustomer) {
                updateCustomerInfo(currentCustomer);
            } else {
                resetCustomerInfo();
            }
        });
    }
}

function initDailyCustomersOverlay() {
    const dailyCustomersOverlay = document.getElementById('daily-customers-overlay');
    if (!dailyCustomersOverlay) return;

    const btnCloseDailyCustomers = document.getElementById('btn-close-daily-customers');
    if (btnCloseDailyCustomers) {
        btnCloseDailyCustomers.addEventListener('click', () => dailyCustomersOverlay.classList.add('hidden'));
    }
}

// ==================== AJAX RELOAD ====================
async function reloadPlayerData() {
    try {
        const response = await fetch('game?ajax=true');
        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        const html = await response.text();
        updateUIAfterReload(html);
    } catch (error) {
        showMessage('error', 'Lỗi tải dữ liệu');
    }
}

function updateUIAfterReload(html) {
    const tempDiv = document.createElement('div');
    tempDiv.innerHTML = html;

    const elementsToUpdate = {
        '#player-money': 'player-money',
        '#player-name': 'player-name', 
        '#spirit-value': 'spirit-value',
        '#spirit-circle': 'spirit-circle',
        '#dialogue-text': 'dialogue-text',
        '#character-name': 'character-name',
        '#current-customer-name': 'current-customer-name',
        '#current-customer-id': 'current-customer-id',
        '#current-customer-gender': 'current-customer-gender',
        '#current-customer-age': 'current-customer-age',
        '#current-customer-status': 'current-customer-status'
    };

    Object.entries(elementsToUpdate).forEach(([selector, id]) => {
        const newElement = tempDiv.querySelector(selector);
        const currentElement = document.getElementById(id);
        if (newElement && currentElement) {
            if (selector === '#spirit-circle') {
                currentElement.style.setProperty('--progress', newElement.style.getPropertyValue('--progress'));
            } else {
                currentElement.textContent = newElement.textContent;
            }
        }
    });

    const newShopContent = tempDiv.querySelector('#item-list-container');
    const currentShopContent = document.querySelector('#item-list-container');
    if (newShopContent && currentShopContent) {
        currentShopContent.innerHTML = newShopContent.innerHTML;
        document.querySelectorAll('.buy-button').forEach(btn => {
            btn.addEventListener('click', (e) => {
                e.preventDefault();
                handleBuyItem(btn.getAttribute('data-item'), btn);
            });
        });
    }

    const inventoryOverlay = document.getElementById('inventory-overlay');
    if (inventoryOverlay && !inventoryOverlay.classList.contains('hidden')) {
        const newInventoryContent = tempDiv.querySelector('#inventory-list-container');
        const currentInventoryContent = document.querySelector('#inventory-list-container');
        if (newInventoryContent && currentInventoryContent) {
            currentInventoryContent.innerHTML = newInventoryContent.innerHTML;
            initInventoryEventListeners();
        }
    }
}
function initializeGameDirectly() {
    console.log('Initializing game directly...');
    checkForServerErrors();
    initSubmitAction();
    initMainEventListeners();
    initAllOverlays();
    initShopItems();
    initCustomerAvatarSystem();
    loadCurrentCustomerStatus();
    initGameTimer();
    initLevelSummaryOverlay();
    
    // Hiển thị main container nếu nó đang bị ẩn
    const mainContainer = document.getElementById('main-container');
    if (mainContainer) {
        mainContainer.style.display = 'block';
    }
    
    // Ẩn loading screen nếu nó tồn tại
    const loadingScreen = document.getElementById('loading-screen');
    if (loadingScreen) {
        loadingScreen.style.display = 'none';
    }
}
// ==================== GLOBAL ERROR HANDLER ====================
window.addEventListener('error', function(e) {
    canBuy = true;
    console.error('Global error:', e);
});

window.addEventListener('unhandledrejection', function(e) {
    canBuy = true;
    console.error('Unhandled promise rejection:', e);
});