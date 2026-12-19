package jp.oarts.pirka.core.err;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jp.oarts.pirka.core.kernel.PirkaThreadMap;
import jp.oarts.pirka.core.util.check.PirkaMessage;

/**
 * エラーメッセージストッカー<BR>
 * このクラスのオブジェクトにエラーメッセージが格納されます。
 * 
 * @author ito
 * 
 */
public class ErrorMessageStocker implements Serializable {

	/** エラーメッセージリスト */
	private List<ErrorMessageItem> errorList;

	/** Pirkaメッセージクラスオブジェクト */
	private Class pirkaMessageClass;

	/**
	 * コンストラクタ
	 */
	public ErrorMessageStocker() {
		errorList = new ArrayList<ErrorMessageItem>();
		pirkaMessageClass = PirkaThreadMap.getEntryPointObjct().getPirkaMessageEnumClass();
	}

	/**
	 * エラーメッセージを追加します。
	 * 
	 * @param message
	 *            エラーメッセージ
	 */
	public void addError(String message) {
		if (pirkaMessageClass != null) {
			throw new RuntimeException("PirkaMessageが登録されているためこのメソッドは使用できません");
		}
		errorList.add(new ErrorMessageItem(message));
	}

	/**
	 * エラーメッセージを追加します。
	 * 
	 * @param message
	 *            エラーメッセージ
	 */
	public void addError(PirkaMessage message) {
		if (pirkaMessageClass == null) {
			throw new RuntimeException("PirkaMessageが未登録のためこのメソッドは使用できません");
		}
		if (pirkaMessageClass != message.getClass()) { // クラスオブジェクトの比較
			throw new RuntimeException("登録されたPirkaMessageと違います");
		}
		errorList.add(new ErrorMessageItem(message));
	}

	/**
	 * エラーメッセージを追加します。
	 * 
	 * @param fieldName
	 *            エラーメッセージに表示するフィールド名
	 * @param message
	 *            エラーメッセージ
	 */
	public void addError(String fieldName, String message) {
		if (pirkaMessageClass != null) {
			throw new RuntimeException("PirkaMessageが登録されているためこのメソッドは使用できません");
		}
		errorList.add(new ErrorMessageItem(fieldName, message));
	}

	/**
	 * エラーメッセージを追加します。
	 * 
	 * @param fieldName
	 *            エラーメッセージに表示するフィールド名
	 * @param message
	 *            エラーメッセージ
	 */
	public void addError(String fieldName, PirkaMessage message) {
		if (pirkaMessageClass == null) {
			throw new RuntimeException("PirkaMessageが未登録のためこのメソッドは使用できません");
		}
		if (pirkaMessageClass != message.getClass()) { // クラスオブジェクトの比較
			throw new RuntimeException("登録されたPirkaMessageと違います");
		}
		errorList.add(new ErrorMessageItem(fieldName, message));
	}

	/**
	 * 登録されている全エラーメッセージをクリアします。
	 * 
	 */
	public void clear() {
		errorList.clear();
	}

	/**
	 * エラーリストを取得します。
	 * 
	 * @return エラーリスト
	 */
	public List<ErrorMessageItem> getErrorMessageList() {
		return errorList;
	}
}
