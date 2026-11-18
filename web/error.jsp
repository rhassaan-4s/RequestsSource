<%@ page language="java" isErrorPage="true" %>
<%@ taglib uri="http://java.sun.com/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jstl/fmt" prefix="fmt" %>

<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN"
	"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">

<html>
<head> <meta charset="UTF-8">
    <title><fmt:message key="errorPage.title"/></title>
    <link rel="stylesheet" type="text/css" media="all" 
        href="<c:url value="/styles/default.css"/>" /> 
        
        <style>
        body {
            font-family: Arial, sans-serif;
            background: #f5f5f5;
            margin: 0;
            padding: 0;
        }

        .error-container {
            width: 600px;
            margin: 100px auto;
            padding: 40px;
            background: white;
            border-radius: 8px;
            text-align: center;
            box-shadow: 0 2px 10px rgba(0,0,0,0.15);
        }

        .error-title {
            font-size: 26px;
            margin-bottom: 20px;
        }

        .error-message {
            font-size: 16px;
            color: #555;
            margin-bottom: 30px;
        }
    </style>
        
</head>

<%@ page contentType="text/html; charset=UTF-8" %>




<body>

	<% if (exception != null) { %>
	    <h3>Exception Message:</h3>
	    <p><strong><%= exception.getMessage() %></strong></p>
	    
	    <h3>Full Stack Trace:</h3>
	    <pre><%
	        java.io.StringWriter sw = new java.io.StringWriter();
	        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
	        exception.printStackTrace(pw);
	        out.print(sw.toString());
	    %></pre>
	<% } else { %>
	    <p>No explicit exception details were captured by the container.</p>
	<% } %>
	
<div class="error-container">
    <div class="error-message">
        Something went wrong
    </div>

    <div class="error-message">
        ${errorMessage}
    </div>

</div>

</body>
</html>
