package com.blooddonation.servlet;

import com.blooddonation.dao.DonationDAO;
import com.blooddonation.model.Donation;
import com.blooddonation.util.SessionUtil;
import com.blooddonation.util.WebUtil;

import java.io.IOException;
import java.sql.Date;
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

@WebServlet("/api/reports")
public class ReportServlet extends HttpServlet {

    private final DonationDAO donationDAO = new DonationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = WebUtil.param(request, "action");

        try {
            switch (action) {
                case "donations" -> {
                    requireAdmin(request);
                    handleDonationReport(request, response);
                }
                case "certificate" -> handleCertificate(request, response);
                default -> WebUtil.writeJson(response, WebUtil.error("Unknown report action."));
            }
        } catch (SecurityException ex) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            WebUtil.writeJson(response, WebUtil.error(ex.getMessage()));
        } catch (SQLException ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            WebUtil.writeJson(response, WebUtil.error("Database error: " + ex.getMessage()));
        }
    }

    private void handleDonationReport(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        String start = WebUtil.param(request, "startDate");
        String end = WebUtil.param(request, "endDate");
        Date startDate = start.isEmpty() ? Date.valueOf(java.time.LocalDate.now().minusDays(30)) : Date.valueOf(start);
        Date endDate = end.isEmpty() ? Date.valueOf(java.time.LocalDate.now()) : Date.valueOf(end);

        List<Donation> donations = donationDAO.reportByDateRange(startDate, endDate);
        Map<String, Object> payload = WebUtil.ok("Donation report loaded.");
        payload.put("startDate", startDate);
        payload.put("endDate", endDate);
        payload.put("totalRecords", donations.size());
        payload.put("data", donationPayload(donations));
        WebUtil.writeJson(response, payload);
    }

    private void handleCertificate(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        String certificateNo = WebUtil.param(request, "certificateNo");
        Donation donation = donationDAO.findByCertificateNo(certificateNo);

        response.setContentType("text/html;charset=UTF-8");
        if (donation == null) {
            response.getWriter().write("<html><body><h3>Certificate not found.</h3></body></html>");
            return;
        }

        String html = "<!DOCTYPE html><html><head><title>Donation Certificate</title>"
                + "<style>body{font-family:Arial,sans-serif;background:#f6f8fb;padding:40px}.card{max-width:720px;margin:auto;background:#fff;border:1px solid #d8e2ef;border-radius:16px;padding:32px;box-shadow:0 16px 40px rgba(16,24,40,.08)}h1{color:#b42318} .meta{margin:10px 0;color:#344054}</style>"
                + "</head><body><div class='card'>"
                + "<h1>Blood Donation Certificate</h1>"
                + "<p class='meta'><strong>Certificate No:</strong> " + donation.getCertificateNo() + "</p>"
                + "<p class='meta'><strong>Donor:</strong> " + donation.getDonorName() + "</p>"
                + "<p class='meta'><strong>Blood Group:</strong> " + donation.getBloodGroup() + "</p>"
                + "<p class='meta'><strong>Units Donated:</strong> " + donation.getUnitsDonated() + "</p>"
                + "<p class='meta'><strong>Date:</strong> " + donation.getDonationDate() + "</p>"
                + "<p>Thank you for your life-saving contribution to the blood bank.</p>"
                + "</div></body></html>";
        response.getWriter().write(html);
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!SessionUtil.hasRole(request, "admin")) {
            throw new SecurityException("Admin session required.");
        }
    }

    private List<Map<String, Object>> donationPayload(List<Donation> donations) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Donation donation : donations) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("donationId", donation.getDonationId());
            item.put("donorId", donation.getDonorId());
            item.put("donorName", donation.getDonorName());
            item.put("bloodGroup", donation.getBloodGroup());
            item.put("unitsDonated", donation.getUnitsDonated());
            item.put("donationDate", donation.getDonationDate());
            item.put("certificateNo", donation.getCertificateNo());
            item.put("notes", donation.getNotes());
            items.add(item);
        }
        return items;
    }
}