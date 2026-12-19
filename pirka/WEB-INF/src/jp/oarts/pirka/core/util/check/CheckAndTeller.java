package jp.oarts.pirka.core.util.check;

import java.io.Serializable;

import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.kernel.FieldMap;

/**
 * チェック＆テラークラス抽象クラス<BR>
 * このクラスより派生させたクラスを作成し入力値のチェック及び変換を行います。<BR>
 * このクラスはスレッドセーフでなければなりません。
 * 
 * @author ito
 * 
 */
public abstract class CheckAndTeller implements Serializable {

	/** フィールドマップ */
	private FieldMap fieldMap;

	/** エラーメッセージストッカー */
	private ErrorMessageStocker errorMessageStocker;

	/**
	 * チェックを行ないます。<BR>
	 * このメソッドオーバーライドして独自のチェック＆変換処理を作成してください。<BR>
	 * チェック時にエラーが発生したらaddErrorメソッドやFieldMapのsetErrorを使用して<BR>
	 * エラーを登録する必要があります。<BR>
	 * また、エラー時はfalseを必ず戻すようにしてください。<BR>
	 * 
	 * 
	 * @return true=正常、false=エラー
	 */
	public abstract boolean check();

	/**
	 * フィールドマップを取得します。
	 * 
	 * @return フィールドマップ
	 */
	public FieldMap getFieldMap() {
		// return PirkaKernel.getFieldMapObjct();
		return fieldMap;
	}

	/**
	 * エラーメッセージを追加します。
	 * 
	 * @param message
	 *            エラーメッセージ
	 */
	protected void addError(String message) {
		errorMessageStocker.addError(message);
	}

	/**
	 * エラーメッセージを追加します。
	 * 
	 * @param message
	 *            エラーメッセージ
	 */
	protected void addError(PirkaMessage message) {
		errorMessageStocker.addError(message);
	}

	/**
	 * エラーメッセージを追加します。
	 * 
	 * @param fieldName
	 *            エラーメッセージに表示する正式なフィールド名(この文字列がそのまま画面に表示されます)
	 * @param message
	 *            エラーメッセージ
	 */
	protected void addError(String fieldName, String message) {
		errorMessageStocker.addError(fieldName, message);
	}

	/**
	 * エラーメッセージを追加します。
	 * 
	 * @param fieldName
	 *            エラーメッセージに表示する正式なフィールド名(この文字列がそのまま画面に表示されます)
	 * @param message
	 *            エラーメッセージ
	 */
	protected void addError(String fieldName, PirkaMessage message) {
		errorMessageStocker.addError(fieldName, message);
	}

	/**
	 * エラーメッセージストッカーのセット
	 * 
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 */
	@Deprecated
	public void setErrorMessageStocker(ErrorMessageStocker errorMessageStocker) {
		this.errorMessageStocker = errorMessageStocker;
	}

	/**
	 * フィルドマップを設定します。
	 * 
	 * @param fieldMap
	 *            フィルドマップ
	 */
	@Deprecated
	protected void setFieldMap(FieldMap fieldMap) {
		this.fieldMap = fieldMap;
	}

}
