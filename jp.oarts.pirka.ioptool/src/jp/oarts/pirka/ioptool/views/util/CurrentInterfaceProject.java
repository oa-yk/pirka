package jp.oarts.pirka.ioptool.views.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import org.eclipse.core.resources.IProject;

import jp.oarts.pirka.iop.tool.core.business.InterfaceException;
import jp.oarts.pirka.iop.tool.core.business.InterfaceProject;
import jp.oarts.pirka.ioptool.Exception.ConfigFileNotExistsException;

public class CurrentInterfaceProject {

	private static final String CONFIG_FILE_NAME = "iopConfig.xml";
	
	/**
	 * パラメータのプロジェクトのiopConfigを読み込み、InterfaceProject を生成して返す
	 * @param project
	 * @return
	 */
	public static InterfaceProject getCurrent(IProject project)throws ConfigFileNotExistsException
	{
		InputStream is = null;
		ByteArrayOutputStream baos = null;

		File configFile = new File(getConfigFilePath(project));
		if (!configFile.exists()) {
			throw new ConfigFileNotExistsException("このプロジェクトには iopConfig.xml がありません。");
		}

		InterfaceProject interfaceProject = null;// = new InterfaceProject("","","");

		try {
			is = new FileInputStream(getConfigFilePath(project));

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
			return null;
		} finally {
			try {
				is.close();
			} catch (Exception e) {
				// 何もしない
			}
		}
		
		return interfaceProject;
	}
	/**
	 * iopConfig 更新処理
	 */
	public static void updateInterface(IProject project, InterfaceProject interfaceProject){

		interfaceProject.setChanged(true);
		// ファイル書き出し
		FileOutputStream fos = null;

		try {
			fos = new FileOutputStream(getConfigFilePath(project));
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
	}

	public static String getConfigFilePath(IProject project){
		String projectDir = project.getLocation().getDevice();
		for (int i=0;i<project.getLocation().segmentCount();i++){
			projectDir = projectDir + "/" + project.getLocation().segment(i);
		}
		return projectDir + "/" + CONFIG_FILE_NAME;
	}
}
