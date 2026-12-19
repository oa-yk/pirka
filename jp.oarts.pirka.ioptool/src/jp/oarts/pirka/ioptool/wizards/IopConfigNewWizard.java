package jp.oarts.pirka.ioptool.wizards;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.TransformerFactoryConfigurationError;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.IWorkspaceRoot;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Path;
import org.eclipse.core.runtime.Status;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.operation.IRunnableWithProgress;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.ui.INewWizard;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchWizard;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.ide.IDE;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Text;

/**
 * iopConfig.xmlを作成するクラス
 */

public class IopConfigNewWizard extends Wizard implements INewWizard {
	private IopConfigNewWizardPage page;
	private ISelection selection;

	/**
	 * Constructor for IopConfigNewWizard.
	 */
	public IopConfigNewWizard() {
		super();
		setNeedsProgressMonitor(true);
	}
	
	/**
	 * Adding the page to the wizard.
	 */

	public void addPages() {
		page = new IopConfigNewWizardPage(selection);
		addPage(page);
	}

	/**
	 * This method is called when 'Finish' button is pressed in
	 * the wizard. We will create an operation and run it
	 * using wizard as execution context.
	 */
	public boolean performFinish() {
		final String containerName = page.getContainerName();
		final String fileName = page.getFileName();
		IRunnableWithProgress op = new IRunnableWithProgress() {
			public void run(IProgressMonitor monitor) throws InvocationTargetException {
				try {
					doFinish(containerName, fileName, monitor);
				} catch (CoreException e) {
					throw new InvocationTargetException(e);
				} finally {
					monitor.done();
				}
			}
		};
		try {
			getContainer().run(true, false, op);
		} catch (InterruptedException e) {
			return false;
		} catch (InvocationTargetException e) {
			Throwable realException = e.getTargetException();
			MessageDialog.openError(getShell(), "Error", realException.getMessage());
			return false;
		}
		return true;
	}
	
	/**
	 * The worker method. It will find the container, create the
	 * file if missing or just replace its contents, and open
	 * the editor on the newly created file.
	 */

	private void doFinish(
		String containerName,
		String fileName,
		IProgressMonitor monitor)
		throws CoreException {
		// create a sample file
		monitor.beginTask("Creating " + fileName, 2);
		IWorkspaceRoot root = ResourcesPlugin.getWorkspace().getRoot();
		IResource resource = root.findMember(new Path(containerName));
		if (!resource.exists() || !(resource instanceof IContainer)) {
			throwCoreException("Container \"" + containerName + "\" does not exist.");
		}
		IContainer container = (IContainer) resource;
		final IFile file = container.getFile(new Path(fileName));
		try {
			InputStream stream = openContentStream(resource.getName());
			if (file.exists()) {
				file.setContents(stream, true, true, monitor);
			} else {
				file.create(stream, true, monitor);
			}
			stream.close();
		} catch (IOException e) {
		}
		monitor.worked(1);
		monitor.setTaskName("Opening file for editing...");
		getShell().getDisplay().asyncExec(new Runnable() {
			public void run() {
				IWorkbenchPage page =
					PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
				try {
					IDE.openEditor(page, file, true);
				} catch (PartInitException e) {
				}
			}
		});
		monitor.worked(1);
	}
	
	/**
	 * iopConfig.xml の初期データを作成する
	 * We will initialize file contents with a sample text.
	 */

	private InputStream openContentStream(String projectName) {
		String contents = "";
		Document document;
		try {
			document = DocumentBuilderFactory.newInstance()
			.newDocumentBuilder()
			.newDocument();

			Element elementProject = document.createElement("InterfaceProject");

			Element elementName = document.createElement("name");
			Text txtName = document.createTextNode(projectName);
			elementName.appendChild(txtName);
			elementProject.appendChild(elementName);

			Element elementNameJP = document.createElement("nameJp");
			Text txtNameJP = document.createTextNode(projectName);
			elementNameJP.appendChild(txtNameJP);
			elementProject.appendChild(elementNameJP);

			Element elemenComment = document.createElement("comment");
			Text txtComment = document.createTextNode("IOP-tool project");
			elemenComment.appendChild(txtComment);
			elementProject.appendChild(elemenComment);

			Element elementInterfaceDataManager = document.createElement("InterfaceDataManager");

			Element elemenMaxId = document.createElement("maxId");
			Text txtMaxId = document.createTextNode("0");
			elemenMaxId.appendChild(txtMaxId);
			elementInterfaceDataManager.appendChild(elemenMaxId);

			Element elemenDataMap = document.createElement("dataMap");
			Text txtDataMap = document.createTextNode("");
			elemenDataMap.appendChild(txtDataMap);
			elementInterfaceDataManager.appendChild(elemenDataMap);

			elementProject.appendChild(elementInterfaceDataManager);

			Element elementParameterDataManager = document.createElement("parameterDataManager");

			Element elemenParameterMap = document.createElement("parameterMap");
			Text txtParameterMap = document.createTextNode("");
			elemenParameterMap.appendChild(txtParameterMap);
			elementParameterDataManager.appendChild(elemenParameterMap);

			elementProject.appendChild(elementParameterDataManager);

			document.appendChild(elementProject);


		    TransformerFactory tf = TransformerFactory.newInstance();
			//インデントの文字数
		    tf.setAttribute("indent-number", "2");

		    Transformer transformer = tf.newTransformer();
			//インデントを行う
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.setOutputProperty(OutputKeys.METHOD, "xml");

			StringWriter writer = new StringWriter();
			transformer.transform(new DOMSource(document),
			new StreamResult(writer));
			contents = writer.toString();


		} catch (ParserConfigurationException e) {
			e.printStackTrace();
		} catch (TransformerConfigurationException e) {
			e.printStackTrace();
		} catch (TransformerFactoryConfigurationError e) {
			e.printStackTrace();
		} catch (TransformerException e) {
			e.printStackTrace();
		}

		return new ByteArrayInputStream(contents.getBytes());
	}

	private void throwCoreException(String message) throws CoreException {
		IStatus status =
			new Status(IStatus.ERROR, "jp.oarts.pirka.ioptool", IStatus.OK, message, null);
		throw new CoreException(status);
	}

	/**
	 * We will accept the selection in the workbench to see if
	 * we can initialize from it.
	 * @see IWorkbenchWizard#init(IWorkbench, IStructuredSelection)
	 */
	public void init(IWorkbench workbench, IStructuredSelection selection) {
		this.selection = selection;
	}
}