package jp.oarts.pirka.ioptool.Exception;

import java.io.Serializable;

public class ConfigFileNotExistsException extends Exception implements Serializable{

	public ConfigFileNotExistsException() {
		super("");
	}

	/**
	 * コンストラクタ
	 * 
	 * @param message
	 *            エラーメッセージ
	 */
	public ConfigFileNotExistsException(String message) {
		super(message);
	}


	/**
	 * コンストラクタ
	 * 
	 * @param message
	 *            エラーメッセージ
	 * @param cause
	 *            このエラーが発生した元の例外
	 */
	public ConfigFileNotExistsException(String message, Throwable cause) {
		super(message, cause);
	}

}
