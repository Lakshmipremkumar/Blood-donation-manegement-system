package com.blooddonation.servlet;

import com.blooddonation.dao.DonorDAO;
import com.blooddonation.model.Donor;
import com.blooddonation.util.PasswordUtil;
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

@WebServlet("/api/donors")
public class DonorServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();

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
                    WebUtil.writeJson(response, donorsPayload(donorDAO.listAll()));
                }
                case "create" -> {
                    requireAdmin(request);
                    Donor donor = readDonor(request, false);
                    int donorId = donorDAO.insert(donor);
                    Map<String, Object> payload = WebUtil.ok("Donor created successfully.");
                    payload.put("donorId", donorId);
                    WebUtil.writeJson(response, payload);
                }
                case "update", "profileUpdate" -> {
                    Donor donor_u = readDonor(request, true);
                    if ("profileUpdate".equals(action) && !SessionUtil.hasRole(request, "donor")) {
                        throw new SecurityException("Donor session required.");
                    }
                    if ("profileUpdate".equals(action)) {
                        donor_u.setDonorId(SessionUtil.getUserId(request));
                    } else {
                        requireAdmin(request);
                    }
                    boolean updated = donorDAO.update(donor_u);
                    WebUtil.writeJson(response, updated ? WebUtil.ok("Donor updated successfully.") : WebUtil.error("Donor not found."));
                }
                case "delete" -> {
                    requireAdmin(request);
                    int donorId_d = WebUtil.intParam(request, "donorId", 0);
                    boolean deleted = donorDAO.delete(donorId_d);
                    WebUtil.writeJson(response, deleted ? WebUtil.ok("Donor deleted successfully.") : WebUtil.error("Donor not found."));
                }
                case "searchBloodGroup" ->
                    WebUtil.writeJson(response, donorsPayload(donorDAO.searchByBloodGroup(WebUtil.param(request, "bloodGroup"))));
                case "searchCity" ->
                    WebUtil.writeJson(response, donorsPayload(donorDAO.searchByCity(WebUtil.param(request, "city"))));
                case "get" -> {
                    int donorId_g = WebUtil.intParam(request, "donorId", 0);
                    Donor donor_g = donorDAO.findById(donorId_g);
                    if (donor_g == null) {
                        WebUtil.writeJson(response, WebUtil.error("Donor not found."));
                    } else {
                        WebUtil.writeJson(response, donorPayload(donor_g));
                    }
                }
                default -> WebUtil.writeJson(response, WebUtil.error("Unknown donor action."));
            }
        } catch (IllegalArgumentException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            WebUtil.writeJson(response, WebUtil.error(ex.getMessage()));
        } catch (SecurityException ex) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            WebUtil.writeJson(response, WebUtil.error(ex.getMessage()));
        } catch (SQLException ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            WebUtil.writeJson(response, WebUtil.error("Database error: " + ex.getMessage()));
        }
    }

    private Donor readDonor(HttpServletRequest request, boolean allowMissingPassword) {
        Donor donor = new Donor();
        donor.setDonorId(WebUtil.intParam(request, "donorId", 0));
        donor.setFullName(WebUtil.param(request, "fullName"));
        donor.setGender(WebUtil.param(request, "gender"));
        donor.setDateOfBirth(Date.valueOf(WebUtil.param(request, "dateOfBirth")));
        donor.setBloodGroup(WebUtil.param(request, "bloodGroup"));
        donor.setPhone(WebUtil.param(request, "phone"));
        donor.setEmail(WebUtil.param(request, "email"));
        donor.setCity(WebUtil.param(request, "city"));
        donor.setAddress(WebUtil.param(request, "address"));
        String lastDonation = WebUtil.param(request, "lastDonationDate");
        donor.setLastDonationDate(lastDonation.isEmpty() ? null : Date.valueOf(lastDonation));
        donor.setEligibilityStatus(WebUtil.param(request, "eligibilityStatus").isEmpty() ? "Eligible" : WebUtil.param(request, "eligibilityStatus"));

        String password = WebUtil.param(request, "password");
        if (!password.isEmpty()) {
            if (!PasswordUtil.isStrongPassword(password)) {
                throw new IllegalArgumentException("Password must be strong.");
            }
            donor.setPasswordHash(PasswordUtil.hashPassword(password));
        } else if (!allowMissingPassword) {
            throw new IllegalArgumentException("Password is required.");
        }

        return donor;
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!SessionUtil.hasRole(request, "admin")) {
            throw new SecurityException("Admin session required.");
        }
    }

    private Map<String, Object> donorPayload(Donor donor) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("donorId", donor.getDonorId());
        item.put("fullName", donor.getFullName());
        item.put("gender", donor.getGender());
        item.put("dateOfBirth", donor.getDateOfBirth());
        item.put("bloodGroup", donor.getBloodGroup());
        item.put("phone", donor.getPhone());
        item.put("email", donor.getEmail());
        item.put("city", donor.getCity());
        item.put("address", donor.getAddress());
        item.put("lastDonationDate", donor.getLastDonationDate());
        item.put("eligibilityStatus", donor.getEligibilityStatus());
        return item;
    }

    private Map<String, Object> donorsPayload(List<Donor> donors) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Donor donor : donors) {
            items.add(donorPayload(donor));
        }
        Map<String, Object> payload = WebUtil.ok("Donor data loaded.");
        payload.put("data", items);
        return payload;
    }
}