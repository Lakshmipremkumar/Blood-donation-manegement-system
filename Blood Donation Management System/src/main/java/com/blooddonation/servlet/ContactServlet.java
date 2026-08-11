package com.blooddonation.servlet;

import com.blooddonation.dao.ContactMessageDAO;
import com.blooddonation.model.ContactMessage;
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

@WebServlet("/api/contact")
public class ContactServlet extends HttpServlet {

    private final ContactMessageDAO contactMessageDAO = new ContactMessageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = WebUtil.param(request, "action");

        try {
            switch (action) {
                case "create" -> {
                    ContactMessage message = new ContactMessage();
                    if (SessionUtil.hasRole(request, "donor")) {
                        message.setDonorId(SessionUtil.getUserId(request));
                        message.setSenderType("Donor");
                    } else if (SessionUtil.hasRole(request, "hospital")) {
                        message.setHospitalId(SessionUtil.getUserId(request));
                        message.setSenderType("Hospital");
                    } else {
                        message.setSenderType("Visitor");
                    }
                    message.setSenderName(WebUtil.param(request, "senderName"));
                    message.setSenderEmail(WebUtil.param(request, "senderEmail"));
                    message.setSenderPhone(WebUtil.param(request, "senderPhone"));
                    message.setSubject(WebUtil.param(request, "subject"));
                    message.setMessage(WebUtil.param(request, "message"));
                    message.setReplyStatus("Open");
                    int messageId = contactMessageDAO.insert(message);
                    Map<String, Object> payload = WebUtil.ok("Message submitted successfully.");
                    payload.put("messageId", messageId);
                    WebUtil.writeJson(response, payload);
                }
                case "list" -> {
                    requireAdmin(request);
                    WebUtil.writeJson(response, contactPayload(contactMessageDAO.listAll()));
                }
                case "close" -> {
                    requireAdmin(request);
                    boolean closed = contactMessageDAO.closeMessage(WebUtil.intParam(request, "messageId", 0));
                    WebUtil.writeJson(response, closed ? WebUtil.ok("Message closed successfully.") : WebUtil.error("Message not found."));
                }
                default -> WebUtil.writeJson(response, WebUtil.error("Unknown contact action."));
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

    private Map<String, Object> messagePayload(ContactMessage message) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("messageId", message.getMessageId());
        item.put("donorId", message.getDonorId());
        item.put("hospitalId", message.getHospitalId());
        item.put("senderName", message.getSenderName());
        item.put("senderEmail", message.getSenderEmail());
        item.put("senderPhone", message.getSenderPhone());
        item.put("subject", message.getSubject());
        item.put("message", message.getMessage());
        item.put("senderType", message.getSenderType());
        item.put("replyStatus", message.getReplyStatus());
        item.put("createdAt", message.getCreatedAt());
        item.put("repliedAt", message.getRepliedAt());
        return item;
    }

    private Map<String, Object> contactPayload(List<ContactMessage> messages) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (ContactMessage message : messages) {
            items.add(messagePayload(message));
        }
        Map<String, Object> payload = WebUtil.ok("Contact messages loaded.");
        payload.put("data", items);
        return payload;
    }
}