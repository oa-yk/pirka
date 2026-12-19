package jp.oarts.pirka.ioptool.views;


import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import jp.oarts.pirka.iop.tool.core.business.InterfaceData;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDataManager;
import jp.oarts.pirka.iop.tool.core.business.InterfaceDesignerPlugin;
import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.PluginManager;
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
 * @author oa Furukawa
 * @version $Revision: 1.9 $ $Date: 2010/06/11 08:44:42 $ @
 */

public class InterfaceListView extends IopToolCommonView {

	private String thisViewPartName = "jp.oarts.pirka.ioptool.views.InterfaceListView" ;

	/**
	 * The ID of the view as specified by the extension.
	 */
	public static final String ID = "jp.oarts.pirka.ioptool.views.InterfaceListView";

	private TableViewer viewer;
	private Action doubleClickAction;  //  @jve:decl-index=0:

	// インターフェースデザイナプラグインのマップ
	HashMap<Integer,InterfaceDesignerPlugin> pluginMap;
	
	// インターフェース一覧テーブルの設定
    private final ColumnPixelData[] INTERFACE_COLUMN_LAYOUTS = {
    	    new ColumnPixelData(100), new ColumnPixelData(200), new ColumnPixelData(200)};
   	private final IField[] INTERFACE_FIELDS = { 
   			new ListField(null,"インターフェースID"),
   			new ListField(null,"インターフェース名"),
   			new ListField(null,"コメント")}; 
   	private List<String[]> interfaceList;  //  @jve:decl-index=0:

	
	/**
	 * The constructor.
	 */
	public InterfaceListView() {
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
			title.setText("定義済みインターフェース一覧");
			GridData titleGrid = new GridData(GridData.HORIZONTAL_ALIGN_BEGINNING);
			title.setLayoutData(titleGrid);
			
			//2行目：ライン
			Label line = new Label(parent, SWT.SEPARATOR | SWT.HORIZONTAL);
	        GridData data = new GridData(GridData.HORIZONTAL_ALIGN_FILL);
	        line.setLayoutData(data);
			

			//ボタンの設定
	        Composite buttonGroup = new Composite(parent, SWT.NONE);
	        GridLayout buttonLayout = new GridLayout();
	        buttonLayout.numColumns = 10;
	        buttonGroup.setLayout(buttonLayout);
			GridData buttonGrid = new GridData(
					GridData.HORIZONTAL_ALIGN_END);
			buttonGroup.setLayoutData(buttonGrid);

			Button btn1 = new Button(buttonGroup, SWT.PUSH);
			btn1.setText("インターフェース新規作成");
//			btn1.setLayoutData(buttonGrid);
			// インターフェース新規作成ボタンが押されたときの動作
			btn1.addSelectionListener(new SelectionListener() {
				  public void widgetDefaultSelected(SelectionEvent e){
				  }
				 
				  public void widgetSelected(SelectionEvent e){
						openNextView("jp.oarts.pirka.ioptool.views.EditInterfaceNameView",thisViewPartName,thisViewPartName);
				  }
				});

			InterfaceDesignerPlugin[] plugins = PluginManager.getInstance().getInterfaceDesignerPluginList();

			pluginMap = new HashMap<Integer, InterfaceDesignerPlugin>();
			int cnt=0;
			for (InterfaceDesignerPlugin plugin:plugins){
				
				Button btn2 = new Button(buttonGroup, SWT.PUSH);
				btn2.setText(cnt + ":" + plugin.getNameJp());
				pluginMap.put(Integer.valueOf(cnt), plugin);
				cnt++;
				// ボタンが押されたときの動作
				btn2.addSelectionListener(new SelectionListener() {
					  public void widgetDefaultSelected(SelectionEvent e){
					  }
					  public void widgetSelected(SelectionEvent e){
						String[] str = ((Button)e.widget).getText().split(":");
						InterfaceDesignerPlugin pluginName =  pluginMap.get(Integer.parseInt(str[0]));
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
						} catch (PartInitException ex) {
							ex.printStackTrace();
						}
					  }
					});
			}

			for (int i=cnt+1;i<8;i++){
				Label filler = new Label(parent, SWT.NULL);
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
			
			//iopConfig.xmlに設定されているインターフェースの一覧表示部設定
			Group interfaceListGroup = new Group(parent, SWT.NONE);
	        GridLayout interfaceListLayout = new GridLayout();
	        interfaceListGroup.setLayout(interfaceListLayout);
	        initTable(INTERFACE_COLUMN_LAYOUTS, INTERFACE_FIELDS ,true, interfaceListGroup, interfaceList);


	        parent.layout();
	        makeActions();
	        hookDoubleClickAction();
			
		}
	}



	private void makeActions() {
		doubleClickAction = new Action() {
			public void run() {
			}
		};
	}

	private void hookDoubleClickAction() {
		viewer.addDoubleClickListener(new IDoubleClickListener() {
			public void doubleClick(DoubleClickEvent event) {
				doubleClickAction.run();
				// 一覧で選択された行の値を取得する
				IStructuredSelection sel = (IStructuredSelection)event.getSelection();
				Object [] objs = sel.toArray();
				if (objs.length != 1) {
					showMessage("複数行が選択されました。");
				} else {
					int interfaceDataId = 0;
					for (int i=0;i<objs.length;i++){
						String[] obj = (String[])objs[i];
						interfaceDataId = Integer.parseInt(obj[0]);
					}
			        try {
			            IWorkbench workbench = PlatformUI.getWorkbench();
			            IWorkbenchWindow window =
			            workbench.getActiveWorkbenchWindow();
			            IWorkbenchPage workBenchPage = window.getActivePage();
			            // IDを指定してビューを開く
			            InterfaceView viewPart = (InterfaceView)
			            	workBenchPage.showView("jp.oarts.pirka.ioptool.views.InterfaceView");
			            viewPart.setProject(getProject());
			            viewPart.setPreViewPartName(thisViewPartName);
			            viewPart.setUpdateInterfaceDataId(interfaceDataId);
			            viewPart.setFocus();

			            // このビューを閉じる
						IViewReference ref = workBenchPage
								.findViewReference(thisViewPartName);
						workBenchPage.hideView(ref);
			        
			        } catch (PartInitException ex) {
			            ex.printStackTrace();
			        }
				}
			}
		});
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
		System.out.println("InterfaceListView : " + "setFocus");	//TODO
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
					String[] lineData = new String[3];
						ifd = idm.getInterfaceData(interfaceNo);
						lineData[0] = Integer.toString(ifd.getDataId());
						lineData[1] = ifd.getName() + " (" + fmt.format(ifd.getDataId()) + ")";
						lineData[2] = ifd.getComment();
						
					interfaceList.add(lineData);
				}
			} catch (ConfigFileNotExistsException e1) {
				showMessage(e1.getMessage());

			} catch (InterfaceException e) {
				e.printStackTrace();
			}
			

		} else {
		}
		
	}


	/**
	 * テーブルの初期化
	 * @param ColumnPixelData[]	カラムサイズの配列
	 * @param IField[]			カラムの型、名称などの配列
	 * @param boolean			テーブルの一覧を表示する場合はtrue,表示しないときはfalse
	 * @param Group				テーブルを配置する親Group
	 * @param List				テーブルに表示するデータ配列
	 */
	private void initTable(ColumnPixelData[] column,
			IField[] fields,boolean headerVisible, Group group, List data) {
		
        GridLayout gridLayout = new GridLayout();
        gridLayout.numColumns = 1;
        GridData gridData = new GridData(GridData.FILL_BOTH);
        gridData.grabExcessHorizontalSpace = true;
        group.setLayoutData(gridData);
        group.setLayout(gridLayout);

        viewer = new TableViewer(group, SWT.FULL_SELECTION | SWT.BORDER
                | SWT.H_SCROLL | SWT.V_SCROLL | SWT.MULTI );
        
       // 表示内容の設定
        viewer.setContentProvider(new TableContentProvider());
        viewer.setInput(data);

        // 表示項目の設定
        TableLayout layout = new TableLayout();
        

	    ColumnLayoutData[] columnLayouts = getColumnLayouts(column);

	    for (int i = 0; i < columnLayouts.length; i++) {
	        layout.addColumnData(columnLayouts[i]);
	        TableColumn tc = new TableColumn(viewer.getTable(), SWT.NONE, i);
	        tc.setText(fields[i].getColumnHeaderText());
	        tc.setImage(fields[i].getColumnHeaderImage());
	    }
	    viewer.getTable().setLayout(layout);
	    viewer.getTable().setLayoutData(gridData);
	    viewer.getTable().setHeaderVisible(headerVisible); //ヘッダを表示する 
	    viewer.getTable().setLinesVisible(true);  //ラインを表示する

	    viewer.setLabelProvider(new TableLabelProvider());
	}

	private ColumnLayoutData[] getColumnLayouts(ColumnPixelData[] column) {
		  return column;
		}

	/**
	 * テーブルコンテンツプロバイダー
	 * @author oa
	 *
	 */
	class TableContentProvider implements IStructuredContentProvider{
        public Object[] getElements(Object inputElement) {
                java.util.List array = (java.util.List)inputElement;
                return array.toArray();
        }

        public void dispose() {
        }

        public void inputChanged(Viewer viewer, Object oldInput, Object newInput) {
        }       
	}
	
	
	/**
	 * テーブルラベルプロバイダー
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
			String[] data = (String[])element;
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


}  //  @jve:decl-index=0:visual-constraint="10,10,650,200" 