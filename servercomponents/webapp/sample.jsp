<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<%--
 * Licensed Materials - Property of IBM                           
 * 5725-B69 5655-Y17                                              
 * Copyright IBM Corp. 2013, 2020. All Rights Reserved            
 * US Government Users Restricted Rights - Use, duplication or    
 * disclosure restricted by GSA ADP Schedule Contract with        
 * IBM Corp.                                                      
--%>

<%@ include file="header.jsp"%>
<html>
<head>
	<title>Web authoring application</title>
	<meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet"
          href="http://maxcdn.bootstrapcdn.com/bootstrap/3.3.6/css/bootstrap.min.css">
    <script
            src="https://ajax.googleapis.com/ajax/libs/jquery/1.12.0/jquery.min.js"></script>
    <script
            src="http://maxcdn.bootstrapcdn.com/bootstrap/3.3.6/js/bootstrap.min.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/dtrbundle/dtr.bundle.js"></script>
    <script type="text/javascript" src="${pageContext.request.contextPath}/js/intellimirror/IntelliMirror.bundle.js"></script> 
	<script type="text/javascript"
			src="${pageContext.request.contextPath}/js/dojo/dojo/dojo.js"
			data-dojo-config="
				locale: '<%=slocale%>',
				async: true,
				isDebug: true,
				parseOnLoad: true,
				paths:{
					'com/ibm/rules/bdsl': '${pageContext.request.contextPath}/js/com/ibm/rules/bdsl',
					'com/ibm/bdsl/web': '${pageContext.request.contextPath}/js/com/ibm/bdsl/web'
					
				}">
	</script>

	<link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/js/dojo/dojo/resources/dojo.css" />
	<link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/js/dojo/dijit/themes/claro/claro.css" />
	<link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/js/dojo/gridx/resources/claro/Gridx.css"/>
	<link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/js/dojo/dojox/grid/resources/Grid.css">
	<link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/js/dojo/dojox/grid/resources/claroGrid.css" />
	<link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/css/sample.css">
	<link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/js/com/ibm/bdsl/web/editor/IntelliTextEditor.css" />
    <link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/js/intellimirror/IntelliMirror.css">
	<link rel="stylesheet" type="text/css" media="screen" href="${pageContext.request.contextPath}/js/com/ibm/rules/bdsl/dtx/dt.css"/>    

	<script type="text/javascript">
		require([
				'dojo/ready',
                'dojo/request',
				'dojo/dom-construct',
                'dojo/when',
                'dojo/on',
                'dojo/query',
				'dijit/registry',
				'dijit/layout/BorderContainer',
				'dijit/layout/TabContainer',
				'dijit/layout/ContentPane',
				'dijit/form/Form',
				'dojox/form/Uploader',
				'dojox/form/uploader/plugins/HTML5',
				'dijit/form/Button',
				'dijit/form/ToggleButton',
				'dijit/form/TextBox',
				'dijit/form/ComboBox',
				'dijit/form/SimpleTextarea',
				'dijit/form/CheckBox',
				'dijit/form/Select',
				'dijit/Dialog',
				'dojox/data/JsonRestStore',
				'dojo/data/ItemFileWriteStore',
                'dojo/data/ItemFileReadStore',
				'dojo/data/ObjectStore',
				'dojo/store/Memory',
				// Decision Tables
				'com/ibm/rules/bdsl/dtx/DecisionTable',
				'com/ibm/rules/bdsl/dtx/DecisionTableEditor',
				// Rules
				'com/ibm/bdsl/web/editor/dojo/DojoIntelliTextEditorDecorated'
				
			],
			function(ready,
					 request,
					 domConstruct,
                     when,
                     on,
                     query,
                     registry,
					 BorderContainer,
					 TabContainer,
					 ContentPane,
					 Form,
					 Uploader,
					 HTML5,
					 Button,
					 ToggleButton,
					 TextBox,
					 ComboBox,
					 SimpleTextarea,
					 CheckBox,
					 Select,
					 Dialog,
					 JsonRestStore,
					 ItemFileWriteStore,
                     ItemFileReadStore,
					 ObjectStore,
					 Memory,
					 DecisionTable,
					 DecisionTableEditor,
					 DojoIntelliTextEditorDecorated
					 ) {
               
				ready(function() {
					parseOnLoad: true,

                    // Manage Decision Table creation in decision center
                    createDTDialog = function () {
                        var myDialog = registry.byId('dtCreate');
                        if (myDialog) {
                            myDialog.reset();
                            myDialog.show();
                        } else {
                            myDialog = new Dialog({
                                id : 'dtCreate',
                                title: 'Create a new Decision Table'
                            });

                            domConstruct.create('div', {
                                innerHTML: 'Enter Decision Table information'
                            }, myDialog.containerNode);
                            var windiv = domConstruct.create('div', {}, myDialog.containerNode);

                            var infoDiv = domConstruct.create('div', {}, windiv);
                            var nameDiv = domConstruct.create('div', {}, infoDiv);
                            var dtNameDesc = document.createTextNode('Decision Table Name');
                            domConstruct.place(dtNameDesc, nameDiv);
                            var dtNameTextbox = new TextBox({
                                name: 'someName',
                                id: 'dtName',
                                required: true,
                                type: 'text',
                                trim: true,
                                title: 'Decision Table Name'
                            }, domConstruct.create('div', null, nameDiv));

                            var packageDiv = domConstruct.create('div', {}, infoDiv);
                            var dtPackageDesc = document.createTextNode('Decision Table package');
                            domConstruct.place(dtPackageDesc, packageDiv);

                            request.post('${pageContext.request.contextPath}/app', {
                                handleAs: 'json',
                                preventCache: true,
                                data: {
                                    command: 'LoadPackages'
                                }
                            }).then(function (response) {
                                var packageStore = new ItemFileWriteStore({
                                    data : response
                                });
                                var packageSelect = new ComboBox({
                                    id : 'packageSelect',
                                    name : "packageSelect",
                                    store : packageStore,
                                    title : 'package Name',
                                    placeHolder : 'Choose the decision Table Package'
                                }, domConstruct.create('div', null, packageDiv));
                                packageSelect.startup();
                            });

                            var buttonDiv = domConstruct.create('div', {}, windiv);
                            var submitbtn = new Button({
                                name: 'submit',
                                type: 'submit',
                                value: 'Submit',
                                label: 'Ok'
                            }, domConstruct.create('div', null, buttonDiv));

                            on(submitbtn, 'click', function () {
                                var packageSelect = registry.byId('packageSelect');
                                var packageValue = packageSelect.get('value');
                                var dtNameVal = dtNameTextbox.get('value') ;
                                myDialog.hide();
                                request.post('${pageContext.request.contextPath}/app', {
                                    handleAs: 'json',
                                    preventCache: true,
                                    data : {
                                        command: 'CreateDT',
                                        dtName : dtNameVal,
                                        dtPackage: packageValue
                                    }
                                }).then(function (response) {
                                    if (response.created) {
                                        alert('Decision Table created: ' + response.created);
                                        // we add the new dt to the dt list
                                        var dtselect = registry.byId('dtSelect');
                                        var newDTItem = { name: dtNameVal, value: dtNameVal };
                                        dtselect.store.newItem(newDTItem);
                                        // select newly added dt
                                        dtselect.store.fetch({
                                            query: { name: dtNameVal },
                                            onComplete: function (items) {
                                                dtselect.set('item', items[0]);
                                            }
                                        });
                                    } else {
                                        displayError(response);
                                    }
                                });
                            });

                            var cancelbtn = new Button({
                                name: 'cancel',
                                type: 'cancel',
                                value: 'Cancel',
                                label: "Cancel"
                            }, domConstruct.create('div', null, buttonDiv));

                            on(cancelbtn, "click", function () {
								myDialog.hide();
							});
                            myDialog.startup();
                            myDialog.show();
                        }
                    };

                    // Create a new Rule Editor
                    createRuleEditor = function (ruleText,valueRuleEditors,ruleName) {
                        var ruleEditor =
                            new DojoIntelliTextEditorDecorated({
                                id : 'ruleEditor',
                                handlerUrl : '${pageContext.request.contextPath}/ruleeditor',
                                value : ruleText,
								valueEditors : valueRuleEditors,
								customParameters : [ruleName]
                            }, domConstruct.create('div', null, 'ruleGridPanel'));
                        ruleEditor.startup();
                        registry.byId("borderContainerRule").resize();
                        return ruleEditor;
                    };
					
					requireAndBuild = function(a) {
					if (a)
						for (var c = 0; c < a.length; c++) {
							var d = a[c];
							try {
								d.moduleName &&
									dojo.registerModulePath(d.moduleName, contextPath + d.modulePath), dojo.require(d.editorClass)
							} catch (e) {}
						}
					
				}

                    // Manage action Rule creation
                    createRuleDialog = function () {
                        var myDialog = registry.byId("ruleCreate");
                        if (myDialog) {
                            myDialog.reset();
                            myDialog.show();
                        } else {
                            // alert("about to create myDialog" );
                            myDialog = new Dialog({
                                id : "ruleCreate",
                                title: "Create a new Action Rule"
                            });

                            domConstruct.create('div', {innerHTML: 'Enter Action Rule information'}, myDialog.containerNode );
                            var windivRule = domConstruct.create('div', {}, myDialog.containerNode);

                            var infoDivRule = domConstruct.create('div', {}, windivRule);
                            var nameDivRule = domConstruct.create('div', {}, infoDivRule);
                            var ruleNameDesc = document.createTextNode("Action Rule Name");
                            domConstruct.place(ruleNameDesc,nameDivRule);
                            var ruleNameTextbox = new TextBox({
                                name: 'someName',
                                id: 'ruleName',
                                required: true,
                                type: 'text',
                                trim: true,
                                title: 'Action Rule Name'
                            }, domConstruct.create('div', null, nameDivRule));

                            var packageDivRule = dojo.create('div', {}, infoDivRule);
                            var rulePackageDesc = dojo.doc.createTextNode('Rule package');
                            domConstruct.place(rulePackageDesc, packageDivRule);

                            request.post('${pageContext.request.contextPath}/app', {
                                handleAs: 'json',
                                preventCache: true,
                                data: {
                                    command: 'LoadPackages'
                                }
                            }).then(function (response) {
                                var packageStoreRule = new ItemFileWriteStore({
                                    data : response
                                });
                                var packageSelectRule = new ComboBox({
                                    id : 'packageSelectRule',
                                    name : 'packageSelectRule',
                                    store : packageStoreRule,
                                    title : 'package Name',
                                    placeHolder : 'Choose the Action Rule Package'
                                }, domConstruct.create('div', null, packageDivRule));
                                packageSelectRule.startup();
                            });

                            var buttonDivRule = domConstruct.create('div', {}, windivRule);
                            var submitbtnRule = new Button({
                                name: 'submit',
                                type: 'submit',
                                value: 'Submit',
                                label: "Ok"
                            }, domConstruct.create('div', null, buttonDivRule));

                            on(submitbtnRule, 'click', function () {
                                var packageSelectRule = registry.byId('packageSelectRule');
                                var packageValue = packageSelectRule.get('value');
                                var ruleNameVal = ruleNameTextbox.get('value') ;
                                myDialog.hide();
                                request.post('${pageContext.request.contextPath}/app', {
                                    data: {
                                        command: 'CreateRule',
                                        ruleName: ruleNameVal,
                                        packageName: packageValue
                                    },
                                    handleAs: 'json',
                                    preventCache: true
                                }).then(function (response) {
                                    if (response.created) {
                                        alert("Action rule created: " + response.created);
                                        // we add the new Action Rule to the rule list
                                        var ruleselect = registry.byId('ruleSelect');
                                        var newRuleItem = { name: ruleNameVal, value: ruleNameVal };
                                        ruleselect.store.newItem(newRuleItem);
                                        // select newly added rule
                                        ruleselect.store.fetch({
                                            query: { name: ruleNameVal },
                                            onComplete:function (items) {
                                                ruleselect.set("item", items[0]);
                                            }
                                        });
                                    } else {
                                        displayError(response);
                                    }
                                });
                            });

                            var cancelbtnRule = new Button({
                                name: 'cancel',
                                type: 'cancel',
                                value: 'Cancel',
                                label: 'Cancel'
                            }, domConstruct.create('div', null, buttonDivRule));

                            on(cancelbtnRule, 'click', function () {
                                myDialog.hide();
                            });
                            myDialog.startup();
                            myDialog.show();
                        }
                    };

                    // display error when action failed
                    displayError = function (response) {
                        if (!response.success) {
                            var errors = response.errors;
                            var message = 'An error occurs';
                            if (errors.length > 0) {
                                message = errors[0];
                            }
                            alert(message);
                        }
                    };

                    // Create a Rule list combo box
                    loadRules = function () {
                        var ruleListSelect = registry.byId('ruleSelect');
                        if (ruleListSelect) {
                            ruleListSelect.destroyRecursive();
                        }

                        request.post('${pageContext.request.contextPath}/app', {
                            handleAs: 'json',
                            preventCache: true,
                            data: {
                                command: 'LoadActionRules'
                            }
                        }).then(function (response) {
                            // if response
                            var ruleStore = new ItemFileWriteStore({
                                data : response
                            });
                            // create ComboBox widget, populating its options from the store
                            var ruleselect = new ComboBox({
                                id : 'ruleSelect',
                                name : 'ruleSelect',
                                store : ruleStore,
                                placeHolder : 'Choose your Action Rule'
                            }, domConstruct.create('div', null, 'ruleChoice'));

                            if (response.selected != null) {
                                ruleselect.set('value', response.selected);
                            } else {
                                var saveRuleButton = registry.byId('saveRuleButton');
                                saveRuleButton.setAttribute('disabled', true);
                                var removeRuleButton = registry.byId('removeRuleButton');
                                removeRuleButton.setAttribute('disabled', true);
                                var ruleEditor = registry.byId('ruleEditor');
                                if (ruleEditor) {
                                    ruleEditor.destroyRecursive(false);
                                }
                            }

                            on(ruleselect, 'change', function () {
                                var newValue = ruleselect.get('value');
                                var saveRuleButton = registry.byId('saveRuleButton');
                                var removeRuleButton = registry.byId('removeRuleButton');
                                if (newValue.length > 0) {
                                    saveRuleButton.setAttribute('disabled', false);
                                    removeRuleButton.setAttribute('disabled', false);
                                    request.post('${pageContext.request.contextPath}/app', {
                                        sync: true,
                                        handleAs: 'json',
                                        preventCache: true,
                                        data: {
                                            command: 'LoadRule',
                                            ruleName: newValue
                                        }
                                    }).then(function (response) {
                                        var ruleEditor = registry.byId('ruleEditor');
                                        if (ruleEditor) {
                                            ruleEditor.destroyRecursive(false);
                                        }
                                        if (response.errors) {
                                            displayError(response);
                                        } else {
											requireAndBuild(response.valueEditors);
                                            ruleEditor = createRuleEditor(response.data,response.valueEditors,newValue);
                                        }
                                    });
                                } else { // Nothing selected
                                    saveRuleButton.setAttribute('disabled', true);
                                    removeRuleButton.setAttribute('disabled', true);
                                    var ruleEditor = registry.byId('ruleEditor');
                                    if (ruleEditor) {
                                        ruleEditor.destroyRecursive(false);
                                    }
                                }
                            });
                            ruleselect.startup();
                            registry.byId('borderContainerRule').layout();
                        });
                    };

                    // Create a DT list combo box
                    loadDTs = function () {
                        // ensure we recreate the select
                        var dtListSelect = registry.byId('dtSelect');
                        if (dtListSelect) {
                            dtListSelect.destroyRecursive();
                        }
                        var dt = registry.byId('dtxEditor');
                        if (dt) {
                            dt.destroyRecursive();
                        }
                        request.post('${pageContext.request.contextPath}/app', {
                            handleAs: 'json',
                            preventCache: true,
                            data: {
                                command: 'LoadDTs'
                            }
                        }).then(function (response) {
                            var dtStore = new ItemFileWriteStore({
                                data : response
                            });
							var valueeditors = response.valueEditors;
							requireAndBuild(valueeditors);

                            // create ComboBox widget, populating its options from the store
                            var dtselect = new ComboBox({
                                id : 'dtSelect',
                                name : 'dtSelect',
                                store : dtStore,
                                placeHolder : 'Choose your Decision Table',
								customValueEditor : valueeditors
                            }, domConstruct.create('div', null, 'dtChoice'));

                            if (response.selected) {
                                dtselect.set('value', response.selected);
                            } else {
                                var saveDtButton = registry.byId('saveDTButton');
                                saveDtButton.setAttribute('disabled', true);
                                var removeDTButton = registry.byId('removeDTButton');
                                removeDTButton.setAttribute('disabled', true);
                            }

                            on(dtselect, 'change', function() {
								var valueEditor =  dtselect.get('customValueEditor');
								requireAndBuild(valueEditor);
                                var newValue = dtselect.get('value');
                                var dt = registry.byId('dtxEditor');
                                if (dt) {
                                    dt.destroyRecursive();
                                }
                                var saveDtButton = registry.byId('saveDTButton');
                                var removeDTButton = registry.byId('removeDTButton');
                                if (newValue.length > 0) {
                                    // activate save and delete when a dt is selected
                                    saveDtButton.setAttribute('disabled', false);
                                    removeDTButton.setAttribute('disabled', false);
                                    when(DecisionTable.loadGrid({
                                            editable: true,
                                            xhrPost: dojo.xhrPost,                                            
                                            baseUrl: "${pageContext.request.contextPath}/dteditor",
											valueEditors: valueEditor
                                        },
                                        {
                                            dtName: newValue
                                        }),
                                        function (g) {
                                            var editor = new DecisionTableEditor({
                                                'class': 'dtxEditor',
                                                id: 'dtxEditor',
                                                grid: g
                                            });
                                            editor.placeAt('gridPanel');
                                            editor.startup();
                                            registry.byId("borderContainer").resize();
                                        },
                                        function (error) {
                                        	saveDtButton.setAttribute('disabled', true);
                                            removeDTButton.setAttribute('disabled', true);
                                            var message = 'An error occurs : Not able to load the decision table ' + newValue;
                                            alert(message);
                                        }
                                    );
                                } else { // no load needed - no rule selected
                                    saveDtButton.setAttribute('disabled', true);
                                    removeDTButton.setAttribute('disabled', true);
                                }
                            });
                        });
                    };

                    // init page display
					// Create a project list combo box
					request.post('${pageContext.request.contextPath}/app', {
                        handleAs: 'json',
                        preventCache: true,
                        data: {
                            command: 'LoadProjects'
                        }
                    }).then(function (response) {
							// if response
							var projectStore = new ItemFileReadStore({data : response});

							// create ComboBox widget, populating its options from the store
							var select = new ComboBox({
								name : 'projectSelect',
								store : projectStore
							}, 'projectSelect');
							if (response.selected != null) {
								select.set('value', response.selected);
							}

							on(select, 'change', function () {
								var newValue = select.get('value');

								// Force recreation of the creation dialogs (dt and rule) when project changed
								var myDialog = registry.byId('dtCreate');
								if (myDialog) {
									myDialog.destroyRecursive();
								}
								var myDialogRule = registry.byId('ruleCreate');
								if (myDialogRule) {
									myDialogRule.destroyRecursive();
								}

								request.post('${pageContext.request.contextPath}/app', {
                                    data: {
                                        command: 'ChangeCurrentProject',
                                        project: newValue
                                    },
                                    handleAs: 'json',
                                    preventCache: true
                                }).then(function () {
                                    loadRules();
                                    loadDTs();
                                });
							});
							select.startup();
                    });
                    registry.byId('borderContainerRule').layout();
                    registry.byId('borderContainer').layout();
				});

			});
	</script>
	<style type="text/css">
        .top15 {
        margin-top: 15px;
        }
        .panel {
        margin: 5px;
        padding: 5px;
        }
        .form-group label {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        }
        #use-rules {
            margin-top: 2px;
        }
        button .glyphicon-ok {
            margin-right: 2px;
        }
    </style>
</head>

<body class="claro" style="padding:10px;">
	<div class="container" style="height:99%;padding-bottom:10px;margin-bottom:10px;">
		<div class="jumbotron" style="margin-bottom:5px;">
			<h1>ODM Sample</h1>
			<p id="sample-name">Web authoring application</p>
		</div>
		<div class="row"style="height:75%;">
			<div class="col-sm-12" style="height:100%;">
				<div class="panel panel-info" style="height:99%;">
					<div class="panel-heading" style="height:55px">
						<div class="col-sm-8" style="padding-top:10px;">
							<h4>Current Project:&nbsp;&nbsp;<div id="projectSelect"></div></h4>
						</div>
						<div class="col-sm-4" style="text-align:right;">
							<button type="button" class="btn btn-primary" id="deployButton" onclick="window.open('${pageContext.request.contextPath}/login.jsp?command=logout','_self')">
								<span class="glyphicon glyphicon-off"></span>
								<span></span>
								<span>Logout</span>
							</button>
						</div>
					</div>
					<div class="panel-body" style="height:98%; padding:2px;">
						<div class="row" style="height:99%;padding-bottom:30px;">
							<div class="col-sm-12" style="height:98%;margin-bottom:10px;">
								<div id="sampleContainer">
									<div id="tabs" data-dojo-type="dijit.layout.TabContainer" style="width: 100%; height: 100%;">
										<div data-dojo-type="dijit.layout.ContentPane" title="Rule" id="rulePane" style="height: 100%; width: 100%">
											<div data-dojo-type="dijit.layout.BorderContainer" data-dojo-props="gutters:false, liveSplitters:false" id="borderContainerRule" style="height: 100%; width: 100%">
												<div id="ruleHeaderDiv" data-dojo-type="dijit.layout.ContentPane" data-dojo-props="region:'top'">
													<div id="ruleChoice"></div>
													<div id="ruleedit_container">
														<button data-dojo-type="dijit.form.Button" type="button">
															Create Rule
															<script type="dojo/on" data-dojo-event="click" data-dojo-args="evt">
																createRuleDialog();
															</script>
														</button>						
														<button data-dojo-type="dijit.form.Button" type="button" id="saveRuleButton">
															Save Rule
															<script type="dojo/on" data-dojo-event="click" data-dojo-args="evt">
																require(['dojo/request', 'dijit/registry'], function(request, registry) {
																	var select = registry.byId("ruleSelect");
																	var ruleToSave = select.get('value');
																	var ruleEditor = registry.byId("ruleEditor");
																	var content = ruleEditor.getValue();
																	request.post('${pageContext.request.contextPath}/app', {
																		data: {
																			command: 'SaveRule',
																			ruleContent: content,
																			ruleName: ruleToSave
																		},
																		handleAs: 'json',
																		preventCache: true
																	}).then(function (response) {
																		if (response.saved) {
																			alert("Rule " + response.saved + " saved");
																		} else {
																			displayError(response);
																		}
																	});
																});
															</script>
														</button>
														<button data-dojo-type="dijit.form.Button" type="button" id="removeRuleButton">
															Remove Rule
															<script type="dojo/on" data-dojo-event="click" data-dojo-args="evt">
																require(['dojo/request', 'dijit/registry'], function(request, registry) {
																	var select = registry.byId("ruleSelect");
																	var ruleToRemove = select.get('value');
																	if (ruleToRemove) {
																		request.post('${pageContext.request.contextPath}/app', {
																			data: {
																				command: 'DeleteRule',
																				ruleName: ruleToRemove
																			},
																			handleAs: 'json',
																			preventCache: true
																		}).then(function (response) {
																			if (response.removed) {
																				alert(response.removed + " rule Deleted");
																				var rselect = registry.byId("ruleSelect");
																				// remove the entry from the select
																				rselect.store.deleteItem(rselect.item);
																				rselect.store.save();
																				var ruleEditor =  registry.byId("ruleEditor");
																				ruleEditor.destroyRecursive(false);
																				rselect.reset();
																			} else {
																				displayError(response);
																			}
																		});
																	} else {
																		// button should be disabled in that case
																		alert("No Action Rule selected, no remove possible");
																	}
																});
															</script>
														</button> 
													</div>
												</div>
												<div id="ruleGridPanel" data-dojo-type="dijit.layout.ContentPane" data-dojo-props="region:'center'"></div>
											</div>
										</div>
										<div data-dojo-type="dijit.layout.ContentPane" title="Decision Table" id="dtPane">
											<div data-dojo-type="dijit.layout.BorderContainer" data-dojo-props="gutters:false, liveSplitters:false" id="borderContainer" style="height: 100%; width: 100%">
												<div id="dtHeaderContainer" data-dojo-type="dijit.layout.ContentPane" data-dojo-props="region:'top'">
													<div id="dtChoice"></div>
													<div id="dtMgmt">
													<span id="edit_container">
														<button data-dojo-type="dijit.form.Button" type="button">
															Create Table
															<script type="dojo/on" data-dojo-event="click" data-dojo-args="evt">
																createDTDialog();
															</script>
														</button>							
														<button data-dojo-type="dijit.form.Button" type="button" id="saveDTButton">
															Save Table
															<script type="dojo/on" data-dojo-event="click" data-dojo-args="evt">
																require(['dojo/request', 'dijit/registry'], function(request, registry) {
																	var select = registry.byId("dtSelect");
																	var dtToSave = select.get('value');

																	if (dtToSave) {
																		var dt =  registry.byId("dtxEditor");
																		var uuid = dt.grid.envUuid;
																		request.post('${pageContext.request.contextPath}/app', {
																			data: {
																				command: 'SaveDT',
																				dtName: dtToSave,
																				dtUuid: uuid
																			},
																			handleAs: 'json',
																			preventCache: true
																		}).then(function (response) {
																			if (response.saved) {
																				alert(response.saved + " Decision Table Saved");
																			} else {
																				displayError(response);
																			}
																		});
																	} else {
																		// button should be disabled in that case
																		alert("No Decision Table selected, no save possible");
																	}
																});
															</script>
														</button>
														<button data-dojo-type="dijit.form.Button" type="button" id="removeDTButton">
															Remove Table
															<script type="dojo/on" data-dojo-event="click" data-dojo-args="evt">
																require(['dojo/request', 'dijit/registry'], function(request, registry) {
																	var select = registry.byId("dtSelect");
																	var dtToRemove = select.get('value');
																	if (dtToRemove) {
																		request.post('${pageContext.request.contextPath}/app', {
																			data: {
																				command: 'DeleteDT',
																				dtName: dtToRemove
																			},
																			handleAs: 'json',
																			preventCache: true
																		}).then(function (response) {
																			if (response.removed) {
																				alert(response.removed + " Decision Table Deleted");
																				// remove the entry from the select
																				select.store.deleteItem(select.item);
																				select.store.save();
																				var dt =  registry.byId("dtxEditor");
																				if (dt) {
																					dt.destroyRecursive();
																				}
																				select.reset();
																			} else {
																				displayError(response);
																			}
																		});
																	} else {
																		// button should be disabled in that case
																		alert("No Decision Table selected, no remove possible");
																	}
																});
															</script>
														</button>
														<button data-dojo-type="dijit.form.Button" type="button" id="editPrecondButton">
															Edit preconditions
															<script type="dojo/on" data-dojo-event="click" data-dojo-args="evt">
																require(['dijit/registry'], function(registry) {
																	var editor = registry.byId('dtxEditor');
																	if (editor) {
																		editor.grid.dt.edit.editPreconditions();
																	}
																});
															</script>
														</button>
													</span>
													</div>
												</div>
												<div id="gridPanel" data-dojo-type="dijit.layout.ContentPane" data-dojo-props="region:'center'"></div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>
</body>
</html>
