package jp.oarts.pirka.core.app;

import java.util.Calendar;

import jp.oarts.pirka.core.util.converter.StringConverter;

/**
 * デフォルトの文字列コンバーター
 * 
 * @author ito
 * 
 */
public class DefaultStringConverter implements StringConverter {

	/** 唯一の字クラスオブジェクト */
	private static DefaultStringConverter obj = new DefaultStringConverter();

	/**
	 * new禁止コンストラクタ
	 * 
	 */
	private DefaultStringConverter() {

	}

	/**
	 * DefaultStringConverterオブジェクトの取得
	 * 
	 * @return DefaultStringConverterオブジェクト
	 */
	public static StringConverter getInstance() {
		return obj;
	}

	/**
	 * 文字列を変換します。 <BR>
	 * ただし、デフォルト文字列コンバーターでは無変換です。
	 * 
	 * @param string
	 *            変換対象文字列
	 * @return 変換された文字列
	 */
	public String convert(String string) {
		return string;
	}

}
