package controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.time.LocalTime;
import java.time.Duration;

@WebServlet("/game-timer")
public class GameTimerServlet extends HttpServlet {
    
    private static final int LEVEL_DURATION_MINUTES = 20; // Test với 1 phút
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        
        // Lấy hoặc khởi tạo thời gian bắt đầu màn chơi
        LocalTime levelStartTime = (LocalTime) session.getAttribute("levelStartTime");
        if (levelStartTime == null) {
            levelStartTime = LocalTime.now();
            session.setAttribute("levelStartTime", levelStartTime);
            System.out.println("🕐 Khởi tạo thời gian bắt đầu màn chơi: " + levelStartTime);
        }
        
        // Tính thời gian đã trôi qua
        Duration timeElapsed = Duration.between(levelStartTime, LocalTime.now());
        long minutesElapsed = timeElapsed.toMinutes();
        long secondsElapsed = timeElapsed.minusMinutes(minutesElapsed).getSeconds();
        
        // Kiểm tra nếu màn chơi kết thúc
        boolean levelCompleted = minutesElapsed >= LEVEL_DURATION_MINUTES;
        
        if (levelCompleted) {
            System.out.println("🎯 Màn chơi đã kết thúc! Thời gian: " + minutesElapsed + " phút");
        }
        
        // Tính thời gian còn lại
        long minutesRemaining = LEVEL_DURATION_MINUTES - minutesElapsed;
        long secondsRemaining = 60 - secondsElapsed;
        if (secondsRemaining == 60) {
            secondsRemaining = 0;
        }
        
        // Đảm bảo không hiển thị số âm
        if (minutesRemaining < 0) minutesRemaining = 0;
        if (secondsRemaining < 0) secondsRemaining = 0;
        
        // Format thời gian
        String timeDisplay = String.format("%02d:%02d", minutesRemaining, secondsRemaining);
        
        // Gửi response dưới dạng JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String jsonResponse = String.format(
            "{\"timeDisplay\": \"%s\", \"levelCompleted\": %b, \"minutesElapsed\": %d}",
            timeDisplay, levelCompleted, minutesElapsed
        );
        
        response.getWriter().write(jsonResponse);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // Reset thời gian màn chơi
        HttpSession session = request.getSession();
        session.setAttribute("levelStartTime", LocalTime.now());
        
        System.out.println("🔄 Reset thời gian màn chơi: " + LocalTime.now());
        
        response.setContentType("application/json");
        response.getWriter().write("{\"success\": true, \"message\": \"Level reset thành công\"}");
    }
}