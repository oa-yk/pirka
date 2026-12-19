package jp.oarts.pirka.core.util.check;

/**
 * 入力文字数チェッカー
 * 
 * @author ito
 *
 */
public class PirkaCheckerLength implements Checker {

	/** 固定桁指定 */
	public static final MODE JUST = MODE.JUST;

	/** 範囲指定 */
	public static final MODE RANGE = MODE.RANGE;

	/** チェックモード */
	private MODE mode;

	/** 桁数配列 */
	private int[] lengths;

	/**
	 * コンストラクタ
	 * 
	 * @param mode
	 *            チェックモード
	 * @param lengths
	 *            桁数 <BR>
	 *            値が入力されている時のみチェックを行ないます<BR>
	 *            チェックモードが範囲指定のときは桁数は偶数個指定しなければなりません。このとき1,3,6,9と指定すると1～3又は6～9の範囲が正常となります。<BR>
	 *            チェックモードが固定桁のときも複数の桁数が指定可能です。このとき1,3,6,9と指定すると1,3,6,9の桁が正常となります。
	 */
	public PirkaCheckerLength(MODE mode, int... lengths) {
		if (lengths.length <= 0) {
			throw new RuntimeException("桁数チェックの桁数が指定されていません");
		}
		if (mode == RANGE && (lengths.length % 2) == 1) {
			throw new RuntimeException("桁数チェックで範囲指定(RANGE)のときに指定できる桁数は偶数でなければばりません");
		}
		this.mode = mode;
		this.lengths = lengths;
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
		int valueLength = value.length();
		if (valueLength <= 0) {
			return;
		}
		if (mode == JUST) {
			for (int length : lengths) {
				if (valueLength == length) {
					return;
				}
			}
			StringBuilder sb = new StringBuilder();
			sb.append("桁数に誤りがあります 入力可能な桁数は");
			boolean first = true;
			for (int length : lengths) {
				if (!first) {
					sb.append(", ");
				}
				first = false;
				sb.append(length);
			}
			sb.append("桁です");
			throw new PirkaCheckException(sb.toString());
		} else {
			for (int i = 0; i < lengths.length; i += 2) {
				if (lengths[i] <= valueLength && valueLength <= lengths[i + 1]) {
					return;
				}
			}
			StringBuilder sb = new StringBuilder();
			sb.append("桁数に誤りがあります 入力可能な桁数は");
			for (int i = 0; i < lengths.length; i += 2) {
				if (i > 0) {
					sb.append(", ");
				}
				sb.append(lengths[i]);
				sb.append("～");
				sb.append(lengths[i + 1]);
			}
			sb.append("桁です");
			throw new PirkaCheckException(sb.toString());
		}

	}

	/**	チェックモード	*/
	private enum MODE {
		/** 固定桁 */
		JUST,

		/** 範囲 */
		RANGE,

	}

}
