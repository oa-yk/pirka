package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

/**
 * JavaScriptのinnerText属性への設定 window.document.getElementById(id).innerText = XXXXX;
 * 
 * @author ito
 * 
 */

public class JavaScriptInnerText extends JavaScriptElementById implements Serializable {

	/**
	 * コンストラクタ<BR>
	 * パラメータで指定された固定的な文字列を格納するときに使用する
	 * 
	 * @param id
	 *            格納対象のタグID
	 * @param value
	 *            格納する文字列
	 */
	public JavaScriptInnerText(String id, String value) {
		super(id, "innerText", value);
	}

	/**
	 * コンストラクタ<BR>
	 * レスポンスで返されたデータを格納するときに使用する
	 * 
	 * @param id
	 *            格納対象のタグID
	 * @param name
	 *            レスポンスデータ名（項目名）
	 */
	public JavaScriptInnerText(String id, ResponseName name) {
		super(id, "innerText", name);
	}

}
