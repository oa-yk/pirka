package jp.oarts.pirka.core.util.check;

import java.io.Serializable;

/**
 * 自動チェックを行なうチェッカーI/F <BR>
 * このI/Fはスレッドセーフでなければなりません。
 * 
 * @author ito
 * 
 */
public interface Checker extends Serializable {

	/**
	 * チェックを行ないます。<BR>
	 * このメソッドオーバーライドして独自のチェックを作成してください。<BR>
	 * チェック時にエラーが発生したらPirkaCheckExceptionをスローしてください。
	 * 
	 * @param value
	 *            値
	 * @throws PirkaCheckException
	 *             エラー時
	 */
	public void check(String value) throws PirkaCheckException;

}
