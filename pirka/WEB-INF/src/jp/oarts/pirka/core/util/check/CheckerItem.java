package jp.oarts.pirka.core.util.check;

import java.io.Serializable;

public class CheckerItem implements Serializable {

	/** チェックカー */
	public static final int MODE_CHECKER = 1;

	/** チェック&テラー */
	public static final int MODE_CHECK_AND_TELLER = 2;

	/** チェックブレーカー */
	public static final int MODE_BREAKER = 3;

	/** チェックリターナー */
	public static final int MODE_RETURNER = 4;

	/** ブレーカー */
	public static final CheckerItem BREAKER = new CheckerItem(MODE_BREAKER);

	/** リターナー */
	public static final CheckerItem RETURNER = new CheckerItem(MODE_RETURNER);

	/** 動作モード */
	private int mode;

	/** フィールド名 */
	private String fieldName;

	/** チェッカー */
	private Checker[] checkers;

	/** チェック＆テラー */
	private CheckAndTeller[] checkAndTellers;

	/** エラーメッセージ */
	private String errorMessage;

	/** ピリカメッセージ */
	private PirkaMessage prikaMessage;

	/**
	 * コンストラクタ
	 * 
	 * @param mode
	 *            モード
	 */
	private CheckerItem(int mode) {
		this.mode = mode;
	}

	/**
	 * コンストラクタ
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param checkers
	 *            チェッカー配列
	 */
	public CheckerItem(String fieldName, Checker... checkers) {
		this(fieldName, "", checkers);
	}

	/**
	 * コンストラクタ
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param errorMessage
	 *            エラーメッセージ
	 * @param checkers
	 *            チェッカー配列
	 */
	public CheckerItem(String fieldName, String errorMessage, Checker... checkers) {
		this.mode = MODE_CHECKER;
		this.fieldName = fieldName;
		this.errorMessage = errorMessage;
		this.checkers = checkers;
		this.checkAndTellers = null;
		this.prikaMessage = null;
	}

	/**
	 * コンストラクタ
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param prikaMessage
	 *            Pirkaメッセージ
	 * @param checkers
	 *            チェッカー配列
	 */
	public CheckerItem(String fieldName, PirkaMessage prikaMessage, Checker... checkers) {
		this.mode = MODE_CHECKER;
		this.fieldName = fieldName;
		this.errorMessage = null;
		this.checkers = checkers;
		this.checkAndTellers = null;
		this.prikaMessage = prikaMessage;
	}

	/**
	 * コンストラクタ
	 * 
	 * @param checkAndTellers
	 *            チェック＆テラー配列
	 */
	public CheckerItem(CheckAndTeller... checkAndTellers) {
		this.mode = MODE_CHECK_AND_TELLER;
		this.fieldName = null;
		this.errorMessage = null;
		this.checkers = null;
		this.checkAndTellers = checkAndTellers;
		this.prikaMessage = null;
	}

	/**
	 * @return checkAndTellers を戻します。
	 */
	public CheckAndTeller[] getCheckAndTellers() {
		return checkAndTellers;
	}

	/**
	 * @return checkers を戻します。
	 */
	public Checker[] getCheckers() {
		return checkers;
	}

	/**
	 * @return errorMessage を戻します。
	 */
	public String getErrorMessage() {
		return errorMessage;
	}

	/**
	 * @return fieldName を戻します。
	 */
	public String getFieldName() {
		return fieldName;
	}

	/**
	 * @return mode を戻します。
	 */
	public int getMode() {
		return mode;
	}

	/**
	 * @return prikaMessage を戻します。
	 */
	public PirkaMessage getPrikaMessage() {
		return prikaMessage;
	}

}
