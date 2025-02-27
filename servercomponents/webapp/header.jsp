<%--
 * Licensed Materials - Property of IBM                           
 * 5725-B69 5655-Y17                                              
 * Copyright IBM Corp. 2013, 2020. All Rights Reserved            
 * US Government Users Restricted Rights - Use, duplication or    
 * disclosure restricted by GSA ADP Schedule Contract with        
 * IBM Corp.                                                      
--%>

<%@page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@page import="com.ibm.rules.web.sample.utils.ConnectionBean" %>

<%
    String slocale = request.getParameter("locale");
    if (slocale != null) {
        // convert to rfc3066 (ex: en-us instead of en_US)
        slocale = slocale.toLowerCase();
        slocale = slocale.replace('_', '-');
    } else {
        slocale = "en";
    }
    session = request.getSession();
    if (session != null && !session.isNew()) {
        ConnectionBean cb = ConnectionBean.getInstance(session);
        if (!cb.isSignedIn()) {
            String ds = request.getParameter("dataSource");
            String uid = request.getParameter("uid");
            String cpass = request.getParameter("cpass");
            String srv = request.getParameter("serverUrl");
            String host = request.getServerName();
            int port = request.getServerPort();
            if (ds != null && uid != null && cpass != null && srv != null) {
                /*
				 * The line below forces the use of a particular DecisionServer
				 * instance. If this is ommitted (default), the server details
				 * will be looked up from the was.properties file on the server
				 *
				 * See Also:
				 * com.ibm.rules.web.sample.utils.ConnectionBean#getServerUrl()
				 * com.ibm.rules.web.sample.utils.PermissionHelper#getContext()
				 */
                // cb.setServerUrl("http://" + host + ":" + port + "/" + srv);
                cb.setDatasource(ds);
                cb.setLogin(uid);
                cb.setPassword(cpass);
                // default project
                cb.setProject("Loan Validation Scoring");
                boolean connectionOk;
                try {
                    connectionOk = cb.login(session).equals("loginok");
                } catch (Exception e) {
                    connectionOk = false;
                }
                if (connectionOk) {
                    session.removeAttribute("failedLogin");
                } else {
                    session.setAttribute("failedLogin", Boolean.TRUE);
                    response.sendRedirect("login.jsp");
                }
            } else {
                session.setAttribute("failedLogin", Boolean.TRUE);
                response.sendRedirect("login.jsp");
            }
        }
    } else {
        response.sendRedirect("login.jsp");
    }
%>

<script type="text/javascript">
var contextPath = "${pageContext.request.contextPath}";
</script>
