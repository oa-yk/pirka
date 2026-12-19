package jp.oarts.pirka.core.util.check;

import java.io.Serializable;

/**
 * pirkaメッセージインターフェース
 * 
 * @author ito
 * 
 */
public interface PirkaMessage extends Serializable {

	/**
	 * エラーメッセージを取得します
	 * 
	 * @return エラーメッセージ
	 */
	public String getErrorMessage();

	/**
	 * エラーコードを取得します。
	 * 
	 * @return エラーコード
	 */
	public String getErrorCode();

}
