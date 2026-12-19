package jp.oarts.pirka.ioptool.views;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;

import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.InterfaceProject;
import jp.oarts.pirka.iop.tool.core.business.Plugin;
import jp.oarts.pirka.iop.tool.core.general.vo.ParameterData;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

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
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.ui.IViewReference;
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

public class ParameterLoadView extends IopToolCommonView {

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.ParameterLoadView";
	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.ParameterLoadView";
	
	private Plugin plugin;

	private Composite parent;
	public Label explanation;
	public IProject project;
	private HashMap<String, ParameterData> dataMap;
	private String parameterName;
	private MasterMaintenanceSampleView parameterInput;
	private InterfaceProject interfaceProject;
	
	private TableViewer viewer;
	private CCombo parameterList;
	

	/**
	 * The constructor.
	 */
	public ParameterLoadView() {
	}

	/**
	 * .
	 */
	public void init(Plugin plugin,String parameterName) {
		this.plugin = plugin;
		this.parameterName = parameterName;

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
		title.setText("パラメータの読込");
		GridData titleGrid = new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING);
		title.setLayoutData(titleGrid);

		// 2行目：ボタン
		Composite buttonGroup = new Composite(parent, SWT.NONE);
		GridLayout buttonLayout = new GridLayout();
		buttonLayout.numColumns = 2;
		buttonGroup.setLayout(buttonLayout);
		GridData buttonGrid = new GridData(GridData.HORIZONTAL_ALIGN_END);
		buttonGrid.grabExcessHorizontalSpace = true;
		buttonGroup.setLayoutData(buttonGrid);
		Button loadBtn = new Button(buttonGroup, SWT.PUSH);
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
		Button returnBtn = new Button(buttonGroup, SWT.PUSH);
		returnBtn.setText("戻る");
		returnBtn.addSelectionListener(new SelectionListener() {
			public void widgetDefaultSelected(SelectionEvent e) {
				System.out.println("戻るwidgetDefaultSelected");
				returnPage();
			}

			public void widgetSelected(SelectionEvent e) {
				System.out.println("戻るwidgetSelected");
				returnPage();
			}
		});

		// 3行目：
		Composite parameterGroup = new Composite(parent, SWT.NONE);
		GridLayout parameterlayout = new GridLayout();
		parameterlayout.numColumns = 1;
		parameterGroup.setLayout(parameterlayout);

		GridData parameterGrid = new GridData(GridData.HORIZONTAL_ALIGN_CENTER);
		parameterGroup.setLayoutData(parameterGrid);
		Label parameterLabel = new Label(parameterGroup, SWT.NULL);
		parameterLabel.setText("パラメータ名");

		
		viewer = new TableViewer(parent, SWT.BORDER | SWT.FULL_SELECTION);
		Table table = viewer.getTable();
		parameterGrid = new GridData(GridData.HORIZONTAL_ALIGN_CENTER);
		parameterGrid.grabExcessHorizontalSpace = true;
		table.setLayoutData(parameterGrid);
		table.setLinesVisible(true);

		TableColumn column1 = new TableColumn(table, SWT.NULL);
		column1.setWidth(200);

		TableItem item1 = new TableItem(table, SWT.NULL);
		parameterList = new CCombo(table, SWT.NONE);
		
		if(plugin != null){
			String[] names = interfaceProject.getParameterDataManager().getParameterFileListString(plugin.getName());
	
			for (String name : names) {
				parameterList.add(name);
			}
		}

		TableEditor editor = new TableEditor(table);
		editor.grabHorizontal = true;
		editor.setEditor(parameterList, item1, 0);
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

	/**
	 * iopConfig 更新処理
	 */
	private void updateInterface() {
		System.out.println("*** updateInterface ***");

		interfaceProject.setChanged(true);
		// ファイル書き出し
		CurrentInterfaceProject.updateInterface(project,interfaceProject);
		
/*		
		interfaceProject.setChanged(true);
		// ファイル書き出し
		FileOutputStream fos = null;
		String projectDir = project.getLocation().getDevice();
		for (int i = 0; i < project.getLocation().segmentCount(); i++) {
			projectDir = projectDir + "/" + project.getLocation().segment(i);
		}

		String configFileName = "iopConfig.xml";
		try {
			fos = new FileOutputStream(projectDir + "/" + configFileName);
			fos.write(interfaceProject.toXmlByteArray());
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {

			if (fos != null) {
				try {
					fos.close();
				} catch (IOException ex) {
					ex.printStackTrace();
				}
			}
		}
*/
	}

	public void load() {
		String selectParameter = "";
		int selectedListIndex = parameterList.getSelectionIndex();
		if (selectedListIndex != -1) {
			selectParameter = parameterList.getItem(selectedListIndex);
		}
		try {
			IWorkbench workbench = PlatformUI.getWorkbench();
			IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
			IWorkbenchPage workBenchPage = window.getActivePage();
			// IDを指定してビューを開く
			ParameterInputView viewPart = (ParameterInputView) workBenchPage.showView("jp.oarts.pirka.ioptool.views.ParameterInputView");
			viewPart.project = project;
            viewPart.setPreViewPartName(thisViewPartName);
			viewPart.init(plugin);
			viewPart.setParameterName(selectParameter);
			viewPart.setFocus();
			
			// このビューを閉じる
			IViewReference ref = workBenchPage.findViewReference(thisViewPartName);
			workBenchPage.hideView(ref);
		} catch (PartInitException ex) {
			ex.printStackTrace();
		}
	}

	public void returnPage() {
		try {
			IWorkbench workbench = PlatformUI.getWorkbench();
			IWorkbenchWindow window = workbench	.getActiveWorkbenchWindow();
			IWorkbenchPage workBenchPage = window.getActivePage();
			// IDを指定してビューを開く
			ParameterInputView viewPart = (ParameterInputView) workBenchPage.showView("jp.oarts.pirka.ioptool.views.ParameterInputView");
			viewPart.project = project;
            viewPart.setPreViewPartName(thisViewPartName);
			viewPart.init(plugin);
			viewPart.setParameterName(parameterName);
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

}