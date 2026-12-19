package jp.oarts.pirka.ioptool.views;

import java.util.ArrayList;
import java.util.List;

import jp.oarts.pirka.core.util.check.Checker;
import jp.oarts.pirka.core.util.check.CheckerItem;
import jp.oarts.pirka.core.util.check.PirkaCheckException;
import jp.oarts.pirka.core.util.check.PirkaChecker;
import jp.oarts.pirka.core.util.check.PirkaCheckerString;
import jp.oarts.pirka.core.util.check.PirkaCheckerStringChars;
import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.ioptool.Exception.ConfigFileNotExistsException;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.ide.IDE;

/**
 * IOP-tool インターフェース新規登録/編集ビュー
 * 
 * @author oa Furukawa
 * @version $Revision: 1.5 $ $Date: 2010/06/11 05:52:08 $ @
 */

public class EditInterfaceNameView extends IopToolCommonView {

	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.EditInterfaceNameView" ;

	public static final String ID = "jp.oarts.pirka.ioptool.views.EditInterfaceNameView"; // @jve:decl-index=0:


	private Text name; // インターフェース名(入力値)
	private Text nameJp; // インターフェース名日本語(入力値)
	private Text comment; // 説明(入力値)

	private int mode = 0; // 新規登録 = 0, 更新 = 1;(デフォルト値：新規)

	/**
	 * The constructor.
	 */
	public EditInterfaceNameView() {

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
			Label title = new Label(parent, SWT.FILL);
			title.setText("新規インターフェース作成");
			if (mode != 0) {
				title.setText("インターフェース名編集");
			}
			GridData titleGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			title.setLayoutData(titleGrid);

			// 2行目：ライン
			Label line = new Label(parent, SWT.SEPARATOR | SWT.HORIZONTAL);
			GridData data = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
			line.setLayoutData(data);

			// 3行目：ボタン
			Composite buttonGroup = new Composite(parent, SWT.NULL);
			GridLayout buttonLayout = new GridLayout();
			buttonLayout.numColumns = 2;
			buttonGroup.setLayout(buttonLayout);
			GridData buttonGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_END);
			buttonGroup.setLayoutData(buttonGrid);
			// buttonGroup.setLayoutData(textLeftGrid);

			// 登録ボタン
			Button updateBtn = new Button(buttonGroup, SWT.PUSH);
			updateBtn.setText("登録");
			// ボタンが押されたときの動作
			updateBtn.addSelectionListener(new SelectionListener() {
				public void widgetDefaultSelected(SelectionEvent e) {

					int rtn = validateInputValue();

					if (rtn == 0) {
						// 入力チェックでエラーがなければファイルに書込む

						// iopConfig に出力
						InterfaceDataManager interfaceDataManager = getInterfaceProject()
								.getInterfaceDataManager();
						InterfaceData ifData;
						try {
							if (mode == 0) {
								ifData = interfaceDataManager
										.createInterfaceData();
								setUpdateInterfaceDataId(ifData.getDataId());
							} else {
								int id = getUpdateInterfaceDataId();
								ifData = interfaceDataManager
										.getInterfaceData(id);
							}

							ifData.setName(name.getText());
							ifData.setNameJp(nameJp.getText());
							ifData.setComment(comment.getText());
							getInterfaceProject().setChanged(true);

						} catch (InterfaceException e1) {
							e1.printStackTrace();
						}

						CurrentInterfaceProject.updateInterface(getProject(),
								getInterfaceProject());

						IResource[] resources;
						IFile ifile = null;
						try {
							resources = getProject().members(true);

							for (int i = 0; i < resources.length; i++) {
								int type = resources[i].getType();
								switch (type) {
								case IResource.FOLDER:
									break;
								case IResource.FILE:
									IFile file = (IFile) resources[i];
									String thisFile = file.getLocation()
											.toString();
									String openFile = CurrentInterfaceProject
											.getConfigFilePath(getProject());
									if (thisFile.compareTo(openFile) == 0) {
										ifile = file;
									}
									break;
								default:
								}
							}

							// Editor を開く
							IWorkbenchPage page = PlatformUI.getWorkbench()
									.getActiveWorkbenchWindow().getActivePage();
							try {
								IEditorPart editorPart = IDE.openEditor(page,
										ifile, true);
								editorPart.setFocus();
							} catch (PartInitException ex) {
								ex.printStackTrace();
							} catch (Exception ex) {
								ex.printStackTrace();
							} finally {
								// 何もしない
							}
						} catch (CoreException e1) {
							e1.printStackTrace();
						}
						// ファイル書き込み後に画面遷移(インターフェースデザイナ)
						openNextView("jp.oarts.pirka.ioptool.views.InterfaceView",thisViewPartName, null);
					}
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

					openNextView(getPreViewPartName(),thisViewPartName, null);
				}

				public void widgetSelected(SelectionEvent e) {
					widgetDefaultSelected(e);
				}
			});

			// 4行目：選択しているプロジェクト名を設定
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

			// 入力項目の設定
			String nameValue = "";
			String nameJpValue = "";
			String commentValue = "";
			try {
				if (mode != 0) {
					InterfaceData updateInterface;
					updateInterface = getInterfaceProject()
							.getInterfaceDataManager().getInterfaceData(
									getUpdateInterfaceDataId());

					nameValue = updateInterface.getName();
					nameJpValue = updateInterface.getNameJp();
					commentValue = updateInterface.getComment();
				}
			} catch (InterfaceException e1) {
				e1.printStackTrace();
			}

			Composite editArea = new Composite(parent, SWT.NONE);
			GridLayout editAreaLayout = new GridLayout();
			editAreaLayout.numColumns = 2;
			editArea.setLayout(editAreaLayout);
			GridData editAreaGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_BEGINNING);
			GridData inputGrid = new GridData(GridData.FILL_HORIZONTAL);

			// 5行目：インターフェース名
			Label dummyLabel = new Label(editArea, SWT.NULL);
			dummyLabel.setText("");
			Label dummyLabel2 = new Label(editArea, SWT.NULL);
			dummyLabel2.setText("                                                            ");
			
			Label nameLabel = new Label(editArea, SWT.NULL);
			nameLabel.setText("インターフェース名");
			name = new Text(editArea, SWT.SINGLE | SWT.BORDER);
			name.setText(nameValue);
			name.setLayoutData(inputGrid);

			Label nameJpLabel = new Label(editArea, SWT.NULL);
			nameJpLabel.setText("インターフェース名(日本語)");
			nameJp = new Text(editArea, SWT.SINGLE | SWT.BORDER);
			nameJp.setText(nameJpValue);
			nameJp.setLayoutData(inputGrid);

			Label commentLabel = new Label(editArea, SWT.NULL);
			commentLabel.setText("説明など\n\n\n");
			commentLabel.setLayoutData(editAreaGrid);
			GridData multiLineGrid = new GridData(GridData.FILL_HORIZONTAL
					| GridData.FILL_VERTICAL);
			comment = new Text(editArea, SWT.MULTI | SWT.V_SCROLL | SWT.BORDER);
			comment.setText(commentValue);
			comment.setLayoutData(multiLineGrid);

		}

		// 画面を再描画
		parent.layout();

	}

	private void showMessage(String message) {
		IopDialog dialog = new IopDialog(getParent().getShell());
		dialog.message = message;
		dialog.open();
	}

	/**
	 * Passing the focus request to the viewer's control.
	 */
	public void setFocus() {
		System.out.println("EditInterfaceNameView : " + "setFocus"); // TODO
		setItems();
		createPartControl(getParent());
		getParent().setFocus();
	}

	/**
	 * 画面項目の値をセットする
	 */
	public void setItems() {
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
	 * 入力値チェック
	 * 
	 * @return
	 */
	private int validateInputValue() {
		int rturnCode = 0;
		List<String> errors = new ArrayList<String>();
		
		CheckerItem nameChecker = new CheckerItem("name",
				PirkaChecker.required, new PirkaCheckerString(
						PirkaCheckerStringChars.NUM,
						PirkaCheckerStringChars.LOW_ALPHABET,
						PirkaCheckerStringChars.HIGHT_ALPHABET,
						new PirkaCheckerStringChars("_")));

		try {
			for (Checker checker : nameChecker.getCheckers()) {
				checker.check(name.getText());
			}
		} catch (PirkaCheckException e1) {
			errors.add("インターフェース名：" + e1.getMessage());
			rturnCode = 1;
		}

		CheckerItem nameJpChecker = new CheckerItem("nameJp",
				PirkaChecker.required);

		try {
			for (Checker checker : nameJpChecker.getCheckers()) {
				checker.check(nameJp.getText());
			}
		} catch (PirkaCheckException e1) {
			errors.add("インターフェース名(日本語)：" + e1.getMessage());
			rturnCode = 1;
		}

		if (rturnCode != 0){
			String message = "";
			for (String error:errors) {
				message = message + error + "\n";
			}
			showMessage(message);
		}
		return rturnCode;
	}

	/**
	 * @param mode
	 *            セットする mode
	 */
	public void setMode(int mode) {
		this.mode = mode;
	}


}