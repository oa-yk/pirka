package jp.oarts.pirka.core.util.format;

import java.sql.Date;
import java.text.SimpleDateFormat;

/**
 * 日付データのフォーマッター
 * 
 * @author ito
 * 
 */
public class DateFieldFormat implements FieldFormat {

	/** 書式 */
	private String fomatString;

	/**
	 * コンストラクタ
	 * 
	 * @param fomatString
	 *            書式（java.text.SimpleDateFormatの書式）
	 */
	public DateFieldFormat(String fomatString) {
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

		Date dateValue = PirkaFormatUtil.parseDate(value);
		if (dateValue == null) {
			return null;
		}

		SimpleDateFormat sdf = new SimpleDateFormat(fomatString);
		return sdf.format(dateValue);
	}

}
