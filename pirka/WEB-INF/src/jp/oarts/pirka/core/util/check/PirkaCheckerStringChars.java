package jp.oarts.pirka.core.util.check;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;

/**
 * 文字列チェッカー用のキャラクタ<BR>
 * このクラスに定義されているキャラクタを文字列チェッカーのコンストラクタに設定する。
 * 
 * @author ito
 * 
 */
public class PirkaCheckerStringChars implements PirkaCheckerStringCharsIF, Serializable {

	/** 半角数字(0～9) */
	public static final PirkaCheckerStringChars NUM = new PirkaCheckerStringChars("0123456789");

	/** 英小文字（a～z） */
	public static final PirkaCheckerStringChars LOW_ALPHABET = new PirkaCheckerStringChars("abcdefghijklmnopqrstuvwxyz");

	/** 英大文字（A～Z） */
	public static final PirkaCheckerStringChars HIGHT_ALPHABET = new PirkaCheckerStringChars("ABCDEFGHIJKLMNOPQRSTUVWXYZ");

	/** 全ての半角文字 */
	public static final PirkaCheckerStringChars HALF = new PirkaCheckerStringChars() {
		public boolean check(char c) {
			String s = "" + c;
			try {
				return s.getBytes("MS932").length == 1;
			} catch (UnsupportedEncodingException e) {
				throw new RuntimeException("文字コード変換に失敗しました");
			}
		}
	};

	/** 全ての全角文字 */
	public static final PirkaCheckerStringChars WIDE = new PirkaCheckerStringChars() {
		public boolean check(char c) {
			String s = "" + c;
			try {
				return s.getBytes("MS932").length == 2;
			} catch (UnsupportedEncodingException e) {
				throw new RuntimeException("文字コード変換に失敗しました");
			}
		}
	};

	/** 半角かな */
	public static final PirkaCheckerStringChars HALF_KANA = new PirkaCheckerStringChars("ｱｲｳｴｵｶｷｸｹｺｻｼｽｾｿﾀﾁﾂﾃﾄﾅﾆﾇﾈﾉﾊﾋﾌﾍﾎﾏﾐﾑﾒﾓﾔﾕﾖﾗﾘﾙﾚﾛﾜｦﾝｧｨｩｪｫｯｬｭｮｰﾞﾟ､｡･｢｣");

	/** 全角ひらがな */
	public static final PirkaCheckerStringChars WIDE_HIRAGANA = new PirkaCheckerStringChars("あいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわをんぁぃぅぇぉっゃゅょー゛゜がぎぐげござじずぜぞだぢづでどばびぶべぼぱぴぷぺぽ");

	/** 全角カタカナ */
	public static final PirkaCheckerStringChars WIDE_KATAKANA = new PirkaCheckerStringChars("アイウエオカキクケコサシスセソタチツテトナニヌネノハヒフヘホマミムメモヤユヨラリルレロワヲンァィゥェォッャュョー゛゜ガギグゲゴザジズゼゾダヂヅデドバビブベボパピピペポ");

	/** 半角スペース */
	public static final PirkaCheckerStringChars SPACE = new PirkaCheckerStringChars(" ");

	/** 全角スペース */
	public static final PirkaCheckerStringChars WIDE_SPAC = new PirkaCheckerStringChars("　");

	/** メールアドレス */
	public static final PirkaCheckerStringChars MAIL = new PirkaCheckerStringChars("0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ@_.");

	/** パス文字（MS-Windows） */
	public static final PirkaCheckerStringChars PATH_WIN = new PirkaCheckerStringChars() {
		public boolean check(char c) {
			return "/;*?\"<>?".indexOf(c) < 0;
		}
	};

	/** チェックでOKとするキャラクタの文字列 */
	private String checkString;

	/**
	 * コンストラクタ
	 */
	public PirkaCheckerStringChars() {
		this.checkString = null;
	}

	/**
	 * コンストラクタ
	 * 
	 * @param checkString
	 *            チェックでOKとするキャラクタの文字列
	 */
	public PirkaCheckerStringChars(String checkString) {
		this.checkString = checkString;
	}

	/**
	 * チェックを行なう
	 * 
	 * @param c
	 *            チェックを行なう文字
	 * @return true=OK
	 */
	public boolean check(char c) {
		return checkString.indexOf(c) >= 0;
	}

}
