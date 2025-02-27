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

import com.ibm.json.java.JSONObject;
import com.ibm.rules.web.sample.servlet.AppServlet;
import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.JSONUtils;
import com.ibm.rules.web.sample.utils.RTSHelper;
import ilog.rules.teamserver.model.IlrSession;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Create an empty decision table.
 */
final public class DeleteRule extends Command {

    private static final Logger logger = Logger.getLogger(DeleteRule.class.getName());

    private static final String RULENAME_PARAM = "ruleName";

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.info("Executing delete Rule...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);
            String lockedRule = (String) httpSession.getAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME);
            String ruleName = req.getParameter(RULENAME_PARAM);

            if (ruleName.equals(lockedRule)) {
                rtsSession.deleteElement(RTSHelper.getRule(rtsSession, ruleName));
                httpSession.removeAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME);
            } else {
                // Should not happen
                throw new Exception(ruleName + " cannot be removed, it is locked");
            }

            res = new JSONObject();
            res.put("removed", ruleName);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while deleting rule ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = JSONUtils.newError(message);
        }

        res.serialize(resp.getWriter());
    }

}