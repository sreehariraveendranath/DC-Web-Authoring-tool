package com.ibm.rules.web.sample.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.MissingResourceException;
import java.util.Set;
import java.util.logging.Logger;

import com.ibm.json.java.JSONArray;
import com.ibm.json.java.JSONArtifact;
import com.ibm.json.java.JSONObject;

import ilog.rules.teamserver.model.IlrGlobalCache;
import ilog.rules.teamserver.model.IlrSession;
import ilog.rules.teamserver.model.IlrSettings;
import ilog.rules.teamserver.web.components.intelliruleeditor.IlrClientScriptFileValueEditorProvider;
import ilog.rules.teamserver.web.components.intelliruleeditor.IlrClientScriptValueEditorProvider;
import ilog.rules.util.prefs.IlrPreferences;

public class ValueEditorUtil {
	
	private static Logger logger = Logger.getLogger(ValueEditorUtil.class.getPackage().getName());

	 public static JSONArtifact getValueEditorIncludes(IlrSession session) {
		 Set<String> valueEditorKeys =  IlrGlobalCache.getValueEditorKeys(session);
			JSONArray valueEditors = new JSONArray();
			for (String veKey : valueEditorKeys) {
				IlrClientScriptValueEditorProvider scriptProvider = loadValueEditor(veKey, session);
				if (scriptProvider != null) {
					String editorClass = scriptProvider.getClientScriptClassName();
					JSONObject valueEditor = new JSONObject ();
					valueEditor.put("key", veKey);
					valueEditor.put("editorClass", editorClass);
					if (scriptProvider instanceof IlrClientScriptFileValueEditorProvider) {
						String modulePath = ((IlrClientScriptFileValueEditorProvider) scriptProvider).getClientScriptModulePath();
						String moduleName = ((IlrClientScriptFileValueEditorProvider) scriptProvider).getClientScriptModuleName();
						valueEditor.put("moduleName", moduleName);
						valueEditor.put("modulePath", modulePath);
					}
					valueEditors.add(valueEditor);
				}
			}
			return valueEditors;
	    }
	     
	     private static String doGetValueEditors(String key, boolean inSession, IlrSession rtsSession) {
	 		
	 			String valueStr = null;
	 			if (inSession) {
	 				
	 					valueStr = IlrSettings.getGlobalSetting(rtsSession, "decisioncenter.web." + key);
	 				
	 			}
	 			if (valueStr == null) {
	 				valueStr = IlrPreferences.getString("decisioncenter.web." + key);
	 			}
	 			
	 		return valueStr;
	 	}
	     
	     private final static IlrClientScriptValueEditorProvider loadValueEditor(String key, IlrSession rtsSession) {
	 		String editorClassName = null;
	 		try {
	 			editorClassName =doGetValueEditors("core.intelliruleEditor." + key, true, rtsSession);
	 		} catch (MissingResourceException ignore) {
	 		}
	 		if (editorClassName == null) {
	 			logger.warning("Cannot find preference for value editor key: core.intelliruleEditor." + key);
	 			return null;
	 		} else if ("none".equals(editorClassName)) {
	 			return null;
	 		}
	 		try { 
	 			Class<?> editorClass = Class.forName(editorClassName);
	 			Constructor<?> ctor = editorClass.getConstructor();
	 			return (IlrClientScriptValueEditorProvider) ctor.newInstance();
	 		} catch (ClassNotFoundException e) {
	 			logger.severe("Cannot load class " + editorClassName);
	 		} catch (NoSuchMethodException e) {
	 			logger.severe("Cannot find right constructor for class " + editorClassName);
	 		} catch (InstantiationException e) {
	 			logger.severe("Cannot instantiate class " + editorClassName);
	 		} catch (IllegalAccessException e) {
	 			throw new RuntimeException(e);
	 		} catch (InvocationTargetException e) {
	 			throw new RuntimeException(e);
	 		}
	 		return null;
	 	}

}
