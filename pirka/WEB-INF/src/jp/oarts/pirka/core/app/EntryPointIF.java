package jp.oarts.pirka.core.app;

import java.util.Map;

import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.util.converter.StringConverter;

public interface EntryPointIF {

	/** HTML描画（作成）の前に呼び出されるメソッド名 */
	public static final String PRE_DRAW_METHOD_NAME = "preDraw";

	/** 全てのアクションメソッドが呼ばれる前に呼び出されるメソッド名 */
	public static final String PRE_ACTION_METHOD_NAME = "onPre";

	/** 未定義のSUBMITが発行された時のアクションメソッド名 */
	public static final String ELSE_ACTION_METHOD_NAME = "onElse";

	/**
	 * エントリーポイント毎の独自のコントロラープロセッサーマップを戻します。<BR>
	 * この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @return 独自のコントロラープロセッサーマップ
	 */
	public Map<String, CtrlProcesser> getCtrlProcesserMap();

	/**
	 * URLの別名を取得します。 <BR>
	 * この別名URLは2回目以降の画面表示時のブラウザーにURL表示に使用されます。 <BR>
	 * デフォルトはパッケージ＋クラス名称 この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @return 別名URL
	 */
	public String getUrlAlias();

	/**
	 * PirkaMessageをインプリメントしたEnumクラスを返します。<BR>
	 * nullを返すとエラーメッセージとしてStringを用いることができます。<BR>
	 * PirkaMessageをインプリメントしたEnumクラスを返すとエラーメッセージとしてそのEnumクラスのみ使用可能となり、<BR>
	 * Stringのエラーメッセージはランタイムエラーとなります。<BR>
	 * 
	 * @return PirkaMessageをインプリメントしたEnumクラス
	 */
	public Class getPirkaMessageEnumClass();

	/**
	 * 旧サーブレットモードかを確認します。<BR>
	 * この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @return true=旧サーブレットモード
	 */
	public boolean isOldServletMode();

	/**
	 * セションに保存
	 * 
	 * @param keyName
	 *            キー名
	 * @param object
	 *            保存オジェクト
	 */
	public void putSession(String keyName, Object object);

	/**
	 * セションから取得
	 * 
	 * @param keyName
	 *            キー名
	 * @return 保存されていたオジェクト
	 */
	public Object getSession(String keyName);

	/**
	 * リソースHTMLファイルのキャラクターセットを取得します。<BR>
	 * 
	 * @return キャラクターセット名
	 */
	public String getResourceHtmlFileCharset();

	/**
	 * ブラウザーに送信するHTMLイメージのキャラクターセットを取得します。
	 * 
	 * @return キャラクターセット名
	 */
	public String getHtmlStringCharset();

	/**
	 * ブラウザーに送信するレスポンスヘッダのキャラクタセットを取得します。
	 * 
	 * @return キャラクターセット名
	 */
	public String getResponsHeaderCharset();

	/**
	 * ブラウザー入力文字列コンバーター取得<BR>
	 * ブラウザーで入力された文字列に全画面共通な文字変換が必要な時にオーバーライドして<BR>
	 * 独自の文字列コンバーターを戻してください。<BR>
	 * デフォルトでは無変換です。
	 * 
	 * @return 文字列コンバータ
	 */
	public StringConverter getInputStringConverter();

	/**
	 * ブラウザー出力文字列コンバーター取得<BR>
	 * ブラウザーへ出力される文字列に全画面共通な文字変換が必要な時にオーバーライドして<BR>
	 * 独自の文字列コンバーターを戻してください。<BR>
	 * デフォルトでは無変換です。
	 * 
	 * @return 文字列コンバータ
	 */
	public StringConverter getOutputStringConverter();

	/**
	 * 初画面表示のときはセッションをクリアするかの確認
	 * 
	 * @return true=クリアする、false=クリアしない
	 */
	public boolean isClearSessionAtInitScreen();
}
