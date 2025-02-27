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

import com.ibm.json.java.JSONObject;
import com.ibm.rules.web.sample.servlet.AppServlet;
import com.ibm.rules.web.sample.servlet.DecisionTableEditorServlet;
import com.ibm.rules.web.sample.servlet.RuleEditorServlet;
import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.RTSHelper;
import ilog.rules.teamserver.brm.IlrBusinessRule;
import ilog.rules.teamserver.model.IlrSession;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Logger;

public class Logout extends Command {

    private static final Logger logger = Logger.getLogger(Logout.class.getName());

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.info("Logging out...");
        HttpSession httpSession = req.getSession();
        IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

        String lockedRule = (String) httpSession.getAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME);
        String lockedDT = (String) httpSession.getAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME);

        if (lockedRule != null) {
            try {
                RTSHelper.unlockElement(rtsSession, (IlrBusinessRule) RTSHelper.getRule(rtsSession, lockedRule));
            } catch (Exception e) {
                logger.warning(e.getLocalizedMessage());
            }
            httpSession.removeAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME);
        }

        if (lockedDT != null) {
            try {
                RTSHelper.unlockElement(rtsSession, (IlrBusinessRule) RTSHelper.getRule(rtsSession, lockedDT));
            } catch (Exception e) {
                logger.warning(e.getLocalizedMessage());
            }
            httpSession.removeAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME);
        }

        RuleEditorServlet.clearEnvironment(httpSession);
        DecisionTableEditorServlet.clearCache(httpSession);
        ConnectionBean.clear(httpSession);

        JSONObject res = new JSONObject();
        res.put("ready", "true");
        res.serialize(resp.getWriter());
    }

}