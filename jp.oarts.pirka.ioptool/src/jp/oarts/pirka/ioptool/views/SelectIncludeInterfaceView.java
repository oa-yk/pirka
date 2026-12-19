package jp.oarts.pirka.ioptool.views;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.general.vo.IncludeInfo;
import jp.oarts.pirka.ioptool.model.IncludeInterfaceModel;
import jp.oarts.pirka.ioptool.views.tableview.IField;
import jp.oarts.pirka.ioptool.views.tableview.IncludeInterfaceNameField;
import jp.oarts.pirka.ioptool.views.tableview.IncludeNoField;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ColumnLayoutData;
import org.eclipse.jface.viewers.ColumnPixelData;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.ITableLabelProvider;
import org.eclipse.jface.viewers.TableLayout;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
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
 * インクルード画面
 * 
 * @author oa Furukawa
 * @version $Revision: 1.6 $ $Date: 2010/06/11 08:44:42 $ @
 */

public class SelectIncludeInterfaceView extends IopToolCommonView {

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.SelectIncludeInterfaceView";

	private String defaultPreViewPartName = "jp.oarts.pirka.ioptool.views.InterfaceView";
	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.SelectIncludeInterfaceView";

	private Combo includeSelectcombo = null;

	private String[] includeComboArray = null;
	private List<IncludeInterfaceModel> canIncludeList;
	// インクルード一覧テーブルの設定
	private TableViewer includeViewer;
	private final ColumnPixelData[] INCLUDE_COLUMN_LAYOUTS = {
			new ColumnPixelData(50), new ColumnPixelData(200) };
	private final IField[] INCLUDE_FIELDS = { new IncludeNoField(),
			new IncludeInterfaceNameField() };
	private List<String[]> includedList; // @jve:decl-index=0:

	/**
	 * The constructor.
	 */
	public SelectIncludeInterfaceView() {
	}

	/**
	 * ビューの表示項目設定
	 */
	public void createPartControl(Composite parent) {
		setParent(parent);

		if (getProject() != null) {

			Control[] composites = parent.getChildren();
			for (Control target : composites) {
				target.dispose();
			}

			GridLayout layout = new GridLayout();
			parent.setLayout(layout);

			// 1行目：タイトル
			Label title = new Label(parent, SWT.NULL);
			title.setText("インクルード");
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
			buttonLayout.numColumns = 2;
			buttonGroup.setLayout(buttonLayout);
			GridData buttonGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_END);
			buttonGroup.setLayoutData(buttonGrid);
			// 登録ボタン
			Button updateBtn = new Button(buttonGroup, SWT.PUSH);
			updateBtn.setText("登録");
			// ボタン押下時の動作
			updateBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {
					updateInterface();
				}

				public void widgetSelected(SelectionEvent e) {
					widgetDefaultSelected(e);
				}
			});

			// 戻るボタン
			Button returnBtn = new Button(buttonGroup, SWT.PUSH);
			returnBtn.setText("戻る");
			// ボタンが押されたときの動作
			returnBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {

					// IDを指定してビューを開く
					IWorkbench workbench = PlatformUI.getWorkbench();
					IWorkbenchWindow window = workbench
							.getActiveWorkbenchWindow();
					IWorkbenchPage workBenchPage = window.getActivePage();
					IopToolCommonView viewPart;
					try {
						String returnViewName = defaultPreViewPartName;
						if (getPreViewPartName() != null) {
							returnViewName = getPreViewPartName();
						}
						viewPart = (IopToolCommonView) workBenchPage
								.showView(returnViewName);
						viewPart.setProject(getProject());
						viewPart.setPreViewPartName(null);
						viewPart
								.setUpdateInterfaceDataId(getUpdateInterfaceDataId());
						viewPart.setPreViewPartName(null);
						viewPart.setFocus();

						// このビューを閉じる
						IViewReference ref = workBenchPage
								.findViewReference(thisViewPartName);
						workBenchPage.hideView(ref);
					} catch (PartInitException e1) {
						e1.printStackTrace();
					}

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
			} catch (InterfaceException e2) {
				e2.printStackTrace();
			}
			interfaceName.setLayoutData(interfaceNameGrid);

			// 5行目：インクルード選択(Combo)
			Composite includeSelectGroup = new Composite(parent, SWT.NONE);
			GridLayout includeSelectlayout = new GridLayout(2, false);
			includeSelectGroup.setLayout(includeSelectlayout);
			Label includeSelectAreaLabel = new Label(includeSelectGroup,
					SWT.NULL);
			includeSelectAreaLabel.setText("【インクルード】");
			Label filler1 = new Label(includeSelectGroup, SWT.NULL);
			filler1.setText("");
			includeSelectcombo = new Combo(includeSelectGroup, SWT.NONE);
			for (String value : includeComboArray) {
				includeSelectcombo.add(value);
			}
			// インクルードボタン
			Button addListBtn = new Button(includeSelectGroup, SWT.PUSH);
			addListBtn.setText("インクルードする");
			// インクルードボタン押下時の動作
			addListBtn.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent e) {
					// 選択された行を一覧に表示し、画面再表示
					int selectedItem = includeSelectcombo.getSelectionIndex();

					try {
						getInterfaceProject().getInterfaceDataManager()
								.getInterfaceData(getUpdateInterfaceDataId())
								.includeInterfaceData(
										canIncludeList.get(selectedItem)
												.getIncludeNo());

						setFocus();

					} catch (InterfaceException e1) {
						e1.printStackTrace();
					}
				}
			});


			// 6行目：インクルード一覧(テーブル)
			Group includes = new Group(parent, SWT.NONE);
			// インクルードボタン
			Button deleteBtn = new Button(includes, SWT.PUSH);
			deleteBtn.setText("選択した行を削除する");
			// ボタン押下時の動作
			deleteBtn.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent e) {
					int[] selectedlines = includeViewer.getTable()
							.getSelectionIndices();

					if (selectedlines.length == 0) {
						showMessage("削除する行が選択されていません");
					} else {
						MessageBox box = new MessageBox(getParent().getShell(), SWT.OK
								| SWT.CANCEL | SWT.ICON_WARNING);
						box.setText("インクルード削除？");
						box.setMessage("本当に削除しますか？");

						int bRet = box.open();
						if (bRet == SWT.OK) {
							for (int i : selectedlines) {
								String[] selectedLine = includedList.get(i);
								try {
									getInterfaceProject()
											.getInterfaceDataManager()
											.getInterfaceData(
													getUpdateInterfaceDataId())
											.removeIncludeInterfaceData(
													Integer
															.parseInt(selectedLine[0]));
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

			initTable(INCLUDE_COLUMN_LAYOUTS, INCLUDE_FIELDS, true, includes,
					includedList);

			parent.layout();
		}

	}

	/**
	 * メッセージダイアログを表示
	 * @param message
	 */
	private void showMessage(String message) {
		MessageDialog
				.openInformation(getParent().getShell(), "インクルード", message);
	}

	/**
	 * Passing the focus request to the viewer's control.
	 */
	public void setFocus() {
		System.out.println("SelectIncludeInterfaceView : " + "setFocus"); // TODO
		setItems();
		createPartControl(getParent());
	}

	/**
	 * 画面項目の値をセットする
	 */
	public void setItems() {
		if (getProject() != null) {

			getIncludeInterfaceList();
		}
	}


	/**
	 * インクルード可能なインターフェースの一覧と、インクルードしたインターフェースの一覧を取得する
	 * 
	 */
	private void getIncludeInterfaceList() {
		DecimalFormat fmt = new DecimalFormat("0000");

		// 各データの初期化
		canIncludeList = new ArrayList<IncludeInterfaceModel>(); // インクルード可能なインターフェースの一覧
		includeComboArray = null;
		includedList = new ArrayList<String[]>();

		InterfaceDataManager interfaceDataManager = getInterfaceProject()
				.getInterfaceDataManager();
		try {
			InterfaceData interfaceData = interfaceDataManager
					.getInterfaceData(getUpdateInterfaceDataId());
			// Combo用データリスト作成
			for (Integer wkDataId : interfaceDataManager
					.getInterfaceDataIdListOrderByName()) {
				IncludeInterfaceModel data = new IncludeInterfaceModel();
				InterfaceData includeInterfaceData = interfaceDataManager
						.getInterfaceData(wkDataId);
				if (includeInterfaceData.canInclude(getUpdateInterfaceDataId())) {
					data.setIncludeName(includeInterfaceData.getName() + " ( "
							+ fmt.format(includeInterfaceData.getDataId())
							+ " : " + includeInterfaceData.getNameJp() + " )");
					data.setIncludeNo(includeInterfaceData.getDataId());
					canIncludeList.add(data);
				}

			}

			if (canIncludeList.size() > 0) {
				includeComboArray = new String[canIncludeList.size()];
				int i = 0;
				for (IncludeInterfaceModel data : canIncludeList) {
					includeComboArray[i] = data.getIncludeName();
					i = i + 1;
				}
			}

			// インクルード済みインターフェースの一覧作成
			if (interfaceData.getIncludeIfoList().length > 0) {
				for (IncludeInfo info : interfaceData.getIncludeIfoList()) {
					InterfaceData idwk = interfaceDataManager
							.getInterfaceData(info.getIncludeDataId());
					String[] lineData = new String[2];
					lineData[0] = Integer.toString(info.getIncludeId());
					lineData[1] = idwk.getName() + " ("
							+ fmt.format(info.getIncludeDataId()) + " : "
							+ idwk.getNameJp() + ")";
					includedList.add(lineData);
				}

			}
		} catch (InterfaceException e) {
			e.printStackTrace();
		}
	}

	/**
	 * テーブルの初期化(インクルード一覧専用)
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
	private void initTable(ColumnPixelData[] column, IField[] fields,
			boolean headerVisible, Group group, List<String[]> data) {

		GridLayout gridLayout = new GridLayout();
		gridLayout.numColumns = 1;
		GridData gridData = new GridData(GridData.FILL_BOTH);
		gridData.grabExcessHorizontalSpace = true;
		group.setLayoutData(gridData);
		group.setLayout(gridLayout);

		includeViewer = new TableViewer(group, SWT.FULL_SELECTION | SWT.BORDER
				| SWT.H_SCROLL | SWT.V_SCROLL | SWT.MULTI);

		// 表示内容の設定
		includeViewer.setContentProvider(new TableContentProvider());
		includeViewer.setInput(data);

		// 表示項目の設定
		TableLayout layout = new TableLayout();

		ColumnLayoutData[] columnLayouts = getColumnLayouts(column);

		for (int i = 0; i < columnLayouts.length; i++) {
			layout.addColumnData(columnLayouts[i]);
			TableColumn tc = new TableColumn(includeViewer.getTable(),
					SWT.NONE, i);
			tc.setText(fields[i].getColumnHeaderText());
			tc.setImage(fields[i].getColumnHeaderImage());
		}
		includeViewer.getTable().setLayout(layout);
		includeViewer.getTable().setLayoutData(gridData);
		includeViewer.getTable().setHeaderVisible(headerVisible); // ヘッダを表示する
		includeViewer.getTable().setLinesVisible(true); // ラインを表示する

		includeViewer.setLabelProvider(new TableLabelProvider());
	}

	private ColumnLayoutData[] getColumnLayouts(ColumnPixelData[] column) {
		return column;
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
	class TableLabelProvider implements ITableLabelProvider {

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

	}

}