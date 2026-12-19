package jp.oarts.pirka.core.ajax;

import java.util.HashMap;
import java.util.Set;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;

/**
 * レスポンスマップ Ajax処理実行後のレスポンスデータとして使用されます
 * 
 */
public class ResponseData {

	/** データ保存用マップ */
	private HashMap<String, String> map;

	/**
	 * コンストラクタ
	 */
	public ResponseData() {
		map = new HashMap<String, String>();
	}

	/**
	 * データを格納します。<BR>
	 * データはセキュリティのためHTML上の特殊文字（<>&等）は安全な文字列に変換されます。<BR>
	 * また、Javascriptの文字列上のセキュリティのため"や改行コードも\"や\rに変換されます。<BR>
	 * これは put(keyName, value, true, true); と同じ動作です。
	 * 
	 * @param keyName
	 *            データ名
	 * @param value
	 *            データ値
	 */
	public void put(String keyName, String value) {
		put(keyName, value, true, true);
	}

	/**
	 * データを格納します。<BR>
	 * データ値はセキュリティ上安全な文字に変換されますが2つのフラグsafeHTML、safeStringにより制御可能です。<BR>
	 * 各フラグをfalseにすることは悪意のあるユーザーがセキュリティホールとして利用するかもしれず大変危険です。<BR>
	 * 各フラグをfalseにする時はレスポンスデータ受信後に動作するJavascriptの動作結果の影響考慮してください。<BR>
	 * 
	 * @param keyName
	 *            データ名
	 * @param value
	 *            データ値
	 * @param safeHTML
	 *            true=HTML上の特殊文字（<>&等）は安全な文字列に変換されます。
	 * @param safeString
	 *            true=Javascriptの文字列上のセキュリティのため"や改行コードも\"や\rに変換されます。
	 */
	public void put(String keyName, String value, boolean safeHTML, boolean safeString) {
		if (safeHTML) {
			value = HtmlTools.webString(value);
		}
		value = HtmlTools.javaScriptString(value);
		if (safeString) {
			value = HtmlTools.javaScriptString(value);
		}
		map.put(keyName, value);
	}

	/**
	 * データを取得する
	 * 
	 * @param keyName
	 *            データ名
	 * @return データ値
	 */
	public String get(String keyName) {
		return map.get(keyName);
	}

	/**
	 * キーセットを取得する
	 * 
	 * @return キーセット
	 */
	public Set<String> keySet() {
		return map.keySet();
	}

}
