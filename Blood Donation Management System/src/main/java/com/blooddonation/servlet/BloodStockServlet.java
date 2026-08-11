package com.blooddonation.servlet;

import com.blooddonation.dao.BloodStockDAO;
import com.blooddonation.model.BloodStock;
import com.blooddonation.util.SessionUtil;
import com.blooddonation.util.WebUtil;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/stock")
public class BloodStockServlet extends HttpServlet {

    private final BloodStockDAO bloodStockDAO = new BloodStockDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = WebUtil.param(request, "action");

        try {
            switch (action) {
                case "list" -> {
                    requireAdmin(request);
                    WebUtil.writeJson(response, stockPayload(bloodStockDAO.listAll()));
                }
                case "save" -> {
                    requireAdmin(request);
                    BloodStock stock = new BloodStock();
                    stock.setBloodGroup(WebUtil.param(request, "bloodGroup"));
                    stock.setUnitsAvailable(WebUtil.intParam(request, "unitsAvailable", 0));
                    stock.setLowStockThreshold(WebUtil.intParam(request, "lowStockThreshold", 5));
                    boolean saved = bloodStockDAO.upsert(stock);
                    WebUtil.writeJson(response, saved ? WebUtil.ok("Stock saved successfully.") : WebUtil.error("Unable to save stock."));
                }
                case "lowStock" -> {
                    requireAdmin(request);
                    WebUtil.writeJson(response, stockPayload(bloodStockDAO.lowStockList()));
                }
                default -> WebUtil.writeJson(response, WebUtil.error("Unknown stock action."));
            }
        } catch (SecurityException ex) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            WebUtil.writeJson(response, WebUtil.error(ex.getMessage()));
        } catch (SQLException ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            WebUtil.writeJson(response, WebUtil.error("Database error: " + ex.getMessage()));
        }
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!SessionUtil.hasRole(request, "admin")) {
            throw new SecurityException("Admin session required.");
        }
    }

    private Map<String, Object> stockPayload(List<BloodStock> stocks) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (BloodStock stock : stocks) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("stockId", stock.getStockId());
            item.put("bloodGroup", stock.getBloodGroup());
            item.put("unitsAvailable", stock.getUnitsAvailable());
            item.put("lowStockThreshold", stock.getLowStockThreshold());
            item.put("lastUpdated", stock.getLastUpdated());
            items.add(item);
        }
        Map<String, Object> payload = WebUtil.ok("Stock data loaded.");
        payload.put("data", items);
        return payload;
    }
}