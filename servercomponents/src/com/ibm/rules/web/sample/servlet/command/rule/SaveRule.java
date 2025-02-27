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
import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.JSONUtils;
import com.ibm.rules.web.sample.utils.RTSHelper;
import ilog.rules.teamserver.brm.IlrActionRule;
import ilog.rules.teamserver.brm.IlrBranch;
import ilog.rules.teamserver.brm.IlrDefinition;
import ilog.rules.teamserver.model.*;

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
final public class SaveRule extends Command {

    private static final Logger logger = Logger.getLogger(SaveRule.class.getName());

    private static final String RULENAME_PARAM = "ruleName";
    private static final String RULECONTENT_PARAM = "ruleContent";

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.info("Executing Save Rule Command...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            String ruleName = req.getParameter(RULENAME_PARAM);
            String ruleContent = req.getParameter(RULECONTENT_PARAM);

            // Save the new content

            // Retrieve the rule
            IlrActionRule rule = (IlrActionRule) RTSHelper.getRule(rtsSession, ruleName);

            rtsSession.checkPermissionUpdate(rule, "definition");

            // Get the rule details
            IlrElementDetails ruleDetails = rtsSession.getElementDetailsForThisHandle(rule);
            // Prepare the commit wrapper
            IlrCommitableObject cObj = new IlrCommitableObject(rule);
            cObj.setRootDetails(ruleDetails);
            // Modify the definition
            IlrDefinition definition = rule.getDefinition();
            RTSHelper.setDefinition(rtsSession, cObj, definition, ruleContent);

            // Persist in the database
            IlrBranch current = (IlrBranch) rtsSession.getWorkingBaseline();
            rtsSession.commit(current, cObj);

            res = new JSONObject();
            res.put("saved", ruleName);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while saving rule ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = JSONUtils.newError(message);
        }

        res.serialize(resp.getWriter());
    }

}