<%--
 * Licensed Materials - Property of IBM
 * 5725-B69 5655-Y17
 * Copyright IBM Corp. 2013, 2020. All Rights Reserved
 * US Government Users Restricted Rights - Use, duplication or
 * disclosure restricted by GSA ADP Schedule Contract with
 * IBM Corp.
--%>

<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ page import="com.ibm.rules.web.sample.utils.ConnectionBean" %>
<%
    session = request.getSession();

    String command = request.getParameter("command");
    String errorMessage = null;

    if (command != null && command.equals("logout")) {
        ConnectionBean cb = ConnectionBean.getInstance(session);
        cb.logout();
        response.sendRedirect("login.jsp");
    } else {
        ConnectionBean cb = ConnectionBean.getInstance(session);
        if (cb.isSignedIn()) {
            response.sendRedirect("sample.jsp");
        } else {
            Boolean loginFailed = (Boolean) session.getAttribute("failedLogin");
            if (Boolean.TRUE.equals(loginFailed)) {
                errorMessage = "<span style=\"color: red; font-weight: bold; font-size: 20px;\">! </span>Login failed. Check username and password";
                session.removeAttribute("failedLogin");
            }
        }
    }
%>

<html>
<head>
    <title>Web authoring application</title>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet"
          href="http://maxcdn.bootstrapcdn.com/bootstrap/3.3.6/css/bootstrap.min.css">
    <script
            src="https://ajax.googleapis.com/ajax/libs/jquery/1.12.0/jquery.min.js"></script>
    <script
            src="http://maxcdn.bootstrapcdn.com/bootstrap/3.3.6/js/bootstrap.min.js"></script>
    <style type="text/css">
        .top15 {
        margin-top: 15px;
        }
        .panel {
        margin: 5px;
        padding: 5px;
        }
        .form-group label {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        }
        #use-rules {
            margin-top: 2px;
        }
        button .glyphicon-ok {
            margin-right: 2px;
        }
	</style>
</head>
<body>
<div class="container">
    <div class="jumbotron">
        <h1>Sample</h1>

        <p id="sample-name">Web authoring application</p>
    </div>
				<form id="f1" name="loginForm" role="form" action="sample.jsp" method="POST" class="form-horizontal">
					<div class="row">
						<div class="col-sm-6 col-md-offset-3">
							<div class="form-group">
								<div class="panel panel-info">
									<div class="panel-heading"><h4>Login</h4></div>
									<div class="panel-body">
										<div class="form-group">
											<label for="username" class="control-label col-xs-4">Username:</label>

											<div class="col-xs-8">
												<input type="text"
													   class="form-control" id="username" name="uid" value="Paul" placeholder="uid">
											</div>
										</div>
										<div class="form-group">
											<label for="cpass" class="control-label col-xs-4">Password:</label>

											<div class="col-xs-8">
												<input type="password"
													   class="form-control" id="password" name="cpass" value="Paul">
											</div>
										</div>
										<input name="serverUrl" type="hidden" value="decisioncenter"/>
										<input name="dataSource" type="hidden" value="jdbc/ilogDataSource"/>
										<% if (errorMessage != null) { %>
											<div class="error"><p id="errorAlert" role="alert"><%=errorMessage%></p></div>
										<% } %>
										<div style="text-align: right">
											<button type="submit" id="okButton" class="btn btn-primary">
												<span class="glyphicon glyphicon-ok"></span>
												<span></span>
												<span>OK</span>
											</button>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>
				</form>
</div>
</body>

</html>