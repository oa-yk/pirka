package jp.oarts.pirka.core.util.format;

import java.math.BigDecimal;
import java.text.DecimalFormat;

/**
 * 数値データのフォーマッター
 * 
 * @author ito
 * 
 */
public class NumericFieldFormat implements FieldFormat {

	/** 書式 */
	private String fomatString;

	/**
	 * コンストラクタ
	 * 
	 * @param fomatString
	 *            書式（java.text.DecimalFormatの書式）
	 */
	public NumericFieldFormat(String fomatString) {
		this.fomatString = fomatString;
	}

	/**
	 * あたえられた文字列を表示用の文字列に変換します。<BR>
	 * あたえられた文字列の値が表示用の文字列に変換できないときはnullを戻します。
	 * 
	 * @param value
	 *            文字列
	 * @return 表示用の文字列
	 */
	public String format(String value) {

		BigDecimal bigValue = PirkaFormatUtil.parseBigDecimal(value);
		if (bigValue == null) {
			return null;
		}

		DecimalFormat df = new DecimalFormat(fomatString);
		return df.format(bigValue);
	}

}
