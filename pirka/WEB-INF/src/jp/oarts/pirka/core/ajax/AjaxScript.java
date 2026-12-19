package jp.oarts.pirka.core.ajax;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;


/**
 * Ajaxスクリプト
 */
public abstract class AjaxScript implements Serializable {

	/** 呼び出し前に実行するJavaScriptリスト */
	private List<JavaScript> preScriptList = new LinkedList<JavaScript>();

	/** 呼び出し後に実行するJavaScriptリスト */
	private List<JavaScript> resScriptList = new LinkedList<JavaScript>();

	/** 呼び出しエラー時に実行するJavaScriptリスト */
	private List<JavaScript> errScriptList = new LinkedList<JavaScript>();

	/**
	 * Ajaxからの呼び出し処理開始
	 * 
	 * @param param
	 *            パラメータ
	 * @return リターンデータマップ（キー：項目名、データ：値）
	 */
	public abstract ResponseData run(Map<String, String[]> param);


	/**
	 * Ajax呼び出し前に実行するJavascriptを取得する
	 * 
	 * @return Javascriptソース
	 */
	public String getPreScript() {
		StringBuilder sb = new StringBuilder();
		for (JavaScript javaScript : preScriptList) {
			sb.append(javaScript.getScript());
			sb.append("\n");
		}
		return sb.toString();
	}

	/**
	 * Ajax呼び出し前に実行するJavascriptを全て削除する
	 */
	public void clearPreScript() {
		preScriptList.clear();
	}

	/**
	 * Ajax呼び出し前に実行するJavascriptソースに新たな行を追加する
	 * 
	 * @param javaScripts
	 *            JavaScriptオブジェクト
	 */
	public void addPreScript(JavaScript... javaScripts) {
		for (JavaScript javaScript : javaScripts) {
			preScriptList.add(javaScript);
		}
	}

	/**
	 * Ajax呼び出してレスポンスを受け取った後に実行するJavascriptを取得する
	 * 
	 * @return Javascriptソース
	 */
	public String getResScript() {
		StringBuilder sb = new StringBuilder();
		for (JavaScript javaScript : resScriptList) {
			sb.append(javaScript.getScript());
			sb.append("\n");
		}
		return sb.toString();
	}

	/**
	 * Ajax呼び出してレスポンスを受け取った後に実行するJavascriptを全て削除する
	 */
	public void clearResScript() {
		resScriptList.clear();
	}

	/**
	 * Ajax呼び出してレスポンスを受け取った後に実行するJavascriptソースに新たな行を追加する
	 * 
	 * @param javaScripts
	 *            JavaScriptオブジェクト
	 */
	public void addResScript(JavaScript... javaScripts) {
		for (JavaScript javaScript : javaScripts) {
			resScriptList.add(javaScript);
		}
	}

	/**
	 * Ajax呼び出しがエラーとなったときに実行するJavascriptを取得する
	 * 
	 * @return Javascriptソース
	 */
	public String getErrScript() {
		StringBuilder sb = new StringBuilder();
		for (JavaScript javaScript : errScriptList) {
			sb.append(javaScript.getScript());
			sb.append("\n");
		}
		return sb.toString();
	}

	/**
	 * Ajax呼び出しがエラーとなったときに実行するJavascriptを全て削除する
	 */
	public void clearErrScript() {
		errScriptList.clear();
	}

	/**
	 * Ajax呼び出しがエラーとなったときに実行するJavascriptソースに新たな行を追加する
	 * 
	 * @param javaScripts
	 *            JavaScriptオブジェクト
	 */
	public void addErrScript(JavaScript... javaScripts) {
		for (JavaScript javaScript : javaScripts) {
			errScriptList.add(javaScript);
		}
	}

}
