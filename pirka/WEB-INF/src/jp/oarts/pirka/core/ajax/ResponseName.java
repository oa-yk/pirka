package jp.oarts.pirka.core.ajax;

import java.io.Serializable;

/**
 * レスポンスオブジェクト内のメンバー名<br>
 * JavaScriptXXXXXX系のメソッドでレスポンスデータの中のメンバーの値を格納したいときに用います
 * 
 * @author ito
 * 
 */
public class ResponseName implements Serializable {

	/** レスポンスオブジェクト名 */
	public static final String RESPONSE_VAR_NAME = "response";

	/** レスポンスオブジェクトの中のメンバー名 */
	private String responceName;

	/**
	 * コンストラクタ
	 * 
	 * @param responceName
	 *            レスポンス名
	 */
	public ResponseName(String responceName) {
		this.responceName = responceName;
	}

	/**
	 * レスポンス名の取得
	 * 
	 * @return レスポンス名
	 */
	public String getResponseName() {
		return responceName;
	}

}
