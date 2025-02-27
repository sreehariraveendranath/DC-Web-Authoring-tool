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

import ilog.rules.teamserver.brm.IlrBaseline;
import ilog.rules.teamserver.brm.IlrBranch;
import ilog.rules.teamserver.brm.IlrDependency;
import ilog.rules.teamserver.brm.IlrProjectInfo;
import ilog.rules.teamserver.brm.IlrRuleProject;
import ilog.rules.teamserver.client.IlrRemoteSessionFactory;
import ilog.rules.teamserver.model.IlrApplicationException;
import ilog.rules.teamserver.model.IlrCommitableObject;
import ilog.rules.teamserver.model.IlrObjectNotFoundException;
import ilog.rules.teamserver.model.IlrSession;
import ilog.rules.teamserver.model.IlrSessionHelper;
import ilog.rules.teamserver.model.permissions.IlrPermission;
import ilog.rules.teamserver.model.permissions.IlrPermissionConstants;
import ilog.rules.teamserver.model.permissions.IlrRoleRestrictedPermissionException;
import ilog.rules.teamserver.model.permissions.IlrSecurityProfileData;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.StringTokenizer;

public class PermissionHelper {

    /**
     * The new defined group.
     */
    public static String REMOTE_USER_GROUP = "rmtUserGroup"; //$NON-NLS-1$

    /**
     * Used for permissions.
     */
    public static String NO = "no"; //$NON-NLS-1$

    /**
     * Used for permissions.
     */
    public static String GROUP = "group";     //$NON-NLS-1$
    /**
     * The prefix used for the permission property.
     */
    public static String BRM_PREFIX = "brm."; //$NON-NLS-1$

    /**
     * Used for the 'create' permission.
     */
    public static String CREATE = "create"; //$NON-NLS-1$

    /**
     * Used for the 'update' permission.
     */
    public static String UPDATE = "update"; //$NON-NLS-1$

    /**
     * Used for the 'delete' permission.
     */
    public static String DELETE = "delete"; //$NON-NLS-1$
    /**
     * Used for the 'view' permission.
     */
    public static String VIEW = "view"; //$NON-NLS-1$

    /**
     * The sample project name.
     */
    public static String PROJECT_NAME = "Loan Validation Service";  //$NON-NLS-1$

    private IlrSession session;

    public PermissionHelper(IlrSession session) {
        super();
        this.session = session;
    }

    /**
     * The main entry point, in order to enforce security for the project,
     * allow users of the 'rmtUserGroup' to access the project, and
     * associate access rights on artifact elements.
     *
     * @param args
     * @throws Exception
     */
    public static void main(String[] args) throws Exception {
        IlrSession session = null;
        try {
            IlrRemoteSessionFactory factory = new IlrRemoteSessionFactory();
            factory.connect("rtsAdmin", "rtsAdmin", getContext(), "jdbc/ilogDataSource"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$ //$NON-NLS-4$
            session = factory.getSession();
            PermissionHelper helper = new PermissionHelper(session);
            if (args.length > 0) {
                helper.disableSecurity(session, PROJECT_NAME);
            } else {
                helper.setPermissionsForRole();
            }
            System.out.println(Messages.getString("PermissionHelper.PERMISSION_SUCCESSFULL")); //$NON-NLS-1$
        } catch (Exception e) {
            System.out.println(Messages.getString("PermissionHelper.PERMISSION_ERROR")); //$NON-NLS-1$
            throw e;
        }
    }

    /**
     * @return The Decision Center context.
     */
    public static String getContext() {
        String port = "9090";
        String host = "localhost";
        return "http://" + host + ":" + port + "/decisioncenter";
    }

    /**
     * Loads the resource file containing the access rights on artifact elements.
     *
     * @param resource The resource file.
     * @return The file content as a hashmap.
     * @throws IOException
     */
    public HashMap<String, String> loadSorted(String resource) throws IOException {
        InputStream input = PermissionHelper.class.getClassLoader().getResourceAsStream(resource);
        if (input == null)
            throw new IOException(Messages.getString("PermissionHelper.UNABLE_TO_FIND") + resource); //$NON-NLS-1$
        LinkedHashMap<String, String> properties = new LinkedHashMap<String, String>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(input))) {
            String str;
            while ((str = in.readLine()) != null) {
                StringTokenizer st = new StringTokenizer(str, "="); //$NON-NLS-1$
                if (str.trim().length() == 0) continue;
                if (str.trim().startsWith("#")) continue; //$NON-NLS-1$
                properties.put(st.nextToken().trim(), st.nextToken().trim());
            }
        }
        return properties;
    }

    /**
     * For each role, loads the defined permissions and sets them in Decision Center.
     *
     * @throws Exception
     * @throws Exception
     */

    public void setPermissionsForRole() throws Exception {
        addGroup(session, REMOTE_USER_GROUP);
        enForceSecurity(session, PROJECT_NAME, REMOTE_USER_GROUP); //$NON-NLS-1$
        HashMap<String, String> properties = loadSorted(REMOTE_USER_GROUP + ".properties"); //$NON-NLS-1$
        setPermissionsForRole(session, REMOTE_USER_GROUP, properties);
    }

    /**
     * Cleans the permissions of a role and sets the ones passed in the properties.
     *
     * @param session
     * @param role
     * @param properties
     * @throws Exception
     * @throws IlrRoleRestrictedPermissionException
     */
    private void setPermissionsForRole(IlrSession session, String role, HashMap<String, String> properties) throws Exception, IlrRoleRestrictedPermissionException {
        // Retrieve security properties for the role
        IlrSecurityProfileData profile = session.getSecurityProfileData(role);
        // Remove all of them
        if (profile != null) {
            while (true) {
                int size = profile.size();
                if (size == 0) break;
                profile.removeData(0);
            }
            session.commitSecurityProfileData(role, profile);
        } else {
            profile = new IlrSecurityProfileData();
        }
        // Now the role is 'clean'
        Iterator<String> iterator = properties.keySet().iterator();
        // Add the security information defined in the passed properties
        while (iterator.hasNext()) {
            String key = iterator.next();
            String val = properties.get(key);

            Permission permission = new Permission(key, val);
            permission.add(profile);
        }
        // Persist in the database
        session.commitSecurityProfileData(role, profile);
    }
    
    /**
     * Enables security for the project.
     *
     * @param session     The Decision Center session.
     * @param projectName The project.
     * @param group      Group that must be attached to the project.
     */
    public static void enForceSecurity(IlrSession session, String projectName, String group) throws IlrApplicationException {
    	
        String[] oldgroups = session.getAvailableGroups();
        List<String> grps = new ArrayList<String>();
        for (int i = 0; i < oldgroups.length; i++) {
            if (grps.contains(oldgroups[i])) continue;
            grps.add(oldgroups[i]);
        }
        if (!grps.contains(group)) {
            grps.add(group);
        }

        // Retrieve the project
        IlrRuleProject project = IlrSessionHelper.getProjectNamed(session, projectName);
        
        if (project == null) {
            throw new IlrObjectNotFoundException(new IllegalArgumentException(projectName + Messages.getString("PermissionHelper.IS_NOT_AN_EXISTING_PROJECT"))); //$NON-NLS-1$
        }
        
        // Enforce Security on referenced (dependency) projects
        IlrBaseline projectBaseLine = IlrSessionHelper.getCurrentBaseline(session, project);
        IlrProjectInfo projectInfo = projectBaseLine.getProjectInfo();
        @SuppressWarnings("unchecked")
		List<Object> projectDependencies = projectInfo.getDependencies();
        for(Object dsDependency : projectDependencies) {
			String depProjectName = ((IlrDependency)dsDependency).getProjectName();
			IlrRuleProject depProject = IlrSessionHelper.getProjectNamed(session, depProjectName);
			if (depProject != null) {
				enForceSecurity(session, depProjectName, group);
			}
        }
        
        
        // Create a commitable artifactType. Hold element to commit in the database along
        // with its details and/or a list of its contained elements to add or delete during the commit.
        IlrCommitableObject cobject = new IlrCommitableObject(project);
        // Retrieve the project main baseline
        IlrBaseline mainBranch = IlrSessionHelper.getCurrentBaseline(session, project);
        // Set the property Security to TRUE
        // Set the property Groups to the given list of groups
        mainBranch.setRawValue(session.getBrmPackage().getBranch_SecurityEnforced(), Boolean.TRUE);

        mainBranch.setRawValue(session.getBrmPackage().getBranch_Groups(), grps);
        // Persist in the database
        cobject.addModifiedElement(session.getBrmPackage().getRuleProject_Baselines(), mainBranch);
        IlrBranch current = (IlrBranch) session.getWorkingBaseline();
        session.commit(current, cobject);
    }

    /**
     * Disables security for the project.
     *
     * @param session     The Decision Center session.
     * @param projectName The project.
     */
    public void disableSecurity(IlrSession session, String projectName) throws IlrApplicationException {
        // Retrieve the project
        IlrRuleProject project = IlrSessionHelper.getProjectNamed(session, projectName);
        if (project == null) {
            throw new IlrObjectNotFoundException(new IllegalArgumentException(projectName + Messages.getString("PermissionHelper.IS_NOT_AN_EXISTING_PROJECT"))); //$NON-NLS-1$
        }
        // Create a commitable artifactType. Hold element to commit in the database along
        // with its details and/or a list of its contained elements to add or delete during the commit.
        IlrCommitableObject cobject = new IlrCommitableObject(project);
        // Retrieve the project main baseline
        IlrBaseline mainBranch = IlrSessionHelper.getCurrentBaseline(session, project);
        // Set the property Security to FALSE

        mainBranch.setRawValue(session.getBrmPackage().getBranch_SecurityEnforced(), Boolean.FALSE);
        // Persist in the database
        cobject.addModifiedElement(session.getBrmPackage().getRuleProject_Baselines(), mainBranch);
        IlrBranch current = (IlrBranch) session.getWorkingBaseline();
        session.commit(current, cobject);
    }

    public static class Permission {
        /**
         * The role.
         */
        String role = null;
        /**
         * The action (delete, update, view, create).
         */
        String action = null;
        /**
         * The artifact type (SmartView, ActionRule, ...).
         */
        String artifactType = null;
        /**
         * The property onto which the permission applies.
         */
        String field = null;
        /**
         * The permission value.
         */
        String value = null;

        /**
         * Builds an instance of a permission.
         *
         * @param key
         * @param value
         * @throws Exception
         */
        public Permission(String key, String value) throws Exception {
            this.value = value;
            StringTokenizer st = new StringTokenizer(key, "."); //$NON-NLS-1$
            try {
                role = st.nextToken().trim();
            } catch (Exception e) {
                throw new Exception(Messages.getString("PermissionHelper.MISSING_ROLE_IN") + key); //$NON-NLS-1$
            }
            try {
                action = st.nextToken().trim();
            } catch (Exception e) {
                throw new Exception(Messages.getString("PermissionHelper.MISSING_ACTION") + key); //$NON-NLS-1$
            }
            if (UPDATE.equalsIgnoreCase(action)) {
                try {
                    artifactType = st.nextToken().trim();
                } catch (Exception e) {
                    throw new Exception(Messages.getString("PermissionHelper.MISSING_ARTIFACT_TYPE") + key); //$NON-NLS-1$
                }
                if ("*".equalsIgnoreCase(artifactType)) { //$NON-NLS-1$
                    field = null;
                } else {
                    try {
                        field = st.nextToken().trim();
                    } catch (Exception e) {
                        throw new Exception(Messages.getString("PermissionHelper.MISSING_FIELD") + artifactType + Messages.getString("PermissionHelper.ARTIFACT_TYPE_IN") + key); //$NON-NLS-1$ //$NON-NLS-2$
                    }
                }
            } else {
                try {
                    artifactType = st.nextToken().trim();
                } catch (Exception e) {
                    throw new Exception(Messages.getString("PermissionHelper.MISSING_ARTIFACT_TYPE") + key); //$NON-NLS-1$
                }
            }
        }

        /**
         * Computes and sets the permission as Decision Center expects them.
         *
         * @param profile
         * @throws Exception
         */
        public void add(IlrSecurityProfileData profile) throws Exception {
            IlrPermission permission = getPermValue(value);
            String[] args = null;
            if (field == null) {
                if (UPDATE.equalsIgnoreCase(action)) {
                    args = new String[]{artifactType.equalsIgnoreCase("*") ? artifactType : BRM_PREFIX + artifactType, "*"}; //$NON-NLS-1$ //$NON-NLS-2$
                } else {
                    args = new String[]{artifactType.equalsIgnoreCase("*") ? artifactType : BRM_PREFIX + artifactType}; //$NON-NLS-1$
                }
            } else {
                if (field.equalsIgnoreCase("*")) { //$NON-NLS-1$
                    args = new String[]{artifactType.equalsIgnoreCase("*") ? artifactType : BRM_PREFIX + artifactType, "*"}; //$NON-NLS-1$ //$NON-NLS-2$
                } else {
                    args = new String[]{artifactType.equalsIgnoreCase("*") ? artifactType : BRM_PREFIX + artifactType, BRM_PREFIX + artifactType + "." + field}; //$NON-NLS-1$ //$NON-NLS-2$
                }
            }
            profile.addData(permission, args);
        }

        /**
         * Computes permission values.
         *
         * @param permissionValue
         * @return
         * @throws Exception
         */
        private IlrPermission getPermValue(String permissionValue) throws Exception {
            if (UPDATE.equalsIgnoreCase(action)) {
                if (permissionValue.equals(NO)) {
                    return IlrPermissionConstants.UPDATE_NONE;
                }
                if (permissionValue.equals(GROUP)) {
                    return IlrPermissionConstants.UPDATE_GROUP;
                }
                return IlrPermissionConstants.UPDATE_ANY;
            }
            if (CREATE.equalsIgnoreCase(action)) {
                if (permissionValue.equals(NO)) {
                    return IlrPermissionConstants.CREATE_FALSE;
                }
                return IlrPermissionConstants.CREATE_TRUE;
            }
            if (DELETE.equalsIgnoreCase(action)) {
                if (permissionValue.equals(NO)) {
                    return IlrPermissionConstants.DELETE_NONE;
                }
                if (permissionValue.equals(GROUP)) {
                    return IlrPermissionConstants.DELETE_GROUP;
                }
                return IlrPermissionConstants.DELETE_ANY;
            }
            if (VIEW.equalsIgnoreCase(action)) {
                if (permissionValue.equals(NO)) {
                    return IlrPermissionConstants.VIEW_NONE;
                }
                if (permissionValue.equals(GROUP)) {
                    return IlrPermissionConstants.VIEW_GROUP;
                }
                return IlrPermissionConstants.VIEW_ANY;
            }
            throw new Exception(permissionValue + Messages.getString("PermissionHelper.INVALID_VALUE")); //$NON-NLS-1$
        }
    }

    /**
     * Adds a group to Decision Center.
     *
     * @param session
     * @param newgroup
     */
    public static void addGroup(IlrSession session, String newgroup) {
        // Retrieve group already defined in Decision Center
        String[] oldgroups = session.getAvailableGroups();
        // Build a list of groups
        List<String> list = new ArrayList<>();
        for (int i = 0; i < oldgroups.length; i++) {
            if (list.contains(oldgroups[i])) continue;
            list.add(oldgroups[i]);
        }
        if (!list.contains(newgroup)) {
            list.add(newgroup);
        }
        // Add them to Decision Center
        String[] temp = new String[list.size()];
        list.toArray(temp);
        session.setAvailableGroups(temp);
    }
}
