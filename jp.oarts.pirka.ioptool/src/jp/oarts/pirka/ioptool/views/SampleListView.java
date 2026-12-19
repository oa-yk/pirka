package jp.oarts.pirka.ioptool.views;


import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import jp.oarts.pirka.iop.tool.core.business.FileCreatorSampleModelerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDesignerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.PluginManager;
import jp.oarts.pirka.iop.tool.core.general.constants.PluginType;
import jp.oarts.pirka.ioptool.Exception.ConfigFileNotExistsException;
import jp.oarts.pirka.ioptool.views.tableview.IField;
import jp.oarts.pirka.ioptool.views.tableview.ListField;
import jp.oarts.pirka.ioptool.views.util.CurrentInterfaceProject;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.viewers.ColumnLayoutData;
import org.eclipse.jface.viewers.ColumnPixelData;
import org.eclipse.jface.viewers.DoubleClickEvent;
import org.eclipse.jface.viewers.IDoubleClickListener;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.ITableLabelProvider;
import org.eclipse.jface.viewers.TableLayout;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.ui.IViewReference;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;


/**
 * IOP-tool インターフェース一覧ビュー
 * 
 * @version $Revision: 1.2 $ $Date: 2010/06/09 04:26:31 $ @
 */

public class SampleListView extends IopToolCommonView {

	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.SampleListView" ;

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.SampleListView";

	private TableViewer viewer;

	// インターフェースデザイナプラグインのマップ
	HashMap<Integer,FileCreatorSampleModelerPlugin> pluginMap;
	

   	private List<String[]> interfaceList;  //  @jve:decl-index=0:

	
	/**
	 * The constructor.
	 */
	public SampleListView() {
	}

	/**
	 * This is a callback that will allow us
	 * to create the viewer and initialize it.
	 */
	public void createPartControl(Composite parent) {
		setParent(parent);
		
		if (getProject()!=null){
			// 表示要素を削除
			Control[] composites = parent.getChildren();
			for (Control target:composites){
				target.dispose();
			}

			GridLayout layout = new GridLayout();
			parent.setLayout(layout);

			//1行目：タイトル
			Label title = new Label(parent, SWT.NULL);
			title.setText("サンプル作成一覧");
			GridData titleGrid = new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING);
			title.setLayoutData(titleGrid);
			
			//2行目：ライン
			Label line = new Label(parent, SWT.SEPARATOR | SWT.HORIZONTAL);
	        GridData data = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
	        line.setLayoutData(data);
			

			//ボタンの設定
	        Composite buttonGroup = new Composite(parent, SWT.NONE);
	        GridLayout buttonLayout = new GridLayout();
//	        buttonLayout.numColumns = 1;
	        buttonGroup.setLayout(buttonLayout);
	        GridData buttonGrid = new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING);
	        buttonGroup.setLayoutData(buttonGrid);
	        FileCreatorSampleModelerPlugin[] plugins = PluginManager.getInstance().getAttachPluginList();

			pluginMap = new HashMap<Integer, FileCreatorSampleModelerPlugin>();
			int cnt=0;
			for (FileCreatorSampleModelerPlugin plugin:plugins){
				
				if (plugin.canExecute()) {
					if (plugin.getPluginType() == PluginType.SAMPLE_MODELER) {
						
						Button btn2 = new Button(buttonGroup, SWT.PUSH);
						btn2.setText(cnt + ":" + plugin.getNameJp());
						pluginMap.put(Integer.valueOf(cnt), plugin);
						cnt++;
						// ボタンが押されたときの動作
						btn2.addSelectionListener(new SelectionListener() {
							  public void widgetDefaultSelected(SelectionEvent e){
							    System.out.println(e.text + "widgetDefaultSelected");
							  }
							  public void widgetSelected(SelectionEvent e){
								String[] str = ((Button)e.widget).getText().split(":");
								FileCreatorSampleModelerPlugin pluginName =  pluginMap.get(Integer.parseInt(str[0]));
								try {
									IWorkbench workbench = PlatformUI.getWorkbench();
									IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
									IWorkbenchPage workBenchPage = window.getActivePage();
									// IDを指定してビューを開く
									ParameterInputView viewPart = (ParameterInputView) workBenchPage.showView("jp.oarts.pirka.ioptool.views.ParameterInputView");
									viewPart.init(pluginName);
						            viewPart.project = getProject();
						            viewPart.setPreViewPartName(thisViewPartName);
						            viewPart.setFocus();
									
									// このビューを閉じる
									IViewReference ref = workBenchPage.findViewReference(thisViewPartName);
									workBenchPage.hideView(ref);
	//							    System.out.println(((Button)e.widget).getText() + " widgetSelected");
								} catch (PartInitException ex) {
									ex.printStackTrace();
								}
							  }	
						});
					}
				}				

			}



			//選択しているプロジェクト名を設定
	        Composite projectNameGroup = new Composite(parent, SWT.NONE);
	        GridLayout projectNamelayout = new GridLayout();
	        projectNamelayout.numColumns = 2;
	        projectNameGroup.setLayout(projectNamelayout);
			GridData projectNameGrid = new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING);
			Label projectNameLabel = new Label(projectNameGroup, SWT.NULL);
			projectNameLabel.setText("プロジェクト名：");
			Label projectName = new Label(projectNameGroup, SWT.NULL);
			projectName.setText(getInterfaceProject().getNameJp() + " (" + getInterfaceProject().getName() + ")");
			projectName.setLayoutData(projectNameGrid);
			
	
	        parent.layout();

		}
	}


	/**
	 * メッセージダイアログを表示
	 * @param message
	 */
	private void showMessage(String message) {
		IopDialog dialog = new IopDialog(getParent().getShell());
		dialog.message = message;
		dialog.open();
	}

	
	/**
	 * Passing the focus request to the viewer's control.
	 */
	public void setFocus() {
		System.out.println("SampleListView : " + "setFocus");	//TODO
		getItems();
		createPartControl(getParent());
		getParent().setFocus();
	}


	
	private void getItems() {

		interfaceList = new ArrayList<String[]>();
		
		
		//
		if (getProject()!=null) {

			try {
				setInterfaceProject(CurrentInterfaceProject.getCurrent(getProject()));
				DecimalFormat fmt = new DecimalFormat("0000");
				InterfaceData ifd;
				InterfaceDataManager idm = getInterfaceProject().getInterfaceDataManager();
				Integer[] interfaces = idm.getInterfaceDataIdList();
				for (Integer interfaceNo:interfaces){
					String[] lineData = new String[2];
						ifd = idm.getInterfaceData(interfaceNo);
						lineData[0] = Integer.toString(ifd.getDataId());
						lineData[1] = ifd.getName() + " (" + fmt.format(ifd.getDataId()) + ")";
						
					interfaceList.add(lineData);
				}
			} catch (ConfigFileNotExistsException e1) {
				showMessage(e1.getMessage());

			} catch (InterfaceException e) {
				e.printStackTrace();
			}
			

		} else {
			//System.out.println("プロジェクト未選択");
		}
		
	}



}  //  @jve:decl-index=0:visual-constraint="10,10,650,200" 