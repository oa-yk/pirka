package jp.oarts.pirka.ioptool.views;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import jp.oarts.pirka.iop.tool.core.business.AttributeItem;
import jp.oarts.pirka.iop.tool.core.business.FileCreatorSampleModelerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.PluginManager;
import jp.oarts.pirka.iop.tool.core.general.vo.AttributeData;
import jp.oarts.pirka.iop.tool.core.general.vo.IncludeInfo;
import jp.oarts.pirka.iop.tool.core.general.vo.InterfaceDataItem;
import jp.oarts.pirka.iop.tool.web.tools.IopUtil;
import jp.oarts.pirka.ioptool.Exception.ConfigFileNotExistsException;
import jp.oarts.pirka.ioptool.views.tableview.ListField;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

import org.eclipse.jface.viewers.ColumnLayoutData;
import org.eclipse.jface.viewers.ColumnPixelData;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.ITableColorProvider;
import org.eclipse.jface.viewers.ITableLabelProvider;
import org.eclipse.jface.viewers.TableLayout;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.ui.IViewReference;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

public class InterfaceView extends IopToolCommonView {

	private Group items;

	private List<String[]> includeList;
	private List<String[]> attachList;  //  @jve:decl-index=0:
	private List<String[]> itemList;

	private String defaultPreViewPartName = "jp.oarts.pirka.ioptool.views.InterfaceListView";
	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.InterfaceView";

	// インクルード一覧テーブルの設定
	private final ColumnPixelData[] INCLUDE_COLUMN_LAYOUTS = {
			new ColumnPixelData(200), new ColumnPixelData(200) };
	private final ListField[] INCLUDE_FIELDS = {
			new ListField(null, "インクルードNo."), new ListField(null, "インターフェース名") };
	// アタッチ一覧テーブルの設定
	private final ColumnPixelData[] ATTACH_COLUMN_LAYOUTS = { new ColumnPixelData(
			500) };
	private final ListField[] ATTACH_FIELDS = { new ListField(null, "アタッチ名") };
	// 項目一覧テーブルの設定(基本部分)
	private final ColumnPixelData[] ITEM_BASE_COLUMN_LAYOUTS = {
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(150), new ColumnPixelData(200),
			new ColumnPixelData(100), new ColumnPixelData(50),
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(50), new ColumnPixelData(50) };
	private final ListField[] ITEM_BASE_FIELDS = {
			new ListField(null, "ItemNo."), new ListField(null, "incNo."),
			new ListField(null, "項目名"), new ListField(null, "項目名(日本語)"),
			new ListField(null, "型"), new ListField(null, "項目長"),
			new ListField(null, "小数部長"), new ListField(null, "主キー"),
			new ListField(null, "inc項目名"), new ListField(null, "inc項目名(日本語)"),
			new ListField(null, "inc型・長さ"), new ListField(null, "inc主キー") };

	// 項目一覧テーブルの設定
	private ColumnPixelData[] itemColumns;// = {
	// new ColumnPixelData(1)};
	private ListField[] itemFields;// = {

	
	/**
	 * コンストラクタ
	 */

	public void createPartControl(Composite parent) {

		setParent(parent);

		if (getProject() != null) {

			// 表示要素を削除
			Control[] composites = parent.getChildren();
			for (Control target : composites) {
				target.dispose();
			}

			GridLayout layout = new GridLayout();
			parent.setLayout(layout);

			// 1行目：タイトル
			Label title = new Label(parent, SWT.NULL);
			title.setText("インターフェース・デザイン");
			GridData titleGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			title.setLayoutData(titleGrid);

			// ライン
			Label line = new Label(parent, SWT.SEPARATOR | SWT.HORIZONTAL);
			GridData data = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
			line.setLayoutData(data);

			// 2行目：ボタン
			Composite buttonGroup = new Composite(parent, SWT.NONE);
			GridLayout buttonLayout = new GridLayout();
			buttonLayout.numColumns = 6;
			buttonGroup.setLayout(buttonLayout);
			GridData buttonGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_END);
			buttonGroup.setLayoutData(buttonGrid);
			// インターフェース名編集ボタン
			Button updateBtn = new Button(buttonGroup, SWT.PUSH);
			updateBtn.setText("インターフェース名編集");
			// ボタン押下時の動作
			updateBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
				}

				public void widgetSelected(SelectionEvent e) {
					try {
						IWorkbench workbench = PlatformUI.getWorkbench();
						IWorkbenchWindow window = workbench
								.getActiveWorkbenchWindow();
						IWorkbenchPage workBenchPage = window.getActivePage();
						// IDを指定してビューを開く
						EditInterfaceNameView viewPart = (EditInterfaceNameView) workBenchPage
								.showView("jp.oarts.pirka.ioptool.views.EditInterfaceNameView");
						viewPart.setProject(getProject());
						viewPart.setInterfaceProject(getInterfaceProject());
						viewPart
								.setUpdateInterfaceDataId(getUpdateInterfaceDataId());
						viewPart.setPreViewPartName(thisViewPartName);
						viewPart.setMode(1); // 更新モード
						viewPart.setFocus();

						// このビューを閉じる
						IViewReference ref = workBenchPage
								.findViewReference(thisViewPartName);
						workBenchPage.hideView(ref);
					} catch (PartInitException ex) {
						ex.printStackTrace();
					}
				}
			});

			// 項目編集ボタン
			Button addItemBtn = new Button(buttonGroup, SWT.PUSH);
			addItemBtn.setText("項目編集");
			// ボタン押下時の動作
			addItemBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
				}

				public void widgetSelected(SelectionEvent e) {
					openNextView(
							"jp.oarts.pirka.ioptool.views.EditInterfaceView",
							thisViewPartName, thisViewPartName);
				}
			});

			// インクルードボタン
			Button addIncludeBtn = new Button(buttonGroup, SWT.PUSH);
			addIncludeBtn.setText("インクルード");
			// ボタン押下時の動作
			addIncludeBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
				}

				public void widgetSelected(SelectionEvent e) {
					openNextView(
							"jp.oarts.pirka.ioptool.views.SelectIncludeInterfaceView",
							thisViewPartName, thisViewPartName);
				}
			});

			// アタッチボタン
			Button addAttachUpdateBtn = new Button(buttonGroup, SWT.PUSH);
			addAttachUpdateBtn.setText("アタッチ");
			// ボタン押下時の動作
			addAttachUpdateBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
				}

				public void widgetSelected(SelectionEvent e) {
					openNextView(
							"jp.oarts.pirka.ioptool.views.AttachAttributeView",
							thisViewPartName, thisViewPartName);
				}
			});

			// 削除ボタン
			Button deleteBtn = new Button(buttonGroup, SWT.PUSH);
			deleteBtn.setText("削除");
			// ボタン押下時の動作
			deleteBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
					widgetSelected(e);
				}

				public void widgetSelected(SelectionEvent e) {
					if (deleteInterface()) {
						String returnViewName = defaultPreViewPartName;
						if (getPreViewPartName() != null) {
							returnViewName = getPreViewPartName();
						}
						openNextView(returnViewName, thisViewPartName,
								thisViewPartName);
					}
				}
			});

			// 戻るボタン
			Button returnBtn = new Button(buttonGroup, SWT.PUSH);
			returnBtn.setText("戻る");
			// ボタンが押されたときの動作
			returnBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {

					String returnViewName = defaultPreViewPartName;
					if (getPreViewPartName() != null) {
						returnViewName = getPreViewPartName();
					}
					openNextView(returnViewName, thisViewPartName,
							thisViewPartName);
				}

				@Override
				public void widgetSelected(SelectionEvent e) {
					widgetDefaultSelected(e);
				}
			});

			// 3行目：プロジェクト名
			Composite projectNameGroup = new Composite(parent, SWT.NONE);
			GridLayout projectNamelayout = new GridLayout();
			projectNamelayout.numColumns = 2;
			projectNameGroup.setLayout(projectNamelayout);
			GridData projectNameGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			Label projectNameLabel = new Label(projectNameGroup, SWT.NULL);
			projectNameLabel.setText("プロジェクト名：");
			Label projectName = new Label(projectNameGroup, SWT.NULL);
			projectName.setText(getInterfaceProject().getNameJp() + " ("
					+ getInterfaceProject().getName() + ")");
			projectName.setLayoutData(projectNameGrid);

			// 4行目：インターフェース名
			Composite interfaceNameGroup = new Composite(parent, SWT.NONE);
			GridLayout interfaceNamelayout = new GridLayout();
			interfaceNamelayout.numColumns = 2;
			interfaceNameGroup.setLayout(interfaceNamelayout);
			GridData interfaceNameGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			Label interfaceNameLabel = new Label(interfaceNameGroup, SWT.NULL);
			interfaceNameLabel.setText("インターフェース名：");
			Label interfaceName = new Label(interfaceNameGroup, SWT.NULL);
			DecimalFormat fmt = new DecimalFormat("0000");
			try {
				interfaceName.setText(
						getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getName() 
						+ " ( " + fmt.format(getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getDataId()) + " : "
						+ getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getNameJp() + " )");
			} catch (InterfaceException e1) {
				e1.printStackTrace();
			}
			interfaceName.setLayoutData(interfaceNameGrid);

			// 5行名：インクルード一覧
			Group includes = new Group(parent, SWT.NONE);
			includes.setText("インクルード");
			initTable(INCLUDE_COLUMN_LAYOUTS, INCLUDE_FIELDS, true, includes,
					includeList);

			// 6行目：アタッチ一覧
			Group attachs = new Group(parent, SWT.NONE);
			attachs.setText("アタッチ");
			initTable(ATTACH_COLUMN_LAYOUTS, ATTACH_FIELDS, false, attachs,
					attachList);

			// 7行目：項目一覧
			items = new Group(parent, SWT.NONE);
			items.setText("項目");
			initTable(itemColumns, itemFields, true, items, itemList);

			// isCalledListView = false;
		}
		parent.layout();
	}

	// テーブルの初期化
	/**
	 * テーブルの初期化
	 * 
	 * @param ColumnPixelData
	 *            [] カラムサイズの配列
	 * @param IField
	 *            [] カラムの型、名称などの配列
	 * @param boolean テーブルの一覧を表示する場合はtrue,表示しないときはfalse
	 * @param Group
	 *            テーブルを配置する親Group
	 * @param List
	 *            テーブルに表示するデータ配列
	 */
	private void initTable(ColumnPixelData[] column, ListField[] fields,
			boolean headerVisible, Group group, List data) {

		GridLayout gridLayout = new GridLayout();
		gridLayout.numColumns = 1;
		GridData gridData = new GridData(GridData.FILL_BOTH);
		gridData.grabExcessHorizontalSpace = true;
		group.setLayoutData(gridData);
		group.setLayout(gridLayout);

		TableViewer viewer = new TableViewer(group, SWT.FULL_SELECTION
				| SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL | SWT.MULTI);

		// 表示内容の設定
		viewer.setContentProvider(new TableContentProvider());
		viewer.setInput(data);

		// 表示項目の設定
		TableLayout layout = new TableLayout();

		ColumnLayoutData[] columnLayouts = getColumnLayouts(column);

		for (int i = 0; i < columnLayouts.length; i++) {
			layout.addColumnData(columnLayouts[i]);
			TableColumn tc;
			if (itemFields[i].getEditType() != null) {
				if (itemFields[i].getEditType().matches("CHECK")
						|| itemFields[i].getEditType().matches("CENTER")) {
					tc = new TableColumn(viewer.getTable(), SWT.NONE
							| SWT.CENTER, i);

				} else if (itemFields[i].getEditType().matches("RIGHT")) {
					tc = new TableColumn(viewer.getTable(), SWT.NONE
							| SWT.RIGHT, i);
				} else {
					tc = new TableColumn(viewer.getTable(),
							SWT.NONE | SWT.LEFT, i);
				}
			} else {
				tc = new TableColumn(viewer.getTable(), SWT.NONE | SWT.LEFT, i);
			}
			tc.setText(fields[i].getColumnHeaderText());
			tc.setImage(fields[i].getColumnHeaderImage());
		}
		viewer.getTable().setLayout(layout);
		viewer.getTable().setLayoutData(gridData);
		viewer.getTable().setHeaderVisible(headerVisible); // ヘッダを表示する
		viewer.getTable().setLinesVisible(true); // ラインを表示する

		viewer.setLabelProvider(new TableLabelProvider(viewer.getTable().getDisplay()));
	}

	private ColumnLayoutData[] getColumnLayouts(ColumnPixelData[] column) {
		return column;
	}

	/**
	 * 
	 */
	@Override
	public void setFocus() {
		System.out.println("InterfaceView : " + "setFocus"); // TODO

		if (getProject() != null) {
			try {
				setInterfaceProject(CurrentInterfaceProject
						.getCurrent(getProject()));
			} catch (ConfigFileNotExistsException e) {
				e.printStackTrace();
			}
			// インクルード一覧取得
			getIncludes();

			// 項目一覧テーブルカラムセット(基本項目)
			itemColumns = new ColumnPixelData[ITEM_BASE_COLUMN_LAYOUTS.length];
			itemFields = new ListField[ITEM_BASE_COLUMN_LAYOUTS.length];
			System.arraycopy(ITEM_BASE_COLUMN_LAYOUTS, 0, itemColumns, 0,
					ITEM_BASE_COLUMN_LAYOUTS.length);
			System.arraycopy(ITEM_BASE_FIELDS, 0, itemFields, 0,
					ITEM_BASE_FIELDS.length);
			// 表示属性セット
			itemFields[0].setEditType("CENTER");
			itemFields[1].setEditType("CENTER");
			itemFields[5].setEditType("RIGHT");
			itemFields[7].setEditType("CENTER");
			itemFields[11].setEditType("CENTER");
			//インクルード項目の背景色をセット
			for (int index=8;index<=11;index++){
				itemFields[index].setBackgroundColor(3);
			}

			// アタッチ一覧取得
			getAttaches();

			// 項目一覧取得
			getItems();
		}

		createPartControl(getParent());

		getParent().setFocus();

	}

	/**
	 * 項目一覧のカラムを組み立てる
	 * 
	 * @param columns
	 * @param fields
	 */
	private void margeItemTable(ColumnPixelData[] columns, ListField[] fields) {

		int cnt = itemColumns.length + columns.length;
		ColumnPixelData[] columnLayout = new ColumnPixelData[cnt];
		ListField[] columnField = new ListField[cnt];
		// 配列の結合
		System.arraycopy(itemColumns, 0, columnLayout, 0, itemColumns.length);
		System.arraycopy(itemFields, 0, columnField, 0, itemFields.length);
		System.arraycopy(columns, 0, columnLayout, itemColumns.length,
				columns.length);
		System.arraycopy(fields, 0, columnField, itemFields.length,
				fields.length);

		// 配列の中を入れ替える
		itemColumns = columnLayout;
		itemFields = columnField;
	}


	/**
	 * インクルードの一覧を取得する
	 */
	private void getIncludes() {

		readIopConfig();

		includeList = new ArrayList<String[]>();

		if (getProject() != null) {

			InterfaceData ifd;
			InterfaceDataManager idm = getInterfaceProject()
					.getInterfaceDataManager();
			DecimalFormat fmt = new DecimalFormat("0000");

			try {
				ifd = idm.getInterfaceData(getUpdateInterfaceDataId());
				IncludeInfo[] includes = ifd.getIncludeIfoList();

				if (includes.length > 0) {
					for (IncludeInfo info : includes) {
						String nameStr = "";
						String[] lineData = new String[2];

						lineData[0] = (Integer.toString(info.getIncludeId()));
						InterfaceData idwk = idm.getInterfaceData(info
								.getIncludeDataId());

						nameStr = idwk.getName() + " ("
								+ fmt.format(info.getIncludeDataId()) + " : "
								+ idwk.getNameJp() + ")";

						lineData[1] = nameStr;
						includeList.add(lineData);
					}
				}

			} catch (InterfaceException e) {
				e.printStackTrace();
			}
		}

	}

	/**
	 * アタッチの一覧を取得する
	 */
	private void getAttaches() {

		readIopConfig();

		attachList = new ArrayList<String[]>();

		if (getProject() != null) {

			InterfaceData ifd;
			InterfaceDataManager idm = getInterfaceProject()
					.getInterfaceDataManager();

			try {
				ifd = idm.getInterfaceData(getUpdateInterfaceDataId());
				String[] attaches = ifd.getAttachList();
				int attachCnt = 0;
				// アタッチ名一覧作成 & 項目一覧のカラム配列作成
				for (String attachName : attaches) {
					FileCreatorSampleModelerPlugin attribute = PluginManager
							.getInstance().getAttachPlugin(attachName);
					// 背景色の設定
					int bgColor = 1;
					if (attachCnt % 2 == 0){
						bgColor = 2;
					}
					if (attribute != null) {
						// アタッチ名リストへ追加
						String[] lineData = new String[1];
						lineData[0] = attribute.getNameJp();
						attachList.add(lineData);

						// カラム配列作成
						AttributeItem[] items = attribute.getAttributeItems();
						if (items.length > 0) {

							ListField[] columns = new ListField[items.length];
							ColumnPixelData[] fields = new ColumnPixelData[items.length];
							int cnt = 0;
							for (AttributeItem item : items) {
								columns[cnt] = new ListField(null, null);
								if (cnt == 0) {
									columns[cnt].setColumnHeaderText(attribute
											.getNameJp()
											+ "/" + item.getNameJp());
								} else {
									columns[cnt].setColumnHeaderText(item
											.getNameJp());
								}
								columns[cnt].setEditType(item
										.getAttributeType().toString());
								columns[cnt].setBackgroundColor(bgColor);	// 背景色のセット
								fields[cnt] = new ColumnPixelData(100 + item
										.getLength());
								cnt = cnt + 1;
							}
							// 項目一覧カラム配列に追加
							margeItemTable(fields, columns);
						}
						attachCnt++;
					}
				}

			} catch (InterfaceException e) {
				e.printStackTrace();
			}
		}

	}

	/**
	 * 項目の一覧を取得する
	 */
	private void getItems() {

		readIopConfig();

		itemList = new ArrayList<String[]>();

		if (getProject() != null) {

			InterfaceData ifd;
			InterfaceDataManager idm = getInterfaceProject()
					.getInterfaceDataManager();

			try {
				ifd = idm.getInterfaceData(getUpdateInterfaceDataId());
				Integer[] itemIds = ifd.getEnableItemIdList();
				String[] attaches = ifd.getAttachList();

				int lineNo = 0;
				for (Integer info : itemIds) {
					String[] lineData = new String[itemFields.length];
					// 項目を取得して設定する
					InterfaceDataItem item = ifd.getItem(info);
					lineNo = lineNo + 1;
					// 基本項目
					// No.
					lineData[0] = Integer.toString(lineNo);
					// インクルードNo : 0 はデフォルト値(設定なし)
					if (item.getIncludeId() > 0) {
						lineData[1] = Integer.toString(item.getIncludeId());
					} else {
						lineData[1] = "";
					}
					// 項目名
					lineData[2] = item.getName();
					// 項目名(日本語)
					lineData[3] = item.getNameJp();
					// 型
					lineData[4] = item.getType().toString();
					// 項目長
					if (item.getLength() > 0) {
						lineData[5] = Long.toString(item.getLength());
					} else {
						lineData[5] = "";
					}
					// 小数部長
					if (item.getSubLength() > 0) {
						lineData[6] = Integer.toString(item.getSubLength());
					} else {
						lineData[6] = "";
					}

					// 主キー
					lineData[7] = item.isPrimaryKey() ? "○" : " ";

					// インクルード項目
					if (!item.isBaseItem()) {
						InterfaceData includeData = getInterfaceProject()
								.getInterfaceDataManager().getInterfaceData(
										item.getIncludeDataId());
						InterfaceDataItem includeItem = includeData
								.getItem(item.getIncludeItemId());

						String includeType = "";
						if (includeData != null
								&& includeItem.getType() != null) {
							includeType = includeItem.getType().toString();
							if (includeItem.getLength() != 0) {
								if (includeItem.getSubLength() != 0) {
									includeType = includeType + "("
											+ includeItem.getLength() + ", "
											+ includeItem.getSubLength() + ")";
								} else {
									includeType = includeType + "("
											+ includeItem.getLength() + ")";
								}
							}
						}

						lineData[8] = includeItem.getName();
						lineData[9] = includeItem.getNameJp();
						lineData[10] = includeType;
						lineData[11] = includeItem.isPrimaryKey() ? "○" : " ";

					} else {
						lineData[8] = "";
						lineData[9] = "";
						lineData[10] = "";
						lineData[11] = "";
					}

					// アタッチ項目
					int itemNo = 11;
					for (String attachName : attaches) {
						FileCreatorSampleModelerPlugin attribute = PluginManager
								.getInstance().getAttachPlugin(attachName);
						AttributeItem[] items = attribute.getAttributeItems();
						if (items.length > 0) {
							for (AttributeItem aIitem : items) {
								itemNo = itemNo + 1;

								AttributeData value = ifd.getAttribute(item
										.getItemId(), attachName, aIitem
										.getName());

								if (value == null) {
									lineData[itemNo] = "";
								} else {

									if (attribute.useDisableItemsAttribute()
											|| item.isEnable()) {
										switch (aIitem.getAttributeType()) {
										case CHECK:
											lineData[itemNo] = (value != null
													&& value.getValueBoolean() ? "○"
													: "-");
											break;
										case SELECT:
											lineData[itemNo] = IopUtil
													.searchTextFromSelectList(
															aIitem
																	.getSelecter(),
															value.getValue());
											break;
										case INTERFACE:
											lineData[itemNo] = IopUtil
													.getInterfaceTitle(
															getInterfaceProject(),
															value.getValue());
											break;
										default:
											lineData[itemNo] = value.getValue();
										}
									} else {
										lineData[itemNo] = "";
									}
								}
							}

						}
					}
					itemList.add(lineData);
				}
			} catch (InterfaceException e) {
				e.printStackTrace();
			}
		}

	}

	/**
	 * iopConfig を読み込む (他の画面で更新されているかも知れないので、常に再読込すること)
	 */
	private void readIopConfig() {
		if (getProject() != null) {
			try {
				setInterfaceProject(CurrentInterfaceProject
						.getCurrent(getProject()));
			} catch (ConfigFileNotExistsException e) {
				e.printStackTrace();
			}
		}
	}

	/**
	 * インターフェース削除処理(削除ボタン押下時の処理
	 */
	private boolean deleteInterface() {
		getInterfaceProject().getInterfaceDataManager().removeInterfaceData(
				getUpdateInterfaceDataId());

		MessageBox box = new MessageBox(getParent().getShell(), SWT.OK
				| SWT.CANCEL | SWT.ICON_WARNING);
		box.setText("インターフェース削除？");
		box.setMessage("本当に削除しますか？");

		int bRet = box.open();
		if (bRet == SWT.CANCEL) {
			return false;
		}

		getInterfaceProject().setChanged(true);
		// ファイル書き出し
		CurrentInterfaceProject.updateInterface(getProject(),
				getInterfaceProject());
		return true;
	}

	/**
	 * テーブルコンテンツプロバイダー
	 * 
	 * @author oa
	 * 
	 */
	class TableContentProvider implements IStructuredContentProvider {
		public Object[] getElements(Object inputElement) {
			List<String[]> array = (List<String[]>) inputElement;
			return array.toArray();
		}

		public void dispose() {
		}

		public void inputChanged(Viewer viewer, Object oldInput, Object newInput) {
		}
	}

	/**
	 * テーブルラベルプロバイダー
	 * 
	 * @author oa
	 * 
	 */
	class TableLabelProvider implements ITableLabelProvider , ITableColorProvider{

		private Display display;
		
		private Color BG_RED = new Color(display, 0xFF, 0x80, 0x80);	// 赤系  
		private Color BG_BLUE = new Color(display, 0xD5, 0xFF, 0xFF);	// 青系
		private Color BG_GRAY = new Color(display, 0xD9, 0xD9, 0xD9);	// グレー系

		public TableLabelProvider(Display display){
			this.display = display;
		}
		@Override
		public Image getColumnImage(Object element, int columnIndex) {
			return null;
		}

		@Override
		public String getColumnText(Object element, int columnIndex) {
			String[] data = (String[]) element;
			return data[columnIndex];
		}

		@Override
		public void addListener(ILabelProviderListener listener) {

		}

		@Override
		public void dispose() {

		}

		@Override
		public boolean isLabelProperty(Object element, String property) {
			return false;
		}

		@Override
		public void removeListener(ILabelProviderListener listener) {

		}
		@Override
		public Color getBackground(Object element, int columnIndex) {
			ListField fld = itemFields[columnIndex];
			if (fld.getBackgroundColor()==1){
				return BG_RED;	// 赤系
			}
			if (fld.getBackgroundColor()==2){
				return BG_BLUE;	// 青系
			}
			if (fld.getBackgroundColor()==3){
				return BG_GRAY;	// グレー系
			}
			return null;
		}

		@Override
		public Color getForeground(Object element, int columnIndex) {
			// TODO 自動生成されたメソッド・スタブ
			return null;
		}

	}

}
