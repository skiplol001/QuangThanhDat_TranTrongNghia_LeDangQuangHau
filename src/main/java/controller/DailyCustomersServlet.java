package controller;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.KhachHang;

@WebServlet("/daily-customers")
public class DailyCustomersServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            HttpSession session = request.getSession();
            List<KhachHang> customerProfiles = (List<KhachHang>) session.getAttribute("customerProfiles");
            
            if (customerProfiles != null && !customerProfiles.isEmpty()) {
                String json = convertCustomersToJson(customerProfiles);
                response.getWriter().write(json);
            } else {
                response.getWriter().write("[]");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("[]");
        }
    }
    
    // Tự build JSON thủ công - không cần thư viện
    private String convertCustomersToJson(List<KhachHang> customers) {
        StringBuilder json = new StringBuilder();
        json.append("[");
        
        for (int i = 0; i < customers.size(); i++) {
            KhachHang customer = customers.get(i);
            json.append("{");
            json.append("\"ten\":\"").append(escapeJson(customer.getTen())).append("\",");
            json.append("\"maKH\":\"").append(escapeJson(customer.getMaKH())).append("\",");
            json.append("\"tuoi\":").append(customer.getTuoi()).append(",");
            json.append("\"gioiTinh\":\"").append(escapeJson(customer.getGioiTinh())).append("\",");
            json.append("\"laVong\":").append(customer.isLaVong());
            json.append("}");
            
            if (i < customers.size() - 1) {
                json.append(",");
            }
        }
        
        json.append("]");
        return json.toString();
    }
    
    // Escape ký tự đặc biệt trong JSON
    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}