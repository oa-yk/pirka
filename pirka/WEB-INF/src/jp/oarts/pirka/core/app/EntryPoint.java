package jp.oarts.pirka.core.app;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import jp.oarts.pirka.core.ajax.ResponseData;
import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.kernel.FieldMap;
import jp.oarts.pirka.core.kernel.PirkaImage;
import jp.oarts.pirka.core.kernel.PirkaInfoPool;
import jp.oarts.pirka.core.kernel.PirkaThreadMap;
import jp.oarts.pirka.core.kernel.PirkaUploadManager;
import jp.oarts.pirka.core.res.PirkaFileDownloader;
import jp.oarts.pirka.core.res.PirkaFileDownloaderFromBytes;
import jp.oarts.pirka.core.res.PirkaImageDownloader;
import jp.oarts.pirka.core.res.PirkaRespons;
import jp.oarts.pirka.core.util.check.AutoCheckRuntimeException;
import jp.oarts.pirka.core.util.converter.StringConverter;
import jp.oarts.pirka.core.util.field.FieldItem;
import jp.oarts.pirka.core.win.FatalErrorDefaultWindow;
import jp.oarts.pirka.core.win.PirkaFatalErrorWindow;
import jp.oarts.pirka.core.win.PirkaWindow;
import jp.oarts.pirka.core.win.SessionTimeoutDefaultWindow;

/**
 * Servletエントリーポイント
 * 
 * @author ito
 * 
 */
public abstract class EntryPoint extends HttpServlet implements Serializable, EntryPointIF {

	// URL又はリクエストに格納されるキー項目 //////////////////////////////////////////////////////////////

	/** ピリカマーク ブラウザーから戻されるリクエスト（新規以外）には必ずこの文字が格納されている */
	public static final String REQ_PIRKA_MARK = "__PIRKA__";

	/** リンクリエスト */
	public static final String REQ_LINK = REQ_PIRKA_MARK + "LINK__";

	/** フォームリエスト */
	public static final String REQ_FORM = REQ_PIRKA_MARK + "FORM__";

	/** イメージリクエスト */
	public static final String REQ_IMAGE = REQ_PIRKA_MARK + "IMG__";

	/** Ajaxリクエスト */
	public static final String REQ_AJAX = REQ_PIRKA_MARK + "AJAX__";

	/** インスタンス番号 */
	public static final String REQ_INSTANCE = REQ_PIRKA_MARK + "INS__";

	/** シリアル番号 */
	public static final String REQ_SERIALNO = REQ_PIRKA_MARK + "SNO__";

	/** Aタグでのサブミット名 */
	public static final String REQ_A_SUBMIT = REQ_PIRKA_MARK + "A_SUBMIT__";

	// セッションに格納されるキー項目 //////////////////////////////////////////////////////////////
	/** セッション内のピリカマーク */
	private static final String SESSION_PIRKA_MARK = "__PIRKA__";

	/** インスタンス格納用 */
	private static final String SESSION_INSTANCE = SESSION_PIRKA_MARK + "INSTANCE__";

	/** 最大インスタンス番号 */
	// private static final String SESSION_MAX_INSTANCE_NO = SESSION_PIRKA_MARK + "MAX_INSTANCE_NO__";
	/** セッション番号格納用 */
	private static final String SESSION_SERIALNO = SESSION_PIRKA_MARK + "SERIAL_NO__";

	/** エラー発生フラグ */
	private static final String SESSION_ERROR_FLAG = SESSION_PIRKA_MARK + "ERROR_FLAG__";

	// その他 //////////////////////////////////////////////////////////////////////////////////////

	/**
	 * サーブレットのサービス受け取り用のメソドです。 フレームワークが使用します。（通常は使用しません）
	 */
	@Deprecated
	public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		serviceMain(req, res);
	}

	/**
	 * サーブレットのサービス受け取り用のメソドです。 フレームワークが使用します。（通常は使用しません）
	 */
	@Deprecated
	public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		serviceMain(req, res);
	}

	/**
	 * サーブレットのサービス受け取り用のメソドです。 フレームワークが使用します。（通常は使用しません）
	 */
	@Deprecated
	public void serviceMain(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

		try {
			// セションチェック
			boolean newSessionFlag = false;
			HttpSession session = req.getSession(false);
			if (session == null) {
				newSessionFlag = true;
				session = req.getSession(true);
			}

			PirkaThreadMap.setEntryPointObject(this);
			PirkaThreadMap.setServletPartam(req, res, session);

			PirkaRespons pirkaRespons = null;

			try {

				// リクエストマップ
				Map<String, String[]> reqMap = new HashMap<String, String[]>();

				// アップロードファイルリスト
				List<Long> uploadFileList = new ArrayList<Long>();

				// リクエスト解析
				ReqParser.parser(req, reqMap, uploadFileList);

				try {
					if (reqMap.containsKey(REQ_AJAX)) {// Ajax要求？
						pirkaRespons = serviceMainAjaxProc(newSessionFlag, session, req, res, reqMap, uploadFileList);
					} else if (reqMap.containsKey(REQ_IMAGE)) {// イメージ要求？
						pirkaRespons = serviceMainImageProc(newSessionFlag, session, req, res, reqMap, uploadFileList);
					} else {
						inputDataConvert(reqMap);
						if (isOldServletMode()) {
							pirkaRespons = serviceMainOldServletProc(newSessionFlag, session, req, res, reqMap, uploadFileList);
						} else {
							pirkaRespons = serviceMainProc(newSessionFlag, session, req, res, reqMap, uploadFileList);
						}
					}

				} finally {
					// uploadFile delete
					PirkaUploadManager.deleteFile(uploadFileList);
				}

				// if (pirkaRespons == null) {
				// throw new RuntimeException("レスポンスが存在しません");
				// }

			} catch (Throwable e) {
				// e.printStackTrace();
				pirkaRespons = getFatalErrorWindow();// フェータルエラー
				if (pirkaRespons instanceof PirkaFatalErrorWindow) {
					((PirkaFatalErrorWindow) pirkaRespons).setError(e);
				}
				setErrorFlag(PirkaThreadMap.getSession(), true);
			}

			// レスポンスを返す
			if (pirkaRespons != null) {
				pirkaRespons.remakeHeader(res);
				OutputStream out = null;
				try {
					out = res.getOutputStream();
					if (pirkaRespons != null) {
						pirkaRespons.writeRespons(out);
						out.flush();
					}
				} finally {
					if (out != null) {
						out.close();
					}
				}
			}
		} finally {
			PirkaThreadMap.removeEntryPointObject();
			PirkaThreadMap.removeServletParam();
		}

	}

	private void inputDataConvert(Map<String, String[]> reqMap) {
		StringConverter converter = getInputStringConverter();
		for (String key : reqMap.keySet()) {
			String[] values = reqMap.get(key);
			if (values != null) {
				for (int i = 0; i < values.length; i++) {
					values[i] = converter.convert(values[i]);
				}
			}
		}
	}

	/**
	 * Ajax処理<BR>
	 * フレームワークが使用します。（通常は使用しません）
	 * 
	 * @param newSessionFlag
	 *            新規にセッションが作成されたときはtrue
	 * @param session
	 *            セッション
	 * @param req
	 *            リクエスト
	 * @param res
	 *            レスポンス
	 * @param reqMap
	 *            リクエストマップ
	 * @param uploadFileList
	 *            アップロードファイルリスト
	 * @return レスポンスオブジェクト
	 * @throws ServletException
	 * @throws IOException
	 */
	@Deprecated
	protected PirkaRespons serviceMainAjaxProc(boolean newSessionFlag, HttpSession session, HttpServletRequest req, HttpServletResponse res, Map<String, String[]> reqMap, List<Long> uploadFileList)
			throws ServletException, IOException {

		HashMap<String, String[]> params = new HashMap<String, String[]>();
		for (String key : reqMap.keySet()) {
			String[] values = reqMap.get(key);
			if (values == null) {
				params.put(decodeUnicodeEscp(key), new String[0]);
			} else {
				for (int i = 0; i < values.length; i++) {
					values[i] = decodeUnicodeEscp(values[i]);
				}
				params.put(decodeUnicodeEscp(key), values);
			}
		}
		inputDataConvert(params);

		PirkaRespons respons = new PirkaFileDownloaderFromBytes("", new byte[0]); // デフォルトは空

		if (session != null) {
			// イメージ名、インスタンス番号取得
			String ajaxName = getSingleReqParam(params, REQ_AJAX);
			String instanceNo = getSingleReqParam(params, REQ_INSTANCE);

			if (ajaxName != null && instanceNo != null) {
				// セション及びリクエストからシリアル番号を取得
				String sessionSerialNo = getSerialNoFromSession(session, instanceNo);
				String reqSerialNo = getSingleReqParam(reqMap, REQ_SERIALNO);

				// シリアル番号チェック
				if (sessionSerialNo != null && reqSerialNo != null && reqSerialNo.equals(sessionSerialNo)) {
					// 前回画面オブジェクトの取得
					PirkaWindow window = getWindowObjectFromSession(session, instanceNo);
					if (window != null) {
						// 整合正チェック（シリアル番号からクラス名を取り出し、それは前回画面と同じかのチェック）
						String className = getClassNameFromSerialNo(reqSerialNo);
						if (className != null && className.equals(window.getClass().getName())) {

							FieldItem fieldItem = window.getRootFieldItem(ajaxName);
							if (fieldItem != null && fieldItem.getCtrl() != null && fieldItem.getCtrl().getAjaxScript() != null) {
								boolean firstFlag = true;
								ResponseData resMap = fieldItem.getCtrl().getAjaxScript().run(params);
								StringBuilder sb = new StringBuilder();
								sb.append("{\n");
								if (resMap != null) {
									for (String key : resMap.keySet()) {
										String value = resMap.get(key);
										if (value == null) {
											value = "";
										}
										if (!firstFlag) {
											sb.append(",\n");
										} else {
											firstFlag = false;
										}
										sb.append('\"');
										sb.append(key);
										sb.append("\": \"");
										sb.append(getOutputStringConverter().convert(value));
										sb.append('\"');
									}
								}
								sb.append("\n}\n");
								byte[] buffer = sb.toString().getBytes("UTF-8");
								if (buffer != null) {
									respons = new PirkaFileDownloaderFromBytes("", "text/plain", buffer);
								}
							}
						}
					}
				}
			}
		}
		return respons;
	}

	private String decodeUnicodeEscp(String str) {

		StringBuilder sb = new StringBuilder();
		int i = 0;
		while (i < str.length()) {
			char c = str.charAt(i);
			if (c != '\\') {
				sb.append(c);
				i++;
			} else {
				if (i <= (str.length() - 6) && str.charAt(i + 1) == 'u') {
					char hex = '.';
					String hexStr = str.substring(i + 2, i + 6);
					try {
						hex = (char) Integer.parseInt(hexStr, 16);
						sb.append(hex);
						i += 6;
					} catch (NumberFormatException e) {
						sb.append(c);
						i++;
					}
				} else {
					sb.append(c);
					i++;
				}
			}

		}
		return sb.toString();

	}

	/**
	 * イメージ処理<BR>
	 * フレームワークが使用します。（通常は使用しません）
	 * 
	 * @param newSessionFlag
	 *            新規にセッションが作成されたときはtrue
	 * @param session
	 *            セッション
	 * @param req
	 *            リクエスト
	 * @param res
	 *            レスポンス
	 * @param reqMap
	 *            リクエストマップ
	 * @param uploadFileList
	 *            アップロードファイルリスト
	 * @return レスポンスオブジェクト
	 * @throws ServletException
	 * @throws IOException
	 */
	@Deprecated
	protected PirkaRespons serviceMainImageProc(boolean newSessionFlag, HttpSession session, HttpServletRequest req, HttpServletResponse res, Map<String, String[]> reqMap, List<Long> uploadFileList)
			throws ServletException, IOException {

		PirkaRespons respons = new PirkaFileDownloaderFromBytes("", new byte[0]); // デフォルトは空

		if (session != null) {
			// イメージ名、インスタンス番号取得
			String imageName = getSingleReqParam(reqMap, REQ_IMAGE);
			String instanceNo = getSingleReqParam(reqMap, REQ_INSTANCE);

			if (imageName != null && instanceNo != null) {
				// セション及びリクエストからシリアル番号を取得
				String sessionSerialNo = getSerialNoFromSession(session, instanceNo);
				String reqSerialNo = getSingleReqParam(reqMap, REQ_SERIALNO);

				// シリアル番号チェック
				if (sessionSerialNo != null && reqSerialNo != null && reqSerialNo.equals(sessionSerialNo)) {
					// 前回画面オブジェクトの取得
					PirkaWindow window = getWindowObjectFromSession(session, instanceNo);
					if (window != null) {
						// 整合正チェック（シリアル番号からクラス名を取り出し、それは前回画面と同じかのチェック）
						String className = getClassNameFromSerialNo(reqSerialNo);
						if (className != null && className.equals(window.getClass().getName())) {

							FieldItem fieldItem = window.getRootFieldItem(imageName);
							if (fieldItem != null && fieldItem.getCtrl() != null && fieldItem.getCtrl().getImage() != null) {

								PirkaImage image = fieldItem.getCtrl().getImage();
								byte[] buffer = image.getImage();
								if (buffer != null) {
									respons = new PirkaImageDownloader(image.getMimeType(), buffer);
								}
							}
						}
					}
				}
			}
		}
		return respons;
	}

	/**
	 * 通常リクエスト処理<BR>
	 * フレームワークが使用します。（通常は使用しません）
	 * 
	 * @param newSessionFlag
	 *            新規にセッションが作成されたときはtrue
	 * @param session
	 *            セッション
	 * @param req
	 *            リクエスト
	 * @param res
	 *            レスポンス
	 * @param reqMap
	 *            リクエストマップ
	 * @param uploadFileList
	 *            アップロードファイルリスト
	 * @return レスポンスオブジェクト
	 * @throws ServletException
	 * @throws IOException
	 */
	@Deprecated
	protected PirkaRespons serviceMainProc(boolean newSessionFlag, HttpSession session, HttpServletRequest req, HttpServletResponse res, Map<String, String[]> reqMap, List<Long> uploadFileList)
			throws ServletException, IOException {

		synchronized (session) {
			return serviceMainProcAsync(newSessionFlag, session, req, res, reqMap, uploadFileList);
		}
	}

	/**
	 * 通常リクエスト処理(セションで同期領域の中)<BR>
	 * フレームワークが使用します。（通常は使用しません）
	 * 
	 * @param newSessionFlag
	 *            新規にセッションが作成されたときはtrue
	 * @param session
	 *            セッション
	 * @param req
	 *            リクエスト
	 * @param res
	 *            レスポンス
	 * @param reqMap
	 *            リクエストマップ
	 * @param uploadFileList
	 *            アップロードファイルリスト
	 * @return レスポンスオブジェクト
	 * @throws ServletException
	 * @throws IOException
	 */
	@Deprecated
	protected PirkaRespons serviceMainProcAsync(boolean newSessionFlag, HttpSession session, HttpServletRequest req, HttpServletResponse res, Map<String, String[]> reqMap, List<Long> uploadFileList)
			throws ServletException, IOException {

		PirkaRespons nextWindow = null;
		String instanceNo = "";
		boolean actionMethodNoCallFlag = false;

		do {

			// 初期画面確認
			boolean initWindowFlag = false;
			// セッションチェック取り出し
			if (newSessionFlag) {
				if (isErrorFlag(session)) {
					initWindowFlag = true;
				} else {
					if (reqMap.containsKey(REQ_PIRKA_MARK)) {
						nextWindow = getSessionTimeoutWindow();// セッションタイムオーバー
						setErrorFlag(session, true);
						break;
					} else {
						initWindowFlag = true;
					}
				}
			} else {
				if (isErrorFlag(session)) {
					initWindowFlag = true;
				} else {
					if (!reqMap.containsKey(REQ_PIRKA_MARK)) {
						initWindowFlag = true;
					}
				}
			}

			// インスタンス番号取得
			instanceNo = getSingleReqParam(reqMap, REQ_INSTANCE);
			if (initWindowFlag) { // ピリカマークがあるか？無い時は新規アクセスとする
				if (instanceNo == null || instanceNo.length() <= 0) {
					// 初画面を使用するときはセッションを一度無効化し再作成する(セッションハイジャック防止)
					if(isClearSessionAtInitScreen()){
						session.invalidate();
						session = req.getSession(true);
					}
					PirkaThreadMap.setServletPartam(req, res, session);

					instanceNo = "";
					setErrorFlag(session, false);
					nextWindow = getInitWindow(reqMap);
					break;
				} else {
					nextWindow = getSubWindow(reqMap);
					break;
				}
			}

			// セション及びリクエストからシリアル番号を取得
			String sessionSerialNo = getSerialNoFromSession(session, instanceNo);
			String reqSerialNo = getSingleReqParam(reqMap, REQ_SERIALNO);

			// シリアル番号チェック
			if (sessionSerialNo == null || reqSerialNo == null) {
				nextWindow = getSessionTimeoutWindow(); // セッションタイムオーバー
				setErrorFlag(session, true);
				break;
				// シリアル番号チェック
			} else if (!reqSerialNo.equals(sessionSerialNo)) {
				// 前回画面オブジェクトの取得
				nextWindow = getWindowObjectFromSession(session, instanceNo);
				if (nextWindow == null) {
					throw new RuntimeException("セション内に前回のウィンドウクラスが見つかりません ");
				}
				return nextWindow;
			} else {
				// 前回画面オブジェクトの取得
				nextWindow = getWindowObjectFromSession(session, instanceNo);
				if (nextWindow == null) {
					throw new RuntimeException("セション内に前回のウィンドウクラスが見つかりません ");
				}

				// 整合正チェック（シリアル番号からクラス名を取り出し、それは前回画面と同じかのチェック）
				String className = getClassNameFromSerialNo(reqSerialNo);
				if (className == null || !className.equals(nextWindow.getClass().getName())) {
					throw new RuntimeException("セッション内のウィンドウとリクエストウィンドウが違います インスタンス番号=" + instanceNo);
				}
			}

			clearErrorFlag(((PirkaWindow) nextWindow).getRootFieldMap()); // エラーを解除
			((PirkaWindow) nextWindow).getErrorMessageStocker().clear();

			String actionName = getActionName((PirkaWindow) nextWindow, reqMap); // アクション名を取得
			FieldItem actionFieldItem = null;
			if (actionName != null) {
				actionFieldItem = ((PirkaWindow) nextWindow).getRootFieldItem(actionName);
			}
			if (actionFieldItem != null) {
				setActionLoopIndex((PirkaWindow) nextWindow, actionName, actionFieldItem.getLoopDeepLevel());
			} else {
				((PirkaWindow) nextWindow).setActionLoopIndex(new int[0]);
			}

			String mark = getSingleReqParam(reqMap, REQ_PIRKA_MARK);

			PirkaWindow oldWindow = (PirkaWindow) nextWindow;

			if (REQ_FORM.equals(mark)) { // FORMタグのsubmit（Aタグではない）？

				// データ取り出しフィールドマップにセット
				getReqValue(((PirkaWindow) nextWindow).getFieldMap(), reqMap);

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
			String newSerialNo = createSerialNo((PirkaWindow) nextWindow);
			setSerialNoToSession(session, instanceNo, newSerialNo);

			WindowBaseData windowBaseData = new WindowBaseData();
			windowBaseData.setSerialNo(newSerialNo);
			windowBaseData.setInstanceNo(instanceNo);
			((PirkaWindow) nextWindow).setWindowBaseData(windowBaseData);

			// インスタンスにこの画面のオブジェクト格納
			setWindowObjectToSession(session, instanceNo, (PirkaWindow) nextWindow);
		}
		// Object wait = new Object();
		// synchronized (wait) {
		// try {
		// wait.wait(5000);
		// } catch (InterruptedException e) {
		// }
		// }
		return nextWindow;
	}

	/**
	 * 通常リクエスト処理(旧サーブレットモード)<BR>
	 * フレームワークが使用します。（通常は使用しません）
	 * 
	 * @param newSessionFlag
	 *            新規にセッションが作成されたときはtrue
	 * @param session
	 *            セッション
	 * @param req
	 *            リクエスト
	 * @param res
	 *            レスポンス
	 * @param reqMap
	 *            リクエストマップ
	 * @param uploadFileList
	 *            アップロードファイルリスト
	 * @return レスポンスオブジェクト
	 * @throws ServletException
	 * @throws IOException
	 */
	@Deprecated
	protected PirkaRespons serviceMainOldServletProc(boolean newSessionFlag, HttpSession session, HttpServletRequest req, HttpServletResponse res, Map<String, String[]> reqMap,
			List<Long> uploadFileList) throws ServletException, IOException {

		PirkaRespons nextWindow = null;
		String instanceNo = "";
		boolean actionMethodNoCallFlag = false;

		do {

			// 初期画面確認
			// boolean initWindowFlag = false;
			// // セッションチェック取り出し
			// if (newSessionFlag) {
			// initWindowFlag = true;
			// }

			// 初期画面確認
			boolean initWindowFlag = false;
			// セッションチェック取り出し
			if (newSessionFlag) {
				initWindowFlag = true;
			} else {
				if (isErrorFlag(session)) {
					initWindowFlag = true;
				} else {
					if (!reqMap.containsKey(REQ_PIRKA_MARK)) {
						initWindowFlag = true;
					}
				}
			}

			// if (initWindowFlag) { // ピリカマークがあるか？無い時は新規アクセスとする
			// // 初画面を使用するときはセッションを一度無効化し再作成する(セッションハイジャック防止)
			// session.invalidate();
			// session = req.getSession(true);
			// PirkaThreadMap.setServletPartam(req, res, session);
			//
			// // instanceNo = "1";
			// instanceNo = "";
			// // session.setAttribute(SESSION_MAX_INSTANCE_NO, 1);
			// nextWindow = getInitWindow(reqMap);
			// sendRedirect(req, res, (PirkaWindow) nextWindow, instanceNo);
			// return null;
			// // break;
			// }
			//
			// // インスタンス番号取得
			// instanceNo = getSingleReqParam(reqMap, REQ_INSTANCE);
			// if (instanceNo == null) {
			// // インスタンス番号が無ければサブ画面とみなす
			// // Integer newInstanceNo = (Integer) session.getAttribute(SESSION_MAX_INSTANCE_NO);
			// // if (newInstanceNo == null || !(newInstanceNo instanceof Integer)) {
			// // throw new RuntimeException("セッション内の最大インスタンス番号の取得に失敗しました");
			// // }
			// // newInstanceNo++;
			// // session.setAttribute(SESSION_MAX_INSTANCE_NO, newInstanceNo);
			// // instanceNo = newInstanceNo.toString();
			// nextWindow = getSubWindow(reqMap);
			// break;
			// }

			// インスタンス番号取得
			instanceNo = getSingleReqParam(reqMap, REQ_INSTANCE);
			if (initWindowFlag) { // ピリカマークがあるか？無い時は新規アクセスとする
				if (instanceNo == null || instanceNo.length() <= 0) {
					// 初画面を使用するときはセッションを一度無効化し再作成する(セッションハイジャック防止)
					if(isClearSessionAtInitScreen()){
						session.invalidate();
						session = req.getSession(true);
					}
					PirkaThreadMap.setServletPartam(req, res, session);

					instanceNo = "";
					setErrorFlag(session, false);
					nextWindow = getInitWindow(reqMap);
					break;
				} else {
					nextWindow = getSubWindow(reqMap);
					break;
				}
			}

			// リクエストからシリアル番号を取得
			String sessionSerialNo = getSerialNoFromSession(session, instanceNo);
			String reqSerialNo = getSingleReqParam(reqMap, REQ_SERIALNO);

			if (reqSerialNo == null) {
				nextWindow = getSessionTimeoutWindow(); // セッションタイムオーバー
				setErrorFlag(session, true);
				// sendRedirect(req, res, session, (PirkaWindow) nextWindow);
				break;
			}

			if (sessionSerialNo != null && sessionSerialNo.equals(reqSerialNo)) {
				// 前回画面オブジェクトの取得
				nextWindow = getWindowObjectFromSession(session, instanceNo);
				if (nextWindow == null) {
					throw new RuntimeException("セション内に前回のウィンドウクラスがが見つかりません インスタンス番号=" + instanceNo);
				}

				// 整合正チェック（シリアル番号からクラス名を取り出し、それは前回画面と同じかのチェック）
				String className = getClassNameFromSerialNo(reqSerialNo);
				if (className == null || !className.equals(nextWindow.getClass().getName())) {
					throw new RuntimeException("セッション内のウィンドウとリクエストウィンドウが違います インスタンス番号=" + instanceNo);
				}
			} else {
				String className = getClassNameFromSerialNo(reqSerialNo);
				nextWindow = cleateWindowObject(className);
				if (nextWindow == null) {
					throw new RuntimeException("ウィンドウクラスがが見つかりません " + className);
				}
				break;
			}

			clearErrorFlag(((PirkaWindow) nextWindow).getRootFieldMap()); // エラーを解除
			((PirkaWindow) nextWindow).getErrorMessageStocker().clear();

			String actionName = getActionName((PirkaWindow) nextWindow, reqMap); // アクション名を取得
			FieldItem actionFieldItem = null;
			if (actionName != null) {
				actionFieldItem = ((PirkaWindow) nextWindow).getRootFieldItem(actionName);
			}
			if (actionFieldItem != null) {
				setActionLoopIndex((PirkaWindow) nextWindow, actionName, actionFieldItem.getLoopDeepLevel());
			} else {
				((PirkaWindow) nextWindow).setActionLoopIndex(new int[0]);
			}

			String mark = getSingleReqParam(reqMap, REQ_PIRKA_MARK);

			PirkaWindow oldWindow = (PirkaWindow) nextWindow;

			if (REQ_FORM.equals(mark)) { // FORMタグのsubmit（Aタグではない）？

				// データ取り出しフィールドマップにセット
				getReqValue(((PirkaWindow) nextWindow).getFieldMap(), reqMap);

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
				// シリアル番号作成＆設定（画面）
				sendRedirect(req, res, (PirkaWindow) nextWindow, instanceNo);
				return null;
			}

		} while (false);

		if (nextWindow instanceof PirkaWindow) {
			// 描画前処理を行なう
			callAction((PirkaWindow) nextWindow, PRE_DRAW_METHOD_NAME);
			changeLabelErrorFlag(((PirkaWindow) nextWindow).getFieldMap()); // ラベルのエラーフラグ操作

			((PirkaWindow) nextWindow).fixField();

			// シリアル番号作成＆設定（画面、セッション）
			String newSerialNo = createSerialNo((PirkaWindow) nextWindow);
			setSerialNoToSession(session, instanceNo, newSerialNo);

			WindowBaseData windowBaseData = new WindowBaseData();
			windowBaseData.setSerialNo(newSerialNo);
			windowBaseData.setInstanceNo(instanceNo);
			((PirkaWindow) nextWindow).setWindowBaseData(windowBaseData);

			// インスタンスにこの画面のオブジェクト格納
			setWindowObjectToSession(session, instanceNo, (PirkaWindow) nextWindow);
		}

		return nextWindow;
	}

	private boolean isErrorFlag(HttpSession session) {
		Boolean ret = (Boolean) session.getAttribute(SESSION_ERROR_FLAG);
		if (ret == null) {
			return false;
		}
		return ret;
	}

	private void setErrorFlag(HttpSession session, boolean errorFlag) {
		session.setAttribute(SESSION_ERROR_FLAG, errorFlag);
	}

	private void sendRedirect(HttpServletRequest req, HttpServletResponse res, PirkaWindow nextWindow, String instanceNo) throws IOException {
		String newSerialNo = createSerialNo(nextWindow);

		StringBuilder sb = new StringBuilder();
		sb.append(req.getRequestURL());
		sb.append('?');
		sb.append(EntryPoint.REQ_PIRKA_MARK);
		sb.append('=');
		sb.append('&');
		sb.append(EntryPoint.REQ_INSTANCE);
		sb.append('=');
		sb.append(instanceNo);
		sb.append('&');
		sb.append(EntryPoint.REQ_SERIALNO);
		sb.append('=');
		sb.append(newSerialNo);

		// System.out.println(sb.toString());
		res.sendRedirect(sb.toString());

	}

	/**
	 * 全てのフィールドのエラーを解除する<BR>
	 * フレームワークが使用します。（通常は使用しません）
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
	 * ウインドウへアクションループインデックスを設定する
	 * 
	 * @param window
	 *            ウインドウ
	 * @param actionName
	 *            アクション名
	 * @param loopDeepLevel
	 *            ループ階層レベル
	 */
	private void setActionLoopIndex(PirkaWindow window, String actionName, int loopDeepLevel) {
		int[] index = null;
		if (loopDeepLevel == 0) {
			index = new int[0];
		} else {
			String[] deeps = actionName.split("\\$");
			index = new int[loopDeepLevel];

			for (int i = 0; i < index.length; i++) {
				int ix = i + 1;
				if (ix <= deeps.length) {
					try {
						index[i] = Integer.parseInt(deeps[ix]);
					} catch (NumberFormatException e) {
						// 何もしない
					}
				} else {
					index[i] = 0;
				}
			}
		}
		window.setActionLoopIndex(index);
	}

	/**
	 * アクションメソッド名の取得
	 * 
	 * @param window
	 *            ウィンドウ
	 * @param reqMap
	 *            リクエストマップ
	 * @return アクションメソッド名(サッフィックス付き)
	 */
	private String getActionName(PirkaWindow window, Map<String, String[]> reqMap) {

		for (String name : reqMap.keySet()) {
			int index = name.indexOf('.');
			if (index >= 0) {
				name = name.substring(0, index);
			}

			FieldItem fieldItem = window.getRootFieldItem(name);
			if (fieldItem != null) {
				HtmlCtrlParts ctrlParts = fieldItem.getCtrl();

				if (ctrlParts != null) {
					CtrlProcesser ctrlProcesser = ctrlParts.getCtrlProcesser();
					if (ctrlProcesser != null && ctrlProcesser.isActionCtrl()) {
						return name;
					}
				}
			}
		}

		// Ver1.02
		String[] aSubmitName = reqMap.get(REQ_A_SUBMIT);
		if (aSubmitName != null && aSubmitName.length >= 1 && aSubmitName[0] != null && aSubmitName[0].length() > 0) {
			return aSubmitName[0];
		}

		return null;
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
	 * リクエストに格納されているデータをフィールドマップへ格納する
	 * 
	 * @param fieldMap
	 *            フィールドマップ
	 * @param reqMap
	 *            リクエストデータが格納されているマップ
	 */
	private void getReqValue(FieldMap fieldMap, Map<String, String[]> reqMap) {
		getReqValueMain(fieldMap, reqMap, "");
	}

	/**
	 * リクエストに格納されているデータをフィールドマップへ格納処理の主処理
	 * 
	 * @param fieldMap
	 *            フィールドマップ
	 * @param reqMap
	 *            リクエストデータが格納されているマップ
	 * @param suffix
	 *            ループサフィクス
	 */
	private void getReqValueMain(FieldMap fieldMap, Map<String, String[]> reqMap, String suffix) {
		String[] fieldNames = fieldMap.getFieldNames();
		for (String fieldName : fieldNames) {
			FieldItem fieldItem = fieldMap.getFieldItem(fieldName);
			if (fieldItem.getCtrl().getCtrlProcesser().isInputCtrl()) {

				String reqFieldName = null;
				if (fieldItem.getCtrl().getCtrlProcesser().isGroupItem()) {
					reqFieldName = fieldItem.getCtrl().getBaseName() + changeSuffix(suffix, fieldItem.getCtrl().getGroupLevel());
				} else {
					reqFieldName = fieldItem.getCtrl().getBaseName() + suffix + fieldItem.getCtrl().getSuffixName();
				}

				// String value = getSingleReqParam(reqMap, reqFieldName);
				String[] values = reqMap.get(reqFieldName);
				fieldItem.getCtrl().getCtrlProcesser().setReq(reqMap, reqFieldName, fieldItem, values);

			} else if (fieldItem.getCtrl().getCtrlProcesser().isLoop()) {
				Object loop = fieldItem.getValue();
				if (loop != null && loop instanceof List) {
					List<FieldMap> list = (List<FieldMap>) loop;
					for (int index = 0; index < list.size(); index++) {
						getReqValueMain(list.get(index), reqMap, suffix + '$' + index);
					}
				}
			}
		}
	}

	/**
	 * グループレベルにしたがいサフィックスを変更する
	 * 
	 * @param suffix
	 *            サフィックス
	 * @param groupLevel
	 *            グループレベル
	 * @return 変更されたサフックス
	 */
	private String changeSuffix(String suffix, int groupLevel) {
		if (groupLevel <= 0) {
			return suffix;
		}
		int index = suffix.length();
		for (int i = 0; i < groupLevel; i++) {
			index = suffix.lastIndexOf('$', index - 1);
			if (index <= 0) {
				return "";
			}
		}
		return suffix.substring(0, index);

	}

	/**
	 * セッションよりインスタンス番号で指定されたウインドウオブジェクトを取得する
	 * 
	 * @param session
	 *            セッション
	 * @param InstanceNo
	 *            インスタンス番号
	 * @return ウインドウオブジェクト
	 */
	private PirkaWindow getWindowObjectFromSession(HttpSession session, String InstanceNo) {
		return (PirkaWindow) session.getAttribute(SESSION_INSTANCE + InstanceNo);
	}

	/**
	 * セッションへ指定されたインスタンス番号でウインドウオブジェクトを格納する
	 * 
	 * @param session
	 *            セッション
	 * @param InstanceNo
	 *            インスタンス番号
	 * @param windowObject
	 *            ウィンドウオブジェクト
	 */
	private void setWindowObjectToSession(HttpSession session, String InstanceNo, PirkaWindow windowObject) {
		session.setAttribute(SESSION_INSTANCE + InstanceNo, windowObject);
	}

	/**
	 * 1つのキーに対して複数ある文字列データのうち最初の一つ（インデックスの0番目）を取得する
	 * 
	 * @param map
	 *            マップ
	 * @param key
	 *            キー
	 * @return 値
	 */
	private String getSingleReqParam(Map<String, String[]> map, String key) {
		String[] strings = map.get(key);
		if (strings == null || strings.length <= 0) {
			return null;
		}
		return strings[0];

	}

	/**
	 * シリアル番号を作成する
	 * 
	 * @param windowObject
	 *            ウインドウオブジェクト
	 * @return シリアル番号
	 */
	private String createSerialNo(PirkaWindow windowObject) {
		return Tools.encodePsw((windowObject.getClass().getName() + "$" + System.currentTimeMillis()));
	}

	/**
	 * シリアル番号文字列よりクラス名を取得する
	 * 
	 * @param serialNo
	 *            シリアル番号
	 * @return クラス名
	 */
	private String getClassNameFromSerialNo(String serialNo) {
		if (serialNo == null) {
			return null;
		}

		String decodeSerialNo = Tools.decodePsw(serialNo);
		int index = decodeSerialNo.indexOf('$');
		if (index <= 0) {
			return null;
		}

		return decodeSerialNo.substring(0, index);
	}

	/**
	 * セッションにインスタンス番号毎のシリアル番号を格納する
	 * 
	 * @param session
	 *            セッション
	 * @param instanceNo
	 *            インスタンス番号
	 * @param serialNo
	 *            シリアル番号
	 */
	private void setSerialNoToSession(HttpSession session, String instanceNo, String serialNo) {
		Map<String, String> instanceMap = (Map<String, String>) session.getAttribute(SESSION_SERIALNO);
		if (instanceMap == null) {
			instanceMap = new HashMap<String, String>();
			session.setAttribute(SESSION_SERIALNO, instanceMap);
		}
		instanceMap.put(instanceNo, serialNo);
	}

	/**
	 * セッションよりシリアル番号を取得する
	 * 
	 * @param session
	 *            セッション
	 * @param instanceNo
	 *            インスタンス番号
	 * @return シリアル番号
	 */
	private String getSerialNoFromSession(HttpSession session, String instanceNo) {
		Map<String, String> instanceMap = (Map<String, String>) session.getAttribute(SESSION_SERIALNO);
		if (instanceMap == null) {
			return null;
		}
		return instanceMap.get(instanceNo);
	}

	/**
	 * 与えられたクラス名称のウィンフォウオブジェクトを作成する
	 * 
	 * @param className
	 *            クラス名
	 * @return ウインドウオブジェクト
	 */
	private PirkaWindow cleateWindowObject(String className) {
		PirkaWindow windowObject = null;
		try {
			Class classObject = Class.forName(className);
			Object newObject = classObject.newInstance();
			if (newObject instanceof PirkaWindow) {
				windowObject = (PirkaWindow) newObject;
			}
		} catch (Exception e) {
			// 何もしない
		}
		return windowObject;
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

	/**
	 * セッションに任意のオブジェクトを登録します。<BR>
	 * 何らかの理由によりサーブレットコンテナにセッションが存在しないとき（セッションタイムアウト等）は登録されません。
	 * 
	 * @param keyName
	 *            保存するオブジェクトを取得するときに使用する名前
	 * @param object
	 *            保存するオブジェクト
	 */
	public void putSession(String keyName, Object object) {
		HttpSession session = PirkaThreadMap.getSession();
		if (session != null) {
			session.putValue(keyName, object);
		}
	}

	/**
	 * セションより指名されたオブジェクトを取得します。<BR>
	 * サーブレット実行中のみ取得可能です。<BR>
	 * 実行中以外はnullを戻します。
	 * 
	 * @param keyName
	 *            オブジェクトを識別する名前
	 * @return オブジェクト
	 */
	public Object getSession(String keyName) {
		HttpSession session = PirkaThreadMap.getSession();
		if (session == null) {
			return null;
		}
		return session.getAttribute(keyName);
	}

	// できれば使用しないほうがいいメソッド ///////////////////////////////////////////////////////////////////////////////

	/**
	 * サーブレットリクエストを取得します。<BR>
	 * サーブレット実行中のみ取得可能です。<BR>
	 * 実行中以外はnullを戻します。
	 * 
	 * @return サーブレットリクエスト
	 */
	protected HttpServletRequest getHttpServletRequest() {
		return PirkaThreadMap.getServletReq();
	}

	/**
	 * サーブレットレスポンスを取得します。 <BR>
	 * サーブレット実行中のみ取得可能です。<BR>
	 * 実行中以外はnullを戻します。
	 * 
	 * @return サーブレットレスポンス
	 */
	protected HttpServletResponse getHttpServletResponse() {
		return PirkaThreadMap.getServletRes();
	}

	/**
	 * URLの別名を取得します。 <BR>
	 * この別名URLは2回目以降の画面表示時のブラウザーにURL表示に使用される。 <BR>
	 * デフォルトは呼び出されたURL
	 * 
	 * @return 別名URL
	 */
	public String getUrlAlias() {
		HttpServletRequest req = getHttpServletRequest();
		if (req != null) {
			return req.getRequestURI();
		}
		return this.getClass().getName();
	}

	// 実装又はオーバーライドが必要なメソッド /////////////////////////////////////////////////////////

	/**
	 * 初画面を取得します。<BR>
	 * 
	 * @param reqMap
	 *            パラメータマップ
	 */
	protected abstract PirkaWindow getInitWindow(Map<String, String[]> reqMap);

	/**
	 * サブ画面を取得します。
	 * 
	 * @param reqMap
	 *            パラメータマップ
	 */
	protected PirkaWindow getSubWindow(Map<String, String[]> reqMap) {
		return null;
	}

	/**
	 * セッションタイムアウト画面を取得します。
	 * 
	 * @return デフォルトのセッションタイムアウト画面
	 */
	protected PirkaWindow getSessionTimeoutWindow() {
		return new SessionTimeoutDefaultWindow();
	}

	/**
	 * フェータルエラー画面を取得します。
	 * 
	 * @return デフォルトのフェータルエラー画面
	 */
	protected PirkaWindow getFatalErrorWindow() {
		return new FatalErrorDefaultWindow();
	}

	/**
	 * 旧サーブレットモードかを確認します。<BR>
	 * この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @return true=旧サーブレットモード
	 */
	public boolean isOldServletMode() {
		return false;
	}

	/**
	 * エントリーポイント毎の独自のコントロラープロセッサーマップを戻します。<BR>
	 * この値は常時同じ値とし途中で変更してはいけません。
	 * 
	 * @return 独自のコントロラープロセッサーマップ（独自のコントローラープロセッサーが無い時はnull）
	 */
	public Map<String, CtrlProcesser> getCtrlProcesserMap() {
		return null;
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
		return null;
	}

	/**
	 * リソースHTMLファイルのキャラクターセットを取得します。<BR>
	 * デフォルトでMS932を返します。<BR>
	 * 他のキャラクタセットを使用するときはこのメソッドをオーバーライドし<BR>
	 * そのキャラクタセット名を戻してください。
	 * 
	 * @return キャラクターセット名
	 */
	public String getResourceHtmlFileCharset() {
		return "MS932";
	}

	/**
	 * ブラウザーに送信するHTMLイメージのキャラクターセットを取得します。<BR>
	 * デフォルトでMS932を返します。<BR>
	 * 他のキャラクタセットを使用するときはこのメソッドをオーバーライドし<BR>
	 * そのキャラクタセット名を戻してください。
	 * 
	 * @return キャラクターセット名
	 */
	public String getHtmlStringCharset() {
		return "MS932";
	}

	/**
	 * ブラウザーに送信するレスポンスヘッダのキャラクタセットを取得します。<BR>
	 * デフォルトでShift-jisを返します。 他のキャラクタセットを使用するときはこのメソッドをオーバーライドし<BR>
	 * そのキャラクタセット名を戻してください。
	 * 
	 * @return キャラクターセット名
	 */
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
	 * 初画面表示時にセションを引き継ぎたいときはこのメソッドをオーバーライドして
	 * falseを戻してください。<br>
	 * デフォルトはtureを戻します。
	 * 
	 * @return true=クリアする、false=クリアしない
	 */
	public boolean isClearSessionAtInitScreen(){
		return true;
	}

}
