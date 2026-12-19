package jp.oarts.pirka.core.util.format;

import java.io.Serializable;

public interface FieldFormat  extends Serializable{

	/**
	 * あたえられた文字列を表示用の文字列に変換します。<BR>
	 * あたえられた文字列の値が表示用の文字列に変換できないときはnullを戻します。
	 * 
	 * @param value
	 *            文字列
	 * @return 表示用の文字列
	 */
	public String format(String value);
}
