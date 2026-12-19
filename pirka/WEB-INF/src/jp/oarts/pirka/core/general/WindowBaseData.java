package jp.oarts.pirka.core.general;

import java.io.Serializable;


public class WindowBaseData implements Serializable {

//	/** サーブレット名 */
//	private String servletName;

	/** シリアル番号 */
	private String serialNo;

	/** インスタンス番号 */
	private String instanceNo;

//	/** エントリーポイントクラス名 */
//	private String entryPointClassName;
//
//	/** エントリーポイントクラス毎の独自コントローラー制御マップ */
//	private Map<String, CtrlProcesser> ctrlProcesserMap;
//
//	/**
//	 * @return ctrlProcesserMap を戻します。
//	 */
//	public Map<String, CtrlProcesser> getCtrlProcesserMap() {
//		return ctrlProcesserMap;
//	}
//
//	/**
//	 * @param ctrlProcesserMap
//	 *            設定する ctrlProcesserMap。
//	 */
//	public void setCtrlProcesserMap(Map<String, CtrlProcesser> ctrlProcesserMap) {
//		this.ctrlProcesserMap = ctrlProcesserMap;
//	}

	/**
	 * @return serialNo を戻します。
	 */
	public String getSerialNo() {
		return serialNo;
	}

	/**
	 * @param serialNo
	 *            設定する serialNo。
	 */
	public void setSerialNo(String serialNo) {
		this.serialNo = serialNo;
	}

//	/**
//	 * @return servletName を戻します。
//	 */
//	public String getServletName() {
//		return servletName;
//	}
//
//	/**
//	 * @param servletName
//	 *            設定する servletName。
//	 */
//	public void setServletName(String servletName) {
//		this.servletName = servletName;
//	}

	/**
	 * @return instanceNo を戻します。
	 */
	public String getInstanceNo() {
		return instanceNo;
	}

	/**
	 * @param instanceNo
	 *            設定する instanceNo。
	 */
	public void setInstanceNo(String instanceNo) {
		this.instanceNo = instanceNo;
	}

//	/**
//	 * @return entryPointClassName を戻します。
//	 */
//	public String getEntryPointClassName() {
//		return entryPointClassName;
//	}
//
//	/**
//	 * @param entryPointClassName
//	 *            設定する entryPointClassName。
//	 */
//	public void setEntryPointClassName(String entryPointClassName) {
//		this.entryPointClassName = entryPointClassName;
//	}

}
