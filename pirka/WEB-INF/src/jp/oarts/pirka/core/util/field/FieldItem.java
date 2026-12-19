package jp.oarts.pirka.core.util.field;

import java.io.Serializable;

import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.util.format.FieldFormat;

public class FieldItem  implements Serializable{

	// /** 単独フラグ */
	// private boolean soleFlag;

	/** 値 */
	private Object value;

	/** チェック値（ラジオボタン） */
	private boolean checked;

	/** アップロードファイル番号 */
	private long fileNo;

	/** コントローラー */
	private HtmlCtrlParts ctrl;

	/** フォーマット */
	private FieldFormat format;

	/** ループ階層（ルート=0） */
	private int loopDeepLevel;

	/** エラーフラグ */
	private boolean errorFlag;

	/**
	 * コンストラクタ
	 * 
	 * @param value
	 *            値
	 * @param checked
	 *            ラジオボタン等のチェック値
	 * @param fileNo
	 *            アップロード時のファイル番号
	 * @param ctrl
	 *            コントローラー
	 * @param format
	 *            フォーマット
	 * @param loopDeepLevel
	 *            ループ階層（ルート=0）
	 */
	public FieldItem(Object value, boolean checked, long fileNo, HtmlCtrlParts ctrl, FieldFormat format, int loopDeepLevel) {
		this(value, checked, fileNo, ctrl, format, loopDeepLevel, false);
	}

	/**
	 * コンストラクタ
	 * 
	 * @param value
	 *            値
	 * @param checked
	 *            ラジオボタン等のチェック値
	 * @param fileNo
	 *            アップロード時のファイル番号
	 * @param ctrl
	 *            コントローラー
	 * @param format
	 *            フォーマット
	 * @param loopDeepLevel
	 *            ループ階層（ルート=0）
	 * @param errorFlag
	 *            エラーフラグ
	 */
	public FieldItem(Object value, boolean checked, long fileNo, HtmlCtrlParts ctrl, FieldFormat format, int loopDeepLevel, boolean errorFlag) {
		this.value = value;
		this.checked = checked;
		this.fileNo = fileNo;
		this.ctrl = ctrl;
		this.format = format;
		this.loopDeepLevel = loopDeepLevel;
		this.errorFlag = errorFlag;
	}

	/**
	 * クローン
	 */
	public Object clone() {
		return (Object) new FieldItem(value, checked, fileNo, (HtmlCtrlParts) ctrl.clone(), format, loopDeepLevel, errorFlag);

	}

	/**
	 * @return ctrl を戻します。
	 */
	public HtmlCtrlParts getCtrl() {
		return ctrl;
	}

	/**
	 * @param ctrl
	 *            設定する ctrl。
	 */
	public void setCtrl(HtmlCtrlParts ctrl) {
		this.ctrl = ctrl;
	}

	/**
	 * @return format を戻します。
	 */
	public FieldFormat getFormat() {
		return format;
	}

	/**
	 * @param format
	 *            設定する format。
	 */
	public void setFormat(FieldFormat format) {
		this.format = format;
	}

	/**
	 * @return value を戻します。
	 */
	public Object getValue() {
		return value;
	}

	/**
	 * @param value
	 *            設定する value。
	 */
	public void setValue(Object value) {
		this.value = value;
	}

	/**
	 * @return loopDeepLevel を戻します。
	 */
	public int getLoopDeepLevel() {
		return loopDeepLevel;
	}

	/**
	 * @param loopDeepLevel
	 *            設定する loopDeepLevel。
	 */
	public void setLoopDeepLevel(int loopDeepLevel) {
		this.loopDeepLevel = loopDeepLevel;
	}

	/**
	 * @return checked を戻します。
	 */
	public boolean isChecked() {
		return checked;
	}

	/**
	 * @param checked
	 *            設定する checked。
	 */
	public void setChecked(boolean checked) {
		this.checked = checked;
	}

	/**
	 * @return errorFlag を戻します。
	 */
	public boolean isErrorFlag() {
		return errorFlag;
	}

	/**
	 * @param errorFlag
	 *            設定する errorFlag。
	 */
	public void setErrorFlag(boolean errorFlag) {
		this.errorFlag = errorFlag;
	}

	/**
	 * @return fileNo を戻します。
	 */
	public long getFileNo() {
		return fileNo;
	}

	/**
	 * @param fileNo
	 *            設定する fileNo。
	 */
	public void setFileNo(long fileNo) {
		this.fileNo = fileNo;
	}

}
