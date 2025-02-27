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

import ilog.rules.teamserver.brm.IlrBranch;
import ilog.rules.teamserver.brm.IlrBrmPackage;
import ilog.rules.teamserver.brm.IlrDecisionTable;
import ilog.rules.teamserver.brm.IlrDefinition;
import ilog.rules.teamserver.model.IlrCommitableObject;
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
import com.ibm.rules.web.sample.servlet.DecisionTableEditorServlet;
import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.JSONUtils;
import com.ibm.rules.web.sample.utils.RTSHelper;

/**
 * Save a Decision Table to current decision center repository
 */
public class SaveDT extends Command {

    private static final Logger logger = Logger.getLogger(SaveDT.class.getName());

    private static final String DTNAME_PARAM = "dtName";
    private static final String DTUUID_PARAM = "dtUuid";

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            String dtName = req.getParameter(DTNAME_PARAM);
            String uuid = req.getParameter(DTUUID_PARAM);

            // Load Element
            IlrDecisionTable dt = RTSHelper.getDecisionTable(rtsSession, dtName);
            rtsSession.checkPermissionUpdate(dt, "definition");

            String content = DecisionTableEditorServlet.getDecisionTableBody(uuid, httpSession);

            // Modify an aggregated element and commit
            IlrBrmPackage metaModel = rtsSession.getBrmPackage();
            IlrDefinition definition = dt.getDefinition();
            definition.setRawValue(metaModel.getDefinition_Body(), content);
            IlrCommitableObject co = new IlrCommitableObject(dt);
            co.addModifiedElement(metaModel.getRuleArtifact_Definition(), definition);
            IlrBranch current = (IlrBranch) rtsSession.getWorkingBaseline();
            rtsSession.commit(current, co);

            res = new JSONObject();
            res.put("saved", dtName);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while saving decision table model ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = JSONUtils.newError(message);
        }

        res.serialize(resp.getWriter());
    }

}