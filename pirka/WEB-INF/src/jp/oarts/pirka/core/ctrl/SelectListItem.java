package jp.oarts.pirka.core.ctrl;

import java.io.Serializable;

public class SelectListItem  implements Serializable{

	/** 画面上に表示される値 */
	private String optionValue;

	/** サーバーに送信される値 */
	private String sendValue;

	// /** 選択されているか？ */
	// private boolean selected;

	// /**
	// * コンストラクタ
	// *
	// * @param optionValue 画面に表示する値
	// * @param sendValue サーバに送信する値
	// * @param selected 選択フラグ true=選択
	// */
	// public SelectListItem(String optionValue, String sendValue, boolean selected) {
	// this.optionValue=optionValue;
	// this.sendValue=sendValue;
	// // this.selected=selected;
	// }

	/**
	 * コンストラクタ
	 * 
	 * @param optionValue
	 *            画面に表示する値
	 * @param sendValue
	 *            サーバに送信する値
	 */
	public SelectListItem(String optionValue, String sendValue) {
		this.optionValue = optionValue;
		this.sendValue = sendValue;
	}

	/**
	 * @return optionValue を戻します。
	 */
	public String getOptionValue() {
		return optionValue;
	}

	/**
	 * @param optionValue
	 *            設定する optionValue。
	 */
	public void setOptionValue(String optionValue) {
		this.optionValue = optionValue;
	}

	// /**
	// * @return selected を戻します。
	// */
	// public boolean isSelected() {
	// return selected;
	// }
	//
	// /**
	// * @param selected
	// * 設定する selected。
	// */
	// public void setSelected(boolean selected) {
	// this.selected = selected;
	// }
	//
	/**
	 * @return sendValue を戻します。
	 */
	public String getSendValue() {
		return sendValue;
	}

	/**
	 * @param sendValue
	 *            設定する sendValue。
	 */
	public void setSendValue(String sendValue) {
		this.sendValue = sendValue;
	}

}
