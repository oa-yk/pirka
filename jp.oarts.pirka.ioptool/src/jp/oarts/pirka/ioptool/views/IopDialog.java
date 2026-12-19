package jp.oarts.pirka.ioptool.views;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

public class IopDialog extends Dialog {
	
	public String message;
	
	protected IopDialog(Shell parentShell) {
		super(parentShell);
		// TODO 自動生成されたコンストラクター・スタブ
	}
	protected Point getInitialSize() {
		return new Point(400, 300);
	}
	protected void configureShell(Shell newShell) {
		super.configureShell(newShell);
		newShell.setText("IOP-tool message");
	}
	protected Control createDialogArea(Composite parent) {
		Composite composite = (Composite)super.createDialogArea(parent);
		Text text = new Text(composite,
				SWT.MULTI | SWT.V_SCROLL | SWT.BORDER | SWT.WRAP);
		text.setLayoutData(new GridData(GridData.FILL_BOTH));
		text.setText(message);
		return composite;
	}

}
