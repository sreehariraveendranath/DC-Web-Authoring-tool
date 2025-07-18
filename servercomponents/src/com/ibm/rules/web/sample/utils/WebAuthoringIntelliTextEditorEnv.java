package com.ibm.rules.web.sample.utils;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.ibm.bdsl.web.editor.DefaultIntelliTextEditorEnvironment;

import ilog.rules.brl.brldf.IlrBRLDefinition;
import ilog.rules.brl.brldf.IlrBRLVariableProvider;
import ilog.rules.brl.parsing.IlrBRLParserService;
import ilog.rules.teamserver.model.IlrElementPropertyUtil;
import ilog.rules.teamserver.model.IlrObjectNotFoundException;
import ilog.rules.teamserver.model.IlrSessionEx;
import ilog.rules.teamserver.model.IlrSessionHelperEx;
import ilog.rules.teamserver.model.impl.IlrSessionLocator;
import ilog.rules.vocabulary.model.IlrCategoryManager;

public class WebAuthoringIntelliTextEditorEnv extends DefaultIntelliTextEditorEnvironment {

	public WebAuthoringIntelliTextEditorEnv(IlrBRLParserService parser, IlrBRLVariableProvider variableProvider,
			IlrBRLDefinition definition, String rootAxiom) {
		super(parser, variableProvider, definition, rootAxiom);
		// TODO Auto-generated constructor stub
	}
	
	 private transient Set categoryFilter;

	   public void setCategoryFilter(Set categories) throws IlrObjectNotFoundException {
		   Object translatedValue;
		   /* 69 */     IlrSessionEx session = (IlrSessionEx)IlrSessionLocator.getCurrentSession();
		   /* 70 */     List<String> domain = IlrSessionHelperEx.getProjectCategories(session);
		   /* 71 */     Set values = new HashSet(categories.size());
		   /* 72 */     for (Iterator localIterator1 = categories.iterator(); localIterator1.hasNext();) { translatedValue = localIterator1.next();
		   /* 73 */       for (String domainValue : domain)
		   /* 74 */         if (translatedValue.equals(IlrElementPropertyUtil.getDomainValueLabel(session, domainValue))) {
		   /* 75 */           values.add(domainValue);
		   /* 76 */           break;
		   /*    */         }
		   /*    */     }
		   /*    */    
		   /* 80 */     this.categoryFilter = values;
		   /*    */   }
	   
	   @Override
	    public Set getCategoryFilter() {
	    	
	    	if (categoryFilter == null || categoryFilter.size() == 0) {
				return IlrCategoryManager.getDefaultCategorySet();
			}
	    	return categoryFilter;
	    }

}
