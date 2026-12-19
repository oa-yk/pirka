package jp.oarts.pirka.core.app;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.kernel.FieldMap;
import jp.oarts.pirka.core.kernel.PirkaInfoPool;
import jp.oarts.pirka.core.res.PirkaFileDownloader;
import jp.oarts.pirka.core.res.PirkaRespons;
import jp.oarts.pirka.core.util.check.AutoCheckRuntimeException;
import jp.oarts.pirka.core.util.converter.StringConverter;
import jp.oarts.pirka.core.util.field.FieldItem;
import jp.oarts.pirka.core.win.PirkaWindow;

/**
 * オフライン（WEBサーバーを使用せずにJUnit等）でpirkaの画面をテスト及び表示するときに使用する エントリーポイントです。
 * 
 * @author ito
 * 
 */
public class OfflineEntryPoint implements EntryPointIF, Serializable {

	/** デフォルトのデバッグ用ブラウザ起動コマンド */
	private static final String DEBUG_BROWSER_COMMAND = "C:\\Program Files\\Internet Explorer\\iexplore.exe";

	/** シングルトン・インスタンス */
	private static OfflineEntryPoint instance = null;

	/** オールドサーブレットモード */
	private boolean oldServletMode;

	/** コントローラープロセッサーマップ */
	private Map<String, CtrlProcesser> ctrlProcesserMap;

	/** メッセージEnum */
	private Class pirkaMessageEnumClass;

	/** デバッグ表示用ブラウザ起動コマンド */
	private String debugBrowserCommand;

	/** デバッグ用テンポラリHTMLファイル */
	private File tempHtmlFile;

	/** セッションマップ */
	private Map<String, Object> sessionMap;

	/** リソースHTMLファイルのキャラクタセット名 */
	private String resourceHtmlFileCharset;

	/** ブラウザ用HTMLファイルのキャラクタセット名 */
	private String outHtmlFileCharset;

	/**
	 * new禁止のコンストラクタ
	 */
	private OfflineEntryPoint() {
		oldServletMode = false;
		ctrlProcesserMap = null;
		pirkaMessageEnumClass = null;
		debugBrowserCommand = DEBUG_BROWSER_COMMAND;
		String tempDirName = System.getProperty("java.io.tmpdir");
		tempHtmlFile = new File(tempDirName, "$$pirka.html");
		sessionMap = new HashMap<String, Object>();
		resourceHtmlFileCharset = "MS932";
		outHtmlFileCharset = "MS932";
	}

	/**
	 * インスタンスを取得します。
	 * 
	 * @return 唯一のOfflineEntryPointオブジェクトのインスタンス
	 */
	public static OfflineEntryPoint getInstance() {
		if (instance == null) {
			synchronized (OfflineEntryPoint.class) {
				if (instance == null) {
					instance = new OfflineEntryPoint();
				}
			}
		}
		return instance;
	}

	/**
	 * 新規セッション<BR>
	 * テスト時に新規にセッションを開始するときに最初に必ず呼び出してください。
	 * 
	 */
	public void startSession() {
		sessionMap.clear();
	}

	/**
	 * デバック表示用のブラウザ起動コマンドを設定します。<BR>
	 * 未設定時は『C:\Program Files\Internet Explorer\iexplore.exe』となります。
	 * 
	 * @param debugBrowserCommand
	 *            デバック表示用のブラウザ起動コマンド
	 */
	public void setDebugBrowserCommand(String debugBrowserCommand) {
		this.debugBrowserCommand = debugBrowserCommand;
	}

	/**
	 * デバッグ用テンポラリHTMLファイルを設定します。<BR>
	 * 未設定時はOSのテンポラリディレクトリに『$$pirka.html』が作成されます。
	 * 
	 * @param tempHtmlFile
	 *            デバッグ用テンポラリHTMLファイル
	 */
	public void setTempHtmlFile(File tempHtmlFile) {
		this.tempHtmlFile = tempHtmlFile;
	}

	/**
	 * 旧サーブレットモードを設定します。<BR>
	 * この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * param oldServletMode true=旧サーブレットモード
	 */
	public void setOldServletMode(boolean oldServletMode) {
		this.oldServletMode = oldServletMode;
	}

	/**
	 * エントリーポイント毎の独自のコントロラープロセッサーマップを設定します。<BR>
	 * この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @param ctrlProcesserMap
	 *            独自のコントロラープロセッサーマップ
	 */
	public void getCtrlProcesserMap(Map<String, CtrlProcesser> ctrlProcesserMap) {
		this.ctrlProcesserMap = ctrlProcesserMap;
	}

	/**
	 * PirkaMessageをインプリメントしたEnumクラスを設定します。<BR>
	 * nullを返すとエラーメッセージとしてStringを用いることができます。<BR>
	 * PirkaMessageをインプリメントしたEnumクラスを返すとエラーメッセージとしてそのEnumクラスのみ使用可能となり、<BR>
	 * Stringのエラーメッセージはランタイムエラーとなります。<BR>
	 * 
	 * @param pirkaMessageEnumClass
	 *            PirkaMessageをインプリメントしたEnumクラス
	 */
	public void getPirkaMessageEnumClass(Class pirkaMessageEnumClass) {
		this.pirkaMessageEnumClass = pirkaMessageEnumClass;
	}

	/**
	 * 設定したウインドウをブラウザに表示します。
	 * 
	 * @param window
	 *            ウインドウオブジェクト
	 * @param displaySec
	 *            表示秒数（0はブラウザを終了するまで表示します）
	 */
	public void display(PirkaRespons window, int displaySec) {
		if (window == null || !(window instanceof PirkaWindow)) {
			return;
		}
		WindowBaseData windowBaseData = new WindowBaseData();
		windowBaseData.setInstanceNo("1");
		windowBaseData.setSerialNo("");
		((PirkaWindow) window).setWindowBaseData(windowBaseData);

		try {
			FileOutputStream fos = null;

			try {
				fos = new FileOutputStream(getInstance().tempHtmlFile);
				window.writeRespons(fos);
			} finally {
				if (fos != null) {
					fos.close();
				}
			}

			InputStream stream = null;
			try {
				ProcessBuilder builder = new ProcessBuilder(getInstance().debugBrowserCommand, getInstance().tempHtmlFile.getCanonicalPath());
				Process process = builder.start();

				if (displaySec > 0) {
					Object waitObject = new Object();
					synchronized (waitObject) {
						try {
							waitObject.wait(displaySec * 1000L);
						} catch (InterruptedException e) {
							// 何もしない
						}
					}
					process.destroy();
				} else {
					stream = process.getErrorStream();
					while (true) {
						int c = stream.read();
						if (c < 0) {
							break;
						}
					}
				}
			} finally {
				if (stream != null) {
					stream.close();
				}
			}
		} catch (IOException e) {
			throw new RuntimeException("予期せぬエラーが発生しました", e);
		}

	}

	/**
	 * アクションを発行します。
	 * 
	 * @param window
	 *            アクションを発行するウインドウ
	 * @param actionName
	 *            アクション名
	 * @param index
	 *            ループ時のアクションインデックス
	 * @return 次ウインドウ
	 */
	public PirkaRespons action(PirkaRespons window, String actionName, int... index) {

		try {
			if (window == null || !(window instanceof PirkaWindow)) {
				throw new RuntimeException("windowがPirkaWindowのオブジェクトでは有りません");
			}
			if (isOldServletMode()) {
				return serviceMainOldServletProc(window, actionName, index);
			} else {
				return serviceMainProc(window, actionName, index);
			}
		} catch (Throwable e) {
			throw new RuntimeException("予期しないエラーが発生しました", e);
		}
	}

	private PirkaRespons serviceMainProc(PirkaRespons nextWindow, String actionName, int[] actionLoopIndex) throws IOException {

		boolean actionMethodNoCallFlag = false;

		do {

			clearErrorFlag(((PirkaWindow) nextWindow).getRootFieldMap()); // エラーを解除
			((PirkaWindow) nextWindow).getErrorMessageStocker().clear();

			FieldItem actionFieldItem = null;
			if (actionName != null) {
				actionFieldItem = ((PirkaWindow) nextWindow).getRootFieldItem(actionName);
			}
			if (actionFieldItem != null) {
				((PirkaWindow) nextWindow).setActionLoopIndex(actionLoopIndex);
			} else {
				((PirkaWindow) nextWindow).setActionLoopIndex(new int[0]);
			}

			PirkaWindow oldWindow = (PirkaWindow) nextWindow;

			if (actionFieldItem != null && (!actionFieldItem.getCtrl().getTagName().equalsIgnoreCase("a") || actionFieldItem.getCtrl().isSubmitFlag())) { // FORMタグのsubmit（Aタグではない）？

				// プレ処理を行なう
				nextWindow = callAction((PirkaWindow) nextWindow, PRE_ACTION_METHOD_NAME);

				if (actionFieldItem != null && actionFieldItem.getCtrl().isAutoCheck()) {
					// 自動チェック
					try {
						((PirkaWindow) nextWindow).check();
					} catch (AutoCheckRuntimeException e) {
						actionMethodNoCallFlag = true;
					}
				}
			} else {
				// プレ処理を行なう
				nextWindow = callAction((PirkaWindow) nextWindow, PRE_ACTION_METHOD_NAME);
			}

			// アクション呼び出し
			if (!actionMethodNoCallFlag && nextWindow == oldWindow) {
				try {
					if (actionFieldItem != null) {
						nextWindow = callEventAction((PirkaWindow) nextWindow, actionName);
					} else {
						// elseを呼び出す
						nextWindow = callAction((PirkaWindow) nextWindow, ELSE_ACTION_METHOD_NAME);
					}
				} catch (AutoCheckRuntimeException e) {
					// 自動チェックでエラー発生・なにもしない
				}
			}

			// ファイルダウンロード判定
			if (nextWindow == null) {
				// 一つ前の画面
				PirkaWindow returnWindow = oldWindow.getReturnWindow();
				if (returnWindow != null) {
					nextWindow = returnWindow;
				} else {
					nextWindow = oldWindow;
				}
			} else if (nextWindow instanceof PirkaFileDownloader) {
				// ファイルダウンロード
				// 何もしない
			} else {
				if (nextWindow != oldWindow) { // オブジェクト同士の比較（画面が変わらない）
					// 遷移リンクに同じクラスがあるか？
					boolean hitFlag = false;
					Class nextWindowClass = nextWindow.getClass();
					PirkaWindow tempWindow = (PirkaWindow) oldWindow;
					while (true) {
						Class tempWindowClass = tempWindow.getClass();
						if (tempWindowClass == nextWindowClass) {// クラスオブジェクト同士の比較
							((PirkaWindow) nextWindow).setReturnWindow(tempWindow.getReturnWindow());
							hitFlag = true;
							break;
						}
						tempWindow = tempWindow.getReturnWindow();
						if (tempWindow == null) {
							break;
						}
					}
					if (!hitFlag) {
						((PirkaWindow) nextWindow).setReturnWindow(oldWindow); // 戻り先をセット
					}
				}
			}

		} while (false);

		if (nextWindow instanceof PirkaWindow) {
			// 描画前処理を行なう
			callAction((PirkaWindow) nextWindow, PRE_DRAW_METHOD_NAME);
			changeLabelErrorFlag(((PirkaWindow) nextWindow).getFieldMap()); // ラベルのエラーフラグ操作

			((PirkaWindow) nextWindow).fixField();

			// シリアル番号作成＆設定（画面、セッション）
			String newSerialNo = "";

			WindowBaseData windowBaseData = new WindowBaseData();
			windowBaseData.setSerialNo(newSerialNo);
			windowBaseData.setInstanceNo("1");
			((PirkaWindow) nextWindow).setWindowBaseData(windowBaseData);

		}

		return nextWindow;
	}

	private PirkaRespons serviceMainOldServletProc(PirkaRespons nextWindow, String actionName, int[] actionLoopIndex) throws IOException {

		boolean actionMethodNoCallFlag = false;

		do {

			clearErrorFlag(((PirkaWindow) nextWindow).getRootFieldMap()); // エラーを解除
			((PirkaWindow) nextWindow).getErrorMessageStocker().clear();

			FieldItem actionFieldItem = null;
			if (actionName != null) {
				actionFieldItem = ((PirkaWindow) nextWindow).getRootFieldItem(actionName);
			}
			if (actionFieldItem != null) {
				((PirkaWindow) nextWindow).setActionLoopIndex(actionLoopIndex);
			} else {
				((PirkaWindow) nextWindow).setActionLoopIndex(new int[0]);
			}

			PirkaWindow oldWindow = (PirkaWindow) nextWindow;

			if (actionFieldItem != null && !actionFieldItem.getCtrl().getTagName().equalsIgnoreCase("a")) { // FORMタグのsubmit（Aタグではない）？

				// プレ処理を行なう
				nextWindow = callAction((PirkaWindow) nextWindow, PRE_ACTION_METHOD_NAME);

				if (actionFieldItem != null && actionFieldItem.getCtrl().isAutoCheck()) {
					// 自動チェック
					try {
						((PirkaWindow) nextWindow).check();
					} catch (AutoCheckRuntimeException e) {
						actionMethodNoCallFlag = true;
					}
				}
			} else {
				// プレ処理を行なう
				nextWindow = callAction((PirkaWindow) nextWindow, PRE_ACTION_METHOD_NAME);
			}

			// アクション呼び出し
			if (!actionMethodNoCallFlag && nextWindow == oldWindow) {
				try {
					if (actionFieldItem != null) {
						nextWindow = callEventAction((PirkaWindow) nextWindow, actionName);
					} else {
						// elseを呼び出す
						nextWindow = callAction((PirkaWindow) nextWindow, ELSE_ACTION_METHOD_NAME);
					}
				} catch (AutoCheckRuntimeException e) {
					// System.out.println("error!!");
				}
			}

			// ファイルダウンロード判定
			if (nextWindow == oldWindow) {
				// なにもしない
			} else if (nextWindow == null) {
				nextWindow = oldWindow;
			} else if (nextWindow instanceof PirkaFileDownloader) {
				// ファイルダウンロード
				// 何もしない
			} else {
				try {
					nextWindow = (PirkaWindow) nextWindow.getClass().newInstance();
				} catch (InstantiationException e) {
				} catch (IllegalAccessException e) {
				}
			}

		} while (false);

		if (nextWindow instanceof PirkaWindow) {
			// 描画前処理を行なう
			callAction((PirkaWindow) nextWindow, PRE_DRAW_METHOD_NAME);
			changeLabelErrorFlag(((PirkaWindow) nextWindow).getFieldMap()); // ラベルのエラーフラグ操作

			((PirkaWindow) nextWindow).fixField();

			// シリアル番号作成＆設定（画面、セッション）
			String newSerialNo = "";

			WindowBaseData windowBaseData = new WindowBaseData();
			windowBaseData.setSerialNo(newSerialNo);
			windowBaseData.setInstanceNo("1");
			((PirkaWindow) nextWindow).setWindowBaseData(windowBaseData);

		}

		return nextWindow;
	}

	/**
	 * 全てのフィールドのエラーを解除する
	 * 
	 * @param rootFieldMap
	 *            ルートフィールドマップ
	 */
	private void clearErrorFlag(Map<String, FieldItem> rootFieldMap) {
		for (String fieldName : rootFieldMap.keySet()) {
			rootFieldMap.get(fieldName).setErrorFlag(false);
		}
	}

	/**
	 * アクションメソッドの呼び出し
	 * 
	 * @param window
	 *            ウィンドウ
	 * @param name
	 *            アクションフィールド名
	 * @return 次にブラウザへ送信するレスポンスオブジェクト
	 */
	private PirkaRespons callEventAction(PirkaWindow window, String name) {

		FieldItem fieldItem = window.getRootFieldItem(name);
		if (fieldItem != null) {
			HtmlCtrlParts ctrlParts = fieldItem.getCtrl();

			if (ctrlParts != null) {
				CtrlProcesser ctrlProcesser = ctrlParts.getCtrlProcesser();
				if (ctrlProcesser != null && ctrlProcesser.isActionCtrl()) {
					Method method = PirkaInfoPool.getMethod(window, ctrlParts.getBaseName());
					if (method == null) {
						return window;
					}
					try {
						if (method.getReturnType() == null || method.getReturnType() == void.class) {
							method.invoke(window);
							return window;
						}
						return (PirkaRespons) method.invoke(window);
					} catch (IllegalArgumentException e) {
						throw new RuntimeException("アクションメソッドの呼び出しに失敗しました " + name, e);
					} catch (IllegalAccessException e) {
						throw new RuntimeException("アクションメソッドの呼び出しに失敗しました " + name, e);
					} catch (InvocationTargetException e) {
						if (e.getCause() instanceof AutoCheckRuntimeException) {
							throw (AutoCheckRuntimeException) e.getCause();
						} else {
							throw new RuntimeException("アクションメソッドの呼び出しに失敗しました " + name, e);
						}
					}
				}
			}
		}
		return window;
	}

	/**
	 * その他のアクションメソッドの呼び出し
	 * 
	 * @param window
	 *            ウィンドウ
	 * @param name
	 *            アクションフィールド名
	 * @return 次にブラウザへ送信するレスポンスオブジェクト
	 */
	private PirkaRespons callAction(PirkaWindow window, String name) {

		Method method = PirkaInfoPool.getMethod(window, name);
		if (method == null) {
			return window;
		}
		try {
			if (method.getReturnType() == null || method.getReturnType() == void.class) {
				method.invoke(window);
				return window;
			}
			return (PirkaRespons) method.invoke(window);
		} catch (IllegalArgumentException e) {
			throw new RuntimeException("アクションメソッドの呼び出しに失敗しました " + name, e);
		} catch (IllegalAccessException e) {
			throw new RuntimeException("アクションメソッドの呼び出しに失敗しました " + name, e);
		} catch (InvocationTargetException e) {
			if (e.getCause() instanceof AutoCheckRuntimeException) {
				throw (AutoCheckRuntimeException) e.getCause();
			} else {
				throw new RuntimeException("アクションメソッドの呼び出しに失敗しました " + name, e);
			}
		}
	}

	/**
	 * ラベルのエラーフラグを更新する
	 * 
	 * @param fieldMap
	 *            フィールドマップ
	 */
	private void changeLabelErrorFlag(FieldMap fieldMap) {
		changeLabelErrorFlagMain(fieldMap, fieldMap, "");
	}

	/**
	 * ラベルのエラーフラグを更新メイン処理
	 * 
	 * @param baseFieldMap
	 *            ベースのフィールドマップ
	 * @param fieldMap
	 *            フィールドマップ
	 * @param suffix
	 *            サッフィクス
	 */
	private void changeLabelErrorFlagMain(FieldMap baseFieldMap, FieldMap fieldMap, String suffix) {

		String[] fieldNames = fieldMap.getFieldNames();
		for (String fieldName : fieldNames) {
			FieldItem fieldItem = fieldMap.getFieldItem(fieldName);
			String forId = fieldItem.getCtrl().getOptionMap().get("for");
			if (forId != null) {
				if (fieldItem.getCtrl().isSuffix()) {
					forId = forId + suffix;
				}
				boolean errorFlag = isErrorId(baseFieldMap, forId);
				fieldItem.setErrorFlag(errorFlag);
			}
			if (fieldItem.getCtrl().getCtrlProcesser().isLoop() && fieldItem.getValue() != null && fieldItem.getValue() instanceof List) {
				List<FieldMap> list = (List<FieldMap>) fieldItem.getValue();
				int index = 0;
				for (FieldMap childMap : list) {
					changeLabelErrorFlagMain(baseFieldMap, childMap, suffix + '$' + index);
					index++;
				}

			}
		}

	}

	/**
	 * エラーID確認
	 * 
	 * @param baseFieldMap
	 *            ベースフィールドマップ
	 * @param id
	 *            ID
	 * @return true=エラー
	 */
	private boolean isErrorId(FieldMap baseFieldMap, String id) {

		return isErrorIdMain(baseFieldMap, id, "");

	}

	/**
	 * エラーID確認メイン処理
	 * 
	 * @param baseFieldMap
	 *            ベースフィールドマップ
	 * @param id
	 *            ID
	 * @param suffix
	 *            サフィックス
	 * @return true=エラー
	 */
	private boolean isErrorIdMain(FieldMap baseFieldMap, String id, String suffix) {

		String[] fieldNames = baseFieldMap.getFieldNames();
		for (String fieldName : fieldNames) {
			FieldItem fieldItem = baseFieldMap.getFieldItem(fieldName);
			String targetId = fieldItem.getCtrl().getOptionMap().get("id");
			if (targetId != null) {
				if (fieldItem.getCtrl().isSuffix()) {
					targetId = targetId + suffix;
				}
				if (id.equals(targetId)) {
					if (fieldItem.isErrorFlag()) {
						return true;
					}
				}
			}
			if (fieldItem.getCtrl().getCtrlProcesser().isLoop() && fieldItem.getValue() != null && fieldItem.getValue() instanceof List) {
				List<FieldMap> list = (List<FieldMap>) fieldItem.getValue();
				int index = 0;
				for (FieldMap childMap : list) {
					if (isErrorIdMain(childMap, id, suffix + '$' + index)) {
						return true;
					}
					index++;
				}

			}
		}
		return false;
	}

	// ////////////////////////////////////////////////////////////////////////////////

	/**
	 * エントリーポイント毎の独自のコントロラープロセッサーマップを戻します。<BR>
	 * この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @return 独自のコントロラープロセッサーマップ
	 */
	public Map<String, CtrlProcesser> getCtrlProcesserMap() {
		return ctrlProcesserMap;
	}

	/**
	 * URLの別名を取得します。 <BR>
	 * この別名URLは2回目以降の画面表示時のブラウザーにURL表示に使用されます。 <BR>
	 * デフォルトはパッケージ＋クラス名称 この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @return 別名URL
	 */
	public String getUrlAlias() {
		return "offline";
	}

	/**
	 * PirkaMessageをインプリメントしたEnumクラスを返します。<BR>
	 * nullを返すとエラーメッセージとしてStringを用いることができます。<BR>
	 * PirkaMessageをインプリメントしたEnumクラスを返すとエラーメッセージとしてそのEnumクラスのみ使用可能となり、<BR>
	 * Stringのエラーメッセージはランタイムエラーとなります。<BR>
	 * 
	 * @return PirkaMessageをインプリメントしたEnumクラス
	 */
	public Class getPirkaMessageEnumClass() {
		return pirkaMessageEnumClass;
	}

	/**
	 * 旧サーブレットモードかを確認します。<BR>
	 * この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @return true=旧サーブレットモード
	 */
	public boolean isOldServletMode() {
		return oldServletMode;
	}

	/**
	 * セションに保存
	 * 
	 * @param keyName
	 *            キー名
	 * @param object
	 *            保存オジェクト
	 */
	public void putSession(String keyName, Object object) {
		sessionMap.put(keyName, object);
	}

	/**
	 * セションから取り出す
	 * 
	 * @param keyName
	 *            キー名
	 * @return 保存されていたオジェクト
	 */
	public Object getSession(String keyName) {
		return sessionMap.get(keyName);
	}

	/**
	 * リソースHTMLファイルのキャラクターセットを設定します。<BR>
	 * デフォルトではMS932が設定されています。
	 * 
	 * @param resourceHtmlFileCharset
	 *            キャラクターセット名
	 */
	public void setResourceHtmlFileCharset(String resourceHtmlFileCharset) {
		this.resourceHtmlFileCharset = resourceHtmlFileCharset;
	}

	/**
	 * ブラウザーに送信する（テンポラリディレクトリに出力される）HTMLイメージのキャラクターセットを設定します。<BR>
	 * デフォルトではMS932が設定されています。
	 * 
	 * @param outHtmlFileCharset
	 *            キャラクターセット名
	 */
	public void setHtmlStringCharset(String outHtmlFileCharset) {
		this.outHtmlFileCharset = outHtmlFileCharset;
	}

	/**
	 * リソースHTMLファイルのキャラクターセットを取得します。<BR>
	 * 通常は使用しません。
	 * 
	 * @return キャラクターセット名
	 */
	@Deprecated
	public String getResourceHtmlFileCharset() {
		return resourceHtmlFileCharset;
	}

	/**
	 * ブラウザーに送信するHTMLイメージのキャラクターセットを取得します。<BR>
	 * 通常は使用しません。
	 * 
	 * @return キャラクターセット名
	 */
	@Deprecated
	public String getHtmlStringCharset() {
		return outHtmlFileCharset;
	}

	/**
	 * ブラウザーに送信するレスポンスヘッダのキャラクタセットを取得します。<BR>
	 * 通常は使用しません。
	 * 
	 * @return キャラクターセット名
	 */
	@Deprecated
	public String getResponsHeaderCharset() {
		return "Shift-jis";
	}

	/**
	 * ブラウザー入力文字列コンバーター取得<BR>
	 * ブラウザーで入力された文字列に全画面共通な文字変換が必要な時にオーバーライドして<BR>
	 * 独自の文字列コンバーターを戻してください。<BR>
	 * デフォルトでは無変換です。
	 * 
	 * @return 文字列コンバータ
	 */
	public StringConverter getInputStringConverter() {
		return DefaultStringConverter.getInstance();
	}

	/**
	 * ブラウザー出力文字列コンバーター取得<BR>
	 * ブラウザーへ出力される文字列に全画面共通な文字変換が必要な時にオーバーライドして<BR>
	 * 独自の文字列コンバーターを戻してください。<BR>
	 * デフォルトでは無変換です。
	 * 
	 * @return 文字列コンバータ
	 */
	public StringConverter getOutputStringConverter() {
		return DefaultStringConverter.getInstance();
	}

	/**
	 * 初画面表示のときはセッションをクリアするかの確認<br>
	 * 
	 * @return true=クリアする、false=クリアしない
	 */
	public boolean isClearSessionAtInitScreen(){
		return true;
	}

}
