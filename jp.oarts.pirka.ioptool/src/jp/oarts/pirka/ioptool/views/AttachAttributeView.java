package jp.oarts.pirka.ioptool.views;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

import jp.oarts.pirka.iop.tool.core.business.AttributeItem;
import jp.oarts.pirka.iop.tool.core.business.FileCreatorSampleModelerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.PluginManager;
import jp.oarts.pirka.iop.tool.core.general.vo.AttributeData;
import jp.oarts.pirka.iop.tool.core.general.vo.InterfaceDataItem;
import jp.oarts.pirka.iop.tool.core.general.vo.Selecter;
import jp.oarts.pirka.ioptool.views.tableview.IField;
import jp.oarts.pirka.ioptool.views.tableview.InterfaceSelectLine;
import jp.oarts.pirka.ioptool.views.tableview.ListField;
import jp.oarts.pirka.ioptool.views.tableview.SelectLine;
import jp.oarts.pirka.ioptool.views.util.CellModifier;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.jface.viewers.ColumnLayoutData;
import org.eclipse.jface.viewers.ColumnPixelData;
import org.eclipse.jface.viewers.ComboBoxCellEditor;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.ITableColorProvider;
import org.eclipse.jface.viewers.ITableLabelProvider;
import org.eclipse.jface.viewers.TableLayout;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.viewers.TextCellEditor;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Item;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

/**
 * インクルード項目編集画面
 * 
 * @author oa Furukawa
 * @version $Revision: 1.7 $ $Date: 2010/06/14 03:40:19 $ @
 */

public class AttachAttributeView extends IopToolCommonView {

	private String defaultPreViewPartName = "jp.oarts.pirka.ioptool.views.InterfaceView";
	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.AttachAttributeView";

	private Combo attachSelectcombo;
	private TableViewer attachTableView;
	private TableViewer itemTableView;

	private SelectLine[] canAttachList;
	private SelectLine[] attachedList;
	private List<String[]> itemList;

	private String[] checkBoxItem = { "○", "－" };

	// アタッチ一覧テーブルの設定
	private final ColumnPixelData[] ATTACH_COLUMN_LAYOUTS = { new ColumnPixelData(
			500) };
	private final IField[] ATTACH_FIELDS = { new ListField(null, "アタッチ名") };

	// 項目一覧テーブルの設定(基本部分)
	private final ColumnPixelData[] ITEM_BASE_COLUMN_LAYOUTS = {
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(150), new ColumnPixelData(200),
			new ColumnPixelData(100), new ColumnPixelData(50),
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(50), new ColumnPixelData(50) };
	private final IField[] ITEM_BASE_FIELDS = { new ListField(null, "ItemNo."),
			new ListField(null, "incNo."), new ListField(null, "項目名"),
			new ListField(null, "項目名(日本語)"), new ListField(null, "型"),
			new ListField(null, "項目長"), new ListField(null, "小数部長"),
			new ListField(null, "主キー"), new ListField(null, "inc項目名"),
			new ListField(null, "inc項目名(日本語)"), new ListField(null, "inc型・長さ"),
			new ListField(null, "inc主キー") };
	// 項目一覧テーブルの設定
	private ColumnPixelData[] itemColumns;// = {
	private ListField[] itemFields;// = {

	private List<InterfaceDataItem> keepItems;

	DecimalFormat fmt = new DecimalFormat("0000");

	private boolean useDisableItemsAttributeFlag = false;

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.AttachAttributeView";

	/**
	 * The constructor.
	 */
	public AttachAttributeView() {
	}

	/**
	 * This is a callback that will allow us to create the viewer and initialize
	 * it.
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
			title.setText("アタッチ属性の編集");
			GridData titleGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			title.setLayoutData(titleGrid);

			// 2行目：ライン
			Label line = new Label(parent, SWT.SEPARATOR | SWT.HORIZONTAL);
			GridData data = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
			line.setLayoutData(data);

			// 3行目：ボタン
			// 登録ボタン
			Composite bottunLine = new Composite(parent, SWT.NONE);
			GridLayout bottunLineLayout = new GridLayout();
			bottunLineLayout.numColumns = 2;
			bottunLine.setLayout(bottunLineLayout);
			GridData buttonGrid = new GridData(GridData.HORIZONTAL_ALIGN_END);
			bottunLine.setLayoutData(buttonGrid);
			// 登録ボタン
			Button updateBtn = new Button(bottunLine, SWT.PUSH);
			updateBtn.setText("登録");
			// ボタン押下時の動作
			updateBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
				}

				public void widgetSelected(SelectionEvent e) {
					// 入力チェック ＆ファイル更新＆ビューを閉じる
					if (validateInputValue()) {
						// iopConfig を更新
						getInterfaceProject().setChanged(true);
						if (keepData(true)) {
							// ファイル更新
							updateInterface();

							// このビューを閉じる
							String returnViewName = defaultPreViewPartName;
							if (getPreViewPartName() != null) {
								returnViewName = getPreViewPartName();
							}
							openNextView(returnViewName,thisViewPartName, null);
						}
					}
				}
			});

			// 戻るボタン
			Button returnBtn = new Button(bottunLine, SWT.PUSH);
			returnBtn.setText("戻る");
			// ボタンが押されたときの動作
			returnBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {

					// このビューを閉じる
					String returnViewName = defaultPreViewPartName;
					if (getPreViewPartName() != null) {
						returnViewName = getPreViewPartName();
					}
					openNextView(returnViewName,thisViewPartName, null);

				}

				@Override
				public void widgetSelected(SelectionEvent e) {
					widgetDefaultSelected(e);
				}
			});

			// 4行目：プロジェクト名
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

			// 5行目：インターフェース名
			Composite interfaceNameGroup = new Composite(parent, SWT.NONE);
			GridLayout interfaceNamelayout = new GridLayout();
			interfaceNamelayout.numColumns = 2;
			interfaceNameGroup.setLayout(interfaceNamelayout);
			Label interfaceNameLabel = new Label(interfaceNameGroup, SWT.NULL);
			interfaceNameLabel.setText("インターフェース名：");
			Label interfaceName = new Label(interfaceNameGroup, SWT.NULL);
			try {
				interfaceName.setText(
						getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getName() 
						+ " ( " + fmt.format(getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getDataId()) + " : "
						+ getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getNameJp() + " )");
			} catch (InterfaceException e2) {
				e2.printStackTrace();
			}
			interfaceName.setLayoutData(new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING));

			// 6行目：アタッチ選択タイトル
			Composite attachAreaTitle = new Composite(parent, SWT.NONE);
			GridLayout attachAreaTitlelayout = new GridLayout();
			attachAreaTitle.setLayout(attachAreaTitlelayout);
			GridData attachAreaTitleGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			Label attachAreaTitleLabel = new Label(attachAreaTitle, SWT.NULL);
			attachAreaTitleLabel.setLayoutData(attachAreaTitleGrid);
			attachAreaTitleLabel.setText("【アタッチ】");

			// 7行目:アタッチ可能項目コンボボックス
			// アタッチ名のコンボボックス/アタッチボタン
			Composite addAttachLine = new Composite(parent, SWT.NONE);
			GridLayout addAttachLineLayout = new GridLayout();
			addAttachLineLayout.numColumns = 2;
			addAttachLine.setLayout(addAttachLineLayout);
			attachSelectcombo = new Combo(addAttachLine, SWT.NONE);
			// リスト内容を取得
			for (SelectLine value : canAttachList) {
				attachSelectcombo.add(value.getDisplayText());
			}
			// アタッチボタン
			Button addListBtn = new Button(addAttachLine, SWT.PUSH);
			addListBtn.setText("アタッチ");
			// アタッチボタン押下時の動作
			addListBtn.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent e) {
					// 選択された行を一覧に表示し、画面再表示
					int selectedItem = attachSelectcombo.getSelectionIndex();
					String name = canAttachList[selectedItem].getValue();

					try {
						getInterfaceProject().getInterfaceDataManager()
								.getInterfaceData(getUpdateInterfaceDataId())
								.attach(name);

						setFocus();

					} catch (InterfaceException e1) {
						e1.printStackTrace();
					}
				}
			});

			// 8行目：アタッチ済みテーブル
			// アタッチ一覧 アタッチ済みが無いときは非表示
			if (attachedList != null && attachedList.length > 0) {
				Composite attachListLine = new Composite(parent, SWT.NONE);
				GridLayout attachListLayout = new GridLayout();
				attachListLine.setLayout(attachListLayout);
				// デタッチボタン
				Button deleteListBtn = new Button(attachListLine, SWT.PUSH);
				deleteListBtn.setText("デタッチ");
				// デタッチボタン押下時の動作
				deleteListBtn.addSelectionListener(new SelectionAdapter() {
					public void widgetSelected(SelectionEvent e) {
						// 選択された行を一覧から除去し、画面再表示
						int[] selectedlines = attachTableView.getTable()
								.getSelectionIndices();
						if (selectedlines.length == 0) {
							showMessage("削除する行が選択されていません");
						} else {
							MessageBox box = new MessageBox(getParent().getShell(), SWT.OK
									| SWT.CANCEL | SWT.ICON_WARNING);
							box.setText("デタッチ？");
							box.setMessage("本当にデタッチしますか？");

							int bRet = box.open();
							if (bRet == SWT.OK) {
								// 選択された行のID配列を作成
								List<String> ids = new ArrayList<String>();
								for (int selected : selectedlines) {
									ids.add(attachedList[selected].getValue());
								}
								for (String id : ids) {
									try {
										getInterfaceProject()
												.getInterfaceDataManager()
												.getInterfaceData(
														getUpdateInterfaceDataId())
												.dettach(id);
										setFocus();

									} catch (NumberFormatException e1) {
										e1.printStackTrace();
									} catch (InterfaceException e1) {
										e1.printStackTrace();
									}
								}
							}
						}
					}
				});
				// アタッチ一覧
				List<String[]> lines = new ArrayList<String[]>();
				for (SelectLine attach : attachedList) {
					String[] lineData = new String[1];
					lineData[0] = attach.getDisplayText();
					lines.add(lineData);
				}
				initAttachTable(ATTACH_COLUMN_LAYOUTS, ATTACH_FIELDS, true,
						attachListLine, lines);
			}

			// 9行目：項目一覧タイトル
			// 【項目】
			Composite itemAreaTitle = new Composite(parent, SWT.NONE);
			GridLayout itemAreaTitlelayout = new GridLayout();
			itemAreaTitle.setLayout(itemAreaTitlelayout);
			GridData itemAreaTitleGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			Label itemAreaTitleLabel = new Label(itemAreaTitle, SWT.NULL);
			itemAreaTitleLabel.setLayoutData(itemAreaTitleGrid);
			itemAreaTitleLabel.setText("【項目】");

			// 10行目：項目一覧テーブル
			// 項目一覧(セルごとに編集可能なテーブル)
			Composite itemListLine = new Composite(parent, SWT.NONE);
			GridLayout itemListLayout = new GridLayout();
			itemListLine.setLayout(itemListLayout);
			// GridData itemListGrid = new GridData(
			// GridData.HORIZONTAL_ALIGN_BEGINNING);
			// 項目修正ボタン
			Button itemModifyBtn = new Button(itemListLine, SWT.PUSH);
			itemModifyBtn.setText("項目修正");
			// 項目修正ボタン押下時の動作
			itemModifyBtn.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent e) {
					// 選択された行の編集画面を開く
					int[] selectedlines = itemTableView.getTable()
							.getSelectionIndices();
					if (selectedlines.length == 0) {
						showMessage("修正する行が選択されていません");
					} else if (selectedlines.length != 1) {
						showMessage("複数行が選択されています");
					} else {
						// 選択された行のItem配列を作成(選択は1行のみ)
						InterfaceDataItem editItem = null;
						for (int selected : selectedlines) {
							editItem = keepItems.get(selected);
							break;
						}
						try {
							IWorkbench workbench = PlatformUI.getWorkbench();
							IWorkbenchWindow window = workbench
									.getActiveWorkbenchWindow();
							IWorkbenchPage workBenchPage = window
									.getActivePage();
							// IDを指定してビューを開く
							boolean isMyItem = editItem.isBaseItem();
							if (isMyItem) {
								// 通常の項目編集画面
								EditInterfaceItemView viewPart = (EditInterfaceItemView) workBenchPage
										.showView("jp.oarts.pirka.ioptool.views.EditInterfaceItemView");
								viewPart.setProject(getProject());
								viewPart.setNewMode(false); // 編集モード
								viewPart
										.setInterfaceProject(getInterfaceProject());
								viewPart
										.setUpdateInterfaceDataId(getUpdateInterfaceDataId());
								viewPart.setUpdateItem(editItem);
								viewPart.setPreViewPartName(thisViewPartName);
								viewPart.setFocus();
							} else {
								// インクルード項目の編集画面
								openNextView("jp.oarts.pirka.ioptool.views.EditInterfaceIncludeItemView",thisViewPartName,thisViewPartName);
							}

						} catch (NumberFormatException e1) {
							e1.printStackTrace();
						} catch (PartInitException e1) {
							e1.printStackTrace();
						}

					}
				}
			});
			// 項目一覧
			initItemTable(itemColumns, itemFields, true, itemListLine, itemList);

		}
		// 画面を再描画
		parent.layout();

	}

	private void showMessage(String message) {
		MessageDialog.openInformation(getParent().getShell(), "インターフェース項目編集",
				message);
	}

	/**
	 * Passing the focus request to the viewer's control.
	 */
	public void setFocus() {
		System.out.println("AttachAttributeView : " + "setFocus"); // TODO
		setDisplayItems();
		createPartControl(getParent());
		getParent().setFocus();
	}

	/**
	 * 画面項目の値をセットする
	 */
	public void setDisplayItems() {

		canAttachList = null;
		attachedList = null;

		if (getProject() != null) {
			try {
				// 項目一覧テーブルカラムセット(基本項目)
				itemColumns = new ColumnPixelData[ITEM_BASE_COLUMN_LAYOUTS.length];
				itemFields = new ListField[ITEM_BASE_COLUMN_LAYOUTS.length];
				System.arraycopy(ITEM_BASE_COLUMN_LAYOUTS, 0, itemColumns, 0,
						ITEM_BASE_COLUMN_LAYOUTS.length);
				System.arraycopy(ITEM_BASE_FIELDS, 0, itemFields, 0,
						ITEM_BASE_FIELDS.length);
				// 基本項目のeditType は ブランク(編集しない)
				// 0,1,7,11 は CENTERをセット ：中央表示
				// 5 は RIGHT を セット ： 右寄せ表示
				for (ListField field : itemFields) {
					field.setEditType("");
				}
				itemFields[0].setEditType("CENTER");
				itemFields[1].setEditType("CENTER");
				itemFields[7].setEditType("CENTER");
				itemFields[11].setEditType("CENTER");
				itemFields[5].setEditType("RIGHT");
				//インクルード項目の背景色をセット
				for (int index=8;index<=11;index++){
					itemFields[index].setBackgroundColor(3);
				}

				InterfaceDataManager interfaceDataManager = getInterfaceProject()
						.getInterfaceDataManager();
				InterfaceData interfaceData;
				interfaceData = interfaceDataManager
						.getInterfaceData(getUpdateInterfaceDataId());

				// アタッチコンボボックス用リスト
				FileCreatorSampleModelerPlugin[] attachListWk = PluginManager
						.getInstance().getAttachPluginList();

				List<SelectLine> list = new ArrayList<SelectLine>();
				for (FileCreatorSampleModelerPlugin plugin : attachListWk) {
					if (plugin.canAttach()
							&& !interfaceData.isAttached(plugin.getName())) {
						list.add(new SelectLine(plugin.getName(), plugin
								.getNameJp()));
					}
				}
				canAttachList = new SelectLine[list.size()];
				int i = 0;
				for (SelectLine name : list) {
					canAttachList[i] = name;
					i++;
				}

				// アタッチ済み一覧の作成
				useDisableItemsAttributeFlag = false;

				List<SelectLine> attachLines = new ArrayList<SelectLine>();
				int attachCnt = 0;
				if (interfaceData.getAttachList().length > 0) {
					for (String attachName : interfaceData.getAttachList()) {
						FileCreatorSampleModelerPlugin attribute = PluginManager
								.getInstance().getAttachPlugin(attachName);

						// 背景色の設定
						int bgColor = 1;
						if (attachCnt % 2 == 0){
							bgColor = 2;
						}
						if (attribute != null) {
							attachLines.add(new SelectLine(attribute.getName(),
									attribute.getNameJp()));

							useDisableItemsAttributeFlag |= attribute
									.useDisableItemsAttribute(); // ← これなぁに？？

							// カラム配列作成
							AttributeItem[] items = attribute
									.getAttributeItems();
							if (items.length > 0) {

								ListField[] columns = new ListField[items.length];
								ColumnPixelData[] fields = new ColumnPixelData[items.length];
								int cnt = 0;
								for (AttributeItem item : items) {
									columns[cnt] = new ListField(null, null);
									if (cnt == 0) {
										columns[cnt]
												.setColumnHeaderText(attribute
														.getNameJp()
														+ "<br>"
														+ item.getNameJp());
									} else {
										columns[cnt].setColumnHeaderText(item
												.getNameJp());
									}
									columns[cnt].setEditType(item
											.getAttributeType().toString());
									columns[cnt].setAttachItem(true);
									columns[cnt].setPluginName(attribute
											.getName());
									columns[cnt].setItemName(item.getName());
									columns[cnt].setBackgroundColor(bgColor);	// 背景色のセット

									// type が INTERFACE/SELECT の時はCombo
									// の選択肢を取得する
									if (item.getAttributeType().toString()
											.compareTo("INTERFACE") == 0) {
										// インターフェースのリストを作成

										List<InterfaceSelectLine> lines = new ArrayList<InterfaceSelectLine>();
										int lineCnt = 0;
										for (Integer dataId : interfaceDataManager
												.getInterfaceDataIdListOrderByName()) {
											InterfaceSelectLine line = new InterfaceSelectLine();
											InterfaceData iData = interfaceDataManager
													.getInterfaceData(dataId);
											line.setName(iData.getName()
													+ " ( "
													+ fmt.format(iData
															.getDataId())
													+ " : " + iData.getNameJp()
													+ " )" + ":" + lineCnt);
											line.setId(iData.getDataId());
											lines.add(line);
											lineCnt++;
										}
										columns[cnt].setInterfaces(lines);

									} else if (item.getAttributeType()
											.toString().compareTo("SELECT") == 0) {
										// // selectのリストを作成
										List<SelectLine> lines = new ArrayList<SelectLine>();
										Selecter[] selector = item
												.getSelecter();
										int lineCnt = 0;
										for (Selecter selectItem : selector) {
											lines.add(new SelectLine(selectItem
													.getValue(), selectItem
													.getText()
													+ ":" + lineCnt));
											lineCnt++;
										}
										columns[cnt].setSelectValues(lines);

									} else {

									}
									fields[cnt] = new ColumnPixelData(
											100 + item.getLength());
									cnt = cnt + 1;
								}
								// 項目一覧カラム配列に追加
								margeItemTable(fields, columns);
							}
							attachCnt++;
						}
					}

					attachedList = new SelectLine[attachLines.size()];
					int cnt = 0;
					for (SelectLine line : attachLines) {
						attachedList[cnt] = line;
						cnt++;
					}
				}

				getItems();

			} catch (InterfaceException e) {
				e.printStackTrace();
			}

		}
	}

	/**
	 * 項目一覧のカラムを組み立てる
	 * 
	 * @param columns
	 * @param fields
	 */
	private void margeItemTable(ColumnPixelData[] columns, IField[] fields) {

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
	 * 項目の一覧を取得する
	 */
	private void getItems() {

		// readIopConfig();

		itemList = new ArrayList<String[]>();

		if (getProject() != null) {

			InterfaceData ifd;
			InterfaceDataManager idm = getInterfaceProject()
					.getInterfaceDataManager();

			try {
				ifd = idm.getInterfaceData(getUpdateInterfaceDataId());
				Integer[] itemIds = ifd.getEnableItemIdList();
				String[] attaches = ifd.getAttachList();
				keepItems = new ArrayList<InterfaceDataItem>();

				int lineNo = 0;
				for (Integer info : itemIds) {
					String[] lineData = new String[itemFields.length];
					// 項目を取得して設定する
					InterfaceDataItem item = ifd.getItem(info);
					keepItems.add(item);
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
											lineData[itemNo] = "";
											List<SelectLine> sLines = itemFields[itemNo]
													.getSelectValues();
											for (int i = 0; i < sLines.size(); i++) {
												if (sLines
														.get(i)
														.getValue()
														.compareTo(
																value
																		.getValue()) == 0) {
													lineData[itemNo] = sLines
															.get(i)
															.getDisplayText();
													break;
												}
											}
											break;
										case INTERFACE:
											lineData[itemNo] = value.getValue();
											List<InterfaceSelectLine> iLlines = itemFields[itemNo]
													.getInterfaces();
											for (int i = 0; i < iLlines.size(); i++) {
												if (iLlines.get(i).getId() == Integer
														.parseInt(value
																.getValue())) {
													lineData[itemNo] = iLlines
															.get(i).getName();
													break;
												}
											}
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
	 * 入力値チェック
	 * 
	 * @return
	 */
	private boolean validateInputValue() {
		boolean returnCode = true;

		return returnCode;
	}

	/**
	 * iopConfig 更新処理
	 */
	private void updateInterface() {

		getInterfaceProject().setChanged(true);
		// ファイル書き出し
		CurrentInterfaceProject.updateInterface(getProject(),
				getInterfaceProject());
	}

	/**
	 * テーブルの初期化(アタッチ一覧専用)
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
	private void initAttachTable(ColumnPixelData[] column, IField[] fields,
			boolean headerVisible, Composite group, List<String[]> data) {

		GridLayout gridLayout = new GridLayout();
		gridLayout.numColumns = 1;
		GridData gridData = new GridData(GridData.FILL_BOTH);
		gridData.grabExcessHorizontalSpace = true;
		group.setLayoutData(gridData);
		group.setLayout(gridLayout);

		attachTableView = new TableViewer(group, SWT.FULL_SELECTION
				| SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL | SWT.MULTI);

		// 表示内容の設定
		attachTableView.setContentProvider(new TableContentProvider());
		attachTableView.setInput(data);

		// 表示項目の設定
		TableLayout layout = new TableLayout();

		ColumnLayoutData[] columnLayouts = getColumnLayouts(column);

		for (int i = 0; i < columnLayouts.length; i++) {
			layout.addColumnData(columnLayouts[i]);
			TableColumn tc = new TableColumn(attachTableView.getTable(),
					SWT.NONE, i);
			tc.setText(fields[i].getColumnHeaderText());
			tc.setImage(fields[i].getColumnHeaderImage());
		}
		attachTableView.getTable().setLayout(layout);
		attachTableView.getTable().setLayoutData(gridData);
		attachTableView.getTable().setHeaderVisible(headerVisible); // ヘッダを表示する
		attachTableView.getTable().setLinesVisible(true); // ラインを表示する

		attachTableView.setLabelProvider(new TableLabelProvider(attachTableView.getTable().getDisplay()));
	}

	/**
	 * テーブルの初期化(項目一覧専用)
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
	private void initItemTable(ColumnPixelData[] column, ListField[] fields,
			boolean headerVisible, Composite group, List<String[]> data) {

		GridLayout gridLayout = new GridLayout();
		gridLayout.numColumns = 1;
		GridData gridData = new GridData(GridData.FILL_BOTH);
		gridData.grabExcessHorizontalSpace = true;
		group.setLayoutData(gridData);
		group.setLayout(gridLayout);

		itemTableView = new TableViewer(group, SWT.FULL_SELECTION | SWT.BORDER
				| SWT.H_SCROLL | SWT.V_SCROLL | SWT.MULTI);

		// 表示内容の設定
		itemTableView.setContentProvider(new TableContentProvider());
		itemTableView.setInput(data);

		// 表示項目の設定
		TableLayout layout = new TableLayout();

		ColumnLayoutData[] columnLayouts = getColumnLayouts(column);

		// カラムプロパティ
		String[] properties = new String[columnLayouts.length];
		// CellEditor
		CellEditor[] cellEditors = new CellEditor[columnLayouts.length];

		for (int i = 0; i < columnLayouts.length; i++) {
			layout.addColumnData(columnLayouts[i]);
			TableColumn tc;
			// エディタの設定
			// TEXT → TEXT(1行)
			// INTERFACE → Combo
			// SELECT → Combo
			// TEXT_AREA → TEXT(複数行)
			// CHECK → チェックボックス
			if (fields[i].getEditType().compareTo("TEXT") == 0
					|| fields[i].getEditType().compareTo("TEXT_AREA") == 0) {
				tc = new TableColumn(itemTableView.getTable(), SWT.NONE
						| SWT.LEFT, i);
				TextCellEditor textEditor = new TextCellEditor(itemTableView
						.getTable());
				cellEditors[i] = textEditor;
			} else if (fields[i].getEditType().compareTo("SELECT") == 0) {
				tc = new TableColumn(itemTableView.getTable(), SWT.NONE
						| SWT.LEFT, i);
				// Combo
				if (fields[i].getSelectValues() != null
						&& fields[i].getSelectValues().size() > 0) {
					String[] litems = new String[fields[i].getSelectValues()
							.size()];
					int sCnt = 0;
					for (SelectLine line : fields[i].getSelectValues()) {
						litems[sCnt] = line.getDisplayText();
						sCnt++;
					}
					ComboBoxCellEditor comboEditor = new ComboBoxCellEditor(
							itemTableView.getTable(), litems);
					cellEditors[i] = comboEditor;
				}
			} else if (fields[i].getEditType().compareTo("INTERFACE") == 0) {
				// Combo
				tc = new TableColumn(itemTableView.getTable(), SWT.NONE
						| SWT.LEFT, i);
				if (fields[i].getInterfaces() != null
						&& fields[i].getInterfaces().size() > 0) {
					String[] litems = new String[fields[i].getInterfaces()
							.size()];
					int sCnt = 0;
					for (InterfaceSelectLine line : fields[i].getInterfaces()) {
						litems[sCnt] = line.getName();
						sCnt++;
					}

					ComboBoxCellEditor comboEditor = new ComboBoxCellEditor(
							itemTableView.getTable(), litems);
					cellEditors[i] = comboEditor;
				}
			} else if (fields[i].getEditType().compareTo("CHECK") == 0) {
				tc = new TableColumn(itemTableView.getTable(), SWT.NONE
						| SWT.CENTER, i);
				// チェックボックス checkBoxItem
				ComboBoxCellEditor comboEditor = new ComboBoxCellEditor(
						itemTableView.getTable(), checkBoxItem);
				cellEditors[i] = comboEditor;
			} else if (fields[i].getEditType().compareTo("CENTER") == 0) {
				tc = new TableColumn(itemTableView.getTable(), SWT.NONE
						| SWT.CENTER, i);
			} else if (fields[i].getEditType().compareTo("RIGHT") == 0) {
				tc = new TableColumn(itemTableView.getTable(), SWT.NONE
						| SWT.RIGHT, i);
			} else {
				tc = new TableColumn(itemTableView.getTable(), SWT.NONE
						| SWT.LEFT, i);
			}
			tc.setText(fields[i].getColumnHeaderText());
			tc.setImage(fields[i].getColumnHeaderImage());

			properties[i] = fields[i].getEditType() + ":" + Integer.toString(i);
		}

		itemTableView.setCellEditors(cellEditors);
		itemTableView.setColumnProperties(properties);
		itemTableView.setCellModifier(new CellModifier(itemTableView));

		itemTableView.getTable().setLayout(layout);
		itemTableView.getTable().setLayoutData(gridData);
		itemTableView.getTable().setHeaderVisible(headerVisible); // ヘッダを表示する
		itemTableView.getTable().setLinesVisible(true); // ラインを表示する

		itemTableView.setLabelProvider(new TableLabelProvider(itemTableView.getTable().getDisplay()));
	}

	private ColumnLayoutData[] getColumnLayouts(ColumnPixelData[] column) {
		return column;
	}

	/**
	 * 項目一覧テーブルからデータを取得して、入力チェック/変更の有無チェックを行う
	 * 
	 * 入力エラーの時は、エラーメッセージを出して、falseを返す 変更無しのときは、falseを返す
	 * 入力エラーなしで変更ありのときは、InterfaceProject を更新して、trueを返す
	 * 
	 * @param execCheck
	 * @return
	 */
	private boolean keepData(boolean execCheck) {
		boolean error = false;
		int rowCount = 0;

		InterfaceDataManager interfaceDataManager = getInterfaceProject()
				.getInterfaceDataManager();
		InterfaceData interfaceData;
		HashMap<String, TreeMap<Integer, HashMap<String, AttributeData>>> allDataMap = new HashMap<String, TreeMap<Integer, HashMap<String, AttributeData>>>();
		try {
			interfaceData = interfaceDataManager
					.getInterfaceData(getUpdateInterfaceDataId());

			List<String[]> itemLines = new ArrayList<String[]>();
			for (int i = 0; i < itemTableView.getTable().getItemCount(); i++) {
				// 項目一覧の行を取得
				TableItem items = itemTableView.getTable().getItem(i);
				Object obj = ((Item) items).getData();
				String[] elements = (String[]) obj;
				itemLines.add(elements);
			}

			rowCount++;

			// テーブルから取得したデータをcolumnsの配列と合わせて、値を変換し、InterfaceProject を更新する
			int lineCnt = 0;
			for (String[] lineData : itemLines) {
				InterfaceDataItem keepItem = keepItems.get(lineCnt);
				List<String> pluginNames = new ArrayList<String>();

				// 行itemのitemIdを保存データから取得
				int itemId = keepItem.getItemId();
				int columnCnt = 0;

				boolean errorInPlugin = false;

				for (String value : lineData) {
					if (itemFields[columnCnt].isAttachItem()) {
						pluginNames.add(itemFields[columnCnt].getPluginName());

						FileCreatorSampleModelerPlugin attribute = PluginManager
								.getInstance().getAttachPlugin(
										itemFields[columnCnt].getPluginName());
						AttributeItem aItem = attribute
								.getAttributeItem(itemFields[columnCnt]
										.getItemName());

						TreeMap<Integer, HashMap<String, AttributeData>> aData = allDataMap
								.get(itemFields[columnCnt].getPluginName());
						if (aData == null) {
							aData = new TreeMap<Integer, HashMap<String, AttributeData>>();
							allDataMap.put(itemFields[columnCnt]
									.getPluginName(), aData);
						}
						HashMap<String, AttributeData> data = aData.get(itemId);
						if (data == null) {
							data = new HashMap<String, AttributeData>();
							aData.put(itemId, data);
						}

						// 項目の値を設定
						AttributeData upadteValue = null;

						if (!attribute.useDisableItemsAttribute()
								&& !keepItem.isEnable()) {
							continue;
						}

						if (itemFields[columnCnt].getEditType().compareTo(
								"TEXT") == 0) {
							upadteValue = new AttributeData(value);
						} else if (itemFields[columnCnt].getEditType()
								.compareTo("INTERFACE") == 0) {
							String[] str = value.split(":");
							upadteValue = new AttributeData(
									itemFields[columnCnt].getInterfaces().get(
											Integer.parseInt(str[1])).getId());
						} else if (itemFields[columnCnt].getEditType()
								.compareTo("SELECT") == 0) {
							String[] str = value.split(":");
							upadteValue = new AttributeData(
									itemFields[columnCnt].getSelectValues()
											.get(Integer.parseInt(str[1]))
											.getValue());
						} else if (itemFields[columnCnt].getEditType()
								.compareTo("TEXT_AREA") == 0) {
							upadteValue = new AttributeData(value);
						} else if (itemFields[columnCnt].getEditType()
								.compareTo("CHECK") == 0) {
							if (value.compareTo("○") == 0) {
								upadteValue = new AttributeData(true);
							} else {
								upadteValue = new AttributeData(false);
							}
						}

						data.put(aItem.getName(), upadteValue);
						aData.put(itemId, data); // 
						allDataMap.put(itemFields[columnCnt].getPluginName(),
								aData);

						// 入力値のチェック
						try {
							aItem.check(upadteValue.getValue(), interfaceData
									.getItem(itemId));
						} catch (InterfaceException e) {
							error = true;
							errorInPlugin = true;
						}

						// interfaceData に値を設定
						try {
							if (getInterfaceProject().getInterfaceDataManager().getInterfaceData(itemId) !=null) {
								if (!aItem.isAlwaysDefaultValue()) {
									getInterfaceProject().getInterfaceDataManager()
											.getInterfaceData(itemId).setAttribute(
													itemId, attribute.getName(),
													aItem.getName(), upadteValue);
								} else {
									getInterfaceProject().getInterfaceDataManager()
											.getInterfaceData(itemId).setAttribute(
													itemId, attribute.getName(),
													aItem.getName(),
													aItem.getDefaultValue());
								}
							}
						} catch (InterfaceException e) {
							e.printStackTrace();
						} catch (Exception e){
							e.printStackTrace();
						}

					}

					// ↓ これって、なにしてるんだろう？
					// if (execCheck) {
					// if (!errorInPlugin) {
					// for (String pluninName : pluginNames) {
					// FileCreatorSampleModelerPlugin attribute = PluginManager
					// .getInstance().getAttachPlugin(pluninName);
					// if (attribute.useDisableItemsAttribute()
					// || keepItem.isEnable()) {
					//
					// TreeMap<Integer, HashMap<String, AttributeData>> aData =
					// allDataMap
					// .get(attribute.getName());
					// if (aData == null) {
					// aData = new TreeMap<Integer, HashMap<String,
					// AttributeData>>();
					// allDataMap.put(attribute.getName(), aData);
					// }
					// aData.put(itemId, data);
					// }
					// }
					//
					// }
					// }
					columnCnt++;
				}

				// Set dataSet = aData.keySet();
				// Iterator dataIte = dataSet.iterator();
				//					
				// while (dataIte.hasNext()){
				// Integer key = (Integer)dataIte.next();
				// HashMap<String, AttributeData> data = aData.get(key);
				//						
				//							
				// attribute.checkAttribute(
				// updateInterface.getDataId(),
				// itemId, data, interfaceProject);
				// }

				lineCnt++;
			}

			// if (!error && execCheck) {
			//
			// for (String attachName : interfaceData.getAttachList()) {
			// FileCreatorSampleModelerPlugin attribute = PluginManager
			// .getInstance().getAttachPlugin(attachName);
			// if (attribute != null) {
			// try {
			// attribute.preCheckAttribute(updateInterface.getDataId(),
			// allDataMap,
			// interfaceProject);
			// attribute.checkAttribute(updateInterface.getDataId(),
			// allDataMap, interfaceProject);
			// attribute.afterCheckAttribute(updateInterface.getDataId(),
			// allDataMap,
			// interfaceProject);
			// } catch (InterfaceException e) {
			// error = true;
			// }
			//
			// }
			// }
			//
			// }

		} catch (InterfaceException e1) {
			// TODO 自動生成された catch ブロック
			e1.printStackTrace();
		}
		// 項目チェック
		try {
			Set keySet = allDataMap.keySet();
			Iterator keyIte = keySet.iterator();
			while (keyIte.hasNext()) {
				String keyName = (String) keyIte.next();
				FileCreatorSampleModelerPlugin attribute = PluginManager
						.getInstance().getAttachPlugin(keyName);
				attribute.checkAttribute(getUpdateInterfaceDataId(),
						allDataMap, getInterfaceProject());
			}
		} catch (InterfaceException e) {
			error = true;
			showMessage(e.getMessage());
		}
		return !error;
	}

	/**
	 * テーブルコンテンツプロバイダー
	 * 
	 * @author oa
	 * 
	 */
	class TableContentProvider implements IStructuredContentProvider {
		public Object[] getElements(Object inputElement) {
			java.util.List array = (java.util.List) inputElement;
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
	class TableLabelProvider implements ITableLabelProvider, ITableColorProvider {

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