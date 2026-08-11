package com.blooddonation.servlet;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.blooddonation.dao.AdminDAO;
import com.blooddonation.dao.DonorDAO;
import com.blooddonation.dao.HospitalDAO;
import com.blooddonation.model.Admin;
import com.blooddonation.model.Donor;
import com.blooddonation.model.Hospital;
import com.blooddonation.util.PasswordUtil;
import com.blooddonation.util.SessionUtil;
import com.blooddonation.util.WebUtil;

@WebServlet("/api/auth")
public class AuthServlet extends HttpServlet {

    private final AdminDAO adminDAO = new AdminDAO();
    private final DonorDAO donorDAO = new DonorDAO();
    private final HospitalDAO hospitalDAO = new HospitalDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        handleLogout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = WebUtil.param(request, "action");

        try {
            switch (action) {
                case "adminLogin" -> handleAdminLogin(request, response);
                case "donorRegister" -> handleDonorRegister(request, response);
                case "donorLogin" -> handleDonorLogin(request, response);
                case "hospitalRegister" -> handleHospitalRegister(request, response);
                case "hospitalLogin" -> handleHospitalLogin(request, response);
                case "logout" -> handleLogout(request, response);
                default -> WebUtil.writeJson(response, WebUtil.error("Unknown authentication action."));
            }
        } catch (SQLException ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            WebUtil.writeJson(response, WebUtil.error("Database error: " + ex.getMessage()));
        }
    }

    private void handleAdminLogin(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        String username = WebUtil.param(request, "username");
        String password = WebUtil.param(request, "password");
        Admin admin = adminDAO.findByUsername(username);

        if (admin == null || !PasswordUtil.verifyPassword(password, admin.getPasswordHash())) {
            WebUtil.writeJson(response, WebUtil.error("Invalid admin credentials."));
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("role", "admin");
        session.setAttribute("userId", admin.getAdminId());
        session.setAttribute("displayName", admin.getFullName());
        session.setAttribute("email", admin.getUsername());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Admin login successful.");
        payload.put("role", "admin");
        payload.put("redirect", "dashboard.html");
        WebUtil.writeJson(response, payload);
    }

    private void handleDonorRegister(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        String password = WebUtil.param(request, "password");
        if (!PasswordUtil.isStrongPassword(password)) {
            WebUtil.writeJson(response, WebUtil.error("Password must be 8+ characters and include uppercase, lowercase, digit, and special character."));
            return;
        }

        Donor donor = new Donor();
        donor.setFullName(WebUtil.param(request, "fullName"));
        donor.setGender(WebUtil.param(request, "gender"));
        donor.setDateOfBirth(Date.valueOf(WebUtil.param(request, "dateOfBirth")));
        donor.setBloodGroup(WebUtil.param(request, "bloodGroup"));
        donor.setPhone(WebUtil.param(request, "phone"));
        donor.setEmail(WebUtil.param(request, "email"));
        donor.setCity(WebUtil.param(request, "city"));
        donor.setAddress(WebUtil.param(request, "address"));
        donor.setLastDonationDate(null);
        donor.setEligibilityStatus("Eligible");
        donor.setPasswordHash(PasswordUtil.hashPassword(password));

        int donorId = donorDAO.insert(donor);
        donor.setDonorId(donorId);

        HttpSession session = request.getSession(true);
        session.setAttribute("role", "donor");
        session.setAttribute("userId", donorId);
        session.setAttribute("displayName", donor.getFullName());
        session.setAttribute("email", donor.getEmail());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Donor registration completed.");
        payload.put("role", "donor");
        payload.put("redirect", "donor-dashboard.html");
        WebUtil.writeJson(response, payload);
    }

    private void handleDonorLogin(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        String email = WebUtil.param(request, "email");
        String password = WebUtil.param(request, "password");
        Donor donor = donorDAO.findByEmail(email);

        if (donor == null || !PasswordUtil.verifyPassword(password, donor.getPasswordHash())) {
            WebUtil.writeJson(response, WebUtil.error("Invalid donor credentials."));
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("role", "donor");
        session.setAttribute("userId", donor.getDonorId());
        session.setAttribute("displayName", donor.getFullName());
        session.setAttribute("email", donor.getEmail());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Donor login successful.");
        payload.put("role", "donor");
        payload.put("redirect", "donor-dashboard.html");
        WebUtil.writeJson(response, payload);
    }

    private void handleHospitalRegister(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        String password = WebUtil.param(request, "password");
        if (!PasswordUtil.isStrongPassword(password)) {
            WebUtil.writeJson(response, WebUtil.error("Password must be 8+ characters and include uppercase, lowercase, digit, and special character."));
            return;
        }

        Hospital hospital = new Hospital();
        hospital.setHospitalName(WebUtil.param(request, "hospitalName"));
        hospital.setContactPerson(WebUtil.param(request, "contactPerson"));
        hospital.setEmail(WebUtil.param(request, "email"));
        hospital.setPhone(WebUtil.param(request, "phone"));
        hospital.setCity(WebUtil.param(request, "city"));
        hospital.setAddress(WebUtil.param(request, "address"));
        hospital.setPasswordHash(PasswordUtil.hashPassword(password));

        int hospitalId = hospitalDAO.insert(hospital);
        hospital.setHospitalId(hospitalId);

        HttpSession session = request.getSession(true);
        session.setAttribute("role", "hospital");
        session.setAttribute("userId", hospitalId);
        session.setAttribute("displayName", hospital.getHospitalName());
        session.setAttribute("email", hospital.getEmail());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Hospital registration completed.");
        payload.put("role", "hospital");
        payload.put("redirect", "hospital-dashboard.html");
        WebUtil.writeJson(response, payload);
    }

    private void handleHospitalLogin(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        String email = WebUtil.param(request, "email");
        String password = WebUtil.param(request, "password");
        Hospital hospital = hospitalDAO.findByEmail(email);

        if (hospital == null || !PasswordUtil.verifyPassword(password, hospital.getPasswordHash())) {
            WebUtil.writeJson(response, WebUtil.error("Invalid hospital credentials."));
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("role", "hospital");
        session.setAttribute("userId", hospital.getHospitalId());
        session.setAttribute("displayName", hospital.getHospitalName());
        session.setAttribute("email", hospital.getEmail());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Hospital login successful.");
        payload.put("role", "hospital");
        payload.put("redirect", "hospital-dashboard.html");
        WebUtil.writeJson(response, payload);
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (SessionUtil.isLoggedIn(request)) {
            request.getSession(false).invalidate();
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("message", "Logged out successfully.");
        payload.put("redirect", "../index.html");
        WebUtil.writeJson(response, payload);
    }
}