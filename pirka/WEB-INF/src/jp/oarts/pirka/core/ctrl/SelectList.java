package jp.oarts.pirka.core.ctrl;

import java.io.Serializable;
import java.util.LinkedList;

/**
 * セレクトのオプションリスト
 * 
 * @author ito
 * 
 */
public class SelectList implements Serializable {

	/** 一覧リスト */
	private LinkedList<SelectListItem> itemList;

	/**
	 * コンストラクタ
	 */
	public SelectList() {
		itemList = new LinkedList<SelectListItem>();
	}

	/**
	 * このオブジェクトのクローンを返します。
	 * 
	 * @return クローンオブジェクト
	 */
	public Object clone() {
		SelectList newList = new SelectList();

		for (int i = 0; i < itemList.size(); i++) {
			newList.add(getOptionValue(i), getSendValue(i));
		}

		return newList;
	}

	/**
	 * 全一覧をクリアします。
	 */
	public void clear() {
		itemList.clear();
	}

	/**
	 * 現在可能されている一覧数を取得します。
	 * 
	 * @return 一覧数
	 */
	public int size() {
		return itemList.size();
	}

	/**
	 * オプション値（WEB画面に表示される値）を取得します。
	 * 
	 * @param index
	 *            取得を行うインデックス（0～size()-1）
	 * @return オプション値
	 */
	public String getOptionValue(int index) {
		return itemList.get(index).getOptionValue();
	}

	/**
	 * 送信値を取得します。
	 * 
	 * @param index
	 *            取得を行うインデックス（0～size()-1）
	 * @return 送信値
	 */
	public String getSendValue(int index) {
		return itemList.get(index).getSendValue();
	}

	/**
	 * 一覧への追加します。
	 * 
	 * @param optionValue
	 *            オプション値と送信値
	 */
	public void add(String optionValue) {
		itemList.add(new SelectListItem(optionValue, optionValue));
	}

	/**
	 * 一覧への追加します。
	 * 
	 * @param optionValue
	 *            オプション値
	 * @param sendValue
	 *            送信値
	 */
	public void add(String optionValue, String sendValue) {
		itemList.add(new SelectListItem(optionValue, sendValue));
	}

	/**
	 * 一覧からの削除します。
	 * 
	 * @param index
	 *            削除を行うインデックス（0～size()-1）
	 */
	public void remove(int index) {
		itemList.remove(index);
	}

}
