package jp.oarts.pirka.ioptool.views;

import jp.oarts.pirka.iop.tool.core.business.InterfaceProject;

import org.eclipse.core.resources.IProject;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.IViewReference;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;

public abstract class IopToolCommonView extends ViewPart {

	private Composite parent;
	private IProject project; // Eclipse の プロジェクト
	private InterfaceProject interfaceProject;
	
	private String preViewPartName;  //  @jve:decl-index=0:
	private int updateInterfaceDataId;	// 更新するインターフェースのID(更新モードのときに、呼び出し元で設定)

	@Override
	public void createPartControl(Composite parent) {
		// TODO 自動生成されたメソッド・スタブ

	}

	@Override
	public void setFocus() {
		// TODO 自動生成されたメソッド・スタブ

	}

	/**
	 * @return parent
	 */
	public Composite getParent() {
		return parent;
	}

	/**
	 * @param parent セットする parent
	 */
	public void setParent(Composite parent) {
		this.parent = parent;
	}

	/**
	 * @return project
	 */
	public IProject getProject() {
		return project;
	}

	/**
	 * @param project セットする project
	 */
	public void setProject(IProject project) {
		this.project = project;
	}

	/**
	 * @return interfaceProject
	 */
	public InterfaceProject getInterfaceProject() {
		return interfaceProject;
	}

	/**
	 * @param interfaceProject セットする interfaceProject
	 */
	public void setInterfaceProject(InterfaceProject interfaceProject) {
		this.interfaceProject = interfaceProject;
	}

	/**
	 * @return preViewPartName
	 */
	public String getPreViewPartName() {
		return preViewPartName;
	}

	/**
	 * @param preViewPartName セットする preViewPartName
	 */
	public void setPreViewPartName(String preViewPartName) {
		this.preViewPartName = preViewPartName;
	}

	/**
	 * @return updateInterfaceDataId
	 */
	public int getUpdateInterfaceDataId() {
		return updateInterfaceDataId;
	}

	/**
	 * @param updateInterfaceDataId セットする updateInterfaceDataId
	 */
	public void setUpdateInterfaceDataId(int updateInterfaceDataId) {
		this.updateInterfaceDataId = updateInterfaceDataId;
	}

	/**
	 * 次画面を開き、自画面を閉じる
	 * @param nextView	次画面のヴューID
	 * @param thisView	自画面ヴューID
	 * @param returnView	次画面の戻りヴューID
	 * 
	 */
	public void openNextView(String nextView, String thisView, String returnView){
		try {
			IWorkbench workbench = PlatformUI.getWorkbench();
			IWorkbenchWindow window = workbench
					.getActiveWorkbenchWindow();
			IWorkbenchPage workBenchPage = window.getActivePage();
			// IDを指定してビューを開く
			IopToolCommonView viewPart = (IopToolCommonView) workBenchPage
					.showView(nextView);
			viewPart.setProject(getProject());
			viewPart.setInterfaceProject(getInterfaceProject());
			viewPart
					.setUpdateInterfaceDataId(getUpdateInterfaceDataId());
			viewPart.setPreViewPartName(returnView);
			viewPart.setFocus();

			// このビューを閉じる
			IViewReference ref = workBenchPage
					.findViewReference(thisView);
			workBenchPage.hideView(ref);
		} catch (PartInitException ex) {
			ex.printStackTrace();
		}

	}

}
