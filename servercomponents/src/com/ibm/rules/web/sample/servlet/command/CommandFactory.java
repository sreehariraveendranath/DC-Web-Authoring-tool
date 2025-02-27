/*
* Licensed Materials - Property of IBM
* 5725-B69 5655-Y17 5724-Y00 5724-Y17 5655-V84
* Copyright IBM Corp. 1987, 2023. All Rights Reserved.
*
* Note to U.S. Government Users Restricted Rights: 
* Use, duplication or disclosure restricted by GSA ADP Schedule 
* Contract with IBM Corp.
*/
package com.ibm.rules.web.sample.servlet.command;

import com.ibm.rules.web.sample.servlet.command.app.*;
import com.ibm.rules.web.sample.servlet.command.dt.*;
import com.ibm.rules.web.sample.servlet.command.rule.CreateRule;
import com.ibm.rules.web.sample.servlet.command.rule.DeleteRule;
import com.ibm.rules.web.sample.servlet.command.rule.LoadRule;
import com.ibm.rules.web.sample.servlet.command.rule.SaveRule;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CommandFactory {

    private static final Logger logger = Logger.getLogger(CommandFactory.class.getName());
    private static final Map<String, Class<? extends Command>> commands = new HashMap<>();

    static {
        // register commands to load and save content to the editor
        cmd(LoadProjects.class);
        cmd(ChangeCurrentProject.class);
        cmd(LoadDTs.class);
        cmd(LoadActionRules.class);
        cmd(LoadPackages.class);
        cmd(Logout.class);
        // register rule commands
        cmd(CreateRule.class);
        cmd(DeleteRule.class);
        cmd(LoadRule.class);
        cmd(SaveRule.class);
        // register decision tables commands
        cmd(CreateDT.class);
        cmd(DeleteDT.class);
        cmd(SaveDT.class);
    }

    public Command getCommand(String name) {
        Class<? extends Command> clazz = commands.get(name);
        if (clazz == null) {
            logger.severe("no command class found for " + name);
            return null;
        }
        try {
            return clazz.newInstance();
        } catch (Throwable t) {
            logger.log(Level.SEVERE, "exception caught creating command instance from class " + clazz.getName(), t);
            return null;
        }
    }

    private static void cmd(Class<? extends Command> commandClass) {
        commands.put(commandClass.getSimpleName(), commandClass);
    }

}