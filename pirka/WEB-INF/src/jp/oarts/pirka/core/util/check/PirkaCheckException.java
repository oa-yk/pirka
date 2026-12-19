package jp.oarts.pirka.core.util.check;

import java.io.Serializable;

/**
 * チェックエラー時のEXCEPTION<BR>
 * チェッカーでエラーが発生したらこのEXCEPTIONをスローします。 <BR>
 * コンストラクターで与えられたメッセージがエラーメッセージとして WEB画面に表示されます。
 * 
 * @author ito
 * 
 */
public class PirkaCheckException extends Exception implements Serializable{

	/**
	 * コンストラクタ
	 * 
	 * @param message
	 *            エラーメッセージ
	 */
	public PirkaCheckException(String message) {
		super(message);
	}

	/**
	 * コンストラクタ
	 * 
	 * @param message
	 *            エラーメッセージ
	 * @param cause
	 *            このエラーが発生した元の例外
	 */
	public PirkaCheckException(String message, Throwable cause) {
		super(message, cause);
	}

}
