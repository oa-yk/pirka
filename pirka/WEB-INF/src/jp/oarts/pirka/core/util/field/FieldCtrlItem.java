package jp.oarts.pirka.core.util.field;

import java.io.Serializable;

import jp.oarts.pirka.core.general.HtmlCtrlParts;

public class FieldCtrlItem  implements Serializable{

	/** 初期値 */
	private Object initValue;

	/** コントローラー */
	private HtmlCtrlParts ctrl;

	/** ループ階層（ルート=0） */
	private int loopDeepLevel;

	/**
	 * コンストラクタ
	 * 
	 * @param initValue
	 *            値
	 * @param ctrl
	 *            コントローラー
	 * @param loopDeepLevel
	 *            ループ階層（ルート=0）
	 */
	public FieldCtrlItem(Object initValue, HtmlCtrlParts ctrl, int loopDeepLevel) {
		this.initValue = initValue;
		this.ctrl = ctrl;
		this.loopDeepLevel = loopDeepLevel;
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
	 * @return initValue を戻します。
	 */
	public Object getInitValue() {
		return initValue;
	}

	/**
	 * @param initValue 設定する initValue。
	 */
	public void setInitValue(Object initValue) {
		this.initValue = initValue;
	}

}
