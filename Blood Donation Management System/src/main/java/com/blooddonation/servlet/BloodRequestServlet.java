package com.blooddonation.servlet;

import com.blooddonation.dao.BloodRequestDAO;
import com.blooddonation.model.BloodRequest;
import com.blooddonation.util.SessionUtil;
import com.blooddonation.util.WebUtil;
import com.blooddonation.database.DBConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/requests")
public class BloodRequestServlet extends HttpServlet {

    private final BloodRequestDAO bloodRequestDAO = new BloodRequestDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = WebUtil.param(request, "action");

        try {
            switch (action) {
                case "create" -> handleCreate(request, response);
                case "list" -> {
                    requireAdmin(request);
                    WebUtil.writeJson(response, requestsPayload(bloodRequestDAO.listAll()));
                }
                case "history" -> handleHistory(request, response);
                case "status" -> {
                    requireAdmin(request);
                    handleStatusChange(request, response);
                }
                default -> WebUtil.writeJson(response, WebUtil.error("Unknown request action."));
            }
        } catch (SecurityException ex) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            WebUtil.writeJson(response, WebUtil.error(ex.getMessage()));
        } catch (SQLException ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            WebUtil.writeJson(response, WebUtil.error("Database error: " + ex.getMessage()));
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        BloodRequest bloodRequest = new BloodRequest();
        Integer hospitalId = SessionUtil.getUserId(request);
        if (hospitalId == null) {
            hospitalId = WebUtil.intParam(request, "hospitalId", 0);
        }
        bloodRequest.setHospitalId(hospitalId);
        bloodRequest.setPatientName(WebUtil.param(request, "patientName"));
        bloodRequest.setBloodGroup(WebUtil.param(request, "bloodGroup"));
        bloodRequest.setUnitsRequired(WebUtil.intParam(request, "unitsRequired", 1));
        bloodRequest.setUrgencyLevel(WebUtil.param(request, "urgencyLevel").isEmpty() ? "Normal" : WebUtil.param(request, "urgencyLevel"));
        bloodRequest.setReason(WebUtil.param(request, "reason"));
        bloodRequest.setRequestStatus("Pending");

        int requestId = bloodRequestDAO.insert(bloodRequest);
        Map<String, Object> payload = WebUtil.ok("Blood request submitted successfully.");
        payload.put("requestId", requestId);
        WebUtil.writeJson(response, payload);
    }

    private void handleHistory(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        if (!SessionUtil.hasRole(request, "hospital") && !SessionUtil.hasRole(request, "admin")) {
            throw new SecurityException("Hospital or admin session required.");
        }
        int hospitalId;
        if (SessionUtil.hasRole(request, "hospital")) {
            Integer userId = SessionUtil.getUserId(request);
            hospitalId = userId != null ? userId : 0;
        } else {
            hospitalId = WebUtil.intParam(request, "hospitalId", 0);
        }
        WebUtil.writeJson(response, requestsPayload(bloodRequestDAO.listByHospital(hospitalId)));
    }

    private void handleStatusChange(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        int requestId = WebUtil.intParam(request, "requestId", 0);
        String newStatus = WebUtil.param(request, "status");
        Integer adminId = SessionUtil.getUserId(request);

        BloodRequest requestRow = bloodRequestDAO.findById(requestId);
        if (requestRow == null) {
            WebUtil.writeJson(response, WebUtil.error("Blood request not found."));
            return;
        }

        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            connection.setAutoCommit(false);

            if ("Approved".equalsIgnoreCase(newStatus)) {
                int currentUnits;
                try (PreparedStatement stockSelect = connection.prepareStatement("SELECT units_available FROM blood_stock WHERE blood_group = ? FOR UPDATE")) {
                    stockSelect.setString(1, requestRow.getBloodGroup());
                    try (ResultSet resultSet = stockSelect.executeQuery()) {
                        if (resultSet.next()) {
                            currentUnits = resultSet.getInt(1);
                        } else {
                            connection.rollback();
                            WebUtil.writeJson(response, WebUtil.error("Blood group not found in stock."));
                            return;
                        }
                    }
                }

                if (currentUnits < requestRow.getUnitsRequired()) {
                    connection.rollback();
                    WebUtil.writeJson(response, WebUtil.error("Insufficient blood stock available."));
                    return;
                }

                try (PreparedStatement updateStock = connection.prepareStatement("UPDATE blood_stock SET units_available = units_available - ? WHERE blood_group = ?")) {
                    updateStock.setInt(1, requestRow.getUnitsRequired());
                    updateStock.setString(2, requestRow.getBloodGroup());
                    updateStock.executeUpdate();
                }
            }

            try (PreparedStatement updateRequest = connection.prepareStatement("UPDATE blood_requests SET request_status = ?, processed_by_admin = ?, processed_at = ? WHERE request_id = ?")) {
                updateRequest.setString(1, newStatus);
                if (adminId == null) {
                    updateRequest.setNull(2, java.sql.Types.INTEGER);
                } else {
                    updateRequest.setInt(2, adminId);
                }
                updateRequest.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                updateRequest.setInt(4, requestId);
                updateRequest.executeUpdate();
            }

            connection.commit();
            WebUtil.writeJson(response, WebUtil.ok("Request status updated successfully."));
        } catch (SQLException ex) {
            if (connection != null) {
                connection.rollback();
            }
            throw ex;
        } finally {
            if (connection != null) {
                connection.setAutoCommit(true);
                connection.close();
            }
        }
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!SessionUtil.hasRole(request, "admin")) {
            throw new SecurityException("Admin session required.");
        }
    }

    private Map<String, Object> requestPayload(BloodRequest request) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("requestId", request.getRequestId());
        item.put("hospitalId", request.getHospitalId());
        item.put("hospitalName", request.getHospitalName());
        item.put("patientName", request.getPatientName());
        item.put("bloodGroup", request.getBloodGroup());
        item.put("unitsRequired", request.getUnitsRequired());
        item.put("urgencyLevel", request.getUrgencyLevel());
        item.put("reason", request.getReason());
        item.put("requestStatus", request.getRequestStatus());
        item.put("requestDate", request.getRequestDate());
        item.put("processedByAdmin", request.getProcessedByAdmin());
        item.put("processedAt", request.getProcessedAt());
        return item;
    }

    private Map<String, Object> requestsPayload(List<BloodRequest> requests) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (BloodRequest bloodRequest : requests) {
            items.add(requestPayload(bloodRequest));
        }
        Map<String, Object> payload = WebUtil.ok("Request data loaded.");
        payload.put("data", items);
        return payload;
    }
}