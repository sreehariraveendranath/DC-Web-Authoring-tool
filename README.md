# Web-Authoring-custom-value-editor-integration

## Features
This is the source code of dcclient Web Authoring app after enhanced to include custom value editor for action rule and decision table, vocabulary suggestion based on rule category in rule editor.

<img width="1295" alt="Screenshot 2025-05-09 at 4 06 37 PM" src="https://github.ibm.com/odm-l3-services/Web-Authoring-custom-value-editor-integration/assets/450701/c13206ae-75eb-4777-8111-e53688227400">

## Requirements
 1. Need to install ODM 8.11 or 8.12 version. This is tested with both these versions

## Deployment
 1. Copy and Replace the businessvalueeditor folder from repo to <ODM Install Dir>/teamserver/samples
  2. Copy and Replace the servercomponents folder from repo to <ODM Install Dir>/teamserver/samples
  3. Build the dcclient.war using ant command from Sample commands(build,war).
  4. Build businessvalueeditor using ant command from Sample commands(repack, run).
  5. Integrate businessvalueeditor jar files from /ODM_dir/teamserver/samples/businessvalueeditor/build/lib(servervalueeditor.jar, servervaluetranslator.jar) to WEB_INF/lib and web.xml(Only servlet addition part without security constratints), js files(businessvalueeditor/build/webresources/js) with dcclient war.
  6. Verify web.xml of dcclient is only added with sample valueeditor servlet addition.
  7. If Decision table is not loading properly, hardcode config.profile.dtCompactMode variable in DecisionTable.js to false.

# Issues and contributions
For issues relating specifically to this repository, please use the [GitHub issue tracker](../../issues).
We welcome contributions following [our guidelines](CONTRIBUTING.md).

# License
The code found in this project are licensed under the [Apache License 2.0](LICENSE).

# Notice
© Copyright IBM Corporation 2025.
