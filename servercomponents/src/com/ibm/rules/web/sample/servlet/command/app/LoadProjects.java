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
import ilog.rules.teamserver.brm.IlrRuleProject;
import ilog.rules.teamserver.model.IlrSession;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static com.ibm.rules.web.sample.utils.JSONUtils.newError;
import static com.ibm.rules.web.sample.utils.JSONUtils.newObject;

/**
 * Load the project list in decision center
 */
public class LoadProjects extends Command {

    private static final Logger logger = Logger.getLogger(LoadProjects.class.getName());

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.info("Executing LoadProjects...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);
            List<IlrRuleProject> projects = rtsSession.getAccessibleProjects();
            Iterator<IlrRuleProject> itProjects = projects.iterator();
            JSONArray array = new JSONArray();
            String selected = null;
            while (itProjects.hasNext()) {
                IlrRuleProject currentProject = itProjects.next();
                JSONObject value;
                String projectName = currentProject.getName();
                if (projectName.equals("Loan Validation Scoring")) {
                    value = newObject("name", projectName, "value", projectName, "selected", true);
                    selected = projectName;
                } else {
                    value = newObject("name", projectName, "value", projectName);
                }
                array.add(value);
            }

            res = new JSONObject();
            res.put("identifier", "name");
            if (selected != null) {
                res.put("selected", selected);
            }
            res.put("items", array);

            logger.info("LoadProjects result" + res.toString());

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while loading projects list ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = newError(message);
        }

        res.serialize(resp.getWriter());
    }

}