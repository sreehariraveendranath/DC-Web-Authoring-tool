/*
* Licensed Materials - Property of IBM
* 5725-B69 5655-Y17 5724-Y00 5724-Y17 5655-V84
* Copyright IBM Corp. 1987, 2023. All Rights Reserved.
*
* Note to U.S. Government Users Restricted Rights: 
* Use, duplication or disclosure restricted by GSA ADP Schedule 
* Contract with IBM Corp.
*/
package com.ibm.rules.web.sample.servlet.command.dt;

import ilog.rules.teamserver.brm.IlrDecisionTable;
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

/**
 * Remove a Decision Table from the decision center repository
 */
final public class DeleteDT extends Command {

    private static final Logger logger = Logger.getLogger(DeleteDT.class.getName());

    private static final String DTNAME_PARAM = "dtName";

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.info("Entering delete DT...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            String lockedDT = (String) httpSession.getAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME);

            String dtName = req.getParameter(DTNAME_PARAM);
            IlrDecisionTable dt = RTSHelper.getDecisionTable(rtsSession, dtName);
            if (dtName.equals(lockedDT)) {
                rtsSession.deleteElement(dt);
                httpSession.removeAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME);
            } else {
                // Should not happen
                throw new Exception(dtName + " cannot be removed, it is locked");
            }

            res = new JSONObject();
            res.put("removed", dtName);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while deleting decision table model ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = JSONUtils.newError(message);
        }

        res.serialize(resp.getWriter());
    }

}