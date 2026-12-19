package jp.oarts.pirka.core.util.converter;

import java.io.Serializable;

/**
 * データコンバーター
 * 
 * @author ito
 * 
 */
public interface DataConverter  extends Serializable{

	/**
	 * 画面で入力された文字列データをDTOまたはBeanに格納するオブジェクトに変換します。
	 * 
	 * @param windowFieldData
	 *            画面で入力された文字列又はBooleanオブジェクトデータ
	 * @return 変換されたオブジェクト
	 */
	public Object win2Target(Object windowFieldData);

	/**
	 * DTO又はBeanに格納されているオブジェクトを画面上の文字列データに変換します。
	 * 
	 * @param targetData
	 *            ターゲットに格納されているオブジェクト
	 * @return 画面上の文字列または、Booleanオブジェクトデータ
	 */
	public Object target2Win(Object targetData);

}
