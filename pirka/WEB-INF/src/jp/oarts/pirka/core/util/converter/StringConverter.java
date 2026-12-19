package jp.oarts.pirka.core.util.converter;

import java.io.Serializable;

/**
 * 文字列コンバーター
 * 
 * @author ito
 * 
 */
public interface StringConverter extends Serializable {

	/**
	 * 文字列を変換します。
	 * 
	 * @param string
	 *            変換対象文字列
	 * @return 変換された文字列
	 */
	public String convert(String string);

}
