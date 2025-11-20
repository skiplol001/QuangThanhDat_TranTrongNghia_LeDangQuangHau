package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.KhachHang;

@WebServlet("/reject-customer")
public class RejectCustomerServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        
        try {
            KhachHang currentCustomer = (KhachHang) session.getAttribute("currentCustomer");
            
            if (currentCustomer == null) {
                response.getWriter().write("{\"success\": false, \"message\": \"Không có khách hàng để từ chối\"}");
                return;
            }
            
            String customerName = currentCustomer.getTen();
            
            // TODO: Thêm logic từ chối (trừ tinh thần, etc.)
            
            // Xóa khách hàng khỏi session
            session.removeAttribute("currentCustomer");
            
            response.getWriter().write("{\"success\": true, \"message\": \"Đã từ chối khách hàng " + customerName + "\"}");
            System.out.println("✅ Đã từ chối khách: " + customerName);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("{\"success\": false, \"message\": \"Lỗi server\"}");
        }
    }
}