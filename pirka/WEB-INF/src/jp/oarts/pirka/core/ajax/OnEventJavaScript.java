package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

/**
 * イベント発生時のJavaScriptソース作成ツール
 * 
 * @author ito
 * 
 */
public class OnEventJavaScript implements Serializable {

	/**
	 * Ajax呼び出し用のJavascriptソースの作成
	 * 
	 * @param scriptFieldName
	 *            pirka上のscriptタグ名
	 * @param asyncFlag
	 *            true=非同期呼び出し、false=同期呼び出し
	 * @param data
	 *            送信データ
	 * @return Ajax呼び出し用のJavascriptソース
	 */
	public static String getSource(String scriptFieldName, boolean asyncFlag, RequestData... data) {
		StringBuilder sb = new StringBuilder();

		sb.append(scriptFieldName);
		// sb.append("({");
		sb.append("(");
		sb.append(asyncFlag);
		sb.append(", {");
		for (int i = 0; i < data.length; i++) {
			if (i > 0) {
				sb.append(", ");
			}
			sb.append(data[i].getSource());
		}
		sb.append("});");

		return sb.toString();
	}
}
