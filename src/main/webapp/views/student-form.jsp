<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>
    <c:choose>
      <c:when test="${student != null && student.id > 0}">Edit Student</c:when>
      <c:otherwise>Add New Student</c:otherwise>
    </c:choose>
  </title>
  <style>
    body { font-family: Arial, sans-serif; margin: 24px; }
    .box { max-width: 520px; padding: 16px; border: 1px solid #ddd; border-radius: 8px; }
    .row { margin-bottom: 12px; }
    label { display:block; margin-bottom: 6px; }
    input, select { width: 100%; padding: 10px; box-sizing: border-box; }
    .error { color: red; font-size: 13px; display: block; margin-top: 6px; }
    .actions { display:flex; gap: 10px; margin-top: 14px; }
    button, a { padding: 10px 12px; text-decoration:none; }
  </style>
</head>
<body>

<div class="box">
  <h3>
    <c:choose>
      <c:when test="${student != null && student.id > 0}">Edit Student</c:when>
      <c:otherwise>Add New Student</c:otherwise>
    </c:choose>
  </h3>

  <form action="student" method="post">
    <input type="hidden" name="action" value="${student != null && student.id > 0 ? 'update' : 'insert'}" />

    <c:if test="${student != null && student.id > 0}">
      <input type="hidden" name="id" value="${student.id}" />
    </c:if>

    <div class="row">
      <label>Student Code</label>
      <input type="text" name="studentCode"
             value="${student.studentCode}"
             ${student != null && student.id > 0 ? 'readonly' : ''} />
      <c:if test="${not empty errorCode}">
        <span class="error">${errorCode}</span>
      </c:if>
    </div>

    <div class="row">
      <label>Full Name</label>
      <input type="text" name="fullName" value="${student.fullName}" />
      <c:if test="${not empty errorName}">
        <span class="error">${errorName}</span>
      </c:if>
    </div>

    <div class="row">
      <label>Email</label>
      <input type="text" name="email" value="${student.email}" />
      <c:if test="${not empty errorEmail}">
        <span class="error">${errorEmail}</span>
      </c:if>
    </div>

    <div class="row">
      <label>Major</label>
      <select name="major">
        <option value="">-- Select Major --</option>
        <option value="Computer Science" ${student.major == 'Computer Science' ? 'selected' : ''}>Computer Science</option>
        <option value="Information Technology" ${student.major == 'Information Technology' ? 'selected' : ''}>Information Technology</option>
        <option value="Software Engineering" ${student.major == 'Software Engineering' ? 'selected' : ''}>Software Engineering</option>
        <option value="Business Administration" ${student.major == 'Business Administration' ? 'selected' : ''}>Business Administration</option>
      </select>
      <c:if test="${not empty errorMajor}">
        <span class="error">${errorMajor}</span>
      </c:if>
    </div>

    <div class="actions">
      <button type="submit">${student != null && student.id > 0 ? 'Update' : 'Add'}</button>
      <a href="student?action=list">Cancel</a>
    </div>
  </form>
</div>

</body>
</html>
