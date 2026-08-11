package com.blooddonation.servlet;

import com.blooddonation.util.BloodCompatibilityUtil;
import com.blooddonation.util.WebUtil;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/api/compatibility")
public class CompatibilityServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String recipientGroup = WebUtil.param(request, "recipientBloodGroup");
        List<String> compatibleGroups = BloodCompatibilityUtil.compatibleDonorGroups(recipientGroup);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("recipientBloodGroup", recipientGroup);
        payload.put("compatibleDonorGroups", compatibleGroups);
        WebUtil.writeJson(response, payload);
    }
}