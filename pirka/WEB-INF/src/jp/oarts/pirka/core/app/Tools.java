package jp.oarts.pirka.core.app;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * アプリケーンツール
 * 
 * @author ito
 * 
 */
class Tools implements Serializable {

	/** シリアル番号用の暗号化文字列1 */
	private static final String pswBase1 = "0123456789.abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ_";

	/** シリアル番号用の暗号化文字列2 */
	private static final String pswBase2 = "iMEtuv45zA3OPmnCjcdFGHI9.aJKLpqrsQDTUB2V78bXwYZ_01oNRS6efghxyWkl";

	/** エンコードマップ */
	private static final HashMap<Character, Character> pswMapEmc = new HashMap<Character, Character>();

	/** デコードマップ */
	private static final HashMap<Character, Character> pswMapDec = new HashMap<Character, Character>();

	static {
		// マップ作成
		for (int index = 0; index < pswBase1.length(); index++) {
			Character c = pswBase1.charAt(index);
			pswMapEmc.put(c, pswBase2.charAt(index));
			pswMapDec.put(pswBase2.charAt(index), c);
		}
	}

	/**
	 * エンコード
	 * 
	 * @param str
	 *            エンコードする文字列
	 * @return エンコードされた文字列
	 */
	public static String encodePsw(String str) {
		return convert(str, pswMapEmc);
	}

	/**
	 * デコード
	 * 
	 * @param str
	 *            デコードする文字列
	 * @return デコードされた文字列
	 */
	public static String decodePsw(String str) {
		return convert(str, pswMapDec);
	}

	/**
	 * 文字列変換
	 * 
	 * @param str
	 *            変換する文字列
	 * @return 変換された文字列
	 */
	public static String convert(String str, Map<Character, Character> convertMap) {
		StringBuilder sb = new StringBuilder();
		for (char c : str.toCharArray()) {
			Character cc = convertMap.get(c);
			if (cc == null) {
				sb.append(c);
			} else {
				sb.append(cc);
			}
		}
		return sb.toString();
	}
}
