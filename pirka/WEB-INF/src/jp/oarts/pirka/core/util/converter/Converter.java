package jp.oarts.pirka.core.util.converter;

import java.io.Serializable;

/**
 * コンバーター
 * 
 * @author ito
 * 
 */
public class Converter implements Serializable {

	/** 画面フィールド名 */
	String windowFieldName;

	/** DTOフィールド名 */
	String targetFieldName;

	/** データーコンバーター */
	DataConverter dataConverter;

	/**
	 * コンストラクタ
	 * 
	 * @param windowFieldName
	 *            画面フィールド名
	 * @param targetFieldName
	 *            DTOフィールド名
	 */
	public Converter(String windowFieldName, String targetFieldName) {
		this(windowFieldName, targetFieldName, null);
	}

	/**
	 * コンストラクタ
	 * 
	 * @param windowFieldName
	 *            画面フィールド名
	 * @param dataConverter
	 *            データーコンバーター
	 */
	public Converter(String windowFieldName, DataConverter dataConverter) {
		this(windowFieldName, windowFieldName, dataConverter);

	}

	/**
	 * コンストラクタ
	 * 
	 * @param windowFieldName
	 *            画面フィールド名
	 * @param targetFieldName
	 *            DTOフィールド名
	 * @param dataConverter
	 *            データーコンバーター
	 */
	public Converter(String windowFieldName, String targetFieldName, DataConverter dataConverter) {
		if (windowFieldName == null) {
			throw new RuntimeException("コンバーターオブジェクトには画面フィールド名を指定してください");
		}
		this.windowFieldName = windowFieldName;
		this.targetFieldName = targetFieldName;
		this.dataConverter = dataConverter;
	}

	/**
	 * 名称変更が必要かの確認を行います。
	 * 
	 * @return true=名称変更が必要
	 */
	public boolean isNameChange() {
		return !windowFieldName.equals(targetFieldName);
	}

	/**
	 * データのコンバートが必要かの確認を行います。
	 * 
	 * @return true=要データのコンバート
	 */
	public boolean isDataConvert() {
		return !(dataConverter == null);
	}

	/**
	 * @return dataConverter を戻します。
	 */
	public DataConverter getDataConverter() {
		return dataConverter;
	}

	/**
	 * @param dataConverter
	 *            設定する dataConverter。
	 */
	public void setDataConverter(DataConverter dataConverter) {
		this.dataConverter = dataConverter;
	}

	/**
	 * @return targetFieldName を戻します。
	 */
	public String getTargetFieldName() {
		return targetFieldName;
	}

	/**
	 * @param targetFieldName
	 *            設定する targetFieldName。
	 */
	public void setTargetFieldName(String targetFieldName) {
		this.targetFieldName = targetFieldName;
	}

	/**
	 * @return windowFieldName を戻します。
	 */
	public String getWindowFieldName() {
		return windowFieldName;
	}

	/**
	 * @param windowFieldName
	 *            設定する windowFieldName。
	 */
	public void setWindowFieldName(String windowFieldName) {
		if (windowFieldName == null) {
			throw new RuntimeException("コンバーターオブジェクトには画面フィールド名を指定してください");
		}
		this.windowFieldName = windowFieldName;
	}

}
