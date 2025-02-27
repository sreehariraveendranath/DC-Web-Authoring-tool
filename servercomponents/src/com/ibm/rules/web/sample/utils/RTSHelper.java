/*
* Licensed Materials - Property of IBM
* 5725-B69 5655-Y17 5724-Y00 5724-Y17 5655-V84
* Copyright IBM Corp. 1987, 2023. All Rights Reserved.
*
* Note to U.S. Government Users Restricted Rights: 
* Use, duplication or disclosure restricted by GSA ADP Schedule 
* Contract with IBM Corp.
*/
package com.ibm.rules.web.sample.utils;

import ilog.rules.dt.IlrDTController;
import ilog.rules.teamserver.brm.*;
import ilog.rules.teamserver.model.*;
import ilog.rules.teamserver.model.permissions.IlrPermissionException;
import ilog.rules.teamserver.model.permissions.IlrRoleRestrictedPermissionException;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RTSHelper {

    /**
     * Retrieve a rule using its name.
     *
     * @param session The session
     * @param name    The name of the rule.
     * @return The rule
     * @throws IlrRoleRestrictedPermissionException
     * @throws IlrObjectNotFoundException
     */
    public static IlrRule getRule(IlrSession session, String name) throws IlrRoleRestrictedPermissionException, IlrObjectNotFoundException {
        IlrBrmPackage brm = session.getBrmPackage();
        // Set the features to filter.
        List<EAttribute> features = new ArrayList<>();
        // Here the filter is only based on the name
        features.add(brm.getModelElement_Name());
        // Set the values of the features
        List<String> values = new ArrayList<>();
        // Here the name must be equal to the one passed in the parameter
        values.add(name);
        // The search applies only on rule objects
        IlrDefaultSearchCriteria searchCriteria = new IlrDefaultSearchCriteria(brm.getActionRule(), features, values);
        // Execute the search
        @SuppressWarnings("rawtypes") List list = session.findElements(searchCriteria);
        // Retrieve the first element
        IlrRule rule = null;
        if (list.size() > 0) {
            rule = (IlrRule) list.get(0);
        } else {
            throw new IlrObjectNotFoundException("Action rule " + name + " cannot be found.");
        }
        return rule;
    }

    /**
     * Retrieve a decision table using its name.
     *
     * @param session The session
     * @param name    The name of the decision table.
     * @return The decision table
     * @throws IlrRoleRestrictedPermissionException
     * @throws IlrObjectNotFoundException
     */
    public static IlrDecisionTable getDecisionTable(IlrSession session, String name) throws IlrRoleRestrictedPermissionException, IlrObjectNotFoundException {
        IlrBrmPackage brm = session.getBrmPackage();
        // Set the features to filter.
        List<EAttribute> features = new ArrayList<>();
        // Here the filter is only based on the name
        features.add(brm.getModelElement_Name());
        // Set the values of the features
        List<String> values = new ArrayList<>();
        // Here the name must be equal to the one passed in the parameter
        values.add(name);
        // The search applies only on rule objects
        IlrDefaultSearchCriteria searchCriteria = new IlrDefaultSearchCriteria(brm.getDecisionTable(), features, values);
        // Execute the search
        @SuppressWarnings("rawtypes") List list = session.findElements(searchCriteria);
        // Retrieve the first element
        IlrDecisionTable dt = null;
        if (list.size() > 0) {
            dt = (IlrDecisionTable) list.get(0);
        } else {
            throw new IlrObjectNotFoundException("Decision table " + name + " cannot be found.");
        }
        return dt;
    }

    /**
     * Sets the definition of a rule.
     *
     * @throws IlrObjectNotFoundException
     */
    public static IlrElementDetails setDefinition(IlrSession session, IlrCommitableObject co, IlrElementHandle definition, String body) throws IlrObjectNotFoundException {
        IlrBrmPackage brm = session.getModelInfo().getBrmPackage();
        // Retrieve the feature corresponding to the "definition" of the rule
        EReference rule_definition = brm.getRuleArtifact_Definition();
        // Create one if it does not yet exist
        if (definition == null) definition = session.createElement(brm.getDefinition());
        IlrElementDetails defDetails = session.getElementDetails(definition);
        // Set the value
        defDetails.setRawValue(brm.getDefinition_Body(), body);
        // Add a modified element to the commit wrapper
        co.addModifiedElement(rule_definition, defDetails);

        return defDetails;
    }

    /**
     * Returns true if the current user has an "admin" role, and false otherwise.
     */
    public static boolean isAdmin(IlrSession session) {
        return session.isUserInRole("rtsAdmin");
    }

    /**
     * Checks whether an element is busy, that is, being edited by another user.
     *
     * @param session The Decision Center session.
     * @param element The element.
     * @throws IlrApplicationException
     */
    public static boolean isElementBusy(IlrSession session, IlrBusinessRule element) throws IlrApplicationException {
        session.getElementDetails(element);
        return session.isElementBusy(element);
    }

    /**
     * Locks an element.
     *
     * @param session The Decision Center session.
     * @param element The element.
     * @throws IlrObjectNotFoundException
     * @throws IlrObjectLockedException
     * @throws IlrFrozenBaselineException
     * @throws IlrObjectNotRootLockException
     */
    public static void lockElement(IlrSession session, IlrBusinessRule element) throws IlrObjectNotFoundException, IlrObjectLockedException, IlrFrozenBaselineException, IlrObjectNotRootLockException, IlrPermissionException {
        session.lockElement(element);
    }

    /**
     * Unlocks an element.
     *
     * @param session The Decision Center session.
     * @param element The element to unlock.
     * @throws IlrObjectNotFoundException
     * @throws IlrObjectLockedException
     * @throws IlrObjectNotLockedException
     * @throws IlrFrozenBaselineException
     * @throws IlrObjectNotRootLockException
     */
    public static void unlockElement(IlrSession session, IlrBusinessRule element) throws IlrObjectNotFoundException, IlrObjectLockedException, IlrObjectNotLockedException, IlrFrozenBaselineException, IlrObjectNotRootLockException, IlrPermissionException {
        session.unlockElement(element);
    }

    /**
     * Returns the owner of the locked element, and null if it is not locked.
     *
     * @param session The Decision Center session.
     * @param element The element.
     * @throws IlrApplicationException
     */
    public static String getLocker(IlrSession session, IlrBusinessRule element) throws IlrApplicationException {
        if (session.isElementBusy(element)) {
            return session.getLockOwner(element);
        }
        return null;
    }

    /**
     * Releases a lock on an element.
     *
     * @param session The Decision Center session.
     * @param element The element.
     * @throws IlrPermissionException
     * @throws IlrObjectNotFoundException
     * @throws IlrObjectNotRootLockException
     * @throws IlrObjectLockedException
     * @throws IlrObjectNotLockedException
     * @throws IlrFrozenBaselineException
     */
    public static void releaseLock(IlrSession session, IlrBusinessRule element) throws IlrApplicationException {
        session.releaseElementLock(element);
    }

    /**
     * Creates an action rule.
     */
    public static IlrActionRule createActionRule(IlrSession session, IlrRulePackage parent, String name, String status, String doc) throws IlrApplicationException {
        IlrBrmPackage brm = session.getBrmPackage();
        // Create an action rule
        IlrActionRule rule = IlrSessionHelper.newActionRule(session);
        // Retrieve the details of the rule
        IlrElementDetails ruleDetails = session.getElementDetailsForThisHandle(rule);
        // Set the name
        ruleDetails.setRawValue(brm.getModelElement_Name(), name);
        // Set the status. Notice that the status is an extended property.
        ruleDetails.setRawValue((EAttribute) session.getModelInfo().getElementFromFQN("brm.BusinessRule.status"), status); //$NON-NLS-1$
        // Set the documentation
        ruleDetails.setRawValue(brm.getProjectElement_Documentation(), doc);
        // Set the rule package
        ruleDetails.setRawValue(brm.getPackageElement_RulePackage(), parent);
        // Create a wrapper to commit
        IlrCommitableObject cObj = new IlrCommitableObject(rule);
        cObj.setRootDetails(ruleDetails);
        // Set an empty definition
        setDefinition(session, cObj, null, "then \n <action> ;"); //$NON-NLS-1$
        // Persist in the database
        IlrBranch current = (IlrBranch) session.getWorkingBaseline();
        IlrElementHandle h = session.commit(current, cObj);
        // Retrieve an element with the IDs
        return (IlrActionRule) session.getElementDetailsForThisHandle(h);
    }

    /**
     * Creates a decision table artifact.
     *
     * @param name The name of the decision table.
     * @return A description of this action.
     * @throws IlrObjectNotFoundException
     * @throws IlrInvalidElementException
     * @throws IlrKnownUUIDException
     * @throws IlrObjectLockedException
     * @throws IlrFolderLockedException
     * @throws IlrPermissionException
     * @throws IlrFrozenBaselineException
     */
    public static IlrDecisionTable createDecisionTable(IlrSession session, IlrRulePackage parent, String name) throws IlrApplicationException {
        IlrBrmPackage brm = session.getBrmPackage();
        // Create a decision table
        IlrElementHandle handle = session.createElement(brm.getDecisionTable());
        IlrDecisionTable dt = (IlrDecisionTable) session.getElementDetails(handle);
        // Set its name
        dt.setRawValue(brm.getModelElement_Name(), name);
        dt.setRawValue(brm.getPackageElement_RulePackage(), parent);

        // Retrieve the decision table definition
        String def = IlrSessionHelper.dtControllerToStorableString(session, buildDecisionTable(session, dt));
        // Prepare the commit wrapper
        IlrCommitableObject co = new IlrCommitableObject(handle);
        co.setRootDetails(dt);
        // Set the decision table definition
        setDefinition(session, co, null, def);
        // Persist in the database
        IlrBranch current = (IlrBranch) session.getWorkingBaseline();
        IlrElementHandle h = session.commit(current, co);
        // Create a log event
        return (IlrDecisionTable) session.getElementDetailsForThisHandle(h);

    }

    /**
     * Builds the empty decision table structure.
     */
    public static IlrDTController buildDecisionTable(IlrSession session, IlrDecisionTable dt) throws IlrObjectNotFoundException, IlrInvalidElementException, IlrKnownUUIDException, IlrObjectLockedException, IlrFolderLockedException, IlrPermissionException {
        IlrDTController controller = IlrSessionHelper.getDTController(session, dt, new Locale(dt.getLocale()));
        return controller;
    }

    /**
     * Checks whether the user can update the definition of the rule.
     *
     * @param session The Decision Center session.
     * @return True if the user can, and false otherwise.
     */
    public static boolean getUpdateOnActionRule(IlrSession session, IlrBusinessRule element) {
        try {
            session.checkPermissionUpdate(element, "definition"); //$NON-NLS-1$
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks whether the user can create an action rule.
     *
     * @param session The Decision Center session.
     * @return True if the user can, and false otherwise.
     */
    public static boolean getCreateRightOnActionRule(IlrSession session) {
        try {
            session.checkPermissionCreate(session.getWorkingBaseline(), "brm.ActionRule"); //$NON-NLS-1$
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks whether the user can create a decision table.
     *
     * @param session The Decision Center session.
     * @return True if the user can, and false otherwise.
     */
    public static boolean getCreateRightOnDT(IlrSession session) {
        try {
            session.checkPermissionCreate(session.getWorkingBaseline(), "brm.DecisionTable"); //$NON-NLS-1$
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks whether the user can delete an element.
     *
     * @param session The Decision Center session.
     * @return True if the user can, and false otherwise.
     */
    public static boolean getDeleteRight(IlrSession session, IlrBusinessRule element) {
        try {
            session.checkPermissionDelete(element);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
