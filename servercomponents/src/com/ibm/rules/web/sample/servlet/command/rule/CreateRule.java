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
import com.ibm.rules.web.sample.utils.RTSHelper;
import ilog.rules.teamserver.brm.IlrBrmPackage;
import ilog.rules.teamserver.brm.IlrBusinessRule;
import ilog.rules.teamserver.brm.IlrRulePackage;
import ilog.rules.teamserver.model.IlrDefaultSearchCriteria;
import ilog.rules.teamserver.model.IlrModelConstants;
import ilog.rules.teamserver.model.IlrSession;
import ilog.rules.teamserver.model.IlrSessionHelper;
import org.eclipse.emf.ecore.EAttribute;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.ibm.rules.web.sample.utils.JSONUtils.newError;
import static com.ibm.rules.web.sample.utils.RTSHelper.getRule;

public class CreateRule extends Command {

    private static final Logger logger = Logger.getLogger(CreateRule.class.getName());

    private static final String RULENAME_PARAM = "ruleName";
    private static final String RULEPACKAGENAME_PARAM = "packageName";

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.log(Level.INFO, "Executing CreateRule...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            String lockedRule = (String) httpSession.getAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME);
            if (lockedRule != null) {
                RTSHelper.unlockElement(rtsSession, (IlrBusinessRule) getRule(rtsSession, lockedRule));
            }

            String ruleName = req.getParameter(RULENAME_PARAM);
            String packageName = req.getParameter(RULEPACKAGENAME_PARAM);

            IlrBrmPackage brm = rtsSession.getBrmPackage();
            // Set the features to filter.
            List<EAttribute> features = new ArrayList<EAttribute>();
            // Here the filter is only based on the name
            features.add(brm.getModelElement_Name());
            // Set the values of the features
            List<String> values = new ArrayList<String>();
            // Here the name must be equal to the one passed in the parameter
            values.add(packageName);

            // The search applies only on packages objects
            IlrDefaultSearchCriteria searchCriteria = new IlrDefaultSearchCriteria(brm.getRulePackage(), features, values, null, IlrModelConstants.SCOPE_PROJECT, null, true);

            // Execute the search
            @SuppressWarnings("rawtypes") List list = rtsSession.findElements(searchCriteria);
            // Retrieve the first element
            IlrRulePackage rulePackage;
            if (list.size() > 0) {
                rulePackage = (IlrRulePackage) list.get(0);
            } else {
                rulePackage = null;
            }
            IlrSessionHelper.createActionRule(rtsSession, rulePackage, ruleName, "");

            RTSHelper.lockElement(rtsSession, (IlrBusinessRule) getRule(rtsSession, ruleName));
            req.getSession().setAttribute(AppServlet.LOCKED_RULE_ATTRIBUTE_NAME, ruleName);

            res = new JSONObject();
            res.put("created", ruleName);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while creating rule ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = newError(message);
        }
        res.serialize(resp.getWriter());
    }

}