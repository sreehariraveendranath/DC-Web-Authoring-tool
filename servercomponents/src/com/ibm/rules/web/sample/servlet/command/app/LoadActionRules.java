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

import com.ibm.json.java.JSONArray;
import com.ibm.json.java.JSONObject;
import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.JSONUtils;
import ilog.rules.teamserver.model.IlrDefaultSearchCriteria;
import ilog.rules.teamserver.model.IlrElementSummary;
import ilog.rules.teamserver.model.IlrModelConstants;
import ilog.rules.teamserver.model.IlrSession;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Load the action Rule List of the current project
 */
public class LoadActionRules extends Command {

    private static final Logger logger = Logger.getLogger(LoadActionRules.class.getName());

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.info("Executing Load Action Rules...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            IlrDefaultSearchCriteria criteria = new IlrDefaultSearchCriteria("Find all Action Rules");
            criteria.setScope(IlrModelConstants.SCOPE_PROJECT);
            List<IlrElementSummary> summaries = rtsSession.findElements(criteria, IlrModelConstants.ELEMENT_SUMMARY);

            JSONArray array = new JSONArray();
            for (IlrElementSummary summary : summaries) {
                String ruleName = summary.getName();
                String name = ruleName;
                int j = 0;
                // if the name already present in the list change the name of the current
                while (JSONUtils.alreadyExists(name, array)) {
                    name = name + j++;
                }
                JSONObject value = JSONUtils.newObject("name", name, "value", ruleName);
                array.add(value);
            }
            res = new JSONObject();
            res.put("identifier", "name");
            res.put("items", array);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while loading Action Rule list ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = JSONUtils.newError(message);
        }

        res.serialize(resp.getWriter());
    }

}