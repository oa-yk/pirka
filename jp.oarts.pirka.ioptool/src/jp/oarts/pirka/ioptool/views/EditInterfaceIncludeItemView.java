package jp.oarts.pirka.ioptool.views;

import java.text.DecimalFormat;

import jp.oarts.pirka.core.util.check.Checker;
import jp.oarts.pirka.core.util.check.CheckerItem;
import jp.oarts.pirka.core.util.check.PirkaCheckException;
import jp.oarts.pirka.core.util.check.PirkaChecker;
import jp.oarts.pirka.core.util.check.PirkaCheckerString;
import jp.oarts.pirka.core.util.check.PirkaCheckerStringChars;
import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.general.constants.FieldType;
import jp.oarts.pirka.iop.tool.core.general.vo.IncludeInfo;
import jp.oarts.pirka.iop.tool.core.general.vo.InterfaceDataItem;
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
 * インターフェース項目編集画面(インクルード項目用)
 * 
 * @author oa
 * 
 */

public class EditInterfaceIncludeItemView extends IopToolCommonView {

	private String defaultPreViewPartName = "jp.oarts.pirka.ioptool.views.EditInterfaceView";
	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.EditInterfaceIncludeItemView";

	private InterfaceDataItem updateItem;
	private IncludeInfo includeInfo;
	private int includeId;

	// 入力項目
	private Button isValid;
	private Button incPrimaryKey;
	private Button chgName;
	private Text itemName;
	private Button chgNameJp;
	private Text itemNameJp;
	private Button chgType;
	private Combo itemType;
	private Button chgLength;
	private Text itemLength;
	private Text itemSubLength;

	private DecimalFormat fmt = new DecimalFormat("0000");

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.EditInterfaceIncludeItemView";

	/**
	 * The constructor.
	 */
	public EditInterfaceIncludeItemView() {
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
					if (validateInputValue()) {
						// ファイル更新
						try {
							InterfaceDataItem item = getInterfaceProject()
									.getInterfaceDataManager()
									.getInterfaceData(
											getUpdateInterfaceDataId())
									.getItem(updateItem.getItemId());
							item.setEnable(isValid.getSelection());
							item.setUseName(chgName.getSelection());
							item.setUseNameJp(chgNameJp.getSelection());
							item.setUseType(chgType.getSelection());
							item.setUseLength(chgLength.getSelection());

							item.setPrimaryKey(incPrimaryKey.getSelection());

							if (item.isUseName()) {
								item.setName(itemName.getText());
							} else {
								item.setName("");
							}

							if (item.isUseNameJp()) {
								item.setNameJp(itemNameJp.getText());
							} else {
								item.setNameJp("");
							}

							if (item.isUseType()) {
								item.setType(FieldType.valueOf(itemType
										.getText()));
							} else {
								item.setType(FieldType.STRING);
							}

							if (item.isUseLength()) {
								item.setLength(Long.valueOf(itemLength
										.getText()));
								item.setSubLength(Integer.valueOf(itemSubLength
										.getText()));
							} else {
								item.setLength(0);
								item.setSubLength(0);
							}
							getInterfaceProject().setChanged(true);
							getInterfaceProject().getInterfaceDataManager()
									.getInterfaceData(
											getUpdateInterfaceDataId())
									.updateItem(item);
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
			try {
				interfaceName.setText(
						getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getName() 
						+ " ( " + fmt.format(getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getDataId()) + " : "
						+ getInterfaceProject().getInterfaceDataManager().getInterfaceData(getUpdateInterfaceDataId()).getNameJp() + " )");
			} catch (InterfaceException e2) {
				e2.printStackTrace();
			}
			interfaceName.setLayoutData(interfaceNameGrid);

			// 6行目：インクルードインターフェース名
			Composite includeInterfaceGroup = new Composite(parent, SWT.NONE);
			GridLayout includeInterfacelayout = new GridLayout();
			includeInterfacelayout.numColumns = 3;
			includeInterfaceGroup.setLayout(includeInterfacelayout);
			GridData includeInterfaceGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			Label includeInterfaceLabel = new Label(includeInterfaceGroup,
					SWT.NULL);
			includeInterfaceLabel.setText("インクルードインターフェース：");
			Label includeInterfaceNo = new Label(includeInterfaceGroup,
					SWT.NULL);
			includeInterfaceNo.setText("IncNo. " + includeInfo.getIncludeId());
			Label includeInterfaceName = new Label(includeInterfaceGroup,
					SWT.NULL);

			InterfaceData includeData;
			InterfaceDataItem includeItem = null;
			try {
				includeData = getInterfaceProject().getInterfaceDataManager()
						.getInterfaceData(includeInfo.getIncludeDataId());
				includeItem = includeData
						.getItem(updateItem.getIncludeItemId());
				includeInterfaceName.setText(includeData.getName() + " ("
						+ fmt.format(includeInfo.getIncludeDataId()) + " : "
						+ includeData.getNameJp() + ")");
			} catch (InterfaceException e1) {
				includeInterfaceName.setText("");
			}

			includeInterfaceName.setLayoutData(includeInterfaceGrid);

			// 7行目：入力欄タイトル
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
			editArea.setLayout(new GridLayout(4, false));
			// 8行目：この項目を有効にするチェックボックス
			Label editValidityLabel = new Label(editArea, SWT.NULL);
			editValidityLabel.setText("この項目を有効にする：");
			isValid = new Button(editArea, SWT.CHECK);
			if (includeItem.isEnable()) {
				isValid.setSelection(true);
			} else {
				isValid.setSelection(false);
			}
			Label filler8_3 = new Label(editArea, SWT.NULL);
			Label filler8_4 = new Label(editArea, SWT.NULL);

			// 9行目：主キーチェックボックス
			Label editPrimaryKeyLabel = new Label(editArea, SWT.NULL);
			editPrimaryKeyLabel.setText("主キー：");
			incPrimaryKey = new Button(editArea, SWT.CHECK);
			if (includeItem.isPrimaryKey()) {
				incPrimaryKey.setSelection(true);
			} else {
				incPrimaryKey.setSelection(false);
			}
			Label filler9_3 = new Label(editArea, SWT.NULL);
			Label filler9_4 = new Label(editArea, SWT.NULL);

			// タイトル行
			Label title1 = new Label(editArea, SWT.NULL);
			title1.setText("");
			Label title2 = new Label(editArea, SWT.NULL);
			title2.setText("インクルード元の値");
			Label title3 = new Label(editArea, SWT.NULL);
			title3.setText("置換");
			Label title4 = new Label(editArea, SWT.NULL);
			title4.setText("置き換える値");

			// 10行目：項目名入力欄
			Label editNameLabel = new Label(editArea, SWT.NULL);
			editNameLabel.setText("項目名：");
			Label incName = new Label(editArea, SWT.NULL);
			incName.setText(includeItem.getName());
			chgName = new Button(editArea, SWT.CHECK);
			itemName = new Text(editArea, SWT.SINGLE | SWT.BORDER);

			// 11行目：項目名(日本語)入力欄
			Label editNameJpLabel = new Label(editArea, SWT.NULL);
			editNameJpLabel.setText("項目名(日本語)：");
			Label incNameJp = new Label(editArea, SWT.NULL);
			incNameJp.setText(includeItem.getNameJp());
			chgNameJp = new Button(editArea, SWT.CHECK);
			itemNameJp = new Text(editArea, SWT.SINGLE | SWT.BORDER);

			// 12行目：型入力欄(Combo)
			Label editTypeLabel = new Label(editArea, SWT.NULL);
			editTypeLabel.setText("型：");
			Label incType = new Label(editArea, SWT.NULL);
			incType.setText(includeItem.getType().toString());
			chgType = new Button(editArea, SWT.CHECK);
			itemType = new Combo(editArea, SWT.READ_ONLY);
			for (FieldType type : FieldType.values()) {
				itemType.add(type.toString());
			}
			itemType.select(-1);

			// 13行目：項目長入力欄(項目長.小数部長)
			Label editItemLengtLabel = new Label(editArea, SWT.NULL);
			editItemLengtLabel.setText("項目長：");
			Label incLength = new Label(editArea, SWT.NULL);
			incLength.setText(Long.toString(includeItem.getLength()) + "."
					+ Integer.toString(includeItem.getSubLength()));
			chgLength = new Button(editArea, SWT.CHECK);
			Composite editItemLength = new Composite(editArea, SWT.NONE);
			editItemLength.setLayout(new GridLayout(3, false));
			itemLength = new Text(editItemLength, SWT.SINGLE | SWT.BORDER);

			Label editItemLengtPeriodLabel = new Label(editItemLength, SWT.NULL);
			editItemLengtPeriodLabel.setText("．");

			itemSubLength = new Text(editItemLength, SWT.SINGLE | SWT.BORDER);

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
		System.out.println("EditInterfaceIncludeItemView : " + "setFocus"); // TODO
		setItem();
		createPartControl(getParent());
		getParent().setFocus();
	}

	private void setItem() {
		if (getProject() != null) {
			try {
				includeInfo = getInterfaceProject().getInterfaceDataManager()
						.getInterfaceData(getUpdateInterfaceDataId())
						.getIncludeIfo(includeId);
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
		// 項目名
		if (chgName.getSelection()) {
			CheckerItem itemNameChecker = new CheckerItem("itemName",
					new PirkaCheckerString(PirkaCheckerStringChars.NUM,
							PirkaCheckerStringChars.LOW_ALPHABET,
							PirkaCheckerStringChars.HIGHT_ALPHABET));

			try {
				for (Checker checker : itemNameChecker.getCheckers()) {
					checker.check(itemName.getText());
				}
			} catch (PirkaCheckException e1) {
				showMessage("項目名：" + e1.getMessage());
				returnCode = false;
			}
			// 追加チェック(未入力)
			if (itemName.getText() == null | itemName.getText().length() < 1) {
				showMessage("項目名：" + "値を格納してください");
				returnCode = false;
			}
		}

		// 項目名(日本語)
		if (chgNameJp.getSelection()) {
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
			// 追加チェック(未入力)
			if (itemNameJp.getText() == null
					| itemNameJp.getText().length() < 1) {
				showMessage("項目名(日本語)：" + "値を格納してください");
				returnCode = false;
			}
		}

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
	 * @param updateItem
	 *            セットする updateItem
	 */
	public void setUpdateItem(InterfaceDataItem updateItem) {
		this.updateItem = updateItem;
	}

	/**
	 * @param includeId
	 *            セットする includeId
	 */
	public void setIncludeId(int includeId) {
		this.includeId = includeId;
	}

}