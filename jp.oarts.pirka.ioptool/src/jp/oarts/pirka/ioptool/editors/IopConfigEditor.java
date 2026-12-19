package jp.oarts.pirka.ioptool.editors;

import org.eclipse.ui.editors.text.TextEditor;

public class IopConfigEditor extends TextEditor {

	private ColorManager colorManager;

	public IopConfigEditor() {
		super();
		colorManager = new ColorManager();
		setSourceViewerConfiguration(new XMLConfiguration(colorManager));
		setDocumentProvider(new XMLDocumentProvider());
	}
	public void dispose() {
		colorManager.dispose();
		super.dispose();
	}

}
