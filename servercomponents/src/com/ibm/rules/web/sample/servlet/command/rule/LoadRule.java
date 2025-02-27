/*
* Licensed Materials - Property of IBM
* 5725-B69 5655-Y17 5724-Y00 5724-Y17 5655-V84
* Copyright IBM Corp. 1987, 2023. All Rights Reserved.
*
* Note to U.S. Government Users Restricted Rights: 
* Use, duplication or disclosure restricted by GSA ADP Schedule 
* Contract with IBM Corp.
*/
package com.ibm.rules.web.sample.servlet.command.rule;

import ilog.rules.teamserver.brm.IlrBusinessRule;
import ilog.rules.teamserver.model.IlrSession;


import java.io.IOException;
import java.text.MessageFormat;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.ibm.json.java.JSONObject;
import com.ibm.rules.web.sample.servlet.AppServlet;
import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.JSONUtils;
import com.ibm.rules.web.sample.utils.RTSHelper;
import com.ibm.rules.web.sample.utils.ValueEditorUtil;

public class LoadRule extends Command {

    private static final Logger logger = Logger.getLogger(LoadRule.class.getName());

    private static final String RULENAME_PARAM = "ruleName";

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.log(Level.INFO, "Executing LoadRule...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);
            String lockedRule = (String) httpSession.getAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME);
            String ruleName = req.getParameter(RULENAME_PARAM);
            String ruleDefinition = "";

            IlrBusinessRule rule = (IlrBusinessRule) RTSHelper.getRule(rtsSession, ruleName);
            if (!RTSHelper.isElementBusy(rtsSession, rule)) {
                if (ruleName != null) {
                    ruleDefinition = rule.getDefinition().getBody();
                    if (lockedRule != null && !lockedRule.equals(ruleName)) {
                        try {
                            RTSHelper.unlockElement(rtsSession, (IlrBusinessRule) RTSHelper.getRule(rtsSession, lockedRule));
                        } catch (Exception e) {
                            logger.log(Level.WARNING, e.getMessage(), e);
                        }
                    }
                    httpSession.removeAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME);
                    RTSHelper.lockElement(rtsSession, (IlrBusinessRule) RTSHelper.getRule(rtsSession, ruleName));
                    httpSession.setAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME, ruleName);
                }
            } else {
                throw new Exception("Action Rule " + ruleName + "cannot be loaded, it is locked.");
            }

            res = new JSONObject();
            res.put("data", ruleDefinition);
            res.put("valueEditors", ValueEditorUtil.getValueEditorIncludes(rtsSession));

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while loading rule content ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = JSONUtils.newError(message);
        }
        res.serialize(resp.getWriter());
    }

    
	


}