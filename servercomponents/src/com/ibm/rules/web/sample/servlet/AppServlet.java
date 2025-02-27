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

import com.ibm.rules.web.sample.servlet.command.Command;
import com.ibm.rules.web.sample.servlet.command.CommandFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AppServlet extends HttpServlet {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	public static final String LOCKED_RULE_ATTRIBUTE_NAME = "lockedRule";
    public static final String LOCKED_DT_ATTRIBUTE_NAME = "lockedDT";
    private static final String REQ_PARAM_COMMAND_NAME = "command";

    private CommandFactory commandFactory;

    @Override
    public void init() throws ServletException {
        super.init();
        commandFactory = new CommandFactory();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleRequest(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleRequest(req, resp);
    }

    private void handleRequest(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String commandName = req.getParameter(REQ_PARAM_COMMAND_NAME);
        Command command = this.commandFactory.getCommand(commandName);
        if (command == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Bad command name");
        } else {
            command.execute(req, resp);
        }
    }

}