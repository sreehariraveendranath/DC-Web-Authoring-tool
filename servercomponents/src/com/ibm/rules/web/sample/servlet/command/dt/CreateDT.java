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

import ilog.rules.teamserver.brm.IlrBrmPackage;
import ilog.rules.teamserver.brm.IlrRulePackage;
import ilog.rules.teamserver.model.IlrDefaultSearchCriteria;
import ilog.rules.teamserver.model.IlrModelConstants;
import ilog.rules.teamserver.model.IlrSession;
import ilog.rules.teamserver.model.IlrSessionHelper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.eclipse.emf.ecore.EAttribute;

import com.ibm.json.java.JSONObject;
import com.ibm.rules.web.sample.servlet.AppServlet;
import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.JSONUtils;
import com.ibm.rules.web.sample.utils.RTSHelper;

/**
 * Add a new empty decision table to the decision center model
 */
final public class CreateDT extends Command {

    private static final Logger logger = Logger.getLogger(CreateDT.class.getName());

    private static final String DTNAME_PARAM = "dtName";
    private static final String DTPACKAGE_PARAM = "dtPackage";

    @Override
    public void execute(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.log(Level.INFO, "Executing CreateDT...");
        JSONObject res;

        try {
            HttpSession httpSession = req.getSession();
            String lockedDT = (String) httpSession.getAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME);

            String dtName = req.getParameter(DTNAME_PARAM);
            String packageName = req.getParameter(DTPACKAGE_PARAM);

            IlrSession rtsSession = ConnectionBean.getRTSSession(httpSession);

            IlrBrmPackage brm = rtsSession.getBrmPackage();
            // Set the features to filter.
            List<EAttribute> features = new ArrayList<>();
            // Here the filter is only based on the name
            features.add(brm.getModelElement_Name());
            // Set the values of the features
            List<String> values = new ArrayList<>();
            // Here the name must be equal to the one passed in the parameter
            values.add(packageName);

            // The search applies only on packages objects
            IlrDefaultSearchCriteria searchCriteria = new IlrDefaultSearchCriteria(brm.getRulePackage(), features, values, null, IlrModelConstants.SCOPE_PROJECT, null, true);
            // Execute the search
            List list = rtsSession.findElements(searchCriteria);
            // Retrieve the first element
            IlrRulePackage rulePackage;
            if (list.size() > 0) {
                rulePackage = (IlrRulePackage) list.get(0);
            } else {
                rulePackage = null;
            }

            //Generate a blank DT definition
            String definition = generateEmptyDefinition();

            //Now create the DT in decision Center
            IlrSessionHelper.createRule(rtsSession, brm.getDecisionTable(), rulePackage, dtName, definition);
            if (lockedDT != null) {
                RTSHelper.unlockElement(rtsSession, RTSHelper.getDecisionTable(rtsSession, lockedDT));
            }

            RTSHelper.lockElement(rtsSession, RTSHelper.getDecisionTable(rtsSession, dtName));
            req.getSession().setAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME, dtName);

            res = new JSONObject();
            res.put("created", dtName);

        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            String message = MessageFormat.format("An error occurred while adding new decision table ''{0}'': {1}", e.getClass().getName(), e.getLocalizedMessage());
            res = JSONUtils.newError(message);
        }

        res.serialize(resp.getWriter());
    }

    /**
     * Generates the definition of an empty decision table.
     * @return the definition of an empty decision table.
     * @throws IOException
     */
    private String generateEmptyDefinition() throws IOException {
            return getContentsAsText(new InputStreamReader(CreateDT.class.getClassLoader().getResourceAsStream("com/ibm/rules/web/sample/servlet/command/dt/EmptyDecisionTable.dta"),
                    Charset.forName("UTF-8")));
    }

    /**
     * <p>Reads the contents of a <code>Reader</code> as text and transforms
     * it into a string. Each line is separated by a <code>\n</code>.
     * This method can be used to turn a rule file into a string.</p>
     * Note that this method systematically add a \n to the last line.
     * @param input The reader to read.
     * @return a string separated by <code>\n</code>.
     * @throws IOException
     */
    private String getContentsAsText(Reader input) throws IOException {
        BufferedReader reader = null;
        StringBuffer buffer;
        try {
            reader = new BufferedReader(input);
            buffer = new StringBuffer();
            String line;
            while ((line = reader.readLine()) != null)
            {
                buffer.append(line);
                buffer.append('\n');
            }
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
        return buffer.toString();
    }

}