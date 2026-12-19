package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

/**
 * JavaScriptのsrc属性への設定 window.document.getElementById(id).src = XXXXX;
 * 
 * @author ito
 * 
 */

public class JavaScriptSrc extends JavaScriptElementById implements Serializable {

	/**
	 * コンストラクタ<BR>
	 * パラメータで指定された固定的な文字列を格納するときに使用する
	 * 
	 * @param id
	 *            格納対象のタグID
	 * @param value
	 *            格納する文字列
	 */
	public JavaScriptSrc(String id, String value) {
		super(id, "src", value);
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
	public JavaScriptSrc(String id, ResponseName name) {
		super(id, "src", name);
	}

}
