package jp.oarts.pirka.core.util.format;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;

/**
 * 時刻データのフォーマッター
 * 
 * @author ito
 * 
 */
public class TimeFieldFormat implements FieldFormat {

	/** 書式 */
	private String fomatString;

	/**
	 * コンストラクタ
	 * 
	 * @param fomatString
	 *            書式（java.text.SimpleDateFormatの書式）
	 */
	public TimeFieldFormat(String fomatString) {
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

		Time timeValue = PirkaFormatUtil.parseTime(value);
		if (timeValue == null) {
			return null;
		}

		SimpleDateFormat sdf = new SimpleDateFormat(fomatString);
		return sdf.format(timeValue);
	}

}
