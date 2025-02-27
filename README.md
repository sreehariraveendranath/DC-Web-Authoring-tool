# Web-Authoring-custom-value-editor-integration

## About
  *This is the source code of dcclient Web Authoring app after enhanced to include custom value editor*
  
## Build Guidelines with sample value editor
  1. Copy and Replace the businessvalueeditor folder from repo to <ODM Install Dir>/teamserver/samples
  2. Copy and Replace the servercomponents folder from repo to <ODM Install Dir>/teamserver/samples*
  3. Build the dcclient.war using ant command from Sample commands.
  4. Build businessvalueeditor using ant command from Sample commands.
  5. Integrate businessvalueeditor jar files to WEB_INF/lib, web.xml(Only servlet addition part without security constratints), js file with dcclient war.

## Notes
1. Verify web.xml of dcclient is only added with sample valueeditor servlet addition.
2. If Decision table is not loading properly, hardcode config.profile.dtCompactMode variable in DecisionTable.js to false.
