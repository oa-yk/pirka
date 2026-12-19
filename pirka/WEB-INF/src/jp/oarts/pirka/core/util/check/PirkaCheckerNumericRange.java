package jp.oarts.pirka.core.util.check;

import java.math.BigDecimal;

/**
 * 数値範囲チェッカー
 * 
 * @author ito
 * 
 */
public class PirkaCheckerNumericRange implements Checker {

	/** 範囲種類 */
	private MODE mode;

	/** 最小整数 */
	private long minLong;

	/** 最大整数 */
	private long maxLong;

	/** 最小実数 */
	private BigDecimal minBigDecimal;

	/** 最大実数 */
	private BigDecimal maxBigDecimal;

	/**
	 * コンストラクタ<BR>
	 * 値が入力されている時のみチェックを行ないます
	 * 
	 * @param minInt
	 *            最小値
	 * @param maxInt
	 *            最大値
	 */
	public PirkaCheckerNumericRange(int minInt, int maxInt) {
		this.mode = MODE.longVal;
		this.minLong = minInt;
		this.maxLong = maxInt;
	}

	/**
	 * コンストラクタ<BR>
	 * 値が入力されている時のみチェックを行ないます
	 * 
	 * @param minLong
	 *            最小値
	 * @param maxLong
	 *            最大値
	 */
	public PirkaCheckerNumericRange(long minLong, long maxLong) {
		this.mode = MODE.longVal;
		this.minLong = minLong;
		this.maxLong = maxLong;
	}

	/**
	 * コンストラクタ<BR>
	 * 値が入力されている時のみチェックを行ないます
	 * 
	 * @param minBigDecimal
	 *            最小値
	 * @param maxBigDecimal
	 *            最大値
	 */
	public PirkaCheckerNumericRange(BigDecimal minBigDecimal, BigDecimal maxBigDecimal) {
		this.mode = MODE.realVal;
		this.minBigDecimal = minBigDecimal;
		this.maxBigDecimal = maxBigDecimal;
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
		if (value.length() <= 0) {
			return;
		}

		if (mode == MODE.longVal) {
			try {
				long num = Long.parseLong(value);
				if (num < minLong || maxLong < num) {
					throw new PirkaCheckException("範囲外の数値が入力されました " + minLong + "～" + maxLong + "の範囲で入力可能です");
				}
			} catch (NumberFormatException e) {
				throw new PirkaCheckException("数値以外が入力されました");
			}
		} else {
			try {
				BigDecimal num = new BigDecimal(value);
				if (minBigDecimal.compareTo(num) > 0 || maxBigDecimal.compareTo(num) < 0) {
					throw new PirkaCheckException("範囲外の数値が入力されました " + minBigDecimal.toString() + "～" + maxBigDecimal.toString() + "の範囲で入力可能です");
				}
			} catch (NumberFormatException e) {
				throw new PirkaCheckException("数値以外が入力されました");
			}
		}
	}

	private enum MODE {
		longVal, realVal;
	}
}
