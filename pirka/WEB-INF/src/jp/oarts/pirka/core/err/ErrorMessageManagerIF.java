package jp.oarts.pirka.core.err;

import java.io.Serializable;

/**
 * エラーメッセージマネージャーインターフェース<BR>
 * 独自のエラーメッセージやエラー強調を行うときはこのインターフェースをインプリし<BR>
 * PirkaWindow#setErrorMessageManagerメソッドでウインドウにセットします。
 * 
 * @author ito
 * 
 */
public interface ErrorMessageManagerIF extends Serializable {

	/** エラーメッセージのフィールドベース名（サフィックスを抜いた名前） */
	public static final String ERROR_MESSAGE_FIELD_BASE_NAME = "errorMessage";

	/**
	 * エラーメッセージストッカーに蓄えられているエラーから表示用のエラーメッセージを作成します。
	 * 
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 * @return 表示用のエラーメッセージ
	 */
	public String createErrorMessage(ErrorMessageStocker errorMessageStocker);

	/**
	 * createErrorMessageメソッドで作成されたエラーメッセージがHTMLタグを含まない時はtrueを返します。<BR>
	 * HTMLタグ（たとえばテーブルなど）を含む場合はfalseを返します。<BR>
	 * falseを返す時は特殊文字の変換が行なわれずにブラウザーに送信されるので注意してください。
	 */
	public boolean isWebSafeErrorMessage();

	/**
	 * エラーフィールドのスタイル取得します。
	 * 
	 * @return エラーフィールドのスタイル
	 */
	public String getNgStyle();

	/**
	 * エラーフィールドに対応するラベルのスタイル取得します。
	 * 
	 * @return エラーベルのスタイル
	 */
	public String getNgLabelStyle();

}
