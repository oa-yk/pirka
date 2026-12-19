package jp.oarts.pirka.core.util.check;

import java.io.Serializable;

/**
 * 文字列チェッカー用のキャラクタインターフェース
 * 
 * @author ito
 *
 */
public interface PirkaCheckerStringCharsIF extends Serializable{
	
	/**
	 * チェックを行ないます。
	 * 
	 * @param c
	 *            チェックを行なう文字
	 * @return true=OK
	 */
	public boolean check(char c);

}
