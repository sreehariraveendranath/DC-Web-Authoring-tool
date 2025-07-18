/*
* Licensed Materials - Property of IBM
* 5725-B69 5655-Y17 5724-Y00 5724-Y17 5655-V84
* Copyright IBM Corp. 1987, 2023. All Rights Reserved.
*
* Note to U.S. Government Users Restricted Rights: 
* Use, duplication or disclosure restricted by GSA ADP Schedule 
* Contract with IBM Corp.
*/
package com.ibm.rules.web.sample.servlet;

import com.ibm.bdsl.web.editor.IntelliTextEditorEnvironment;
import com.ibm.bdsl.web.editor.IntelliTextEditorServlet;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.RTSHelper;
import com.ibm.rules.web.sample.utils.WebAuthoringIntelliTextEditorEnv;

import ilog.rules.brl.bal60.IlrBAL;
import ilog.rules.brl.brldf.IlrBRLVariableProvider;
import ilog.rules.brl.parsing.IlrBRLParserManager;
import ilog.rules.teamserver.brm.IlrBusinessRule;
import ilog.rules.teamserver.model.IlrObjectNotFoundException;
import ilog.rules.teamserver.model.IlrSession;
import ilog.rules.teamserver.model.permissions.IlrRoleRestrictedPermissionException;
import ilog.rules.vocabulary.model.IlrVocabularyManager;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import java.util.Locale;

/**
 * This class extends the default IntelliText servlet to instantiate a dedicated BRL Parser that gives access to
 * a user-defined vocabulary.
 * The getEnvironment() abstract method should be implemented to return a dedicated IntelliTextEnvironment associated
 * to this parser.
 */
public class RuleEditorServlet extends IntelliTextEditorServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public static final String ENV_ATTRIBUTE_NAME = "intellitextEditorEnvironment";
	public static final String CUSTOM_PARAM_INDEX = "0";

    @Override
    protected IntelliTextEditorEnvironment getEnvironment(HttpServletRequest req) {
        HttpSession session = req.getSession();
        IntelliTextEditorEnvironment env = (IntelliTextEditorEnvironment) session.getAttribute(ENV_ATTRIBUTE_NAME);
		 String ruleName = req.getParameter(CUSTOM_PARAM_INDEX);
		 
		 try {
			 IlrSession rtsSession = ConnectionBean.getRTSSession(session);
	           
				IlrBusinessRule rule = (IlrBusinessRule) RTSHelper.getRule(rtsSession, ruleName);
        if (env == null) {
        	
            Locale locale = rtsSession.getUserLocale();
            IlrBRLVariableProvider variableProvider = rtsSession.getWorkingVariableProvider();
            IlrVocabularyManager vocabularyManager = rtsSession.getWorkingVocabulary();
            IlrBRLParserManager parserManager = new IlrBRLParserManager(vocabularyManager);
            env = new WebAuthoringIntelliTextEditorEnv(parserManager, variableProvider, IlrBAL.getDefinition(locale), IlrBAL.RULE_AXIOM);
           
        }  
        ((WebAuthoringIntelliTextEditorEnv) env).setCategoryFilter(rule.getCategoryFilter());
        session.setAttribute(ENV_ATTRIBUTE_NAME, env);
		 } catch (IlrRoleRestrictedPermissionException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (IlrObjectNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        return env;
    }

    public static void clearEnvironment(HttpSession session) {
        session.removeAttribute(ENV_ATTRIBUTE_NAME);
    }

}
