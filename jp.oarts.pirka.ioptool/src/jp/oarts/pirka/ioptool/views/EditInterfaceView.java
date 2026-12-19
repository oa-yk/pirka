package jp.oarts.pirka.ioptool.views;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.general.vo.InterfaceDataItem;
import jp.oarts.pirka.ioptool.Exception.ConfigFileNotExistsException;
import jp.oarts.pirka.ioptool.views.tableview.IField;
import jp.oarts.pirka.ioptool.views.tableview.ListField;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

import org.eclipse.jface.dialogs.MessageDialog;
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
import org.eclipse.swt.events.SelectionAdapter;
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

/**
 * インターフェース項目編集(項目一覧)編集画面
 * 
 * @author oa Furukawa
 * @version $Revision: 1.9 $ $Date: 2010/06/14 05:08:18 $ @
 */

public class EditInterfaceView extends IopToolCommonView {

	private String defaultPreViewPartName = "jp.oarts.pirka.ioptool.views.InterfaceView";
	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.EditInterfaceView" ;

	// 項目一覧テーブルの設定
	private TableViewer itemViewer;
	private final ColumnPixelData[] ITEM_COLUMN_LAYOUTS = {
			new ColumnPixelData(50), new ColumnPixelData(100),
			new ColumnPixelData(150), new ColumnPixelData(50),
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(100), new ColumnPixelData(150),
			new ColumnPixelData(50), new ColumnPixelData(50),
			new ColumnPixelData(50) };
	private final ListField[] ITEM_FIELDS = { new ListField(null, "項目No."), // No.
			new ListField(null, "項目名"), // 項目名
			new ListField(null, "項目名(日本語)"), // 項目名(日本語)
			new ListField(null, "型"), // 型
			new ListField(null, "項目長"), // 項目長
			new ListField(null, "小数部長"), // 小数部長
			new ListField(null, "主キー"), // 主キー
			new ListField(null, "インクルード有効"), // インクルード有効
			new ListField(null, "incNo."), // incNo.
			new ListField(null, "inc項目名"), // 項目名
			new ListField(null, "inc項目名(日本語)"), // 項目名(日本語)
			new ListField(null, "inc型・長さ"), // 型・長さ
			new ListField(null, "inc主キー)") // 主キー
	};
	private List<String[]> itemList;
	private List<Integer> displayItemIdList;

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.EditInterfaceView"; // @jve:decl-index=0:

	/**
	 * The constructor.
	 */
	public EditInterfaceView() {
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
			title.setText("インターフェース項目編集(項目一覧)");
			GridData titleGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			title.setLayoutData(titleGrid);

			// 2行目：ライン
			Label line = new Label(parent, SWT.SEPARATOR | SWT.HORIZONTAL);
			GridData data = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
			line.setLayoutData(data);

	        //3行目：ボタン
	        Composite buttonGroup = new Composite(parent, SWT.NONE);
	        GridLayout buttonLayout = new GridLayout();
	        buttonGroup.setLayout(buttonLayout);
			GridData buttonGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_END);
			buttonGroup.setLayoutData(buttonGrid);

			// 戻るボタン
			Button returnBtn = new Button(buttonGroup, SWT.PUSH);
			returnBtn.setText("戻る");
			// ボタンが押されたときの動作
			returnBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {

					String returnViewName = defaultPreViewPartName;
					if (getPreViewPartName()!= null) {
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
			} catch (InterfaceException e2) {
				e2.printStackTrace();
			}
			interfaceName.setLayoutData(interfaceNameGrid);

			// 6行目:項目一覧タイトル&追加ボタン
			Composite itemMainGroup = new Composite(parent, SWT.NONE);
			GridLayout itemMainLayout = new GridLayout();
			itemMainGroup.setLayout(itemMainLayout);
			Label itemMainLabel = new Label(itemMainGroup, SWT.NULL);
			itemMainLabel.setText("【項目一覧】");
			// 追加ボタン
			Button addBtn = new Button(itemMainGroup, SWT.PUSH);
			addBtn.setText("項目追加");
			// ボタン押下時の動作
			addBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
				}

				public void widgetSelected(SelectionEvent e) {
					try {

						IWorkbench workbench = PlatformUI.getWorkbench();
						IWorkbenchWindow window = workbench
								.getActiveWorkbenchWindow();
						IWorkbenchPage workBenchPage = window.getActivePage();
						EditInterfaceItemView viewPart = (EditInterfaceItemView) workBenchPage
								.showView("jp.oarts.pirka.ioptool.views.EditInterfaceItemView");
						viewPart.setProject(getProject());
						viewPart.setNewMode(true); // 編集モード
						viewPart.setInterfaceProject(getInterfaceProject());
						viewPart.setUpdateInterfaceDataId(getUpdateInterfaceDataId());
						viewPart.setUpdateItem(null);
						viewPart.setPreViewPartName(thisViewPartName);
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

			// 7行目:テーブル編集ボタン
			Composite editButtonGroup = new Composite(parent, SWT.NONE);
			GridLayout editButtonLayout = new GridLayout();
			editButtonLayout.numColumns = 4;
			editButtonGroup.setLayout(editButtonLayout);
			GridData editButtonGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			editButtonGroup.setLayoutData(editButtonGrid);
			// 並順 ↑ボタン
			Button upBtn = new Button(editButtonGroup, SWT.PUSH);
			upBtn.setText("並順 ↑");
			// ボタン押下時の動作
			upBtn.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent e) {
					int selectedlines = getSelectedLines();
					try {
						InterfaceDataManager interfaceDataManager = getInterfaceProject()
								.getInterfaceDataManager();
						interfaceDataManager.getInterfaceData(
								getUpdateInterfaceDataId()).upInterfaceItem(
								displayItemIdList.get(selectedlines));
						getInterfaceProject().setChanged(true);
						updateInterface();
						setFocus();

					} catch (NumberFormatException e1) {
						e1.printStackTrace();
					} catch (InterfaceException e1) {
						e1.printStackTrace();
					}
				}

			});
			// 並順 ↓ボタン
			Button downBtn = new Button(editButtonGroup, SWT.PUSH);
			downBtn.setText("並順 ↓");
			// ボタン押下時の動作
			downBtn.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent e) {
					int selectedlines = getSelectedLines();
					try {
						// 行を入れ替える
						InterfaceDataManager interfaceDataManager = getInterfaceProject()
								.getInterfaceDataManager();
						interfaceDataManager.getInterfaceData(
								getUpdateInterfaceDataId()).downInterfaceItem(
								displayItemIdList.get(selectedlines));
						getInterfaceProject().setChanged(true);
						updateInterface();
						setFocus();

					} catch (NumberFormatException e1) {
						e1.printStackTrace();
					} catch (InterfaceException e1) {
						e1.printStackTrace();
					}
				}

			});
			// 修正ボタン
			Button modifyBtn = new Button(editButtonGroup, SWT.PUSH);
			modifyBtn.setText("修正");
			// ボタン押下時の動作
			modifyBtn.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent e) {
					int selectedlines = getSelectedLines();
					// 
					try {
						InterfaceDataManager interfaceDataManager = getInterfaceProject()
								.getInterfaceDataManager();

						IWorkbench workbench = PlatformUI.getWorkbench();
						IWorkbenchWindow window = workbench
								.getActiveWorkbenchWindow();
						IWorkbenchPage workBenchPage = window.getActivePage();
						// IDを指定してビューを開く
						boolean isMyItem = interfaceDataManager
								.getInterfaceData(getUpdateInterfaceDataId())
								.getItem(displayItemIdList.get(selectedlines))
								.isBaseItem();
						if (isMyItem) {
							// 通常の項目編集画面
							EditInterfaceItemView viewPart = (EditInterfaceItemView) workBenchPage
									.showView("jp.oarts.pirka.ioptool.views.EditInterfaceItemView");
							viewPart.setProject(getProject());
							viewPart.setNewMode(false); // 編集モード
							viewPart.setInterfaceProject(getInterfaceProject());
							viewPart.setUpdateInterfaceDataId(getUpdateInterfaceDataId());
							viewPart.setUpdateItem(interfaceDataManager
									.getInterfaceData(getUpdateInterfaceDataId())
									.getItem(displayItemIdList.get(selectedlines)));
							viewPart.setPreViewPartName(thisViewPartName);
							viewPart.setFocus();
						} else {
							// インクルード項目の編集画面
							EditInterfaceIncludeItemView viewPart = (EditInterfaceIncludeItemView) workBenchPage
									.showView("jp.oarts.pirka.ioptool.views.EditInterfaceIncludeItemView");
							viewPart.setProject(getProject());
							viewPart.setInterfaceProject(getInterfaceProject());
							viewPart.setUpdateInterfaceDataId(getUpdateInterfaceDataId());
							viewPart.setUpdateItem(interfaceDataManager
									.getInterfaceData(getUpdateInterfaceDataId())
									.getItem(displayItemIdList.get(selectedlines)));
							viewPart.setIncludeId(interfaceDataManager
									.getInterfaceData(getUpdateInterfaceDataId())
									.getItem(displayItemIdList.get(selectedlines)).getIncludeId());
							viewPart.setPreViewPartName(thisViewPartName);
							viewPart.setFocus();
						}

						// このビューを閉じる
						IViewReference ref = workBenchPage
								.findViewReference(thisViewPartName);
						workBenchPage.hideView(ref);

					} catch (NumberFormatException e1) {
						e1.printStackTrace();
					} catch (PartInitException e1) {
						e1.printStackTrace();
					} catch (InterfaceException e1) {
						e1.printStackTrace();
					}
				}

			});
			// 削除ボタン
			Button deleteBtn = new Button(editButtonGroup, SWT.PUSH);
			deleteBtn.setText("削除");
			// ボタン押下時の動作
			deleteBtn.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent e) {
					int selectedlines = getSelectedLines();
					try {
						// 行を削除する
						InterfaceDataManager interfaceDataManager = getInterfaceProject()
								.getInterfaceDataManager();
						boolean isMyItem = interfaceDataManager
								.getInterfaceData(getUpdateInterfaceDataId())
								.getItem(displayItemIdList.get(selectedlines))
								.isBaseItem();
						if (isMyItem) {
							interfaceDataManager.getInterfaceData(
									getUpdateInterfaceDataId()).removeMyItem(
									displayItemIdList.get(selectedlines));
							getInterfaceProject().setChanged(true);
							MessageBox box = new MessageBox(getParent().getShell(), SWT.OK
									| SWT.CANCEL | SWT.ICON_WARNING);
							box.setText("項目削除？");
							box.setMessage("本当に削除しますか？");

							int bRet = box.open();
							if (bRet == SWT.OK) {
								updateInterface();
							}

							
						} else {
							showMessage("インクルードされた項目は削除できません");
						}
						setFocus();

					} catch (NumberFormatException e1) {
						e1.printStackTrace();
					} catch (InterfaceException e1) {
						e1.printStackTrace();
					}
				}

			});

			// 8行目:一覧テーブルビュー(initTable)
			Group itemListGroup = new Group(parent, SWT.NONE);
			GridLayout itemListLayout = new GridLayout();
			itemListGroup.setLayout(itemListLayout);
			initTable(ITEM_COLUMN_LAYOUTS, ITEM_FIELDS, true, itemListGroup,
					itemList);

			// 画面を再描画
			parent.layout();
		}

	}

	private void showMessage(String message) {
		MessageDialog.openInformation(getParent().getShell(), "インターフェース項目編集",
				message);
	}

	/**
	 * Passing the focus request to the viewer's control.
	 */
	public void setFocus() {
		System.out.println("EditInterfaceView : " + "setFocus"); // TODO
		// 表示属性セット
		ITEM_FIELDS[4].setEditType("RIGHT");
		ITEM_FIELDS[6].setEditType("CENTER");
		ITEM_FIELDS[7].setEditType("CENTER");
		ITEM_FIELDS[12].setEditType("CENTER");

		setItem();
		createPartControl(getParent());
		getParent().setFocus();
	}

	private void setItem() {

		itemList = new ArrayList<String[]>();
		displayItemIdList = new ArrayList<Integer>();

		if (getProject() != null) {
			try {
				setInterfaceProject(CurrentInterfaceProject.getCurrent(getProject()));
			} catch (ConfigFileNotExistsException e1) {
				e1.printStackTrace();
			}
			InterfaceDataManager interfaceDataManager = getInterfaceProject()
					.getInterfaceDataManager();

			try {
				InterfaceData interfaceData = interfaceDataManager
						.getInterfaceData(getUpdateInterfaceDataId());
				// 項目一覧データ作成
				int no = 0;
				for (Integer itemId : interfaceData.getAllItemIdList()) {
					no++;
					InterfaceDataItem item = interfaceData.getItem(itemId);

					displayItemIdList.add(item.getItemId());

					String[] lineData = new String[13];
					lineData[0] = Integer.toString(no); // No
					lineData[1] = item.getName(); // 項目名
					lineData[2] = item.getNameJp(); // 項目名日本語
					lineData[3] = item.getType().toString(); // 型
					if (item.getLength() > 0) {
						lineData[4] = Long.toString(item.getLength()); // 項目長
					} else {
						lineData[4] = ""; // 項目長
					}
					if (item.getSubLength() > 0) {
						lineData[5] = Integer.toString(item.getSubLength()); // 小数部長
					} else {
						lineData[5] = ""; // 小数部長
					}
					String primaryKey = "-";
					if (item.isPrimaryKey()) {
						primaryKey = "○";
					}
					lineData[6] = primaryKey; // 主キー
					// インクルード情報
					String includeUse = "";
					String includeNo = "";
					String includeName = "";
					String includeNameJp = "";
					String includeType = "";
					String includePrimaryKey = "";

					if (!item.isBaseItem()) {
						if (item.isEnable()) {
							includeUse = "○";
						} else {
							includeUse = "-";
						}

						InterfaceData includeData = interfaceDataManager
								.getInterfaceData(item.getIncludeDataId());
						InterfaceDataItem includeDataItem = includeData
								.getItem(item.getIncludeItemId());

						if (item.getIncludeId() != 0) {
							if (includeData != null) {
								includeNo = "" + item.getIncludeId() + ":"
										+ includeData.getName() + "("
										+ includeData.getNameJp() + ")";
							} else {
								includeNo = "" + item.getIncludeId();
							}
						}

						if (includeData != null
								&& includeDataItem.getName() != null) {
							includeName = includeDataItem.getName();
						}
						if (includeData != null
								&& includeDataItem.getNameJp() != null) {
							includeNameJp = includeDataItem.getNameJp();
						}

						if (includeData != null
								&& includeDataItem.getType() != null) {
							includeType = includeDataItem.getType().toString();
							if (includeDataItem.getLength() != 0) {
								if (includeDataItem.getSubLength() != 0) {
									includeType = includeType + "("
											+ includeDataItem.getLength()
											+ ", "
											+ includeDataItem.getSubLength()
											+ ")";
								} else {
									includeType = includeType + "("
											+ includeDataItem.getLength() + ")";
								}
							}
						}
						if (includeDataItem.isPrimaryKey()) {
							includePrimaryKey = "○";
						} else {
							includePrimaryKey = "-";
						}
					}

					lineData[7] = includeUse; // インクルード有効
					lineData[8] = includeNo; // IncNo
					lineData[9] = includeName; // Inc項目名
					lineData[10] = includeNameJp; // Inc項目名日本語
					lineData[11] = includeType; // Inc型・長さ
					lineData[12] = includePrimaryKey; // Inc主キー

					itemList.add(lineData);

				}
			} catch (InterfaceException e) {
				e.printStackTrace();
			}

		}

	}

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

		itemViewer = new TableViewer(group, SWT.FULL_SELECTION | SWT.BORDER
				| SWT.H_SCROLL | SWT.V_SCROLL | SWT.MULTI);

		// 表示内容の設定
		itemViewer.setContentProvider(new TableContentProvider());
		itemViewer.setInput(data);
		

		// 表示項目の設定
		TableLayout layout = new TableLayout();

		ColumnLayoutData[] columnLayouts = getColumnLayouts(column);

		for (int i = 0; i < columnLayouts.length; i++) {
			layout.addColumnData(columnLayouts[i]);
			TableColumn tc;
			// = new TableColumn(itemViewer.getTable(), SWT.NONE, i)
			if (ITEM_FIELDS[i].getEditType() != null) {
				if (ITEM_FIELDS[i].getEditType().matches("CHECK")
						|| ITEM_FIELDS[i].getEditType().matches("CENTER")) {
					tc = new TableColumn(itemViewer.getTable(), SWT.NONE
							| SWT.CENTER, i);

				} else if (ITEM_FIELDS[i].getEditType().matches("RIGHT")) {
					tc = new TableColumn(itemViewer.getTable(), SWT.NONE
							| SWT.RIGHT, i);
				} else {
					tc = new TableColumn(itemViewer.getTable(),
							SWT.NONE | SWT.LEFT, i);
				}
			} else {
				tc = new TableColumn(itemViewer.getTable(), SWT.NONE | SWT.LEFT, i);
			}
			tc.setText(fields[i].getColumnHeaderText());
			tc.setImage(fields[i].getColumnHeaderImage());
		}
		itemViewer.getTable().setLayout(layout);
		itemViewer.getTable().setLayoutData(gridData);
		itemViewer.getTable().setHeaderVisible(headerVisible); // ヘッダを表示する
		itemViewer.getTable().setLinesVisible(true); // ラインを表示する

		itemViewer.setLabelProvider(new TableLabelProvider(itemViewer.getTable().getDisplay()));
	}

	private ColumnLayoutData[] getColumnLayouts(ColumnPixelData[] column) {
		return column;
	}

	/**
	 * 項目一覧テーブルで選択されている行の行番号を取得する
	 * 
	 * @return
	 */
	private int getSelectedLines() {
		int[] selectedlines = itemViewer.getTable().getSelectionIndices();
		if (selectedlines.length < 1) {
			showMessage("処理する行が選択されていません");
			return -1;
		} else if (selectedlines.length > 1) {
			showMessage("複数行が選択されています");
			return -1;
		}
		return selectedlines[0];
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
	 * テーブルコンテンツプロバイダー
	 * 
	 * @author oa
	 * 
	 */
	class TableContentProvider implements IStructuredContentProvider {
		public Object[] getElements(Object inputElement) {
			List array = (List) inputElement;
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
	class TableLabelProvider implements ITableLabelProvider, ITableColorProvider  {

		private Display display;
		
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
			// インクルード系の背景色をグレーにする
			
//			if (columnIndex==6){
//				return new Color(display, 0xFF, 0x80, 0x80);	// 赤系
//			}
//			if (columnIndex==8){
//				return new Color(display, 0xD5, 0xFF, 0xFF);	// 青系
//			}
			if (columnIndex>=7 && columnIndex<=12){
				return new Color(display, 0xD9, 0xD9, 0xD9);	// グレー系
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