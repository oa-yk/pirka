package jp.oarts.pirka.ioptool.views;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import jp.oarts.pirka.iop.tool.core.business.FileCreatorSampleModelerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDesignerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.InterfaceProject;
import jp.oarts.pirka.iop.tool.core.business.ParameterItem;
import jp.oarts.pirka.iop.tool.core.business.Plugin;
import jp.oarts.pirka.iop.tool.core.business.PluginManager;
import jp.oarts.pirka.iop.tool.core.general.constants.DbType;
import jp.oarts.pirka.iop.tool.core.general.constants.ParameterType;
import jp.oarts.pirka.iop.tool.core.general.constants.PluginType;
import jp.oarts.pirka.iop.tool.core.general.vo.AttributeFileImage;
import jp.oarts.pirka.iop.tool.core.general.vo.ParameterData;
import jp.oarts.pirka.iop.tool.core.general.vo.Selecter;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

import org.eclipse.core.resources.IProject;
import org.eclipse.jface.preference.FileFieldEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CCombo;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.IViewReference;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

public class ParameterInputView extends IopToolCommonView {

	/**
	 *
	 */
	private static final long serialVersionUID = -4522943256446547395L;

	
	public static final String ID = "jp.oarts.pirka.ioptool.views.ParameterInputView";
	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.ParameterInputView";
	private String defaultPreViewPartName = "jp.oarts.pirka.ioptool.views.SampleListView";
	private Plugin plugin;
	public IProject project;
	private InterfaceProject interfaceProject;

	private List interfaceList;
	private CCombo interfaceCombo;
	private Text[] text;
	private int textLength;
	private FileFieldEditor[] fileUpload;
	private int fileUploadLength;
	private Text textarea;
	private Button button;
	private CCombo DataBaseCombo;
	private List DataBaseList;
	private CCombo[] selectCombo;
	private int selectComboLength;
	private List[] selectList;
	private int selectListLength;
	private Button[] checkButton;
	private int checkButtonLength;
	private LinkedHashMap<String, ParameterData> saveMap;
	private String parameterName;
	private HashMap<String, ParameterData> dataMap;
	private LinkedHashMap<String, ParameterItem> paramMap;
	private HashMap<Integer, ParameterItem> buttonParamItemMap;
	private AttributeFileImage fileImage;
	private Composite parent;

	/**
	 * コンストラクタ
	 *
	 * @param plugin
	 *            プラグイン
	 */
	public ParameterInputView() {

	}

	public void init(Plugin plugin){
		System.out.println("*** init ***");

		this.plugin = plugin;
		dataMap = new HashMap<String, ParameterData>();
		paramMap = new LinkedHashMap<String, ParameterItem>();
		buttonParamItemMap = new HashMap<Integer, ParameterItem>();

		int index = 0;
		textLength = 0;
		selectListLength = 0;
		selectComboLength = 0;
		checkButtonLength = 0;
		fileUploadLength = 0;
		for (ParameterItem parameterItem : plugin.getParameterItems()) {			
			dataMap.put(parameterItem.getName(), parameterItem.getDefaultValue());
			paramMap.put(parameterItem.getName(), (ParameterItem) parameterItem.clone());
			if (parameterItem.getParameterType() == ParameterType.TEXT) {
				textLength++;
			}			
			if (parameterItem.getParameterType() == ParameterType.BUTTON) {
				buttonParamItemMap.put(index, parameterItem);
			}
			if (parameterItem.getParameterType() == ParameterType.FILE) {
				fileUploadLength++;
			}					
			if (parameterItem.getParameterType() == ParameterType.CHECK) {
				checkButtonLength++;
			}
			if (parameterItem.getParameterType() == ParameterType.SELECT) {
				if(parameterItem.isMultiSelect() == true){		
					selectListLength++;
				}else{
					selectComboLength++;
				}
			}			
			index++;
		}
		parameterName = "";
		fileImage = null;	
	}
	
	/**
	 * 一覧を更新する
	 */
	public void createPartControl(Composite parent) {

		System.out.println("*** createPartControl ***");
		this.parent = parent;
		if(plugin != null){
			readIopConfig();
	
			GridLayout layout = new GridLayout();
			parent.setLayout(layout);
	
			// 1行目：タイトル
			Label title = new Label(parent, SWT.NULL);
			title.setFont(new Font(parent.getDisplay(), "", 14, SWT.NORMAL));
			title.setText(plugin.getNameJp());
			GridData titleGrid = new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING);
			title.setLayoutData(titleGrid);
			
			// 2行目：ボタン
			Composite buttonGroup = new Composite(parent, SWT.NONE);
			GridLayout buttonLayout = new GridLayout();
			buttonLayout.numColumns = 2;
			buttonGroup.setLayout(buttonLayout);
			GridData buttonGrid = new GridData(GridData.HORIZONTAL_ALIGN_END);
			buttonGroup.setLayoutData(buttonGrid);

			Button startBtn = new Button(buttonGroup, SWT.PUSH);
			startBtn.setText("処理開始");
			startBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
					System.out.println("処理開始widgetDefaultSelected");
					start(e);
	
				}
	
				public void widgetSelected(SelectionEvent e) {
					System.out.println("処理開始widgetSelected");
					start(e);
				}
			});
	
			Button returnBtn = new Button(buttonGroup, SWT.PUSH);
			returnBtn.setText("戻る");	
			returnBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
					System.out.println("戻るwidgetDefaultSelected");
					returnMenu();	
				}
	
				public void widgetSelected(SelectionEvent e) {
					System.out.println("戻るwidgetSelected");
					returnMenu();
				}
			});			
			
			// 3行目：説明
			Composite explanationGroup = new Composite(parent, SWT.NONE);
			GridLayout explanationlayout = new GridLayout();
			explanationlayout.numColumns = 5;
			explanationGroup.setLayout(explanationlayout);
	
			GridData explanationGrid = new GridData(GridData.HORIZONTAL_ALIGN_CENTER);
			explanationGroup.setLayoutData(explanationGrid);
			Label explanationLabel = new Label(explanationGroup, SWT.NULL);
			explanationLabel.setText(plugin.getComment());
			GridData data = new GridData();
			data.horizontalSpan = 5;
			explanationLabel.setLayoutData(data);		
			
			// 4行目：パラメータ
			explanationGroup.setLayoutData(explanationGrid);
			Label parameterLabel = new Label(explanationGroup, SWT.NULL);
			parameterLabel.setText("【パラメーター】");
			Label parameterNameLabel = new Label(explanationGroup, SWT.NULL);
			if(plugin.useSaveAndLoadParameter()){
				// 保存ボタン
				Button saveBtn = new Button(explanationGroup, SWT.PUSH);
				saveBtn.setText("保存");
				saveBtn.addSelectionListener(new SelectionListener() {
					public void widgetDefaultSelected(SelectionEvent e) {
						System.out.println("保存widgetDefaultSelected");
						save();
					}
		
					public void widgetSelected(SelectionEvent e) {
						System.out.println("保存widgetSelected");
						save();
					}
				});
				if(interfaceProject != null){
					String[] parameterNames = interfaceProject.getParameterDataManager().getParameterFileListString(plugin.getName());
					if (parameterNames.length > 0) {
						// 読込ボタン
						Button loadBtn = new Button(explanationGroup, SWT.PUSH);
						loadBtn.setText("読込");
						loadBtn.addSelectionListener(new SelectionListener() {
							public void widgetDefaultSelected(SelectionEvent e) {
								System.out.println("読込widgetDefaultSelected");
								load();
							}
			
							public void widgetSelected(SelectionEvent e) {
								System.out.println("読込widgetSelected");
								load();
							}
						});
					} else {
			
					}
				}
		
				if (parameterName == null || parameterName.trim().length() <= 0) {
		
				} else {
					// 削除ボタン
					Button deleteBtn = new Button(explanationGroup, SWT.PUSH);
					parameterNameLabel.setText("(" + parameterName + ")");
					deleteBtn.setText("削除");
					deleteBtn.addSelectionListener(new SelectionListener() {
						public void widgetDefaultSelected(SelectionEvent e) {
							System.out.println("削除widgetDefaultSelected");
							delete(e);
						}
		
						public void widgetSelected(SelectionEvent e) {
							System.out.println("削除widgetSelected");
							delete(e);
		
						}
					});
				}
			}
	
			// iopConfig.xmlに設定されているインターフェースの一覧表示部設定
			Composite tableGroup = new Composite(parent, SWT.NONE | SWT.BORDER);
			GridLayout tablelayout = new GridLayout();
			tablelayout.numColumns = 3;
			tableGroup.setLayout(tablelayout);
	
			GridData tableGrid = new GridData(GridData.HORIZONTAL_ALIGN_CENTER | SWT.BORDER);
			tableGrid.grabExcessHorizontalSpace = true;
			tableGroup.setLayoutData(tableGrid);

			
			int checkNum = 0;
			int selectListNum = 0;
			int selectComboNum = 0;
			int textNum = 0;
			int fileUploadNum = 0;
			checkButton = new Button[checkButtonLength];
			selectList = new List[selectListLength];
			selectCombo = new CCombo[selectComboLength];
			text = new Text[textLength];
			fileUpload = new FileFieldEditor[fileUploadLength];

			for (ParameterItem parameterItem : paramMap.values()) {	
				ParameterData value = dataMap.get(parameterItem.getName());
				int selectindex = 0;
				int selectCount = 0;
				switch (parameterItem.getParameterType()) {
				
				case BUTTON:
					Label buttonLabel = new Label(tableGroup, SWT.NULL);
					buttonLabel.setText("");
					GridData buttonData = new GridData();
					GridData buttonData2 = new GridData();
					buttonLabel.setLayoutData(buttonData);		
					button = new Button(tableGroup, SWT.NONE | SWT.PUSH);
					button.setData(parameterItem.getName());
					button.setText(parameterItem.getNameJp());
					final ParameterItem buttonItem = parameterItem;

					buttonData2.horizontalSpan = 2;
					button.setLayoutData(buttonData2);
					button.addSelectionListener(new SelectionListener() {
						public void widgetDefaultSelected(SelectionEvent e) {
							System.out.println("ボタンwidgetDefaultSelected");
							attributeButton(buttonItem);
						}
		
						public void widgetSelected(SelectionEvent e) {
							System.out.println("ボタンwidgetSelected");
							attributeButton(buttonItem);
						}
					});					
					Label line = new Label(tableGroup, SWT.SEPARATOR | SWT.HORIZONTAL);
					GridData linedata = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
					linedata.horizontalSpan = 3;
					line.setLayoutData(linedata);

					/*
					itemFieldMap.setOption(fieldName, "title", parameterItem.getMessage());
					 */
					break;
				case TEXT:
					Label textLabel = new Label(tableGroup, SWT.NULL);
					textLabel.setText(parameterItem.getNameJp());
					GridData textData = new GridData();
					GridData textData2 = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
					textLabel.setLayoutData(textData);		
					text[textNum] = new Text(tableGroup, SWT.NONE | SWT.BORDER );
					if (value == null) {
						text[textNum].setText("");
					} else {
						text[textNum].setText(value.getValue());
					}					
					text[textNum].setData(parameterItem.getName());
					textData2.horizontalSpan = 2;
					text[textNum].setLayoutData(textData2);	
					textNum++;
					line = new Label(tableGroup, SWT.SEPARATOR | SWT.HORIZONTAL);
					linedata = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
					linedata.horizontalSpan = 3;
					line.setLayoutData(linedata);
					
					/*
					if (parameterItem.getLength() > 0) {
						itemFieldMap.setOption(fieldName, "maxlength", "" + parameterItem.getLength());
						itemFieldMap.setOption(fieldName, "size", "" + parameterItem.getLength() * 2);
					} else {
						itemFieldMap.clearOption(fieldName, "length");
						itemFieldMap.setOption(fieldName, "size", "100");
					}
					*/
					break;
				case FILE:
				        fileUpload[fileUploadNum] = new FileFieldEditor(parameterItem.getName(), parameterItem.getNameJp(), tableGroup);
				        fileUpload[fileUploadNum].setChangeButtonText("参照");
						if (value == null) {
							 fileUpload[fileUploadNum].setStringValue("");
						} else {
							 fileUpload[fileUploadNum].setStringValue(value.getValue());
						}					

						line = new Label(tableGroup, SWT.SEPARATOR | SWT.HORIZONTAL);
						linedata = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
						linedata.horizontalSpan = 3;
						line.setLayoutData(linedata);
												
					break;
				case INTERFACE:
					Label interfaceLabel = new Label(tableGroup, SWT.NULL);
					interfaceLabel.setText(parameterItem.getNameJp());
					GridData interfaceGrid = new GridData();
					GridData interfaceGrid2 = new GridData();
					interfaceLabel.setLayoutData(interfaceGrid);		

					if (parameterItem.isMultiSelect()) {
						interfaceList = new List(tableGroup, SWT.NONE |SWT.MULTI | SWT.BORDER | SWT.READ_ONLY );
						interfaceList.setData(parameterItem);
					}else{
						interfaceCombo = new CCombo(tableGroup, SWT.NONE | SWT.DROP_DOWN |SWT.BORDER | SWT.READ_ONLY);
						interfaceCombo.setData(parameterItem);
					}
					
					DecimalFormat fmt = new DecimalFormat("0000");
					if(interfaceProject != null){
						try {
							selectindex = 0;
							selectCount = 0;
						
							InterfaceDataManager interfaceDataManager = interfaceProject.getInterfaceDataManager();
							for (Integer dataId : interfaceDataManager.getInterfaceDataIdListOrderByName()) {
								InterfaceData interfaceData = interfaceDataManager.getInterfaceData(dataId);
								String interfaceValue = interfaceData.getName() + " ( "
										+ fmt.format(interfaceData.getDataId()) + " : "
										+ interfaceData.getNameJp() + " )";
								if (parameterItem.isMultiSelect()) {
									interfaceList.add(interfaceValue);
									if (value != null) {
										if(value.getValueInt() == interfaceData.getDataId()){
											selectindex = selectCount;
											interfaceList.select(selectindex);
										}
									}													
								}else{
									interfaceCombo.add(interfaceValue);
									if (value != null) {
										if(value.getValueInt() == interfaceData.getDataId()){
											selectindex = selectCount;
											interfaceCombo.select(selectindex);
										}
									}													
								}
								selectCount++;
							}
						} catch (InterfaceException e) {
							throw new RuntimeException(e);
						}
					}
					interfaceGrid2.horizontalSpan = 2;
					if (parameterItem.isMultiSelect()) {
						interfaceList.setLayoutData(interfaceGrid2);
					}else{
						interfaceCombo.setLayoutData(interfaceGrid2);
					}
					
					line = new Label(tableGroup, SWT.SEPARATOR | SWT.HORIZONTAL);
					linedata = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
					linedata.horizontalSpan = 3;
					line.setLayoutData(linedata);	

					/*
					if (parameterItem.getLength() > 0) {
						itemFieldMap.setOption(fieldName, "size", "" + parameterItem.getLength());
					} else {
						itemFieldMap.clearOption(fieldName, "size");
					}
					*/
					break;
				case DB:
					Label dbLabel = new Label(tableGroup, SWT.NULL);
					dbLabel.setText(parameterItem.getNameJp());
					GridData dbGrid = new GridData();
					GridData dbGrid2 = new GridData();
					dbLabel.setLayoutData(dbGrid);		
					
					if (parameterItem.isMultiSelect()) {
						DataBaseList = new List(tableGroup, SWT.NONE | SWT.MULTI | SWT.BORDER | SWT.READ_ONLY);
						DataBaseList.setData(parameterItem.getName());
					}else{
						DataBaseCombo = new CCombo(tableGroup, SWT.NONE | SWT.BORDER | SWT.READ_ONLY );
						DataBaseCombo.setData(parameterItem.getName());
					}
					
					selectindex = 0;
					selectCount = 0;
					for (DbType type : DbType.values()) {
						if (parameterItem.isMultiSelect()) {
							DataBaseList.add(type.getName());
							if (value != null) {
								if(value.getValue().equals(type.name())){
									selectindex = selectCount;
									DataBaseList.select(selectindex);
								}
							}								
						}else{
							DataBaseCombo.add(type.getName());
							if (value != null) {
								if(value.getValue().equals(type.name())){
									selectindex = selectCount;
									DataBaseCombo.select(selectindex);
								}
							}						
						}
						selectCount++;
					}	
					dbGrid2.horizontalSpan = 2;
					if (parameterItem.isMultiSelect()) {
						DataBaseList.setLayoutData(dbGrid2);
					}else{
						DataBaseCombo.setLayoutData(dbGrid2);	
					}

					line = new Label(tableGroup, SWT.SEPARATOR | SWT.HORIZONTAL);
					linedata = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
					linedata.horizontalSpan = 3;
					line.setLayoutData(linedata);
					/*
					if (parameterItem.getLength() > 0) {
						itemFieldMap.setOption(fieldName, "size", "" + parameterItem.getLength());
					} else {
						itemFieldMap.clearOption(fieldName, "size");
					}
					*/
					break;
				case SELECT:
					Label selectLabel = new Label(tableGroup, SWT.NULL);
					selectLabel.setText(parameterItem.getNameJp());
					GridData selectGrid = new GridData();
					GridData selectGrid2 = new GridData();
					selectLabel.setLayoutData(selectGrid);		
					if (parameterItem.isMultiSelect()) {
						selectList[selectListNum] = new List(tableGroup, SWT.NONE | SWT.MULTI | SWT.BORDER | SWT.READ_ONLY);
						selectList[selectListNum] .setData(parameterItem);
						
					}else{
						selectCombo[selectComboNum]  = new CCombo(tableGroup, SWT.NONE | SWT.BORDER | SWT.READ_ONLY);
						selectCombo[selectComboNum] .setData(parameterItem);
					}	
					selectindex = 0;
					selectCount = 0;
					for (Selecter selecter : parameterItem.getSelecter()) {
						if (parameterItem.isMultiSelect()) {
							selectList[selectListNum] .add(selecter.getText());
							if (value != null) {
								if(value.getValue().equals(selecter.getValue())){
									selectindex = selectCount;
									selectList[selectListNum].select(selectindex);
								}
							}				
						}else{
							selectCombo[selectComboNum] .add(selecter.getText());
							if (value != null) {
								if(value.getValue().equals(selecter.getValue())){
									selectindex = selectCount;
									selectCombo[selectComboNum].select(selectindex);
								}
							}			
						}
						selectCount++;
					}
					selectGrid2.horizontalSpan = 2;
					if (parameterItem.isMultiSelect()) {
						selectList[selectListNum].setLayoutData(selectGrid2);
						selectListNum++;
					}else{					
						selectCombo[selectComboNum] .setLayoutData(selectGrid2);
						selectComboNum++;
					}

					line = new Label(tableGroup, SWT.SEPARATOR | SWT.HORIZONTAL);
					linedata = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
					linedata.horizontalSpan = 3;
					line.setLayoutData(linedata);
					/*
					if (parameterItem.getLength() > 0) {
						itemFieldMap.setOption(fieldName, "size", "" + parameterItem.getLength());
					} else {
						itemFieldMap.clearOption(fieldName, "size");
					}
					*/
					break;
				case TEXT_AREA:
					Label textareaLabel = new Label(tableGroup, SWT.NULL);
					textareaLabel.setText(parameterItem.getNameJp());
					GridData textareaData = new GridData();
					GridData textareaData2 = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
			//		textareaData.heightHint = button.getFont().getFontData()[0].getHeight() * 10;
					textareaLabel.setLayoutData(textareaData);		
					textarea = new Text(tableGroup, SWT.NONE | SWT.MULTI | SWT.V_SCROLL | SWT.BORDER);
					if (value == null) {
						textarea.setText("");
					} else {
						textarea.setText(value.getValue());
					}					
					textarea.setData(parameterItem.getName());
					textareaData2.heightHint = textarea.getFont().getFontData()[0].getHeight() * 10;
			//		textareaData2.widthHint = 200;
					textareaData2.horizontalSpan = 2;
					textarea.setLayoutData(textareaData2);	

					line = new Label(tableGroup, SWT.SEPARATOR | SWT.HORIZONTAL);
					linedata = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
					linedata.horizontalSpan = 3;
					line.setLayoutData(linedata);

					break;
					
				case CHECK:
					
					GridData checkData = new GridData();
					
					checkButton[checkNum] = new Button(tableGroup, SWT.NONE | SWT.CHECK);
					if (value == null) {
						checkButton[checkNum].setSelection(false);
					} else {
						checkButton[checkNum].setSelection(value.getValueBoolean());
					}					
					checkButton[checkNum].setData(parameterItem.getName());
					checkButton[checkNum].setText(parameterItem.getNameJp());
					checkData.horizontalSpan = 3;
					checkButton[checkNum].setLayoutData(checkData);
					checkNum++;

					line = new Label(tableGroup, SWT.SEPARATOR | SWT.HORIZONTAL);
					linedata = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
					linedata.horizontalSpan = 3;
					line.setLayoutData(linedata);						
					break;
	
				}
			}
			
			// 5行目：タイトル
			if(plugin.useSaveAndLoadParameter()){
				Label attention = new Label(parent, SWT.NULL);
				attention.setText("※パラメータの保存：生成されるファイル毎に上記パラメータをプロジェクトファイルに保存します");
				GridData attentionGrid = new GridData(GridData.HORIZONTAL_ALIGN_CENTER);
				attention.setLayoutData(attentionGrid);
			}
		}
		parent.layout();
	}

	
	public boolean remakeDataMap() {
		HashMap<String, ParameterData> keepDataMap = (HashMap<String, ParameterData>) dataMap.clone();
		dataMap.clear();

			
		// エラーチェック
		boolean errorFlag = false;

		for (String paramKey : paramMap.keySet()) {

			ParameterItem parameterItem = paramMap.get(paramKey);

			String text = null;
			ParameterData value = null;
			try {
				switch (parameterItem.getParameterType()) {
				case TEXT:
					text = saveMap.get(paramKey).getValue();
					parameterItem.check(text);
					value = new ParameterData(text);
					break;
				case FILE:
					byte[] fileImage = new byte[0];
					text = saveMap.get(paramKey).getValue();
					if (text == null || text.length() <= 0) {
						if (keepDataMap.containsKey(paramKey)) {
							ParameterData tempParamData = keepDataMap.get(paramKey);
							text = tempParamData == null ? "" : tempParamData.getValue();
							fileImage = tempParamData == null ? null :	tempParamData.getFileImage();
						}
					} else {
						InputStream is = null;
						ByteArrayOutputStream baos = null;
						byte[] buff = new byte[4096];
						try {
							try {
								is = new FileInputStream(text);
								if (is != null) {
									try	{
										baos = new ByteArrayOutputStream();
										while (true) {
											int length = is.read(buff);
											if (length <= 0) {
												break;
											}
											baos.write(buff, 0, length);
										}
										fileImage = baos.toByteArray();
									} finally {
										if (baos != null) {
											baos.close();
										}
									}
								}
							} finally {
								if (is != null) {
									is.close();
								}
							}
						} catch (IOException e) {
							throw new InterfaceException("アップロードファイルの取得に失敗しました", e);
						}
					}
					parameterItem.check(text);
					value = new ParameterData(text, fileImage);
					break;
				case INTERFACE:
					text = saveMap.get(paramKey).getValue();
					parameterItem.check(text);

					value = new ParameterData(text);
					break;

				case DB:
					text = saveMap.get(paramKey).getValue();
					parameterItem.check(text);
					value = new ParameterData(text);
					break;

				case SELECT:
					text = saveMap.get(paramKey).getValue();
					parameterItem.check(text);
					value = new ParameterData(text);
					break;

				case TEXT_AREA:
					text = saveMap.get(paramKey).getValue();
					parameterItem.check(text);
					value = new ParameterData(text);
					break;
				 case CHECK:
					 value = new ParameterData((Boolean)saveMap.get(paramKey).getValueBoolean()); 
					 break;
				}

				if (value != null) {
					dataMap.put(parameterItem.getName(), value);
				}

			} catch (InterfaceException e) {
				errorFlag = true;
				showMessage(parameterItem.getNameJp() + "" + e.getMessage());
			}
		}

		if (!errorFlag) {

			LinkedList<String> errorKeyList = new LinkedList<String>();
			try {
				plugin.checkParameter(dataMap, interfaceProject, errorKeyList);
			} catch (InterfaceException e) {
				errorFlag = true;
				showMessage(e.getMessage());
			}
		}
		return errorFlag;
	}
	
	public boolean remakeDataMapNoCheck() {

		HashMap<String, ParameterData> keepDataMap = (HashMap<String, ParameterData>) dataMap.clone();
		dataMap.clear();

		// エラーチェック
		boolean errorFlag = false;

		for (String paramKey : paramMap.keySet()) {

			ParameterItem parameterItem = paramMap.get(paramKey);

			String text = null;
			ParameterData value = null;
			try {
				switch (parameterItem.getParameterType()) {
				case TEXT:
					text = saveMap.get(paramKey).getValue();
				//	parameterItem.check(text);
					value = new ParameterData(text);
					break;

				case FILE:
					byte[] fileImage = new byte[0];
					text = saveMap.get(paramKey).getValue();
					if (text == null || text.length() <= 0) {
						if (keepDataMap.containsKey(paramKey)) {
							ParameterData tempParamData = keepDataMap.get(paramKey);
							text = tempParamData == null ? "" : tempParamData.getValue();
							fileImage = tempParamData == null ? null :	tempParamData.getFileImage();
						}
					} else {
						InputStream is = null;
						ByteArrayOutputStream baos = null;
						byte[] buff = new byte[4096];
						try {
							try {
								is = new FileInputStream(text);
								if (is != null) {
									try {
										baos = new ByteArrayOutputStream();
										while (true) {
											int length = is.read(buff);
											if (length <= 0) {
												break;
											}
											baos.write(buff, 0, length);
										}
										fileImage = baos.toByteArray();
									} finally {
										if (baos != null) {
											baos.close();
										}
									}
								}
							} finally {
								if (is != null) {
									is.close();
								}
							}
						} catch (IOException e) {
							throw new InterfaceException("アップロードファイルの取得に失敗しました", e);
							}
					}
				//	parameterItem.check(text); value = new ParameterData(text,fileImage);
					break;
				case INTERFACE:
					text = saveMap.get(paramKey).getValue();
				//	parameterItem.check(text);
					value = new ParameterData(text);
					break;

				case DB:
					text = saveMap.get(paramKey).getValue();
				//	parameterItem.check(text);
					value = new ParameterData(text);
					break;

				case SELECT:
					text = saveMap.get(paramKey).getValue();
				//	parameterItem.check(text);
					value = new ParameterData(text);
					break;

				case TEXT_AREA:
					text = saveMap.get(paramKey).getValue();
				//	parameterItem.check(text);
					value = new ParameterData(text);
					break;
				case CHECK:
				//	value = new ParameterData((Boolean)	saveMap.get(paramKey).getValueBoolean());
					break;
				}

				if (value != null) {
					dataMap.put(parameterItem.getName(), value);
				}

			} catch (InterfaceException e) {
				errorFlag = true;
				showMessage(parameterItem.getNameJp() + "" + e.getMessage());
			}
		}
		
		return errorFlag;
	}

	/**
	 * 処理開始ボタンがクリックされた時の処理
	 *
	 * @return 次画面
	 */
	public void start(SelectionEvent e) {
		renewSaveMap();
		boolean errorFlag = remakeDataMap();

		if (errorFlag == false) {
			try {
				
				for (InterfaceDesignerPlugin interfacePlugin : PluginManager.getInstance().getInterfaceDesignerPluginList()) {
					if(interfacePlugin.getName().equals(plugin.getName())){
						try {
							String message = interfacePlugin.createInterfaceDesign(dataMap, interfaceProject);

							if (message == null || message.length() <= 0) {
								interfaceProject.setChanged(true);
								// ファイル書き出し
								CurrentInterfaceProject.updateInterface(project,interfaceProject);
								showMessage("正常に終了しました");
							} else {
								showMessage(message);
							}

						} catch (InterfaceException ex) {
							showMessage(ex.getMessage());
						}
					}
				}
				
		        FileCreatorSampleModelerPlugin[] plugins = PluginManager.getInstance().getAttachPluginList();
		        
				for (FileCreatorSampleModelerPlugin samplePlugin:plugins){
					if (samplePlugin.canExecute()) {
						if (samplePlugin.getPluginType() == PluginType.SAMPLE_MODELER) {				
							if(samplePlugin.getName().equals(plugin.getName())){
								fileImage = samplePlugin.create(dataMap, interfaceProject);
							}
						}else if (samplePlugin.getPluginType() == PluginType.FILE_CREATOR) {
							if(samplePlugin.getName().equals(plugin.getName())){
								fileImage = samplePlugin.create(dataMap, interfaceProject);
							}
						}
					}
				}
			} catch (InterfaceException ex) {
				ex.printStackTrace();
			}					
			if (fileImage != null) {
				saveFile(e, fileImage);
				fileImage = null;
			} else {
				// return this;
			}
		}
//		setFocus();
	}

	@SuppressWarnings("deprecation")
	public void save() {
		renewSaveMap();
		boolean errorFlag = remakeDataMap();
		if (errorFlag == false) {
			try {
				IWorkbench workbench = PlatformUI.getWorkbench();
				IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
				IWorkbenchPage workBenchPage = window.getActivePage();
				// IDを指定してビューを開く
				ParameterSaveView viewPart = (ParameterSaveView) workBenchPage.showView("jp.oarts.pirka.ioptool.views.ParameterSaveView");
				viewPart.project = project;
	            viewPart.setPreViewPartName(thisViewPartName);
	            viewPart.init(plugin, parameterName, dataMap);
				viewPart.setFocus();
				
				// このビューを閉じる
				IViewReference ref = workBenchPage.findViewReference(thisViewPartName);
				workBenchPage.hideView(ref);
			} catch (PartInitException ex) {
				ex.printStackTrace();
			}
		}
	}

	public void load() {
		try {
			IWorkbench workbench = PlatformUI.getWorkbench();
			IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
			IWorkbenchPage workBenchPage = window.getActivePage();
			// IDを指定してビューを開く
			ParameterLoadView viewPart = (ParameterLoadView) workBenchPage.showView("jp.oarts.pirka.ioptool.views.ParameterLoadView");
			viewPart.project = project;
            viewPart.setPreViewPartName(thisViewPartName);
            viewPart.init(plugin, parameterName);
			viewPart.setFocus();
			
			// このビューを閉じる
			IViewReference ref = workBenchPage.findViewReference(thisViewPartName);
			workBenchPage.hideView(ref);
		} catch (PartInitException ex) {
			ex.printStackTrace();
		}		
	}

	public void setParameterName(String parameterName) {
		
		this.parameterName = parameterName;
		readIopConfig();
		dataMap = interfaceProject.getParameterDataManager().getParameterDataMap(plugin.getName(), parameterName);
		if (dataMap == null) {
			dataMap = new HashMap<String, ParameterData>();
			for (ParameterItem parameterItem : paramMap.values()) {
				dataMap.put(parameterItem.getName(), parameterItem.getDefaultValue());
			}
		}
		createPartControl(parent);
		
	}

	public void delete(SelectionEvent e) {
		MessageBox msg = new MessageBox(parent.getShell(), SWT.OK | SWT.CANCEL	| SWT.ICON_WARNING);
		msg.setText("本当に削除しますか？");
		msg.setMessage("本当に削除しますか？");
		int ret = msg.open();
		if (ret == SWT.CANCEL) {
			e.doit = false;
			return;
		}

		if (parameterName == null || parameterName.trim().length() <= 0) {
			return;
		}

		readIopConfig();
		interfaceProject.getParameterDataManager().removeParameterDataMap(plugin.getName(), parameterName);

		parameterName = "";
		setFocus();
		interfaceProject.setChanged(true);

	}

	/**
	 * Passing the focus request to the viewer's control.
	 */
	public void setFocus() {
		System.out.println("*** setFocus ***");
		Control[] cotrols = parent.getChildren();

		for (int i = 0; i < cotrols.length; i++) {
			cotrols[i].dispose();
		}
		createPartControl(parent);
		parent.redraw();
		parent.setFocus();
		System.out.println("*** setFocus end***");
	}
	
	/**
	 * iopConfig を読み込む (他の画面で更新されているかも知れないので、常に再読込すること)
	 */
	private void readIopConfig() {
		InputStream is = null;
		ByteArrayOutputStream baos = null;

		// プロジェクトのホームディレクトリを取得して、iopConfig.xmlを読み込む
		String projectDir;
		String configFileName;

		//
		if (project != null) {
			projectDir = project.getLocation().getDevice();
			for (int i = 0; i < project.getLocation().segmentCount(); i++) {
				projectDir = projectDir + "/" + project.getLocation().segment(i);
			}
			// TODO iopConfig.xml が存在しないときの処理を実装すること
			configFileName = "iopConfig.xml";
			File configFile = new File(projectDir + "/" + configFileName);
			if (!configFile.exists()) {
				showMessage("選択したプロジェクトには、iopConfigが有りません。作成してください。");
				System.out.println("iopConfigがない！");
			}
			 
			interfaceProject = null;// = new InterfaceProject("","","");

			try {
				is = new FileInputStream(projectDir + "/" + configFileName);

				try {
					byte[] buf = new byte[4096];

					baos = new ByteArrayOutputStream();
					while (true) {
						int length = is.read(buf);
						if (length <= 0) {
							break;
						}
						baos.write(buf, 0, length);
					}
					interfaceProject = InterfaceProject.fromXml(baos.toByteArray());
				} catch (InterfaceException e) {
					// TODO 自動生成された catch ブロック
					e.printStackTrace();
				} finally {
					try {
						baos.close();
					} catch (Exception e) {
						// 何もしない
					}
				}
			} catch (IOException e) {
				// return null;
			} finally {
				try {
					is.close();
				} catch (Exception e) {
					// 何もしない
				}
			}
		} else {
			// System.out.println("プロジェクト未選択");
			//
		}
	}	
	
	public void returnMenu() {
		// 前画面を開く
		String returnViewName = defaultPreViewPartName;
		if (getPreViewPartName() != null) {
			returnViewName = getPreViewPartName();
		}
		
		try {
			IWorkbench workbench = PlatformUI.getWorkbench();
			IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
			IWorkbenchPage workBenchPage = window.getActivePage();
			// IDを指定してビューを開く
			IopToolCommonView viewPart = (IopToolCommonView)workBenchPage.showView(returnViewName);
            viewPart.setProject(project);
            viewPart.setPreViewPartName(null);
			viewPart.setFocus();
			
			// このビューを閉じる
			IViewReference ref = workBenchPage.findViewReference(thisViewPartName);
			workBenchPage.hideView(ref);
		} catch (PartInitException ex) {
			ex.printStackTrace();
		}
				
	}
	
	
	/**
	 * メッセージダイアログを表示
	 * 
	 * @param message
	 */
	private void showMessage(String message) {
		IopDialog dialog = new IopDialog(parent.getShell());
		dialog.message = message;
		dialog.open();
	}

	/**
	 * 入力したパラメータをsaveMapに設定する
	 */	
	private void renewSaveMap(){
		saveMap = new LinkedHashMap<String, ParameterData>();

		if(interfaceList != null){
			String selectInterface = "";
			int[] selectedListIndex = interfaceList.getSelectionIndices();
			ParameterItem parameterItem = (ParameterItem)interfaceList.getData();
			for(int i = 0; i < selectedListIndex.length; i++){
				if (selectedListIndex[i] != -1) {
					String interfaceStr = interfaceList.getItem(selectedListIndex[i]);
					interfaceStr = interfaceStr.substring(interfaceStr.lastIndexOf("(") + 1,interfaceStr.lastIndexOf(":")).trim();
					selectInterface += interfaceStr + "\t";
				}
			}
			saveMap.put(parameterItem.getName(), new ParameterData(selectInterface));
		}
		if(interfaceCombo != null){
			String selectInterface = "";
			int selectedListIndex = interfaceCombo.getSelectionIndex();
			ParameterItem parameterItem = (ParameterItem)interfaceCombo.getData();
			if (selectedListIndex != -1) {
				String interfaceStr = interfaceCombo.getItem(selectedListIndex);
				selectInterface = interfaceStr.substring(interfaceStr.lastIndexOf("(") + 1,interfaceStr.lastIndexOf(":")).trim();
			}
			saveMap.put(parameterItem.getName(), new ParameterData(selectInterface));
		}		

		if(text != null && text.length > 0){
			for(int i = 0; i < text.length; i++){
				saveMap.put(text[i].getData().toString(), new ParameterData(text[i].getText()));
			}
		}
			
		if(DataBaseList != null){
			String selectDb = "";
			int[] selectedListIndex = DataBaseList.getSelectionIndices();
			for(int i = 0; i < selectedListIndex.length; i++){
				if (selectedListIndex[i] != -1) {
					String dataBaseStr = DataBaseList.getItem(selectedListIndex[i]);
					for (DbType type : DbType.values()) {
						if (type.getName().equals(selectDb)) {
							dataBaseStr = type.name();
							selectDb += dataBaseStr + "\t";
							break;
						}
					}
				}
				
			}			
			saveMap.put(DataBaseList.getData().toString(), new ParameterData(selectDb));
		}		
		if(DataBaseCombo != null){
			String selectDb = "";
			int selectedListIndex = DataBaseCombo.getSelectionIndex();
			if (selectedListIndex != -1) {
				selectDb = DataBaseCombo.getItem(selectedListIndex);
			}
			for (DbType type : DbType.values()) {
				if (type.getName().equals(selectDb)) {
					selectDb = type.name();
					break;
				}
			}
			saveMap.put(DataBaseCombo.getData().toString(), new ParameterData(selectDb));
		}

		if(checkButton != null && checkButton.length > 0){
			for(int i = 0; i < checkButton.length; i++){
				saveMap.put(checkButton[i].getData().toString(), new ParameterData(checkButton[i].getSelection()));
			}
		}

		if(selectList != null && selectList.length > 0){
			for(int i = 0; i < selectList.length; i++){
				String selectSelect = "";
				int[] selectedListIndex = selectList[i].getSelectionIndices();
				ParameterItem parameterItem = (ParameterItem)selectList[i].getData();
				for(int k = 0; k < selectedListIndex.length; k++){
					if (selectedListIndex[i] != -1) {
						selectSelect = parameterItem.getSelecter()[selectedListIndex[i]].getValue() + "\t";
					}
				}
				saveMap.put(parameterItem.getName(), new ParameterData(selectSelect));
			}
		}		
		if(selectCombo != null && selectCombo.length > 0){
			for(int i = 0; i < selectCombo.length; i++){
				ParameterItem parameterItem = (ParameterItem)selectCombo[i].getData();
				String selectSelect = "";
				int selectedListIndex = selectCombo[i].getSelectionIndex();
				if (selectedListIndex != -1) {
					selectSelect = parameterItem.getSelecter()[selectedListIndex].getValue();
				}
				saveMap.put(parameterItem.getName(), new ParameterData(selectSelect));
			}
		}
		
		if(textarea != null){
			saveMap.put(textarea.getData().toString(), new ParameterData(textarea.getText()));
		}
		
		if(fileUpload != null && fileUpload.length > 0){
			for(int i = 0; i < fileUpload.length; i++){
				saveMap.put(fileUpload[i].getPreferenceName(), new ParameterData(fileUpload[i].getStringValue()));
			}
		}
		
	}

	public void attributeButton(ParameterItem buttonItem) {
		renewSaveMap();
		boolean errorFlag = remakeDataMapNoCheck();
		if (errorFlag == false) {
	
	//		if (getErrorMessageStocker().getErrorMessageList().size() > 0) {
	//			return;
	//		}
	
			ParameterItem item = buttonItem;
			if (item != null) {
				try {
					item.clickButton(paramMap, dataMap);
				} catch (InterfaceException e) {
					showMessage(e.getMessage());
				}
				setFocus();
			}
		}
	}
	
	public void saveFile(SelectionEvent e, AttributeFileImage fileImage) {
		try {
			
			String projectDir = "";
			//
			if (project != null) {
				 projectDir = project.getLocation().getDevice(); 
				 for (int i = 0; i < project.getLocation().segmentCount(); i++) {
					 projectDir = projectDir + "/" + project.getLocation().segment(i); 
				}
			}
			if(fileImage.getFileNmae().substring(fileImage.getFileNmae().lastIndexOf(".") + 1).equals("zip")){
				// ファイルを保存
				File file = new File(fileImage.getFileNmae());
				FileOutputStream fos = new FileOutputStream(fileImage.getFileNmae());
				fos.write(fileImage.getFileImage());
				fos.close();
	            File zipFile = new File(file.getAbsolutePath());
	            // zipファイルの解凍
	            unzip(zipFile);
			}else{
				projectDir = projectDir +  "/src";
				// .javaはsrc の下に指定したパッケージを作成
				if(fileImage.getFileNmae().substring(fileImage.getFileNmae().lastIndexOf(".") + 1).equals("java") && dataMap.get("package") != null){
		        	projectDir = projectDir + dataMap.get("package").getValue();
	        		projectDir = packageToPath(projectDir);
				}
			
/*	
 * // 保存先を指定する場合				
				else{
					FileDialog saveDialog = new FileDialog(parent.getShell(), SWT.SAVE);
					saveDialog.setFileName(fileImage.getFileNmae());
					String saveFile = saveDialog.open();
					File file = new File(saveFile);
					if (file.exists()) {
						MessageBox mes = new MessageBox(parent.getShell(), SWT.OK | SWT.CANCEL | SWT.ICON_QUESTION);
						mes.setText("保存");
						mes.setMessage("上書きしてよろいいですか？");
						if (mes.open() == SWT.CANCEL) {
							return;
						}
					}
					FileOutputStream fos = new FileOutputStream(saveFile);
					fos.write(fileImage.getFileImage());
					fos.close();				
				}
*/
				FileOutputStream fos = new FileOutputStream(projectDir + "/" + fileImage.getFileNmae());
				fos.write(fileImage.getFileImage());
				fos.close();
			}
		} catch (IOException ex) {
			ex.printStackTrace();
		}

	}
	
    /**
     * Zip ファイルの解凍メソッド
     * @param file 対象のZIPファイル
     * @throws ZipException 
     * @throws IOException 
     */
    public void unzip(File file) throws ZipException, IOException {

        // 対象のZipファイルと同名のディレクトリを作成する。
        String fileName = file.getName();
        int exindex = fileName.lastIndexOf(".");
        String baseDirName = fileName.substring(0, exindex);


		File baseDir = new File(file.getParent(), baseDirName);
/*		
		if (baseDir.exists()) {

		}else if (!baseDir.mkdir()) {
           throw new FileNotFoundException(baseDir + "の生成に失敗しました。");
        }
*/
        // Zip ファイルから ZipEntry を一つずつ取り出し、ファイルに保存していく。
        ZipFile zipFile = new ZipFile(file);
        Enumeration<? extends ZipEntry> entries = zipFile.entries();
        while (entries.hasMoreElements()) {
            ZipEntry ze = entries.nextElement();
            // 出力先ファイル
    		String projectDir = "";
    		//
    		if (project != null) {
    			 projectDir = project.getLocation().getDevice(); 
    			 for (int i = 0; i < project.getLocation().segmentCount(); i++) {
    				 projectDir = projectDir + "/" + project.getLocation().segment(i); 
    			}
    		}else{            
    			projectDir = baseDir.getPath();
    		}
    		projectDir = projectDir + "/" + "src";
    		// .javaはsrc の下に指定したパッケージを作成
    		if(ze.getName().substring(ze.getName().lastIndexOf(".") + 1).equals("java") && dataMap.get("package") != null){
        		projectDir = projectDir + "/" + dataMap.get("package").getValue();
        		projectDir = packageToPath(projectDir);
    		}
    		
            File outFile = new File(projectDir, ze.getName());
           
            
            if (ze.isDirectory()) {
                // ZipEntry がディレクトリの場合はディレクトリを作成。
                outFile.mkdirs();
            } else {

                BufferedInputStream bis = null;
                BufferedOutputStream bos = null;
                try {
                    // ZipFile から 対象ZipEntry の InputStream を取り出す。
                    InputStream is = zipFile.getInputStream(ze);
                    // 効率よく読み込むため BufferedInputStream でラップする。
                    bis = new BufferedInputStream(is);

                    if (!outFile.getParentFile().exists()) {
                        // 出力先ファイルの保存先ディレクトリが存在しない場合は、
                        // ディレクトリを作成しておく。
                        outFile.getParentFile().mkdirs();
                    }

                    // 出力先 OutputStream を作成。
                    bos = new BufferedOutputStream(new FileOutputStream(outFile));

                    // 入力ストリームから読み込み、出力ストリームへ書き込む。
                    int ava;
                    while ((ava = bis.available()) > 0) {
                        byte[] bs = new byte[ava];
                        // 入力
                        bis.read(bs);

                        // 出力
                        bos.write(bs);
                    }
                } catch (FileNotFoundException e) {
                    throw e;
                } catch (IOException e) {
                    throw e;
                } finally {
                    try {
                        if (bis != null)
                            // ストリームは必ず close する。
                            bis.close();
                    } catch (IOException e) {
                    }
                    try {
                        if (bos != null)
                            // ストリームは必ず close する。
                            bos.close();
                    } catch (IOException e) {
                    }
                }
            }
        }
    }
    
    public String packageToPath(String projectDir){
		StringBuffer projectDirSb = new StringBuffer();
		for(int i = 0; i < projectDir.length(); i++){
			if(projectDir.charAt(i) == '.'){
				projectDirSb.append("/");
			}else{
				projectDirSb.append(projectDir.charAt(i));
			}
		}
		return projectDirSb.toString();
    }
    
}
