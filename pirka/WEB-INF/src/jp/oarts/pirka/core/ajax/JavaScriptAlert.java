package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;

/**
 * JavaScriptのアラート
 * 
 * @author ito
 * 
 */
public class JavaScriptAlert implements JavaScript, Serializable {

	/** アラートで表示するメッセージ */
	private String message;

	/**
	 * コンストラクタ<BR>
	 * パラメータで指定された固定的な文字列を表示するときに使用する
	 * 
	 * @param message
	 *            文字列
	 */
	public JavaScriptAlert(String message) {
		this.message = "\"" + HtmlTools.javaScriptString(message) + "\"";
	}

	/**
	 * コンストラクタ<BR>
	 * レスポンスで返されたデータを表示する
	 * 
	 * @param name
	 *            レスポンスデータ名（項目名）
	 */
	public JavaScriptAlert(ResponseName name) {
		this.message = ResponseName.RESPONSE_VAR_NAME + "." + HtmlTools.javaScriptString(name.getResponseName());
	}

	public String getScript() {

		return "alert(" + message + ");";
	}

}
