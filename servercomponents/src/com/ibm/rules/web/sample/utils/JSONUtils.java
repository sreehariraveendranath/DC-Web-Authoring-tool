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

import java.util.Collections;
import com.ibm.json.java.JSONArray;
import com.ibm.json.java.JSONObject;

public class JSONUtils {

	/**
	 * Creates a new JSONObject with the elems added as name:value,
	 * name:value.....following the order of the arguments.
	 * 
	 * @param elems
	 * @return JSONObject with the elems data
	 */
	public static JSONObject newObject(Object... elems) {
		JSONObject res = new JSONObject();
		for (int p = 0; p < elems.length; p += 2) {
			res.put(elems[p], elems[p + 1]);
		}
		return res;
	}

	/**
	 * Creates a new JSONArray with the Object items.
	 *
	 * @param items The Object items to be added to JSONArray
	 * @return JSONArray with the items
	 */
	public static JSONArray newArray(Object... items) {
		JSONArray res = new JSONArray(items.length);
		Collections.addAll(res, items);
		return res;
	}
	
	/**
	 * Creates a new JSON object that represents a failed operation.
	 *
	 * @param errors the error details
	 * @return a JSON object that represents the error.
	 */
	public static JSONObject newError(JSONArray errors) {
		return newObject("success", false, "errors", errors);
	}
	
	/**
	 * Creates a new JSON object that represents a failed operation.
	 *
	 * @param errors the error details
	 * @return a JSON object that represents the error.
	 */
	public static JSONObject newError(Object... errors) {
		return newObject("success", false, "errors", newArray(errors));
	}

	public static boolean alreadyExists(String name, JSONArray array) {
		int i = 0;
		boolean found = false;
		while (!found && i <array.size()) {
			JSONObject current = (JSONObject)array.get(i);
			String currentName = (String)current.get("name");
			if (name.equals(currentName)) {
				found = true;
			}
			i++;
		}
		return found;
	}
	
}