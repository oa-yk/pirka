package jp.oarts.pirka.ioptool.popup.actions;

import java.util.Iterator;

import jp.oarts.pirka.ioptool.views.FileCreatePluginMenuView;
import jp.oarts.pirka.ioptool.views.SampleListView;

import org.eclipse.core.resources.IProject;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.ui.IActionDelegate;
import org.eclipse.ui.IObjectActionDelegate;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

public class CreateFiles implements IObjectActionDelegate {

//	private Shell shell;
	private ISelection selection;

	
	/**
	 * Constructor for Action1.
	 */
	public CreateFiles() {
		super();
	}

	/**
	 * @see IObjectActionDelegate#setActivePart(IAction, IWorkbenchPart)
	 */
	public void setActivePart(IAction action, IWorkbenchPart targetPart) {
//		shell = targetPart.getSite().getShell();
	}

	/**
	 * iopインターフェースデザイナを開く
	 * @see IActionDelegate#run(IAction)
	 */
	public void run(IAction action) {
        try {
            IWorkbench workbench = PlatformUI.getWorkbench();
            IWorkbenchWindow window =
            workbench.getActiveWorkbenchWindow();
            IWorkbenchPage workBenchPage = window.getActivePage();
            // IDを指定してビューを開く
            FileCreatePluginMenuView viewPart = (FileCreatePluginMenuView)workBenchPage.showView("jp.oarts.pirka.ioptool.views.FileCreatePluginMenuView");
            
            //selectionをIStructuredselection型にキャストする。
            IStructuredSelection iss = (IStructuredSelection) selection;
            //イテレータを取得
            Iterator<?> iter = iss.iterator();
            while (iter.hasNext()) {
            	Object o = (Object) iter.next();
            	if (o instanceof IProject) {
            		viewPart.setProject((IProject) o);
            	}
            }

            
            viewPart.setFocus();
        } catch (PartInitException e) {
            e.printStackTrace();
        }
	}

	/**
	 * @see IActionDelegate#selectionChanged(IAction, ISelection)
	 */
	public void selectionChanged(IAction action, ISelection selection) {
		this.selection = selection;
	}

}
