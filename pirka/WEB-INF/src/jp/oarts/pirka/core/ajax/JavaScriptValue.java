package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

/**
 * JavaScriptのvalue属性への設定 window.document.getElementById(id).value = XXXXX;
 * 
 * @author ito
 * 
 */

public class JavaScriptValue extends JavaScriptElementById implements Serializable {

	/**
	 * コンストラクタ<BR>
	 * パラメータで指定された固定的な文字列を格納するときに使用する
	 * 
	 * @param id
	 *            格納対象のタグID
	 * @param value
	 *            格納する文字列
	 */
	public JavaScriptValue(String id, String value) {
		super(id, "value", value);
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
	public JavaScriptValue(String id, ResponseName name) {
		super(id, "value", name);
	}

}
