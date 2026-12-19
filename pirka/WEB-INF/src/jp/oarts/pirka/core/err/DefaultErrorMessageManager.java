package jp.oarts.pirka.core.err;

import java.util.List;

import jp.oarts.pirka.core.analyzer.html.HtmlTools;

/**
 * pirkaデフォルトのエラーメッセージマネージャー
 * 
 * @author ito
 * 
 */
public class DefaultErrorMessageManager implements ErrorMessageManagerIF {

	/** 自インスタンス */
	public static final DefaultErrorMessageManager MANAGER = new DefaultErrorMessageManager();

	/**
	 * エラーメッセージストッカーに蓄えられているエラーから表示用のエラーメッセージを作成します。
	 * 
	 * @param errorMessageStocker
	 *            エラーメッセージストッカー
	 * @return 表示用のエラーメッセージ
	 */
	public String createErrorMessage(ErrorMessageStocker errorMessageStocker) {

		StringBuilder sb = new StringBuilder();
		List<ErrorMessageItem> list = errorMessageStocker.getErrorMessageList();

		for (ErrorMessageItem item : list) {
			if (sb.length() > 0) {
				sb.append("<br>");
			}

			if (item.getFieldName() != null && item.getFieldName().length() > 0) {
				sb.append(HtmlTools.webStringWithSpace(item.getFieldName()));
				sb.append(HtmlTools.webStringWithSpace(" ： "));
			}
			if (item.getPirkaMessage() == null) {
				sb.append(HtmlTools.webStringWithSpace(item.getMessage()));
			} else {
				String code = item.getPirkaMessage().getErrorCode();
				String message = item.getPirkaMessage().getErrorMessage();
				if (code == null || code.length() <= 0) {
					sb.append(HtmlTools.webStringWithSpace(message));
				} else {
					sb.append(HtmlTools.webStringWithSpace(code));
					sb.append(HtmlTools.webStringWithSpace(" "));
					sb.append(HtmlTools.webStringWithSpace(message));
				}
			}
		}

		return sb.toString();
	}

	/**
	 * createErrorMessageメソッドで作成されたエラーメッセージがHTMLタグを含まない時はtrueを返します。<BR>
	 * HTMLタグ（たとえばテーブルなど）を含む場合はfalseを返す。<BR>
	 * falseを返す時は特殊文字の変換が行なわれずにブラウザーに送信されるので注意すること。
	 */
	public boolean isWebSafeErrorMessage() {
		return false;
	}

	/**
	 * エラーフィールドのスタイル取得します。 デフォルトはbackground-color: #ff8080です。
	 * 
	 * @return エラーフィールドのスタイル
	 */
	public String getNgStyle() {
		return "background-color: #ff8080";
	}

	/**
	 * エラーフィールドに対応するラベルのスタイル取得します。 デフォルトはcolor: #ff8080です。
	 * 
	 * @return エラーベルのスタイル
	 */
	public String getNgLabelStyle() {
		return "color: #ff8080";
	}

}
