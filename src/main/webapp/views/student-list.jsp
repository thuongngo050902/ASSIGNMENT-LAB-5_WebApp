<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Student List - MVC</title>
  <style>
    body { font-family: Arial, sans-serif; margin: 24px; }
    .row { display:flex; gap:12px; align-items:center; flex-wrap: wrap; }
    .box { padding:12px; border:1px solid #ddd; border-radius:8px; margin: 12px 0; }
    table { width:100%; border-collapse: collapse; margin-top: 10px; }
    th, td { border:1px solid #ddd; padding: 10px; }
    th { background:#f2f2f2; }
    .msg { padding:10px; border-radius:6px; margin:10px 0; }
    .success { background:#e6fffa; border:1px solid #81e6d9; }
    .error { background:#fff5f5; border:1px solid #feb2b2; }
    .actions a { margin-right: 10px; }
    .pagination { margin-top: 14px; display:flex; gap: 8px; align-items:center; flex-wrap: wrap; }
    .pagination a, .pagination span { padding:6px 10px; border:1px solid #ddd; border-radius:4px; text-decoration:none; }
    .disabled { color:#999; border-color:#eee; pointer-events:none; }
    .hint { color:#666; font-size: 12px; }
  </style>
</head>
<body>

<h2>Student Management (MVC)</h2>

<c:if test="${not empty param.message}">
  <div class="msg success">✅ ${param.message}</div>
</c:if>
<c:if test="${not empty param.error}">
  <div class="msg error">❌ ${param.error}</div>
</c:if>

<div class="row">
  <a href="student?action=new">➕ Add New Student</a>
</div>

<!-- SEARCH (Ex5) -->
<div class="box">
  <form class="row" action="student" method="get">
    <input type="hidden" name="action" value="search">
    <input type="hidden" name="sortBy" value="${sortBy}">
    <input type="hidden" name="order" value="${order}">
    <input type="hidden" name="major" value="${selectedMajor}">
    <input type="hidden" name="size" value="${pageSize}">

    <input type="text" name="keyword" placeholder="Search by code, name, or email..."
           value="${keyword}">
    <button type="submit">🔍 Search</button>

    <c:if test="${not empty keyword}">
      <a href="student?action=list">Clear</a>
    </c:if>
  </form>

  <c:if test="${not empty keyword}">
    <div class="hint">Search results for: <b>${keyword}</b></div>
  </c:if>
</div>

<!-- FILTER (Ex7) -->
<div class="box">
  <form class="row" action="student" method="get">
    <input type="hidden" name="action" value="filter">
    <input type="hidden" name="keyword" value="${keyword}">
    <input type="hidden" name="sortBy" value="${sortBy}">
    <input type="hidden" name="order" value="${order}">
    <input type="hidden" name="size" value="${pageSize}">

    <label>Filter by Major:</label>
    <select name="major">
      <option value="" ${empty selectedMajor ? 'selected' : ''}>All Majors</option>
      <option value="Computer Science" ${selectedMajor == 'Computer Science' ? 'selected' : ''}>Computer Science</option>
      <option value="Information Technology" ${selectedMajor == 'Information Technology' ? 'selected' : ''}>Information Technology</option>
      <option value="Software Engineering" ${selectedMajor == 'Software Engineering' ? 'selected' : ''}>Software Engineering</option>
      <option value="Business Administration" ${selectedMajor == 'Business Administration' ? 'selected' : ''}>Business Administration</option>
    </select>

    <button type="submit">Apply Filter</button>

    <c:if test="${not empty selectedMajor}">
      <a href="student?action=list">Clear Filter</a>
    </c:if>
  </form>

  <c:if test="${not empty selectedMajor}">
    <div class="hint">Filtered Major: <b>${selectedMajor}</b></div>
  </c:if>
</div>

<!-- SORT HELPERS -->
<c:set var="nextOrder" value="${order == 'asc' ? 'desc' : 'asc'}" />

<table>
  <thead>
  <tr>
    <th>
      <a href="student?action=sort&sortBy=id&order=${sortBy=='id' ? nextOrder : 'asc'}&keyword=${keyword}&major=${selectedMajor}&page=1&size=${pageSize}">
        ID <c:if test="${sortBy == 'id'}">${order == 'asc' ? '▲' : '▼'}</c:if>
      </a>
    </th>
    <th>
      <a href="student?action=sort&sortBy=student_code&order=${sortBy=='student_code' ? nextOrder : 'asc'}&keyword=${keyword}&major=${selectedMajor}&page=1&size=${pageSize}">
        Code <c:if test="${sortBy == 'student_code'}">${order == 'asc' ? '▲' : '▼'}</c:if>
      </a>
    </th>
    <th>
      <a href="student?action=sort&sortBy=full_name&order=${sortBy=='full_name' ? nextOrder : 'asc'}&keyword=${keyword}&major=${selectedMajor}&page=1&size=${pageSize}">
        Name <c:if test="${sortBy == 'full_name'}">${order == 'asc' ? '▲' : '▼'}</c:if>
      </a>
    </th>
    <th>
      <a href="student?action=sort&sortBy=email&order=${sortBy=='email' ? nextOrder : 'asc'}&keyword=${keyword}&major=${selectedMajor}&page=1&size=${pageSize}">
        Email <c:if test="${sortBy == 'email'}">${order == 'asc' ? '▲' : '▼'}</c:if>
      </a>
    </th>
    <th>
      <a href="student?action=sort&sortBy=major&order=${sortBy=='major' ? nextOrder : 'asc'}&keyword=${keyword}&major=${selectedMajor}&page=1&size=${pageSize}">
        Major <c:if test="${sortBy == 'major'}">${order == 'asc' ? '▲' : '▼'}</c:if>
      </a>
    </th>
    <th>Actions</th>
  </tr>
  </thead>

  <tbody>
  <c:choose>
    <c:when test="${not empty students}">
      <c:forEach var="s" items="${students}">
        <tr>
          <td>${s.id}</td>
          <td>${s.studentCode}</td>
          <td>${s.fullName}</td>
          <td>${s.email}</td>
          <td>${s.major}</td>
          <td class="actions">
            <a href="student?action=edit&id=${s.id}">Edit</a>
            <a href="student?action=delete&id=${s.id}"
               onclick="return confirm('Are you sure you want to delete this student?')"
               style="color:red;">Delete</a>
          </td>
        </tr>
      </c:forEach>
    </c:when>
    <c:otherwise>
      <tr><td colspan="6">No students found</td></tr>
    </c:otherwise>
  </c:choose>
  </tbody>
</table>

<!-- PAGINATION (Ex8) -->
<div class="pagination">
  <c:set var="prevPage" value="${currentPage - 1}" />
  <c:set var="nextPageNum" value="${currentPage + 1}" />

  <a class="${currentPage <= 1 ? 'disabled' : ''}"
     href="student?action=list&page=${prevPage}&size=${pageSize}&keyword=${keyword}&major=${selectedMajor}&sortBy=${sortBy}&order=${order}">
    « Previous
  </a>

  <span>Page <b>${currentPage}</b> / <b>${totalPages}</b></span>
  <span class="hint">(Total: ${totalRecords})</span>

  <a class="${currentPage >= totalPages ? 'disabled' : ''}"
     href="student?action=list&page=${nextPageNum}&size=${pageSize}&keyword=${keyword}&major=${selectedMajor}&sortBy=${sortBy}&order=${order}">
    Next »
  </a>
</div>

</body>
</html>
