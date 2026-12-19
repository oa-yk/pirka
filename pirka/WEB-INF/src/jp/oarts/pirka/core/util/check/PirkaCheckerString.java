package jp.oarts.pirka.core.util.check;

/**
 * 文字列チェッカー
 * 
 * @author ito
 * 
 */
public class PirkaCheckerString implements Checker {

	/** キャラクタチェッカーリスト */
	private PirkaCheckerStringCharsIF[] pirkaCheckerStringCharsList;

	/**
	 * コンストラクタ
	 * 
	 * @param pirkaCheckerStringCharsList
	 *            キャラクタチェッカー
	 */
	public PirkaCheckerString(PirkaCheckerStringCharsIF... pirkaCheckerStringCharsList) {
		this.pirkaCheckerStringCharsList = pirkaCheckerStringCharsList;
	}

	/**
	 * チェックを行ないます。
	 * 
	 * @param value
	 *            チェックを行なう文字列
	 * @throws PirkaCheckException
	 *             エラー時
	 */
	public void check(String value) throws PirkaCheckException {
		int length = value.length();
		for (int i = 0; i < length; i++) {
			char c = value.charAt(i);
			boolean flg = false;
			for (PirkaCheckerStringCharsIF pirkaCheckerStringChars : pirkaCheckerStringCharsList) {
				if (pirkaCheckerStringChars.check(c)) {
					flg = true;
					break;
				}
			}
			if (!flg) {
				throw new PirkaCheckException("使用できない文字が入力されました");
			}
		}
	}
}
