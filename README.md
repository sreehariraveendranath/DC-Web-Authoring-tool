# Web-Authoring-custom-value-editor-integration
![Build Status]([[BUILD_STATUS_URL]])

## Features
This is the source code of dcclient Web Authoring app after enhanced to include custom value editor.

## Requirements
  1. Copy and Replace the businessvalueeditor folder from repo to <ODM Install Dir>/teamserver/samples
  2. Copy and Replace the servercomponents folder from repo to <ODM Install Dir>/teamserver/samples*
  3. Build the dcclient.war using ant command from Sample commands.
  4. Build businessvalueeditor using ant command from Sample commands.
  5. Integrate businessvalueeditor jar files to WEB_INF/lib, web.xml(Only servlet addition part without security constratints), js file with dcclient war.
  6. Verify web.xml of dcclient is only added with sample valueeditor servlet addition.
  7. If Decision table is not loading properly, hardcode config.profile.dtCompactMode variable in DecisionTable.js to false.

## Contributing
- describe

## Deployment
- describe

# Issues and contributions
For issues relating specifically to this repository, please use the [GitHub issue tracker](../../issues).
We welcome contributions following [our guidelines](CONTRIBUTING.md).

# License
The code found in this project are licensed under the [Apache License 2.0](LICENSE).

# Notice
© Copyright IBM Corporation 2025.
