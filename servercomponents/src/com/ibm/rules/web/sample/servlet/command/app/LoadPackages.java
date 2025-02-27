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
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.ibm.rules.web.sample.utils.JSONUtils.newError;
import static com.ibm.rules.web.sample.utils.JSONUtils.newObject;

/**
 * Load package list of the current project
 */
public class LoadPackages extends Command {

    private static final Logger logger = Logger.getLogger(LoadPackages.class.getName());

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.info("Executing Load Packages...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            IlrDefaultSearchCriteria criteria = new IlrDefaultSearchCriteria(null, Collections.EMPTY_LIST, Collections.EMPTY_LIST, "Find all rule packages", IlrModelConstants.SCOPE_PROJECT, null, true);
            List<IlrElementSummary> summaries = rtsSession.findElements(criteria, IlrModelConstants.ELEMENT_SUMMARY);

            JSONArray array = new JSONArray();
            if (summaries.size() == 0) {
                logger.info("No rule packages returned by the query");
            } else {
                logger.info(summaries.size() + " packages found");
            }
            for (IlrElementSummary summary : summaries) {
                String packageName = summary.getName();
                JSONObject value = newObject("name", packageName, "value", packageName);
                array.add(value);
            }

            res = new JSONObject();
            res.put("identifier", "name");
            res.put("items", array);

            logger.info("LoadPackages result" + res.toString());

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while loading packages list ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = newError(message);
        }

        res.serialize(resp.getWriter());
    }

}