package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;

/**
 * JavaScriptの汎用値設定 window.document.getElementById(id).option = XXXXX;
 * 
 * @author ito
 * 
 */
public class JavaScriptElementById implements JavaScript, Serializable {

	/** ソース */
	private String source;

	/**
	 * コンストラクタ<BR>
	 * パラメータで指定された固定的な文字列を格納するときに使用する
	 * 
	 * @param id
	 *            格納対象のタグID
	 * @param optionName
	 *            格納対象の属性
	 * @param value
	 *            格納する文字列
	 */
	public JavaScriptElementById(String id, String optionName, String value) {
		source = "window.document.getElementById(\"" + HtmlTools.javaScriptString(id) + "\")." + HtmlTools.javaScriptString(optionName) + "=\"" + value + "\";";
	}

	/**
	 * コンストラクタ<BR>
	 * レスポンスで返されたデータを格納するときに使用する<BR>
	 * ただし、対象となるレスポンスデータが存在しないときは格納しない
	 * 
	 * 
	 * @param id
	 *            格納対象のタグID
	 * @param optionName
	 *            格納対象の属性
	 * @param name
	 *            レスポンスデータ名（項目名）
	 */
	public JavaScriptElementById(String id, String optionName, ResponseName name) {
		source = "if(" + ResponseName.RESPONSE_VAR_NAME + "." + HtmlTools.javaScriptString(name.getResponseName()) + "!=undefined){" + "window.document.getElementById(\""
				+ HtmlTools.javaScriptString(id) + "\")." + HtmlTools.javaScriptString(optionName) + "=" + ResponseName.RESPONSE_VAR_NAME + "." + HtmlTools.javaScriptString(name.getResponseName())
				+ "}";
	}

	public String getScript() {

		return source;
	}

}
