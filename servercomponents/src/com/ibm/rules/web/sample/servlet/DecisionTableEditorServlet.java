/*
* Licensed Materials - Property of IBM
* 5725-B69 5655-Y17 5724-Y00 5724-Y17 5655-V84
* Copyright IBM Corp. 1987, 2021. All Rights Reserved.
*
* Note to U.S. Government Users Restricted Rights:
* Use, duplication or disclosure restricted by GSA ADP Schedule
* Contract with IBM Corp.
*/
package com.ibm.rules.web.sample.servlet;

import ilog.rules.brl.bal60.IlrBAL;
import ilog.rules.brl.brldf.IlrBRLVariableProvider;
import ilog.rules.brl.parsing.IlrBRLParserManager;
import ilog.rules.teamserver.brm.IlrBusinessRule;
import ilog.rules.teamserver.brm.IlrDecisionTable;
import ilog.rules.teamserver.brm.IlrDefinition;
import ilog.rules.teamserver.model.IlrSession;
import ilog.rules.vocabulary.model.IlrVocabularyManager;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import com.ibm.bdsl.web.dtx.DecisionTableEditorEnvironment;
import com.ibm.bdsl.web.dtx.DecisionTableHandle;
import com.ibm.bdsl.web.editor.DefaultIntelliTextEditorEnvironment;
import com.ibm.bdsl.web.editor.IntelliTextEditorEnvironment;
import com.ibm.rules.web.sample.utils.ConnectionBean;
import com.ibm.rules.web.sample.utils.RTSHelper;

public class DecisionTableEditorServlet extends com.ibm.bdsl.web.dtx.DecisionTableEditorServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private static Logger logger = Logger.getLogger(DecisionTableEditorServlet.class.getName());

    public static final String CACHE_ATTRIBUTE_NAME = "decisionTableEditorCache";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final String DTNAME_PARAM = "dtName";
    private static final String DTUUID_PARAM ="uuid";
    private static final String DTORG_NAME_PARAM ="nameValue";
    
    public static final String ENV_ATTRIBUTE_NAME = "intellitextEditorEnvironment";


    @Override
    protected DecisionTableEditorEnvironment createEnvironment(HttpServletRequest request) {
    	HttpSession session = request.getSession();
    	String dtName = request.getParameter(DTNAME_PARAM);
    	String uuid = request.getParameter(DTUUID_PARAM);
    	String orgName = request.getParameter(DTORG_NAME_PARAM);
    	
        try {
            IlrSession rtsSession = ConnectionBean.getRTSSession(session);
            Locale locale = rtsSession.getUserLocale();
            String lockedDT = (String) session.getAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME);
            
            String dtDefinition = null;
            if (dtName != null) {
            	
               IlrDecisionTable dt = RTSHelper.getDecisionTable(rtsSession, dtName);
            	 //IlrDecisionTable dt = RTSHelper.getDecisionTable(rtsSession, orgName, uuid);
                if (!RTSHelper.isElementBusy(rtsSession, dt)) {
                    // Retrieve the definition
                    IlrDefinition definition = dt.getDefinition();
                    dtDefinition = definition.getBody();
                    if (lockedDT != null && !lockedDT.equals(dtName)) {
                        try {
                            RTSHelper.unlockElement(rtsSession, (IlrBusinessRule) RTSHelper.getRule(rtsSession, lockedDT));
                        } catch (Exception e) {
                            logger.log(Level.WARNING, e.getMessage(), e);
                        }
                    }
                    RTSHelper.lockElement(rtsSession, dt);
                    session.setAttribute(AppServlet.LOCKED_DT_ATTRIBUTE_NAME, dtName);
                    
                    IntelliTextEditorEnvironment env = (IntelliTextEditorEnvironment) session.getAttribute(ENV_ATTRIBUTE_NAME);
                    if (env == null) {
                    IlrBRLVariableProvider variableProvider = rtsSession.getWorkingVariableProvider();
                    IlrVocabularyManager vocabularyManager = rtsSession.getWorkingVocabulary();
                    IlrBRLParserManager parserManager = new IlrBRLParserManager(vocabularyManager);
                    env = new DefaultIntelliTextEditorEnvironment(parserManager, variableProvider, IlrBAL.getDefinition(locale), IlrBAL.RULE_AXIOM);
                    }
                    session.setAttribute(ENV_ATTRIBUTE_NAME, env);
                } else {
                	throw new RuntimeException("Decision table " + dtName + "cannot be loaded, it is locked.");
                }
            }

            // if def is null then create empty model
            InputStream dtaStream = dtDefinition == null ?
                    createEmptyDta() :
                    new ByteArrayInputStream(dtDefinition.getBytes(StandardCharsets.UTF_8));

            IlrBRLVariableProvider variableProvider = rtsSession.getWorkingVariableProvider();
            IlrVocabularyManager vocabularyManager = rtsSession.getWorkingVocabulary();
            IlrBRLParserManager parserManager = new IlrBRLParserManager(vocabularyManager);

            return new DecisionTableEditorEnvironment(
                    variableProvider,
                    parserManager,
                    dtaStream,
                    EXECUTOR,
                    true,
                    true,
                    locale);

        } catch (Exception e) {
        	throw new RuntimeException(e);
        }
        
        
    }

    @Override
    protected void addHandleToCache(String key, DecisionTableHandle handle, HttpServletRequest request) {
        getCache(request.getSession()).put(key, handle);
    }

    @Override
    protected DecisionTableHandle getHandleFromCache(String key, HttpServletRequest request) {
        return getCache(request.getSession()).get(key);
    }

    @Override
    protected DecisionTableHandle removeHandleFromCache(String key, HttpServletRequest request) {
        return getCache(request.getSession()).remove(key);
    }

    private static Map<String, DecisionTableHandle> getCache(HttpSession session) {
        Map<String, DecisionTableHandle> cache;
        Object o = session.getAttribute(CACHE_ATTRIBUTE_NAME);
        if (o == null) {
            cache = new ConcurrentHashMap<>();
            session.setAttribute(CACHE_ATTRIBUTE_NAME, cache);
        } else {
            cache = (Map<String, DecisionTableHandle>) o;
        }
        return cache;
    }

    public static String getDecisionTableBody(String key, HttpSession session) {
        DecisionTableHandle handle = getCache(session).get(key);
        StringWriter writer = new StringWriter();
        handle.writeDta(writer);
        return writer.toString();
    }

    public static void clearCache(HttpSession session) {
        getCache(session).clear();
    }

}