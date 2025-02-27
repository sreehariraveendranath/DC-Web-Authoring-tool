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
import com.ibm.rules.web.sample.utils.ValueEditorUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.ibm.rules.web.sample.utils.JSONUtils.alreadyExists;
import static com.ibm.rules.web.sample.utils.JSONUtils.newError;
import static com.ibm.rules.web.sample.utils.JSONUtils.newObject;

/**
 * Load the Decision Table list of the current project
 */
public class LoadDTs extends Command {

    private static final Logger logger = Logger.getLogger(LoadDTs.class.getName());

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.info("Executing LoadDTs...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            IlrDefaultSearchCriteria criteria = new IlrDefaultSearchCriteria("Find all decision tables");
            criteria.setScope(IlrModelConstants.SCOPE_PROJECT);
            List<IlrElementSummary> summaries = rtsSession.findElements(criteria, IlrModelConstants.ELEMENT_SUMMARY);

            JSONArray array = new JSONArray();
            for (IlrElementSummary summary : summaries) {
                String dtName = summary.getName();
                String name = dtName;
                int j = 0;
                // if the name already present in the list change the name of the current
                while (alreadyExists(name, array)) {
                    name = name + j++;
                }
                JSONObject value = newObject("name", name, "value", dtName);
                array.add(value);
            }
            res = new JSONObject();
            res.put("identifier", "name");
            res.put("items", array);
			res.put("valueEditors", ValueEditorUtil.getValueEditorIncludes(rtsSession));

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while loading Decision Tables list ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = newError(message);
        }
        res.serialize(resp.getWriter());

    }

}