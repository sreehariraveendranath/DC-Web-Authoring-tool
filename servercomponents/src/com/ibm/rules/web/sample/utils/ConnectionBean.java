/*
* Licensed Materials - Property of IBM
* 5725-B69 5655-Y17 5724-Y00 5724-Y17 5655-V84
* Copyright IBM Corp. 1987, 2023. All Rights Reserved.
*
* Note to U.S. Government Users Restricted Rights: 
* Use, duplication or disclosure restricted by GSA ADP Schedule 
* Contract with IBM Corp.
*/
package com.ibm.rules.web.sample.utils;

import ilog.rules.teamserver.brm.IlrBaseline;
import ilog.rules.teamserver.brm.IlrRuleProject;
import ilog.rules.teamserver.client.IlrRemoteSessionFactory;
import ilog.rules.teamserver.model.*;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The bean that held the connection to Decision Center.
 */
public class ConnectionBean {

    private static final Logger logger = Logger.getLogger(ConnectionBean.class.getName());

    private static final String CONNECTIONBEAN_ATTRIBUTE_NAME = "connection";
    private static final Locale DEFAULT_LOCALE = Locale.US;

    private String serverUrl = ""; //$NON-NLS-1$
    private String datasource = "jdbc/ilogDataSource"; //$NON-NLS-1$
    private String login = "rtsAdmin"; //$NON-NLS-1$
    private String password = "rtsAdmin"; //$NON-NLS-1$
    private String project = "Loan Validation Service"; //$NON-NLS-1$

    private IlrSession session;

    /**
     * The list of parsing errors when a rule is parsed.
     */
    private List<String> errors = new ArrayList<>();

    private ConnectionBean() {
    }

    public static ConnectionBean getInstance(HttpSession httpSession) {
        ConnectionBean connectionBean = (ConnectionBean) httpSession.getAttribute(CONNECTIONBEAN_ATTRIBUTE_NAME);
        if (connectionBean == null) {
            connectionBean = new ConnectionBean();
            httpSession.setAttribute(CONNECTIONBEAN_ATTRIBUTE_NAME, connectionBean);
        }
        return connectionBean;
    }

    /**
     * Creates or retrieves a connection to Decision Center.
     *
     * @return A connection to Decision Center.
     */
    public static IlrSession getRTSSession(HttpSession httpSession) {
        return getInstance(httpSession)._getRTSSession(httpSession);
    }

    public static void clear(HttpSession httpSession) {
        ConnectionBean connectionBean = (ConnectionBean) httpSession.getAttribute(CONNECTIONBEAN_ATTRIBUTE_NAME);
        if (connectionBean != null) {
            connectionBean.logout();
            httpSession.removeAttribute(CONNECTIONBEAN_ATTRIBUTE_NAME);
        }
    }

    private IlrSession _getRTSSession(HttpSession httpSession) {
        this.clearErrors();
        if (session == null) {
            try {
                session = createSession(httpSession);
            } catch (Exception e) {
                logger.log(Level.SEVERE, e.getLocalizedMessage(), e);
                this.addErrorMessage(e.getLocalizedMessage());
            }
        }
        return session;
    }

    /**
     * Checks whether the user is signed in.
     *
     * @return True if the user is signed in, and false otherwise.
     */
    public boolean isSignedIn() {
        return session != null;
    }

    /**
     * Creates a connection to Decision Center.
     *
     * @throws IlrApplicationException
     * @throws IlrConnectException
     */
    private IlrSession createSession(HttpSession httpSession) throws IlrApplicationException, IlrConnectException {
        System.out.println("Enter create session ");
        IlrSessionFactory factory = new IlrRemoteSessionFactory();
        factory.connect(getLogin(), getPassword(), getServerUrl(), getDatasource());
        IlrSession session = factory.getSession();
        // This is where the servlet filter expects the session
        httpSession.setAttribute("ilog.rules.teamserver.session", session);
        // To support multiple locale change the code here
        session.setUserLocale(DEFAULT_LOCALE);
        IlrRuleProject ruleProject = IlrSessionHelper.getProjectNamed(session, getProject());
        IlrBaseline currentBaseline = IlrSessionHelper.getCurrentBaseline(session, ruleProject);
        session.setWorkingBaseline(currentBaseline);
        return session;
    }

    /**
     * Signs out of Decision Center.
     *
     */
    public void logout() {
        clearErrors();
        if (session != null) {
            session.close();
        }
        session = null;
    }

    /**
     * Signs in to Decision Center.
     *
     */
    public String login(HttpSession httpSession) {
        if (_getRTSSession(httpSession) != null) {
            return "loginok"; //$NON-NLS-1$
        }
        return null;
    }

    /**
     * Returns the server URL.
     */
    public String getServerUrl() {
        if (serverUrl.equals("")) serverUrl = PermissionHelper.getContext();
        return serverUrl;
    }

    /**
     * Sets the server URL.
     *
     * @param serverUrl The server URL to set.
     */
    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    /**
     * Returns the datasource.
     */
    public String getDatasource() {
        return datasource;
    }

    /**
     * Sets the datasource.
     *
     * @param datasource The datasource to set.
     */
    public void setDatasource(String datasource) {
        this.datasource = datasource;
    }

    /**
     * Returns the sign-in name.
     */
    public String getLogin() {
        return login;
    }

    /**
     * Sets the sign-in name.
     *
     * @param login The sign-in name to set.
     */
    public void setLogin(String login) {
        this.login = login;
    }

    /**
     * Returns the password.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password.
     *
     * @param password The password to set.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the project.
     */
    public String getProject() {
        return project;
    }

    /**
     * Sets the project.
     *
     * @param project The project to set.
     */
    public void setProject(String project) {
        this.project = project;
    }

    /**
     * Returns the Decision Center session.
     */
    public IlrSession getSession() {
        return session;
    }

    /**
     * Clears the logged errors.
     */
    protected void clearErrors () {
        errors.clear();
    }

    /**
     * Returns the errors.
     */
    public List<String> getErrors() {
        return errors;
    }

    /**
     * Sets the errors.
     *
     * @param errors The errors to set.
     */
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }

    /**
     * Returns true if there are somes errors.
     */
    public boolean getHasErrors () {
        return errors.size() > 0;
    }

    /**
     * Adds an error message to the errors list.
     *
     * @param msg The error message.
     */
    public void addErrorMessage (String msg) {
        if (!errors.contains(msg)) {
            errors.add(msg);
        }
    }

}
