/*
* Licensed Materials - Property of IBM
* 5725-B69 5655-Y17 5724-Y00 5724-Y17 5655-V84
* Copyright IBM Corp. 1987, 2023. All Rights Reserved.
*
* Note to U.S. Government Users Restricted Rights: 
* Use, duplication or disclosure restricted by GSA ADP Schedule 
* Contract with IBM Corp.
*/
package com.ibm.rules.web.sample.servlet.command.app;

import com.ibm.rules.web.sample.servlet.AppServlet;
import com.ibm.rules.web.sample.servlet.DecisionTableEditorServlet;
import com.ibm.rules.web.sample.servlet.RuleEditorServlet;
import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import ilog.rules.teamserver.brm.IlrBaseline;
import ilog.rules.teamserver.brm.IlrRuleProject;
import ilog.rules.teamserver.model.IlrObjectNotFoundException;
import ilog.rules.teamserver.model.IlrSession;
import ilog.rules.teamserver.model.IlrSessionHelper;
import ilog.rules.teamserver.model.permissions.IlrPermissionException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ChangeCurrentProject extends Command {

    private static final Logger logger = Logger.getLogger(ChangeCurrentProject.class.getName());

    private static final String PROJECTNAME_PARAM = "project";

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        logger.info("Executing ChangeCurrentProject...");

        try {
            HttpSession httpSession = req.getSession();
            String projectName = req.getParameter(PROJECTNAME_PARAM);
            ConnectionBean connection = ConnectionBean.getInstance(httpSession);
            connection.setProject(projectName);
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            logger.info("Loading project " + projectName);

            IlrRuleProject ruleProject = IlrSessionHelper.getProjectNamed(rtsSession, projectName);
            IlrBaseline currentBaseline = IlrSessionHelper.getCurrentBaseline(rtsSession, ruleProject);
            rtsSession.setWorkingBaseline(currentBaseline);
            rtsSession.clearAllLocks();
            httpSession.removeAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME);
            httpSession.removeAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME);

            RuleEditorServlet.clearEnvironment(httpSession);
            DecisionTableEditorServlet.clearCache(httpSession);

            logger.info("new selected project is " + projectName);
        } catch (IlrObjectNotFoundException | IlrPermissionException e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
        }
    }

}