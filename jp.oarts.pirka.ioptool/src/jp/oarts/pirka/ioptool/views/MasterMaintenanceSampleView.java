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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import jp.oarts.pirka.iop.tool.core.business.AttributeItem;
import jp.oarts.pirka.iop.tool.core.business.FileCreatorSampleModelerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.InterfaceProject;
import jp.oarts.pirka.iop.tool.core.business.ParameterChecker;
import jp.oarts.pirka.iop.tool.core.business.ParameterItem;
import jp.oarts.pirka.iop.tool.core.business.ParameterSimpleItem;
import jp.oarts.pirka.iop.tool.core.business.PluginManager;
import jp.oarts.pirka.iop.tool.core.general.constants.DbType;
import jp.oarts.pirka.iop.tool.core.general.constants.FieldType;
import jp.oarts.pirka.iop.tool.core.general.constants.ParameterType;
import jp.oarts.pirka.iop.tool.core.general.vo.AttributeData;
import jp.oarts.pirka.iop.tool.core.general.vo.AttributeFileImage;
import jp.oarts.pirka.iop.tool.core.general.vo.InterfaceDataItem;
import jp.oarts.pirka.iop.tool.core.general.vo.ParameterData;
import jp.oarts.pirka.iop.tool.core.plugin.file.db.DataBaseFileCreator;
import jp.oarts.pirka.iop.tool.core.plugin.file.db.VirtualDbTableFileCreator;
import jp.oarts.pirka.iop.tool.core.plugin.file.mnthtml.MntHtmlFileCreator;
import jp.oarts.pirka.iop.tool.core.plugin.sample.mnt.MstMntSample;

import org.eclipse.core.resources.IProject;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CCombo;
import org.eclipse.swt.custom.TableEditor;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;

/**
 * This sample class demonstrates how to plug-in a new workbench view. The view
 * shows data obtained from the model. The sample creates a dummy model on the
 * fly, but a real implementation would connect to the model available either in
 * this or another plug-in (e.g. the workspace). The view is connected to the
 * model using a content provider.
 * <p>
 * The view uses a label provider to define how model objects should be
 * presented in the view. Each view can present the same model objects using
 * different labels and icons, if needed. Alternatively, a single label provider
 * can be shared between views in order to ensure that objects of the same type
 * are presented in the same way everywhere.
 * <p>
 */

public class MasterMaintenanceSampleView extends ViewPart {

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.MasterMaintenanceSampleView";

	private TableViewer viewer;

	private Composite parent;
	public Label explanation;
	public IProject project;
	private InterfaceProject interfaceProject;
	private String parameterName;
	private AttributeFileImage fileImage;

	private CCombo interFace;
	Text packageName;
	private CCombo DataBaseName;
	private HashMap<String, ParameterData> dataMap;
	private LinkedHashMap<String, ParameterItem> paramMap;
	private LinkedHashMap<String, String> saveMap;

	// プラグイン識別名
	public static final String PLUGIN_NAME = "jp.oarts.ifop.tool.core.plugin.sample#MstMntSample";

	// プラグイン日本語名
	public static final String PLUGIN_NAME_JP = "マスターメンテナンスサンプル出力";

	// プラグイン識別名
	public static final String DB_PLUGIN_NAME = "jp.oarts.ifop.tool.core.plugin.file#DataBaseFileCreator";

	// プラグイン日本語名
	public static final String DB_PLUGIN_NAME_JP = "データベーステーブル定義ファイル出力";

	// プラグイン識別名
	public static final String HTML_PLUGIN_NAME = "jp.oarts.ifop.tool.core.plugin.file#MntHtmlFileCreator";

	// プラグイン日本語名
	public static final String HTML_PLUGIN_NAME_JP = "DBメンテナンスHTMLファイル出力";

	public static final String PRIMARY_KEY_ATTACH_NAME = "primaryKey";

	static final HashSet<String> paramerteNameSet;

	static {
		paramerteNameSet = new HashSet<String>();
		paramerteNameSet.add("targetInterface");
		paramerteNameSet.add("package");
		paramerteNameSet.add("db");
	}

	// 属性定義
	// ///////////////////////////////////////////////////////////////////
	private static AttributeItem[] attributeItems = new AttributeItem[] { //

	};
	private static ParameterItem[] parameterItems = new ParameterItem[] { //

	//
			new ParameterSimpleItem("targetInterface", "出力を行うインターフェース",
					"出力対象のインターフェースを指定します", ParameterType.INTERFACE, 0, null,
					new ParameterChecker() {

						@Override
						public void check(String value)
								throws InterfaceException {
							if (value == null || value.length() <= 0) {
								throw new InterfaceException("未入力です");
							}
						}
					}),
			//
			new ParameterSimpleItem("package", "パッケージ名",
					"出力されるクラスが属するパッケージ名を入力します", ParameterType.TEXT, null, null),
			//
			new ParameterSimpleItem("db", "データベース",
					"出力するソースファイルが使用するデータベースを指定します", ParameterType.DB, 0, null,
					new ParameterChecker() {

						@Override
						public void check(String value)
								throws InterfaceException {
							if (value == null || value.length() <= 0) {
								throw new InterfaceException("未入力です");
							}
						}
					})
	//
	};

	/**
	 * The constructor.
	 */
	public MasterMaintenanceSampleView() {

		dataMap = new HashMap<String, ParameterData>();
		paramMap = new LinkedHashMap<String, ParameterItem>();

		int index = 0;
		for (ParameterItem parameterItem : getParameterItems()) {
			dataMap.put(parameterItem.getName(), parameterItem
					.getDefaultValue());
			paramMap.put(parameterItem.getName(), (ParameterItem) parameterItem
					.clone());
			index++;
		}

	}

	/**
	 * This is a callback that will allow us to create the viewer and initialize
	 * it.
	 */
	public void createPartControl(Composite parent) {

		System.out.println("*** createPartControl ***");
		readIopConfig();

		this.parent = parent;
		// GridData gridData = new GridData();
		// gridData.verticalSpan = 2;
		GridLayout layout = new GridLayout();
		parent.setLayout(layout);

		// 1行目：タイトル
		Label title = new Label(parent, SWT.NULL);
		title.setFont(new Font(parent.getDisplay(), "", 14, SWT.NORMAL));
		title.setText("マスターメンテナンスサンプル出力");
		GridData titleGrid = new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING);
		title.setLayoutData(titleGrid);

		// 2行目：ボタン
		Composite buttonGroup = new Composite(parent, SWT.NONE);
		GridLayout buttonLayout = new GridLayout();
		buttonLayout.numColumns = 2;
		buttonGroup.setLayout(buttonLayout);
		GridData buttonGrid = new GridData(GridData.HORIZONTAL_ALIGN_END);
		buttonGroup.setLayoutData(buttonGrid);
		// Composite buttons = createRightAlignmentComposite(parent);
		Button startBtn = new Button(buttonGroup, SWT.PUSH);
		startBtn.setText("処理開始");
		startBtn.addSelectionListener(new SelectionListener() {
			public void widgetDefaultSelected(SelectionEvent e) {
				System.out.println("処理開始widgetDefaultSelected");
				if (fileImage != null) {
					// InterfaceProject interfaceProject = (InterfaceProject)
					// getSession(Define.PROJECT_SESSION_NAME);
					saveMap = new LinkedHashMap<String, String>();

					String selectInterface = "";
					int selectedListIndex = interFace.getSelectionIndex();
					if (selectedListIndex != -1) {
						selectInterface = interFace.getItem(selectedListIndex);
					}
					saveMap.put("targetInterface", selectInterface);

					saveMap.put("package", packageName.getText());

					String selectDb = "";
					selectedListIndex = DataBaseName.getSelectionIndex();
					if (selectedListIndex != -1) {
						selectDb = DataBaseName.getItem(selectedListIndex);
					}
					for (DbType type : DbType.values()) {
						if (type.getName().equals(selectDb)) {
							selectDb = type.name();
							break;
						}
					}
					saveMap.put("db", selectDb);
					boolean errorFlag = remakeDataMap();

					if (errorFlag == false) {
						try {
							MstMntSample mms = new MstMntSample();
							fileImage = mms.create(dataMap, interfaceProject);
						} catch (InterfaceException ex) {
							ex.printStackTrace();
						}
						if (fileImage != null) {

							saveFile(e, fileImage);
							// PirkaFileDownloaderFromBytes download = new
							// PirkaFileDownloaderFromBytes(fileImage.getFileNmae(),
							// fileImage
							// .getFileImage());
							// fileImage = null;
							// return download;
						} else {
							// return this;
						}
					}
				}

			}

			public void widgetSelected(SelectionEvent e) {
				System.out.println("処理開始widgetSelected");
				// InterfaceProject interfaceProject = (InterfaceProject)
				// getSession(Define.PROJECT_SESSION_NAME);
				saveMap = new LinkedHashMap<String, String>();

				String selectInterface = "";
				int selectedListIndex = interFace.getSelectionIndex();
				if (selectedListIndex != -1) {
					selectInterface = interFace.getItem(selectedListIndex);
				}
				saveMap.put("targetInterface", selectInterface);

				saveMap.put("package", packageName.getText());

				String selectDb = "";
				selectedListIndex = DataBaseName.getSelectionIndex();
				if (selectedListIndex != -1) {
					selectDb = DataBaseName.getItem(selectedListIndex);
				}
				for (DbType type : DbType.values()) {
					if (type.getName().equals(selectDb)) {
						selectDb = type.name();
						break;
					}
				}
				saveMap.put("db", selectDb);
				boolean errorFlag = remakeDataMap();

				if (errorFlag == false) {
					try {
						MstMntSample mms = new MstMntSample();
						fileImage = mms.create(dataMap, interfaceProject);
					} catch (InterfaceException ex) {
						ex.printStackTrace();
					}
					if (fileImage != null) {
						saveFile(e, fileImage);
						// PirkaFileDownloaderFromBytes download = new
						// PirkaFileDownloaderFromBytes(fileImage.getFileNmae(),
						// fileImage
						// .getFileImage());
						// fileImage = null;
						// return download;
					} else {
						// return this;
					}
				}

			}
		});

		Button returnBtn = new Button(buttonGroup, SWT.PUSH);
		returnBtn.setText("戻る");

		// 3行目：
		Composite explanationGroup = new Composite(parent, SWT.NONE);
		GridLayout explanationlayout = new GridLayout();
		explanationlayout.marginRight = 250;
		explanationlayout.numColumns = 5;
		explanationGroup.setLayout(explanationlayout);

		GridData explanationGrid = new GridData(
				GridData.HORIZONTAL_ALIGN_CENTER);
		explanationGroup.setLayoutData(explanationGrid);
		Label explanationLabel = new Label(explanationGroup, SWT.NULL);
		String explanationValue = "【説明】" + "\r\n"
				+ "データベーステーブル・マスタメンテナンスに必要なHTMLファイル、" + "\r\n"
				+ "サンプルソースファイル・データベーステーブル定義ファイル等の" + "\r\n" + "各種ファイルを出力します。"
				+ "\r\n" + "\r\n" + "出力を行うインターフェイスには" + "\r\n"
				+ "　『DBメンテナンスHTMLファイル出力』、" + "\r\n" + "　『データベーステーブル定義ファイル出力』が"
				+ "\r\n" + "アタッチされている必要があります。" + "\r\n" + "\r\n"
				+ "※データベースに存在する一部のデータ型に対応していません。" + "\r\n"
				+ "　動作時にエラーが発生するときはソースコードの修正が必要です。" + "\r\n";
		explanationLabel.setText(explanationValue);
		GridData data = new GridData();
		data.horizontalSpan = 5;
		explanationLabel.setLayoutData(data);

		// 4行目：パラメータ
		// Composite parameterGroup = new Composite(parent, SWT.NONE);
		// GridLayout parameterlayout = new GridLayout();
		// parameterlayout.marginRight = 500;
		// parameterlayout.numColumns = 2;
		// parameterlayout.setLayout(explanationlayout);
		// GridData parameterGrid = new
		// GridData(GridData.HORIZONTAL_ALIGN_CENTER);
		explanationGroup.setLayoutData(explanationGrid);
		Label parameterLabel = new Label(explanationGroup, SWT.NULL);
		parameterLabel.setText("【パラメーター】");
		Label parameterNameLabel = new Label(explanationGroup, SWT.NULL);
		Button saveBtn = new Button(explanationGroup, SWT.PUSH);
		saveBtn.setText("保存");
		saveBtn.addSelectionListener(new SelectionListener() {
			public void widgetDefaultSelected(SelectionEvent e) {
				System.out.println("保存widgetDefaultSelected");
				saveMap = new LinkedHashMap<String, String>();

				String selectInterface = "";
				int selectedListIndex = interFace.getSelectionIndex();
				if (selectedListIndex != -1) {
					selectInterface = interFace.getItem(selectedListIndex);
				}
				saveMap.put("targetInterface", selectInterface);

				saveMap.put("package", packageName.getText());

				String selectDb = "";
				selectedListIndex = DataBaseName.getSelectionIndex();
				if (selectedListIndex != -1) {
					selectDb = DataBaseName.getItem(selectedListIndex);
				}
				for (DbType type : DbType.values()) {
					if (type.getName().equals(selectDb)) {
						selectDb = type.name();
						break;
					}
				}
				saveMap.put("db", selectDb);
				boolean errorFlag = remakeDataMap();
				if (errorFlag == false) {
					try {
						IWorkbench workbench = PlatformUI.getWorkbench();
						IWorkbenchWindow window = workbench
								.getActiveWorkbenchWindow();
						IWorkbenchPage workBenchPage = window.getActivePage();
						// IDを指定してビューを開く
						ParameterSaveView viewPart = (ParameterSaveView) workBenchPage
								.showView("jp.oarts.pirka.ioptool.views.ParameterSaveView");
//						viewPart.init(PLUGIN_NAME, parameterName, dataMap);
						viewPart.project = project;
						viewPart.setFocus();
					} catch (PartInitException ex) {
						ex.printStackTrace();
					}
				}
			}

			public void widgetSelected(SelectionEvent e) {
				System.out.println("保存widgetSelected");
				saveMap = new LinkedHashMap<String, String>();

				String selectInterface = "";
				int selectedListIndex = interFace.getSelectionIndex();
				if (selectedListIndex != -1) {
					selectInterface = interFace.getItem(selectedListIndex);
				}
				saveMap.put("targetInterface", selectInterface);

				saveMap.put("package", packageName.getText());

				String selectDb = "";
				selectedListIndex = DataBaseName.getSelectionIndex();
				if (selectedListIndex != -1) {
					selectDb = DataBaseName.getItem(selectedListIndex);
				}
				for (DbType type : DbType.values()) {
					if (type.getName().equals(selectDb)) {
						selectDb = type.name();
						break;
					}
				}
				saveMap.put("db", selectDb);
				boolean errorFlag = remakeDataMap();
				if (errorFlag == false) {
					try {
						IWorkbench workbench = PlatformUI.getWorkbench();
						IWorkbenchWindow window = workbench
								.getActiveWorkbenchWindow();
						IWorkbenchPage workBenchPage = window.getActivePage();
						// IDを指定してビューを開く
						ParameterSaveView viewPart = (ParameterSaveView) workBenchPage
								.showView("jp.oarts.pirka.ioptool.views.ParameterSaveView");
//						viewPart.init(PLUGIN_NAME, parameterName, dataMap);
						viewPart.project = project;
						viewPart.setFocus();
					} catch (PartInitException ex) {
						ex.printStackTrace();
					}
				}
			}
		});

		String[] parameterNames = interfaceProject.getParameterDataManager()
				.getParameterFileListString(PLUGIN_NAME);
		if (parameterNames.length > 0) {
			Button loadBtn = new Button(explanationGroup, SWT.PUSH);
			loadBtn.setText("読込");
			loadBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
					System.out.println("読込widgetDefaultSelected");
					try {
						IWorkbench workbench = PlatformUI.getWorkbench();
						IWorkbenchWindow window = workbench
								.getActiveWorkbenchWindow();
						IWorkbenchPage workBenchPage = window.getActivePage();
						// IDを指定してビューを開く
						ParameterLoadView viewPart = (ParameterLoadView) workBenchPage
								.showView("jp.oarts.pirka.ioptool.views.ParameterLoadView");
//						viewPart.init(PLUGIN_NAME, parameterName);
						viewPart.project = project;
						viewPart.setFocus();
					} catch (PartInitException ex) {
						ex.printStackTrace();
					}
				}

				public void widgetSelected(SelectionEvent e) {
					System.out.println("読込widgetSelected");
					try {
						IWorkbench workbench = PlatformUI.getWorkbench();
						IWorkbenchWindow window = workbench
								.getActiveWorkbenchWindow();
						IWorkbenchPage workBenchPage = window.getActivePage();
						// IDを指定してビューを開く
						ParameterLoadView viewPart = (ParameterLoadView) workBenchPage
								.showView("jp.oarts.pirka.ioptool.views.ParameterLoadView");
//						viewPart.init(PLUGIN_NAME, parameterName);
						viewPart.project = project;
						viewPart.setFocus();
					} catch (PartInitException ex) {
						ex.printStackTrace();
					}
				}
			});
		} else {

		}

		if (parameterName == null || parameterName.trim().length() <= 0) {

		} else {
			Button deleteBtn = new Button(explanationGroup, SWT.PUSH);
			parameterNameLabel.setText("(" + parameterName + ")");
			deleteBtn.setText("削除");
			deleteBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
					System.out.println("削除widgetDefaultSelected");
					deleteParemeter(e);
				}

				public void widgetSelected(SelectionEvent e) {
					System.out.println("削除widgetSelected");
					deleteParemeter(e);

				}
			});
		}

		// iopConfig.xmlに設定されているインターフェースの一覧表示部設定
		viewer = new TableViewer(parent, SWT.BORDER | SWT.FULL_SELECTION);
		Table table = viewer.getTable();
		// tableGrid.horizontalSpan = 4;
		// tableGrid.horizontalAlignment = GridData.FILL;
		// tableGrid.verticalAlignment = GridData.FILL;
		// GridData tableGrid = new GridData(GridData.HORIZONTAL_ALIGN_CENTER);
		explanationGrid = new GridData(GridData.HORIZONTAL_ALIGN_CENTER);
		explanationGrid.grabExcessHorizontalSpace = true;
		// explanationGrid.grabExcessVerticalSpace = false;
		table.setLayoutData(explanationGrid);
		table.setLinesVisible(true);

		TableColumn column1 = new TableColumn(table, SWT.NULL);
		column1.setWidth(200);
		TableColumn column2 = new TableColumn(table, SWT.NULL);
		column2.setWidth(400);

		TableItem item1 = new TableItem(table, SWT.NULL);
		item1.setText(0, "出力を行うインターフェイス");
		interFace = new CCombo(table, SWT.NONE);
		DecimalFormat fmt = new DecimalFormat("0000");
		// TODO インターフェイス取得
		// interfaceProject = new InterfaceProject("IF 1", "テストIF1", "");
		try {
			InterfaceDataManager interfaceDataManager = interfaceProject
					.getInterfaceDataManager();
			/*
			 * InterfaceData id01 = interfaceDataManager.createInterfaceData();
			 * 
			 * id01.setName("syouhin"); id01.setNameJp("商品");
			 * 
			 * InterfaceDataMyItem myItem = new InterfaceDataMyItem("no",
			 * "商品番号", FieldType.STRING, 5L, 0,false); id01.addMyItem(myItem);
			 * 
			 * myItem = new InterfaceDataMyItem("name", "商品名", FieldType.STRING,
			 * 30L, 0,false); id01.addMyItem(myItem);
			 * 
			 * myItem = new InterfaceDataMyItem("price", "単価", FieldType.NUM,
			 * 8L, 0,false); id01.addMyItem(myItem);
			 * 
			 * myItem = new InterfaceDataMyItem("insertDate", "登録日付",
			 * FieldType.DATE_TIME, 0L, 0,false); id01.addMyItem(myItem);
			 * 
			 * id01.sysout();
			 * 
			 * InterfaceData id02 = interfaceDataManager.createInterfaceData();
			 * 
			 * id02.setName("syouhinEx"); id02.setNameJp("商品拡張");
			 * 
			 * id02.includeInterfaceData(id01.getDataId());
			 * 
			 * InterfaceDataItem item = id02.getItem(2); item.setName("aaaa");
			 * item.setNameJp("商品名ふぁよ"); item.setUseNameJp(true);
			 * id02.updateItem(item);
			 * 
			 * id02.includeInterfaceData(id01.getDataId()); item =
			 * id02.getItem(5); item.setNameJp("商品名ふぁよ"); item.setEnable(false);
			 * id02.updateItem(item);
			 */

			for (Integer dataId : interfaceDataManager
					.getInterfaceDataIdListOrderByName()) {
				InterfaceData interfaceData = interfaceDataManager
						.getInterfaceData(dataId);
				String value = interfaceData.getName() + " ( "
						+ fmt.format(interfaceData.getDataId()) + " : "
						+ interfaceData.getNameJp() + " )";
				interFace.add(value);
			}
		} catch (InterfaceException e) {
			throw new RuntimeException(e);
		}

		TableEditor editor = new TableEditor(table);
		editor.grabHorizontal = true;
		editor.setEditor(interFace, item1, 1);

		TableItem item2 = new TableItem(table, SWT.NULL);
		packageName = new Text(table, SWT.NONE);

		item2.setText(0, "パッケージ名");
		editor = new TableEditor(table);
		editor.grabHorizontal = true;
		editor.setEditor(packageName, item2, 1);

		TableItem item3 = new TableItem(table, SWT.NULL);
		item3.setText(0, "データベース名");
		DataBaseName = new CCombo(table, SWT.NONE);
		for (DbType type : DbType.values()) {
			DataBaseName.add(type.getName());
		}

		editor = new TableEditor(table);
		editor.grabHorizontal = true;
		editor.setEditor(DataBaseName, item3, 1);

		// 5行目：タイトル
		Label attention = new Label(parent, SWT.NULL);
		attention.setText("※パラメータの保存：生成されるファイル毎に上記パラメータをプロジェクトファイルに保存します");
		GridData attentionGrid = new GridData(GridData.HORIZONTAL_ALIGN_CENTER);
		attention.setLayoutData(attentionGrid);

		// viewer.setContentProvider(new ArrayContentProvider());
		// viewer.setLabelProvider(new ViewLabelProvider());
		parent.layout();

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
		if (project == null) {
			/*
			 * projectDir = project.getLocation().getDevice(); for (int i = 0; i
			 * < project.getLocation().segmentCount(); i++) { projectDir =
			 * projectDir + "/" + project.getLocation().segment(i); }
			 * 
			 * // TODO iopConfig.xml が存在しないときの処理を実装すること configFileName =
			 * "iopConfig.xml"; File configFile = new File(projectDir + "/" +
			 * configFileName); if (!configFile.exists()) {
			 * showMessage("選択したプロジェクトには、iopConfigが有りません。作成してください。");
			 * System.out.println("iopConfigがない！"); }
			 */
			interfaceProject = null;// = new InterfaceProject("","","");

			try {
				// is = new FileInputStream(projectDir + "/" + configFileName);
				is = new FileInputStream(
						"C:/Users/amano/Desktop/newProject.xml");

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
					interfaceProject = InterfaceProject.fromXml(baos
							.toByteArray());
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

	public boolean remakeDataMap() {
		HashMap<String, ParameterData> keepDataMap = (HashMap<String, ParameterData>) dataMap
				.clone();
		dataMap.clear();

		// エラーチェック
		boolean errorFlag = false;
		int index = 0;

		for (String paramKey : paramMap.keySet()) {

			ParameterItem parameterItem = paramMap.get(paramKey);

			String fieldNmae = getFieldName(parameterItem.getParameterType());
			String text = null;
			ParameterData value = null;
			try {
				switch (parameterItem.getParameterType()) {
				case TEXT:
					text = saveMap.get(paramKey);
					parameterItem.check(text);
					value = new ParameterData(text);
					break;

				/*
				 * case FILE: byte[] fileImage = new byte[0]; text =
				 * saveMap.get(paramKey); if (text == null || text.length() <=
				 * 0) { if (keepDataMap.containsKey(paramKey)) { ParameterData
				 * tempParamData = keepDataMap.get(paramKey); text =
				 * tempParamData == null ? "" : tempParamData.getValue();
				 * fileImage = tempParamData == null ? null :
				 * tempParamData.getFileImage(); } } else { InputStream is =
				 * null; ByteArrayOutputStream baos = null; byte[] buff = new
				 * byte[4096]; try { try { is =
				 * itemFm.getInputStream(fieldNmae); if (is != null) { try {
				 * baos = new ByteArrayOutputStream(); while (true) { int length
				 * = is.read(buff); if (length <= 0) { break; }
				 * 
				 * baos.write(buff, 0, length); }
				 * 
				 * fileImage = baos.toByteArray(); } finally { if (baos != null)
				 * { baos.close(); } } } } finally { if (is != null) {
				 * is.close(); } }
				 * 
				 * } catch (IOException e) { throw new
				 * InterfaceException("アップロードファイルの取得に失敗しました", e); } }
				 * parameterItem.check(text); value = new ParameterData(text,
				 * fileImage); break;
				 */
				case INTERFACE:
					text = saveMap.get(paramKey);
					parameterItem.check(text);
					text = text.substring(text.lastIndexOf("(") + 1,
							text.lastIndexOf(":")).trim();
					value = new ParameterData(text);
					break;

				case DB:
					text = saveMap.get(paramKey);
					parameterItem.check(text);
					value = new ParameterData(text);
					break;

				case SELECT:
					text = saveMap.get(paramKey);
					parameterItem.check(text);
					value = new ParameterData(text);
					break;

				case TEXT_AREA:
					text = saveMap.get(paramKey);
					parameterItem.check(text);
					value = new ParameterData(text);
					break;
				/*
				 * case CHECK: value = new ParameterData((Boolean)
				 * saveMap.get(paramKey)); break;
				 */
				}

				if (value != null) {

					dataMap.put(parameterItem.getName(), value);
				}

			} catch (InterfaceException e) {
				errorFlag = true;
				showMessage(parameterItem.getNameJp() + "" + e.getMessage());
				// itemFm.setError(fieldNmae, true);
			}
		}

		// InterfaceProject interfaceProject = (InterfaceProject)
		// getSession(Define.PROJECT_SESSION_NAME);
		// interfaceProject = new InterfaceProject("IF 1", "テストIF1", "");

		if (!errorFlag) {

			List<String> errorKeyList = new LinkedList<String>();
			try {
				checkParameter(dataMap, interfaceProject, errorKeyList);
			} catch (InterfaceException e) {
				errorFlag = true;
				showMessage(e.getMessage());
				index = 0;
				// for (ParameterItem parameterItem : getParameterItems()) {
				// FieldMap itemFm = itemFms[index++];

				// if (errorKeyList.contains(parameterItem.getName())) {
				// itemFm.setError(getFieldName(parameterItem.getParameterType()),
				// true);
				// }
				// }
			}
		}
		return errorFlag;
	}

	public void checkParameter(HashMap<String, ParameterData> dataMap,
			InterfaceProject interfaceProject, List<String> errrorKeyList)
			throws InterfaceException {

		ParameterData targetInterfaceId = dataMap.get("targetInterface");
		ParameterData packageName = dataMap.get("package");
		ParameterData db = dataMap.get("db");

		List<String> errrorKeyTempList = new LinkedList<String>();
		HashMap<String, ParameterData> paramMap = new HashMap<String, ParameterData>();

		try {
			FileCreatorSampleModelerPlugin plugin = null;

			InterfaceData interfaceData = null;
			if (targetInterfaceId != null) {
				interfaceData = interfaceProject.getInterfaceDataManager()
						.getInterfaceData(targetInterfaceId.getValueInt());

				interfaceData.attach(DB_PLUGIN_NAME);
			}

			// データベース定義
			paramMap.clear();
			paramMap.put("targetInterface", targetInterfaceId);
			paramMap.put("db", db);
			// plugin = new DataBaseFileCreator();
			// plugin.checkParameter(paramMap,
			// interfaceProject,errrorKeyTempList);
			checkDBParameter(paramMap, interfaceProject, errrorKeyTempList);

			// DAO
			paramMap.clear();
			paramMap.put("targetInterface", targetInterfaceId);
			paramMap.put("package", packageName);
			paramMap.put("db", db);
			paramMap.put("common", new ParameterData(true));
			// plugin = new DaoFileCreator();
			// plugin.checkParameter(paramMap, interfaceProject,
			// errrorKeyTempList);
			checkDaoParameter(paramMap, interfaceProject, errrorKeyTempList);

			// VO
			paramMap.clear();
			paramMap.put("targetInterface", targetInterfaceId);
			paramMap.put("package", packageName);
			// plugin = new ValueObjectJavaFileCreator();
			// plugin.checkParameter(paramMap, interfaceProject,
			// errrorKeyTempList);
			checkVoParameter(paramMap, interfaceProject, errrorKeyTempList);

			// HTML
			paramMap.clear();
			paramMap.put("targetInterface", targetInterfaceId);
			paramMap.put("list", new ParameterData(true));
			paramMap.put("reference", new ParameterData(true));
			paramMap.put("insert", new ParameterData(true));
			paramMap.put("update", new ParameterData(true));
			// plugin = new MntHtmlFileCreator();
			// plugin.checkParameter(paramMap, interfaceProject,
			// errrorKeyTempList);
			checkHtmlParameter(paramMap, interfaceProject, errrorKeyTempList);

			// HTML java
			paramMap.clear();
			paramMap.put("targetInterface", targetInterfaceId);
			paramMap.put("package", packageName);
			paramMap.put("list", new ParameterData(true));
			paramMap.put("reference", new ParameterData(true));
			paramMap.put("insert", new ParameterData(true));
			paramMap.put("update", new ParameterData(true));
			// plugin = new MntHtmlJavaFileCreator();
			// plugin.checkParameter(paramMap, interfaceProject,
			// errrorKeyTempList);
			checkHtmlJavaParameter(paramMap, interfaceProject,
					errrorKeyTempList);

		} catch (InterfaceException e) {
			HashSet<String> set = new HashSet<String>();

			for (String keyName : errrorKeyTempList) {
				if (paramerteNameSet.contains(keyName)
						&& !set.contains(keyName)) {
					set.add(keyName);
				}
			}
			for (String keyName : set) {
				errrorKeyList.add(keyName);
			}
			throw e;
		}
	}

	public ParameterItem[] getParameterItems() {
		return parameterItems;
	}

	/**
	 * 
	 * @param type
	 * @return
	 */
	private String getFieldName(ParameterType type) {
		String fieldNmae = "";
		switch (type) {
		case BUTTON:
			fieldNmae = "attributeButton";
			break;
		case TEXT:
			fieldNmae = "attributeText";
			break;
		case FILE:
			fieldNmae = "attributeFile";
			break;
		case INTERFACE:
			fieldNmae = "attributeSelect";
			break;
		case DB:
			fieldNmae = "attributeSelect";
			break;
		case SELECT:
			fieldNmae = "attributeSelect";
			break;
		case TEXT_AREA:
			fieldNmae = "attributeTextArea";
			break;
		case CHECK:
			fieldNmae = "attributeCheckBox";
		}
		return fieldNmae;
	}

	public void checkDBParameter(HashMap<String, ParameterData> dataMap,
			InterfaceProject interfaceProject, List<String> errrorKeyList)
			throws InterfaceException {

		ParameterData targetInterfaceId = dataMap.get("targetInterface");
		InterfaceData interfaceData = null;
		if (targetInterfaceId != null) {
			interfaceData = interfaceProject.getInterfaceDataManager()
					.getInterfaceData(targetInterfaceId.getValueInt());

			interfaceData.attach(DB_PLUGIN_NAME);

			if (!interfaceData.isAttached(DB_PLUGIN_NAME)) {
				throw new InterfaceException("指定されたインターフェースには『"
						+ DB_PLUGIN_NAME_JP + "』をアタッチする必要があります");
			}

			// IopUtil.checkAttach(targetInterfaceId.getValueInt(),
			// interfaceProject);
			checkAttach(targetInterfaceId.getValueInt(), interfaceProject);

			Integer[] itemIds = interfaceData.getEnableItemIdList();

			// プライマリーキー存在チェック
			int keyCount = 0;
			for (Integer itemId : itemIds) {
				AttributeData primaryKey = interfaceData.getAttribute(itemId,
						DB_PLUGIN_NAME, PRIMARY_KEY_ATTACH_NAME);
				if (primaryKey != null && primaryKey.getValueBoolean()) {
					keyCount++;
				}
			}
			// if (keyCount <= 0) {
			// throw new InterfaceException("指定されたインターフェースには主キーが設定されていません");
			// }

			// 項目チェック
			for (Integer itemId : itemIds) {

				InterfaceDataItem item = interfaceData.getItem(itemId);
				AttributeData dokujiType = interfaceData.getAttribute(itemId,
						DB_PLUGIN_NAME, "dokujiType");

				if (dokujiType == null
						|| dokujiType.getValue().trim().length() <= 0) {

					if ((item.getType() == FieldType.STRING
							|| item.getType() == FieldType.NUM || item
							.getType() == FieldType.IMAGE)) {
						if (item.getLength() <= 0) {
							throw new InterfaceException(
									"指定されたインターフェースの項目長が必要な項目に0以下の値が設定されています");
						}
					}

					if ((item.getType() == FieldType.NUM)) {
						if (item.getLength() < item.getSubLength()) {
							throw new InterfaceException(
									"指定されたインターフェースに小数桁数が全体の桁数より大きい数値項目があります");
						}
					}
				}
			}
		}

		String db = dataMap.get("db").getValue();
		if ("".equals(db)) {
			throw new InterfaceException("データベースが選択されていません");
		}

	}

	/**
	 * インターフェースにアッタチされているデータの整合性チェックを行う
	 * 
	 * @param dataId
	 *            チェック対象のインターフェースID
	 * @param interfaceProject
	 *            プロジェクト
	 * @param pluginName
	 *            チェック対象のプラグイン名
	 * @throws InterfaceException
	 */
	public static void checkAttach(int dataId, InterfaceProject interfaceProject)
			throws InterfaceException {

		try {

			HashMap<String, TreeMap<Integer, HashMap<String, AttributeData>>> dataMap = new HashMap<String, TreeMap<Integer, HashMap<String, AttributeData>>>();

			InterfaceData ifData = interfaceProject.getInterfaceDataManager()
					.getInterfaceData(dataId);

			for (Integer itemId : ifData.getAllItemIdList()) {

				InterfaceDataItem item = ifData.getItem(itemId);

				for (String attachName : ifData.getAttachList()) {

					TreeMap<Integer, HashMap<String, AttributeData>> aDataMap = null;
					if (dataMap.containsKey(attachName)) {
						aDataMap = dataMap.get(attachName);
					} else {
						aDataMap = new TreeMap<Integer, HashMap<String, AttributeData>>();
						dataMap.put(attachName, aDataMap);
					}

					HashMap<String, AttributeData> itemDataMap = new HashMap<String, AttributeData>();
					aDataMap.put(itemId, itemDataMap);

					FileCreatorSampleModelerPlugin plugin = PluginManager
							.getInstance().getAttachPlugin(attachName);

					if (plugin.useDisableItemsAttribute() || item.isEnable()) {
						for (AttributeItem aItem : plugin.getAttributeItems()) {
							AttributeData attributeData = ifData.getAttribute(
									itemId, attachName, aItem.getName());
							if (attributeData == null) {
								itemDataMap.put(aItem.getName(), aItem
										.getDefaultValue());
							} else {
								itemDataMap.put(aItem.getName(), attributeData);
							}
							aItem.check(attributeData.getValue(), item);
						}

						plugin.checkAttribute(dataId, itemId, itemDataMap,
								interfaceProject);
					}
				}
			}

			for (String attachName : ifData.getAttachList()) {
				FileCreatorSampleModelerPlugin plugin = PluginManager
						.getInstance().getAttachPlugin(attachName);
				plugin.checkAttribute(dataId, dataMap, interfaceProject);
			}

		} catch (InterfaceException e) {
			throw new InterfaceException("アタッチされている属性に誤りがあります "
					+ e.getMessage());
		}
	}

	public void checkDaoParameter(HashMap<String, ParameterData> dataMap,
			InterfaceProject interfaceProject, List<String> errrorKeyList)
			throws InterfaceException {

		ParameterData targetInterfaceId = dataMap.get("targetInterface");
		InterfaceData interfaceData = null;
		if (targetInterfaceId != null) {
			interfaceData = interfaceProject.getInterfaceDataManager()
					.getInterfaceData(targetInterfaceId.getValueInt());

			if (!interfaceData.isAttached(DataBaseFileCreator.PLUGIN_NAME)) {
				throw new InterfaceException("指定されたインターフェースには『"
						+ DataBaseFileCreator.PLUGIN_NAME_JP
						+ "』をアッタッチする必要があります");
			}
			Integer[] itemIds = interfaceData.getEnableItemIdList();

			checkAttach(targetInterfaceId.getValueInt(), interfaceProject);

			// プライマリーキー存在チェック
			int keyCount = 0;
			for (Integer itemId : itemIds) {
				AttributeData primaryKey = interfaceData.getAttribute(itemId,
						DataBaseFileCreator.PLUGIN_NAME, "primaryKey");
				if (primaryKey != null && primaryKey.getValueBoolean()) {
					keyCount++;
				}
			}
			if (keyCount <= 0) {
				throw new InterfaceException("指定されたインターフェースには主キーが設定されていません");
			}

			// 項目チェック
			for (Integer itemId : itemIds) {
				InterfaceDataItem item = interfaceData.getItem(itemId);
				if ((item.getType() == FieldType.STRING
						|| item.getType() == FieldType.NUM || item.getType() == FieldType.IMAGE)) {
					if (item.getLength() <= 0) {
						throw new InterfaceException(
								"指定されたインターフェースの項目長が必要な項目に0以下の値が設定されています");
					}
				}
				if ((item.getType() == FieldType.NUM)) {
					if (item.getLength() < item.getSubLength()) {
						throw new InterfaceException(
								"指定されたインターフェースに小数桁数が全体の桁数より大きい数値項目があります");
					}
				}
			}

		}

		String db = dataMap.get("db").getValue();
		if ("".equals(db)) {
			throw new InterfaceException("データベースが選択されていません");
		}

	}

	public void checkVoParameter(HashMap<String, ParameterData> dataMap,
			InterfaceProject interfaceProject, List<String> errrorKeyList)
			throws InterfaceException {

		ParameterData targetInterfaceId = dataMap.get("targetInterface");
		InterfaceData interfaceData = null;

		if (targetInterfaceId != null) {
			interfaceData = interfaceProject.getInterfaceDataManager()
					.getInterfaceData(targetInterfaceId.getValueInt());

			// 仮想データベーステーブルがアタッチされていたら整合性チェックを行うこと
			if (interfaceData.isAttached(VirtualDbTableFileCreator.PLUGIN_NAME)) {
				checkAttach(targetInterfaceId.getValueInt(), interfaceProject);
			}
		}

	}

	public void checkHtmlParameter(HashMap<String, ParameterData> dataMap,
			InterfaceProject interfaceProject, List<String> errrorKeyList)
			throws InterfaceException {

		ParameterData targetInterfaceId = dataMap.get("targetInterface");
		InterfaceData interfaceData = null;
		if (targetInterfaceId != null) {
			interfaceData = interfaceProject.getInterfaceDataManager()
					.getInterfaceData(targetInterfaceId.getValueInt());
		}
		if (interfaceData != null) {
			if (!interfaceData.isAttached(HTML_PLUGIN_NAME)) {
				throw new InterfaceException("指定されたインターフェースには『"
						+ HTML_PLUGIN_NAME_JP + "』をアッタッチする必要があります");
			}

			checkAttach(targetInterfaceId.getValueInt(), interfaceProject);

			Integer[] itemIds = interfaceData.getEnableItemIdList();

			// 項目チェック
			for (Integer itemId : itemIds) {
				InterfaceDataItem item = interfaceData.getItem(itemId);
				AttributeData controlType = interfaceData.getAttribute(itemId,
						HTML_PLUGIN_NAME, "controlType");

				if (controlType != null
						&& !"nonUse".equals(controlType.getValue())) {

					if (item.getType() == FieldType.STRING) {
						if (!"text".equals(controlType.getValue())
								&& !"textarea".equals(controlType.getValue())
								&& !"select".equals(controlType.getValue())) {
							throw new InterfaceException(
									"指定されたインターフェースでは文字列項目に使用できないコントロールが設定されています");
						}
						if (item.getLength() <= 0) {
							throw new InterfaceException(
									"指定されたインターフェースの項目長が必要な項目に0以下の値が設定されています");
						}
					}

					if (item.getType() == FieldType.NUM) {
						if (!"text".equals(controlType.getValue())) {
							throw new InterfaceException(
									"指定されたインターフェースでは数値項目に使用できないコントロールが設定されています");
						}
						if (item.getLength() <= 0) {
							throw new InterfaceException(
									"指定されたインターフェースの項目長が必要な項目に0以下の値が設定されています");
						}
						if (item.getLength() < item.getSubLength()) {
							throw new InterfaceException(
									"指定されたインターフェースに小数桁数が全体の桁数より大きい数値項目があります");
						}
					}

					if (item.getType() == FieldType.DATE) {
						if (!"text".equals(controlType.getValue())) {
							throw new InterfaceException(
									"指定されたインターフェースでは日付項目に使用できないコントロールが設定されています");
						}
					}

					if (item.getType() == FieldType.TIME) {
						if (!"text".equals(controlType.getValue())) {
							throw new InterfaceException(
									"指定されたインターフェースでは時間項目に使用できないコントロールが設定されています");
						}
					}

					if (item.getType() == FieldType.DATE_TIME) {
						if (!"text".equals(controlType.getValue())) {
							throw new InterfaceException(
									"指定されたインターフェースでは日時項目に使用できないコントロールが設定されています");
						}
					}

					if (item.getType() == FieldType.BOOLEAN) {
						if (!"checkbox".equals(controlType.getValue())) {
							throw new InterfaceException(
									"指定されたインターフェースでは真偽項目に使用できないコントロールが設定されています");
						}
					}

					if (item.getType() == FieldType.IMAGE) {
						throw new InterfaceException(
								"指定されたインターフェースではイメージ項目が使用されています");
					}
				}
			}
		}

	}

	public void checkHtmlJavaParameter(HashMap<String, ParameterData> dataMap,
			InterfaceProject interfaceProject, List<String> errrorKeyList)
			throws InterfaceException {

		ParameterData targetInterfaceId = dataMap.get("targetInterface");
		InterfaceData interfaceData = null;
		if (targetInterfaceId != null) {
			interfaceData = interfaceProject.getInterfaceDataManager()
					.getInterfaceData(targetInterfaceId.getValueInt());
		}

		if (interfaceData == null
				|| !interfaceData.isAttached(MntHtmlFileCreator.PLUGIN_NAME)) {
			throw new InterfaceException("指定されたインターフェースには『"
					+ MntHtmlFileCreator.PLUGIN_NAME_JP + "』をアッタッチする必要があります");
		}

		if (interfaceData == null
				|| !interfaceData.isAttached(DataBaseFileCreator.PLUGIN_NAME)) {
			throw new InterfaceException("指定されたインターフェースには『"
					+ DataBaseFileCreator.PLUGIN_NAME_JP + "』をアッタッチする必要があります");
		}

		checkAttach(targetInterfaceId.getValueInt(), interfaceProject);

		Integer[] itemIds = interfaceData.getEnableItemIdList();

		// プライマリーキー存在チェック
		int keyCount = 0;
		for (Integer itemId : itemIds) {
			AttributeData primaryKey = interfaceData.getAttribute(itemId,
					DataBaseFileCreator.PLUGIN_NAME, "primaryKey");
			if (primaryKey != null && primaryKey.getValueBoolean()) {
				keyCount++;
			}
		}
		if (keyCount <= 0) {
			throw new InterfaceException("指定されたインターフェースには主キーが設定されていません");
		}

		// 項目チェック
		for (Integer itemId : itemIds) {
			InterfaceDataItem item = interfaceData.getItem(itemId);
			AttributeData controlType = interfaceData.getAttribute(itemId,
					MntHtmlFileCreator.PLUGIN_NAME, "controlType");

			if (controlType != null && !"nonUse".equals(controlType.getValue())) {

				if (item.getType() == FieldType.STRING) {
					if (!"text".equals(controlType.getValue())
							&& !"textarea".equals(controlType.getValue())
							&& !"select".equals(controlType.getValue())) {
						throw new InterfaceException(
								"指定されたインターフェースでは文字列項目に使用できないコントロールが設定されています");
					}
					if (item.getLength() <= 0) {
						throw new InterfaceException(
								"指定されたインターフェースの項目長が必要な項目に0以下の値が設定されています");
					}
				}

				if (item.getType() == FieldType.NUM) {
					if (!"text".equals(controlType.getValue())) {
						throw new InterfaceException(
								"指定されたインターフェースでは数値項目に使用できないコントロールが設定されています");
					}
					if (item.getLength() <= 0) {
						throw new InterfaceException(
								"指定されたインターフェースの項目長が必要な項目に0以下の値が設定されています");
					}
					if (item.getLength() < item.getSubLength()) {
						throw new InterfaceException(
								"指定されたインターフェースに小数桁数が全体の桁数より大きい数値項目があります");
					}
				}

				if (item.getType() == FieldType.DATE) {
					if (!"text".equals(controlType.getValue())) {
						throw new InterfaceException(
								"指定されたインターフェースでは日付項目に使用できないコントロールが設定されています");
					}
				}

				if (item.getType() == FieldType.TIME) {
					if (!"text".equals(controlType.getValue())) {
						throw new InterfaceException(
								"指定されたインターフェースでは時間項目に使用できないコントロールが設定されています");
					}
				}

				if (item.getType() == FieldType.DATE_TIME) {
					if (!"text".equals(controlType.getValue())) {
						throw new InterfaceException(
								"指定されたインターフェースでは日時項目に使用できないコントロールが設定されています");
					}
				}

				if (item.getType() == FieldType.BOOLEAN) {
					if (!"checkbox".equals(controlType.getValue())) {
						throw new InterfaceException(
								"指定されたインターフェースでは真偽項目に使用できないコントロールが設定されています");
					}
				}

				if (item.getType() == FieldType.IMAGE) {
					throw new InterfaceException(
							"指定されたインターフェースではイメージ項目が使用されています");
				}
			}
		}

	}

	public void deleteParemeter(SelectionEvent e) {
		MessageBox msg = new MessageBox(parent.getShell(), SWT.OK | SWT.CANCEL
				| SWT.ICON_WARNING);
		msg.setText("本当に削除しますか？");
		msg.setMessage("本当に終了しますか？");
		int ret = msg.open();
		if (ret == SWT.CANCEL) {
			e.doit = false;
			return;
		}

		if (parameterName == null || parameterName.trim().length() <= 0) {
			return;
		}

		readIopConfig();
		interfaceProject.getParameterDataManager().removeParameterDataMap(
				PLUGIN_NAME, parameterName);

		parameterName = "";
		setFocus();
		interfaceProject.setChanged(true);

	}

	public void saveFile(SelectionEvent e, AttributeFileImage fileImage) {
/*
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
*/
		// ファイルを保存
		File file = new File(fileImage.getFileNmae());
		try {

			FileOutputStream fos = new FileOutputStream(fileImage.getFileNmae());
			fos.write(fileImage.getFileImage());
			fos.close();

			
            File zipFile = new File(file.getAbsolutePath());
            unzip(zipFile);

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
		if (baseDir.exists()) {

		}else if (!baseDir.mkdir()) {
            throw new FileNotFoundException(baseDir + "の生成に失敗しました。");
        }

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
    		if( dataMap.get("package") != null){
    			projectDir = projectDir + "/" + dataMap.get("package").getValue();
    			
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

	

	public String getParameterName() {
		return parameterName;
	}

	public void setParameterName(String parameterName) {
		this.parameterName = parameterName;
	}

}