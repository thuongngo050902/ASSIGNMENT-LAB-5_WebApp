package com.student.controller;

import com.student.dao.StudentDAO;
import com.student.model.Student;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/student")
public class StudentController extends HttpServlet {
    private StudentDAO dao;

    @Override
    public void init() {
        dao = new StudentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "new":
                showForm(request, response, null);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            case "delete":
                deleteStudent(request, response);
                break;
            case "search":
            case "sort":
            case "filter":
            case "list":
            default:
                listStudents(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        if (action == null) action = "";

        switch (action) {
            case "insert":
                insertStudent(request, response);
                break;
            case "update":
                updateStudent(request, response);
                break;
            default:
                response.sendRedirect("student?action=list");
        }
    }

    // ---------- LIST (supports Search + Sort + Filter + Pagination) ----------
    private void listStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = trimOrNull(request.getParameter("keyword"));
        String major = trimOrNull(request.getParameter("major"));
        String sortBy = trimOrDefault(request.getParameter("sortBy"), "id");
        String order = trimOrDefault(request.getParameter("order"), "asc");

        int currentPage = parseIntOrDefault(request.getParameter("page"), 1);
        int pageSize = parseIntOrDefault(request.getParameter("size"), 10);
        if (currentPage < 1) currentPage = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 50) pageSize = 50;

        int totalRecords = dao.getTotalStudents(keyword, major);
        int totalPages = (int) Math.ceil(totalRecords / (double) pageSize);
        if (totalPages < 1) totalPages = 1;
        if (currentPage > totalPages) currentPage = totalPages;

        int offset = (currentPage - 1) * pageSize;

        List<Student> students = dao.getStudentsFiltered(keyword, major, sortBy, order, offset, pageSize);

        request.setAttribute("students", students);
        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedMajor", major);
        request.setAttribute("sortBy", sortBy);
        request.setAttribute("order", order);

        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("totalRecords", totalRecords);

        RequestDispatcher rd = request.getRequestDispatcher("/views/student-list.jsp");
        rd.forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = parseIntOrDefault(request.getParameter("id"), -1);
        if (id <= 0) {
            response.sendRedirect("student?action=list&error=" + enc("Invalid student id"));
            return;
        }
        Student s = dao.getStudentById(id);
        if (s == null) {
            response.sendRedirect("student?action=list&error=" + enc("Student not found"));
            return;
        }
        showForm(request, response, s);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Student student)
            throws ServletException, IOException {

        if (student != null) request.setAttribute("student", student);
        RequestDispatcher rd = request.getRequestDispatcher("/views/student-form.jsp");
        rd.forward(request, response);
    }

    private void insertStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        Student s = new Student(
                trimOrNull(request.getParameter("studentCode")),
                trimOrNull(request.getParameter("fullName")),
                trimOrNull(request.getParameter("email")),
                trimOrNull(request.getParameter("major"))
        );

        if (!validateStudent(s, request, true)) {
            request.setAttribute("student", s);
            forwardForm(request, response);
            return;
        }

        boolean ok = dao.addStudent(s);
        if (ok) response.sendRedirect("student?action=list&message=" + enc("Added successfully"));
        else response.sendRedirect("student?action=list&error=" + enc("Failed to add student (maybe duplicate code)"));
    }

    private void updateStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        int id = parseIntOrDefault(request.getParameter("id"), -1);
        Student s = new Student(
                trimOrNull(request.getParameter("studentCode")),
                trimOrNull(request.getParameter("fullName")),
                trimOrNull(request.getParameter("email")),
                trimOrNull(request.getParameter("major"))
        );
        s.setId(id);

        // when editing, code is readonly in view, but still validate format
        if (!validateStudent(s, request, false)) {
            request.setAttribute("student", s);
            forwardForm(request, response);
            return;
        }

        boolean ok = dao.updateStudent(s);
        if (ok) response.sendRedirect("student?action=list&message=" + enc("Updated successfully"));
        else response.sendRedirect("student?action=list&error=" + enc("Failed to update student"));
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = parseIntOrDefault(request.getParameter("id"), -1);
        if (id <= 0) {
            response.sendRedirect("student?action=list&error=" + enc("Invalid student id"));
            return;
        }
        boolean ok = dao.deleteStudent(id);
        if (ok) response.sendRedirect("student?action=list&message=" + enc("Deleted successfully"));
        else response.sendRedirect("student?action=list&error=" + enc("Failed to delete student"));
    }

    // ---------- Validation (Ex6) ----------
    // Rules + attribute names are specified in file (errorCode, errorName, errorEmail, errorMajor). :contentReference[oaicite:17]{index=17}
    private boolean validateStudent(Student s, HttpServletRequest request, boolean validateCodeUniqOnInsert) {
        boolean isValid = true;

        // 1) Student Code
        String code = trimOrNull(s.getStudentCode());
        String codePattern = "[A-Z]{2}[0-9]{3,}";
        if (code == null) {
            request.setAttribute("errorCode", "Student code is required");
            isValid = false;
        } else if (!code.matches(codePattern)) {
            request.setAttribute("errorCode", "Invalid format. Use 2 letters + 3+ digits (e.g., SV001, IT123)");
            isValid = false;
        }

        // 2) Full Name
        String name = trimOrNull(s.getFullName());
        if (name == null) {
            request.setAttribute("errorName", "Full name is required");
            isValid = false;
        } else if (name.length() < 2) {
            request.setAttribute("errorName", "Full name must be at least 2 characters");
            isValid = false;
        }

        // 3) Email (only if provided)
        String email = trimOrNull(s.getEmail());
        if (email != null) {
            String emailPattern = "^[A-Za-z0-9+_.-]+@(.+)$";
            if (!email.matches(emailPattern)) {
                request.setAttribute("errorEmail", "Invalid email format");
                isValid = false;
            }
        } else {
            // If your table requires NOT NULL email, treat empty as invalid:
            request.setAttribute("errorEmail", "Email is required");
            isValid = false;
        }

        // 4) Major
        String major = trimOrNull(s.getMajor());
        if (major == null) {
            request.setAttribute("errorMajor", "Major is required");
            isValid = false;
        }

        return isValid;
    }

    private void forwardForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher rd = request.getRequestDispatcher("/views/student-form.jsp");
        rd.forward(request, response);
    }

    // ---------- helpers ----------
    private String trimOrNull(String v) {
        if (v == null) return null;
        String s = v.trim();
        return s.isEmpty() ? null : s;
    }

    private String trimOrDefault(String v, String def) {
        String s = trimOrNull(v);
        return s == null ? def : s;
    }

    private int parseIntOrDefault(String v, int def) {
        try { return Integer.parseInt(v); } catch (Exception e) { return def; }
    }

    private String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
