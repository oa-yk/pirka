package jp.oarts.pirka.ioptool.views;

import java.text.DecimalFormat;

import jp.oarts.pirka.core.util.check.Checker;
import jp.oarts.pirka.core.util.check.CheckerItem;
import jp.oarts.pirka.core.util.check.PirkaCheckException;
import jp.oarts.pirka.core.util.check.PirkaChecker;
import jp.oarts.pirka.core.util.check.PirkaCheckerString;
import jp.oarts.pirka.core.util.check.PirkaCheckerStringChars;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.general.constants.FieldType;
import jp.oarts.pirka.iop.tool.core.general.vo.InterfaceDataItem;
import jp.oarts.pirka.iop.tool.core.general.vo.InterfaceDataMyItem;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

/**
 * インターフェース項目編集画面(自項目用)
 * 
 * @author oa
 * 
 */
public class EditInterfaceItemView extends IopToolCommonView {

	private String defaultPreViewPartName = "jp.oarts.pirka.ioptool.views.EditInterfaceView";
	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.EditInterfaceItemView";

	private InterfaceDataItem updateItem; // @jve:decl-index=0:
	private boolean newMode = false;

	// 入力項目
	Text itemName;
	Text itemNameJp;
	Combo itemType;
	Text itemLength;
	Text itemSubLength;
	Button itemPrimaryKey;

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.EditInterfaceItemView";

	/**
	 * The constructor.
	 */
	public EditInterfaceItemView() {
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

			// 3行目：ボタン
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
				}

				public void widgetSelected(SelectionEvent e) {
					// 入力チェック ＆ファイル更新＆ビューを閉じる
					if (validateInputValue()) {
						// iopConfig を更新
						getInterfaceProject().setChanged(true);
						try {
							if (newMode) {
								InterfaceDataMyItem item = new InterfaceDataMyItem(
										itemName.getText(), itemNameJp
												.getText(), FieldType
												.valueOf(itemType.getText()),
										itemLength.getText() != "" ? Long
												.valueOf(itemLength.getText())
												: Long.valueOf(0),
										itemSubLength.getText() != "" ? Integer
												.valueOf(itemSubLength
														.getText()) : Integer
												.valueOf(0), itemPrimaryKey
												.getSelection());
								getInterfaceProject().getInterfaceDataManager()
										.getInterfaceData(
												getUpdateInterfaceDataId())
										.addMyItem(item);

							} else {
								InterfaceDataMyItem item = getInterfaceProject()
										.getInterfaceDataManager()
										.getInterfaceData(
												getUpdateInterfaceDataId())
										.getMyItem(updateItem.getItemId());
								item.setName(itemName.getText());
								item.setNameJp(itemNameJp.getText());
								item.setType(FieldType.valueOf(itemType
										.getText()));
								item
										.setLength(itemLength.getText() != "" ? Long
												.valueOf(itemLength.getText())
												: Long.valueOf(0));
								item
										.setSubLength(itemSubLength.getText() != "" ? Integer
												.valueOf(itemSubLength
														.getText())
												: Integer.valueOf(0));
								item.setPrimaryKey(itemPrimaryKey
										.getSelection());
								getInterfaceProject().getInterfaceDataManager()
										.getInterfaceData(
												getUpdateInterfaceDataId())
										.updateMyItem(item);
							}
							updateInterface();
						} catch (InterfaceException e1) {
							e1.printStackTrace();
						}
						// 前画面を開く
						String returnViewName = defaultPreViewPartName;
						if (getPreViewPartName() != null) {
							returnViewName = getPreViewPartName();
						}
						openNextView(returnViewName,thisViewPartName, null);
					}
				}
			});

			// 戻るボタン
			Button returnBtn = new Button(buttonGroup, SWT.PUSH);
			returnBtn.setText("戻る");
			// ボタンが押されたときの動作
			returnBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {

					// 前画面を開く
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

			// 6行目：入力欄タイトル
			Composite inputAreaLabelLine = new Composite(parent, SWT.NONE);
			GridLayout inputAreaLabellayout = new GridLayout();
			inputAreaLabelLine.setLayout(inputAreaLabellayout);
			GridData inputAreaLabelGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			Label inputAreaLabel = new Label(inputAreaLabelLine, SWT.NULL);
			inputAreaLabel.setLayoutData(inputAreaLabelGrid);
			inputAreaLabel.setText("【項目】");

			// 以下 編集エリア
			Composite editArea = new Composite(parent, SWT.NONE);
			editArea.setLayout(new GridLayout(2, false));
			// 7行目：項目名入力欄
			Label editNameLabel = new Label(editArea, SWT.NULL);
			editNameLabel.setText("項目名：");
			itemName = new Text(editArea, SWT.SINGLE | SWT.BORDER);
			itemName.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			if (newMode) {
				itemName.setText("");
			} else {
				itemName.setText(updateItem.getName());
			}

			// 8行目：項目名(日本語)入力欄
			Label editNameJpLabel = new Label(editArea, SWT.NULL);
			editNameJpLabel.setText("項目名(日本語)：");
			itemNameJp = new Text(editArea, SWT.SINGLE | SWT.BORDER);
			itemNameJp.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			if (newMode) {
				itemNameJp.setText("");
			} else {
				itemNameJp.setText(updateItem.getNameJp());
			}

			// 9行目：型入力欄(Combo)
			Label editTypeLabel = new Label(editArea, SWT.NULL);
			editTypeLabel.setText("型：");
			itemType = new Combo(editArea, SWT.READ_ONLY);
			int index = 0;
			int selectedIndex = -1;
			for (FieldType type : FieldType.values()) {
				itemType.add(type.toString());
				if (!newMode) {
					if (type.toString().compareTo(
							updateItem.getType().toString()) == 0) {
						selectedIndex = index;
					}
				}
				index = index + 1;
			}
			itemType.select(selectedIndex);

			// 10行目：項目長入力欄(項目長.小数部長)
			Label editItemLengtLabel = new Label(editArea, SWT.NULL);
			editItemLengtLabel.setText("項目長：");
			Composite editItemLength = new Composite(editArea, SWT.NONE);
			editItemLength.setLayout(new GridLayout(3, false));
			itemLength = new Text(editItemLength, SWT.SINGLE | SWT.BORDER);
			if (newMode) {
				itemLength.setText("");
			} else {
				itemLength.setText(Long.toString(updateItem.getLength()));
			}

			Label editItemLengtPeriodLabel = new Label(editItemLength, SWT.NULL);
			editItemLengtPeriodLabel.setText("．");

			itemSubLength = new Text(editItemLength, SWT.SINGLE | SWT.BORDER);
			if (newMode) {
				itemSubLength.setText("");
			} else {
				itemSubLength.setText(Integer.toString(updateItem
						.getSubLength()));
			}

			// 11行目：主キー入力欄(チェックボックス)
			Label editPrimaryKeyLabel = new Label(editArea, SWT.NULL);
			editPrimaryKeyLabel.setText("主キー：");
			itemPrimaryKey = new Button(editArea, SWT.CHECK);
			if (newMode) {
				itemPrimaryKey.setSelection(false);
			} else {
				if (updateItem.isPrimaryKey()) {
					itemPrimaryKey.setSelection(true);
				} else {
					itemPrimaryKey.setSelection(false);
				}
			}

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
		System.out.println("EditInterfaceItemView : " + "setFocus"); // TODO
		// setItem();
		createPartControl(getParent());
		getParent().setFocus();
	}

	/**
	 * 入力値チェック
	 * 
	 * @return
	 */
	private boolean validateInputValue() {
		boolean returnCode = true;
		// 項目名
		CheckerItem itemNameChecker = new CheckerItem("name",
				PirkaChecker.required, new PirkaCheckerString(
						PirkaCheckerStringChars.NUM,
						PirkaCheckerStringChars.LOW_ALPHABET,
						PirkaCheckerStringChars.HIGHT_ALPHABET,
						new PirkaCheckerStringChars("_")));

		try {
			for (Checker checker : itemNameChecker.getCheckers()) {
				checker.check(itemName.getText());
			}
		} catch (PirkaCheckException e1) {
			showMessage("項目名：" + e1.getMessage());
			returnCode = false;
		}

		// 項目名(日本語)
		CheckerItem itemNameJpChecker = new CheckerItem("itemNameJp",
				PirkaChecker.required);

		try {
			for (Checker checker : itemNameJpChecker.getCheckers()) {
				checker.check(itemNameJp.getText());
			}
		} catch (PirkaCheckException e1) {
			showMessage("項目名(日本語)：" + e1.getMessage());
			returnCode = false;
		}

		// 型
		CheckerItem itemTypeChecker = new CheckerItem("itemType",
				PirkaChecker.required);

		try {
			for (Checker checker : itemTypeChecker.getCheckers()) {
				checker.check(itemType.getText());
			}
		} catch (PirkaCheckException e1) {
			showMessage("型：" + e1.getMessage());
			returnCode = false;
		}

		// 項目長
		CheckerItem itemLengthChecker = new CheckerItem("itemLength",
				PirkaChecker.numeric);

		try {
			for (Checker checker : itemLengthChecker.getCheckers()) {
				checker.check(itemLength.getText());
			}
		} catch (PirkaCheckException e1) {
			showMessage("項目長：" + e1.getMessage());
			returnCode = false;
		}

		// 小数部長
		CheckerItem itemSubLengthChecker = new CheckerItem("itemSubLength",
				PirkaChecker.numeric);

		try {
			for (Checker checker : itemSubLengthChecker.getCheckers()) {
				checker.check(itemSubLength.getText());
			}
		} catch (PirkaCheckException e1) {
			showMessage("小数部長：" + e1.getMessage());
			returnCode = false;
		}

		// 主キー
		// チェックなし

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
	 * @param newMode
	 *            セットする newMode
	 */
	public void setNewMode(boolean newMode) {
		this.newMode = newMode;
	}

	/**
	 * @param updateItem
	 *            セットする updateItem
	 */
	public void setUpdateItem(InterfaceDataItem updateItem) {
		this.updateItem = updateItem;
	}
}