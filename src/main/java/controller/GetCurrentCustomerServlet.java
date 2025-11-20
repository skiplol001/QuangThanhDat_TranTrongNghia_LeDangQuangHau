package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.KhachHang;
import java.util.Map;

@WebServlet("/get-current-customer")
public class GetCurrentCustomerServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        
        try {
            KhachHang currentCustomer = (KhachHang) session.getAttribute("currentCustomer");
            
            if (currentCustomer != null) {
                // Tạo message yêu cầu từ session
                String yeuCauMessage = createYeuCauMessage(currentCustomer.getVatPhamYeuCau());
                
                String json = "{" +
                    "\"success\": true," +
                    "\"customer\": {" +
                    "\"ten\": \"" + escapeJson(currentCustomer.getTen()) + "\"," +
                    "\"maKH\": \"" + escapeJson(currentCustomer.getMaKH()) + "\"," +
                    "\"gioiTinh\": \"" + escapeJson(currentCustomer.getGioiTinh()) + "\"," +
                    "\"tuoi\": " + currentCustomer.getTuoi() + "," +
                    "\"laVong\": " + currentCustomer.isLaVong() + "," +
                    "\"yeuCau\": \"" + escapeJson(yeuCauMessage) + "\"" +
                    "}" +
                    "}";
                
                response.getWriter().write(json);
                System.out.println("✅ GetCurrentCustomer: " + currentCustomer.getTen() + " - Yêu cầu: " + currentCustomer.getVatPhamYeuCau());
            } else {
                response.getWriter().write("{\"success\": false, \"message\": \"Không có khách hàng\"}");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("{\"success\": false, \"message\": \"Lỗi server\"}");
        }
    }
    
    // Tạo message yêu cầu từ map
    private String createYeuCauMessage(Map<String, Integer> requestedItems) {
        if (requestedItems == null || requestedItems.isEmpty()) {
            return "Xin chào! Tôi muốn mua một vài món đồ...";
        }
        
        StringBuilder message = new StringBuilder("Xin chào! Tôi muốn mua: ");
        int count = 0;
        for (Map.Entry<String, Integer> entry : requestedItems.entrySet()) {
            message.append(entry.getValue()).append(" ").append(entry.getKey());
            if (count < requestedItems.size() - 1) {
                message.append(", ");
            }
            count++;
        }
        return message.toString();
    }
    
    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}