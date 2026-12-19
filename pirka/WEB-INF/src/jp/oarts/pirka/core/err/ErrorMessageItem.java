package jp.oarts.pirka.core.err;

import java.io.Serializable;

import jp.oarts.pirka.core.util.check.PirkaMessage;

/**
 * エラーメッセージアイテム
 * 
 * @author ito
 *
 */
public class ErrorMessageItem  implements Serializable{

	/** フィールド名 */
	private String fieldName;

	/** メッセージ */
	private String message;

	/** Pirkaメッセージ */
	private PirkaMessage pirkaMessage;

	/**
	 * コンストラクタ
	 * 
	 * @param message
	 *            メッセージ
	 */
	public ErrorMessageItem(String message) {
		this.fieldName = "";
		this.message = message;
		this.pirkaMessage = null;
	}

	/**
	 * コンストラクタ
	 * 
	 * @param pirkaMessage
	 *            Pirkaメッセージ
	 */
	public ErrorMessageItem(PirkaMessage pirkaMessage) {
		this.fieldName = "";
		this.message = "";
		this.pirkaMessage = pirkaMessage;
	}

	/**
	 * コンストラクタ
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param message
	 *            メッセージ
	 */
	public ErrorMessageItem(String fieldName, String message) {
		this.fieldName = fieldName;
		this.message = message;
		this.pirkaMessage = null;
	}

	/**
	 * コンストラクタ
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param pirkaMessage
	 *            Pirkaメッセージ
	 */
	public ErrorMessageItem(String fieldName, PirkaMessage pirkaMessage) {
		this.fieldName = fieldName;
		this.message = "";
		this.pirkaMessage = pirkaMessage;
	}

	/**
	 * @return fieldName を戻します。
	 */
	public String getFieldName() {
		return fieldName;
	}

	/**
	 * @return message を戻します。
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * @return pirkaMessage を戻します。
	 */
	public PirkaMessage getPirkaMessage() {
		return pirkaMessage;
	}

}
