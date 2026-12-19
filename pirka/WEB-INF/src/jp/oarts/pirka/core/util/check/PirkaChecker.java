package jp.oarts.pirka.core.util.check;

import java.io.Serializable;

import jp.oarts.pirka.core.util.format.PirkaFormatUtil;

public class PirkaChecker implements Serializable {

	/** 作成済みチェッカー：必須入力チェック */
	public static final Checker required = new Checker() {
		public void check(String value) throws PirkaCheckException {
			if (value == null || value.length() <= 0) {
				throw new PirkaCheckException("未入力です");
			}
		}
	};

	/** 作成済みチェッカー：値が入力されていたらint値として変換可能な文字列であること */
	public static final Checker intValue = new Checker() {
		public void check(String value) throws PirkaCheckException {
			if (value.length() > 0) {
				if (PirkaFormatUtil.parseInteger(value) == null) {
					throw new PirkaCheckException("入力された値は数値以外もしくは桁数オーバーです");
				}
			}
		}
	};

	/** 作成済みチェッカー：値が入力されていたらlong値として変換可能な文字列であること */
	public static final Checker longValue = new Checker() {
		public void check(String value) throws PirkaCheckException {
			if (value.length() > 0) {
				if (PirkaFormatUtil.parseLong(value) == null) {
					throw new PirkaCheckException("入力された値は数値以外もしくは桁数オーバーです");
				}
			}
		}
	};

	/** 作成済みチェッカー：値が入力されていたらBigDecimal値として変換可能な文字列であること */
	public static final Checker numeric = new Checker() {
		public void check(String value) throws PirkaCheckException {
			if (value.length() > 0) {
				if (PirkaFormatUtil.parseBigDecimal(value) == null) {
					throw new PirkaCheckException("入力された値は数値ではありません");
				}
			}
		}
	};

	/** 作成済みチェッカー：日付が入力されていたら日付として変換可能な文字列であること */
	public static final Checker date = new Checker() {
		public void check(String value) throws PirkaCheckException {
			if (value.length() > 0) {
				if (PirkaFormatUtil.parseDate(value) == null) {
					throw new PirkaCheckException("入力された日付の書式にあやまりがあります");
				}
			}
		}
	};

	/** 作成済みチェッカー：時刻が入力されていたら時刻として変換可能な文字列であること */
	public static final Checker time = new Checker() {
		public void check(String value) throws PirkaCheckException {
			if (value.length() > 0) {
				if (PirkaFormatUtil.parseTime(value) == null) {
					throw new PirkaCheckException("入力された時刻の書式にあやまりがあります");
				}
			}
		}
	};

	/** 作成済みチェッカー：日付時刻が入力されていたら日付時刻として変換可能な文字列であること */
	public static final Checker datetime = new Checker() {
		public void check(String value) throws PirkaCheckException {
			if (value.length() > 0) {
				if (PirkaFormatUtil.parseTimestamp(value) == null) {
					throw new PirkaCheckException("入力された日付時刻の書式にあやまりがあります");
				}
			}
		}
	};

	/**
	 * 作成済みチェッカー：一般的なSQLインジェクション対策<BR>
	 * 一般的なSQLインジェクションで使用される文字『空白+,="'|;\』が格納されていないことをチェックします。<BR>
	 * 【重要】このチェッカーの指定で全てのSQLインジェクションに対して安全を保証することはできません。<BR>
	 * SQLで使用される特殊文字はデータベースの種類毎に拡張されているため、<BR>
	 * 使用するSQL文、日本語文字コード、DBへのアクセス方法毎に対策が必要となります。<BR>
	 */
	public static final Checker sqlInjection = new Checker() {
		public void check(String value) throws PirkaCheckException {
			if (value.length() > 0) {
				for (int i = 0; i < value.length(); i++) {
					if (" +,=\"'|;\\".indexOf(value.charAt(i)) >= 0) {
						throw new PirkaCheckException("使用できない文字が入力されました");
					}
				}
			}
		}
	};

	// ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * 構成文字チェック
	 * 
	 * @param string
	 *            チェックを行なう文字列
	 * @param existStrings
	 *            構成文字が格納されている文字列
	 * @throws PirkaCheckException
	 *             エラー時
	 * @return true=構成文字で構成されている
	 */
	public static boolean checkString(String string, String... existStrings) {
		int length = string.length();
		for (int i = 0; i < length; i++) {
			char c = string.charAt(i);
			boolean flg = false;
			for (String existString : existStrings) {
				if (existString.indexOf(c) >= 0) {
					flg = true;
					break;
				}
			}
			if (!flg) {
				return false;
			}
		}
		return true;
	}

	/**
	 * 数字構成チェック
	 * 
	 * @param string
	 *            チェックを行なう文字列
	 * @return true=数字のみ
	 */
	public static boolean isNumber(String string) {
		return checkString(string, "0123456789");
	}

}
