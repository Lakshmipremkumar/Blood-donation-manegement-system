package com.blooddonation.servlet;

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

import com.blooddonation.dao.BloodRequestDAO;
import com.blooddonation.dao.BloodStockDAO;
import com.blooddonation.dao.DonationDAO;
import com.blooddonation.dao.DonorDAO;
import com.blooddonation.dao.HospitalDAO;
import com.blooddonation.model.BloodStock;
import com.blooddonation.model.Donation;
import com.blooddonation.util.SessionUtil;
import com.blooddonation.util.WebUtil;

@WebServlet("/api/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();
    private final HospitalDAO hospitalDAO = new HospitalDAO();
    private final BloodStockDAO bloodStockDAO = new BloodStockDAO();
    private final BloodRequestDAO bloodRequestDAO = new BloodRequestDAO();
    private final DonationDAO donationDAO = new DonationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            requireAdmin(request);

            Map<String, Object> payload = WebUtil.ok("Dashboard data loaded.");
            payload.put("totalDonors", donorDAO.countAll());
            payload.put("totalHospitals", hospitalDAO.countAll());
            payload.put("totalBloodUnits", bloodStockDAO.totalUnitsAvailable());
            payload.put("pendingRequests", bloodRequestDAO.countByStatus("Pending"));
            payload.put("approvedRequests", bloodRequestDAO.countByStatus("Approved"));
            payload.put("totalDonations", donationDAO.totalDonations());
            payload.put("lowStockCount", bloodStockDAO.lowStockList().size());
            payload.put("stockChart", stockChart(bloodStockDAO.listAll()));
            payload.put("requestStatusChart", requestStatusChart());
            payload.put("recentDonations", donationPayload(donationDAO.listAll()));
            WebUtil.writeJson(response, payload);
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

    private List<Map<String, Object>> stockChart(List<BloodStock> stocks) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (BloodStock stock : stocks) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", stock.getBloodGroup());
            item.put("value", stock.getUnitsAvailable());
            items.add(item);
        }
        return items;
    }

    private List<Map<String, Object>> requestStatusChart() throws SQLException {
        List<Map<String, Object>> items = new ArrayList<>();
        items.add(metric("Pending", bloodRequestDAO.countByStatus("Pending")));
        items.add(metric("Approved", bloodRequestDAO.countByStatus("Approved")));
        items.add(metric("Rejected", bloodRequestDAO.countByStatus("Rejected")));
        return items;
    }

    private Map<String, Object> metric(String label, int value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("value", value);
        return item;
    }

    private List<Map<String, Object>> donationPayload(List<Donation> donations) {
        List<Map<String, Object>> items = new ArrayList<>();
        int limit = Math.min(5, donations.size());
        for (int index = 0; index < limit; index++) {
            Donation donation = donations.get(index);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("donationId", donation.getDonationId());
            item.put("donorName", donation.getDonorName());
            item.put("bloodGroup", donation.getBloodGroup());
            item.put("unitsDonated", donation.getUnitsDonated());
            item.put("donationDate", donation.getDonationDate());
            item.put("certificateNo", donation.getCertificateNo());
            items.add(item);
        }
        return items;
    }
}