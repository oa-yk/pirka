package jp.oarts.pirka.core.ajax;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;

/**
 * Ajax用のスクリプトを呼び出すときのサーバーに送信されるデータ
 * 
 */
public class RequestData {

	/** 名前 */
	protected String name;

	/** 値 */
	protected String value;

	/**
	 * コンストラクタ
	 */
	public RequestData(String name, String string) {
		this.name = name;
		this.value = "'" + HtmlTools.javaScriptString(string) + "'";
	}

	/**
	 * コンストラクタ
	 */
	public RequestData(String name, IdName idName) {
		this.name = name;
		this.value = "window.document.getElementById('" + HtmlTools.javaScriptString(idName.getIdName()) + "').value";
	}

	/**
	 * コンストラクタ
	 */
	public RequestData(String name) {
		this.name = name;
		this.value = "this.value";
	}

	/**
	 * ソースを取得する
	 * 
	 * @return ソース
	 */
	public String getSource() {
		return "'" + name + "'" + " : " + value;
	}
}
