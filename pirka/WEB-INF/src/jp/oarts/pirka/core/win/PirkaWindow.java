package jp.oarts.pirka.core.win;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import jp.oarts.pirka.core.analyzer.html.HtmlLoopFieldMapAnalyzer;
import jp.oarts.pirka.core.app.EntryPointIF;
import jp.oarts.pirka.core.err.DefaultErrorMessageManager;
import jp.oarts.pirka.core.err.ErrorMessageManagerIF;
import jp.oarts.pirka.core.err.ErrorMessageStocker;
import jp.oarts.pirka.core.general.WindowBaseData;
import jp.oarts.pirka.core.kernel.FieldMap;
import jp.oarts.pirka.core.kernel.PirkaInfoPool;
import jp.oarts.pirka.core.kernel.PirkaMakeHtml;
import jp.oarts.pirka.core.kernel.PirkaThreadMap;
import jp.oarts.pirka.core.res.PirkaRespons;
import jp.oarts.pirka.core.util.check.AutoCheck;
import jp.oarts.pirka.core.util.check.AutoCheckRuntimeException;
import jp.oarts.pirka.core.util.check.CheckAndTeller;
import jp.oarts.pirka.core.util.check.Checker;
import jp.oarts.pirka.core.util.check.CheckerStocker;
import jp.oarts.pirka.core.util.check.PirkaMessage;
import jp.oarts.pirka.core.util.converter.BeanConverter;
import jp.oarts.pirka.core.util.converter.Converter;
import jp.oarts.pirka.core.util.converter.DtoConverter;
import jp.oarts.pirka.core.util.field.FieldItem;

/**
 * Pirkaで使用できるウィンドウクラスの基底クラス
 * 
 * @author ito
 * 
 */
public abstract class PirkaWindow extends PirkaRespons {

	/** 階層化フィールドマップ */
	private FieldMap stratumFieldMap;

	/** 階層化されていないフィールドマップ */
	private Map<String, FieldItem> rootFieldMap;

	/** ループフィールドマップ */
	private Map<String, FieldMap> loopFieldMap;

	/** デフォルトフィールドマップ */
	private Map<String, FieldItem> defaultFieldMap;

	/** グループマップ */
	private Map<String, String> groupFieldMap;

	/** チェッカーストッカー */
	private CheckerStocker checkerStocker;

	/** エラーメッセージマネージャー */
	private ErrorMessageManagerIF errorMessageManager;

	/** エラーメッセージストッカー */
	private ErrorMessageStocker errorMessageStocker;

	/** 自動チェックで発生したエラー数 */
	private int autoCheckErrorCount;

	/** 共通データ */
	private WindowBaseData windowBaseData;

	/** 戻り作ウインドウ */
	private PirkaWindow returnWindow;

	/** アクションループインデックス */
	private int[] actionLoopIndex;

	/** このオブジェクトのHTMLファイル名（リソースファイル名） */
	private String htmlFileName;

	/**
	 * コンストラクタ
	 */
	protected PirkaWindow() {
		this(null);
	}

	/**
	 * コンストラクタ
	 * 
	 * @param htmlFileName
	 *            HTMLファイル名（リソースファイル名）
	 */
	protected PirkaWindow(String htmlFileName) {

		if (htmlFileName == null) {
			htmlFileName = getDefaultHtmlFileName();
		}
		this.htmlFileName = htmlFileName;
		FieldMap fieldMap = (FieldMap) PirkaInfoPool.getFieldMap(htmlFileName);

		if (fieldMap == null) {
			throw new RuntimeException("HTMLファイルの解析に失敗しました " + htmlFileName);
		}

		stratumFieldMap = (FieldMap) fieldMap.clone();
		String[] fieldNames = stratumFieldMap.getFieldNames();
		for (String fieldName : fieldNames) {
			FieldItem fieldItem = stratumFieldMap.getFieldItem(fieldName);
			if (fieldItem.getCtrl().getCtrlProcesser().isLoop()) {
				fieldItem.setValue(new ArrayList<FieldMap>());
			}
		}
		rootFieldMap = stratumFieldMap.getRootMap();

		loopFieldMap = new HashMap<String, FieldMap>();
		defaultFieldMap = new HashMap<String, FieldItem>();
		groupFieldMap = new HashMap<String, String>();
		HtmlLoopFieldMapAnalyzer.getLoopFieldMap((FieldMap) fieldMap.clone(), loopFieldMap, defaultFieldMap, groupFieldMap);

		checkerStocker = new CheckerStocker();
		errorMessageStocker = new ErrorMessageStocker();
		autoCheckErrorCount = 0;
		returnWindow = null;
		errorMessageManager = DefaultErrorMessageManager.MANAGER;
		actionLoopIndex = new int[0];
	}

	// データ入出力用 /////////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * フィールドマップを取得します。
	 * 
	 * @return フィールドマップ
	 */
	public FieldMap getFieldMap() {
		return stratumFieldMap;
	}

	/**
	 * ループ中で使用するフィールドマップを新規に作成します。<BR>
	 * FieldMap#addFieldMapメソッドではここで作成されたフィールドマップを使用してください。。
	 * 
	 * @param loopFieldName
	 *            ループフィールド名
	 * @return 指定されたループフィールド名に対応する新規作成されたフィールドマップ
	 */
	public FieldMap createLoopFieldMap(String loopFieldName) {
		return (FieldMap) loopFieldMap.get(loopFieldName).cloneLoop();
	}

	/**
	 * ループ中で使用するデフォルトのフィールドマップを取得します。<BR>
	 * このメソッドで取得したフィールドマップ内の各フィールドに設定した値や
	 * フォーマット情報やその他設定はcreateLoopFieldMapメソッドで作成される
	 * フィルドマップのデフォルト値となります。<BR>
	 * またsetDtoメソッド、setBeanListメソッドでデータを格納したループにも用いられます。<BR>
	 * このメソッドで取得したフィールドマップはFieldMap#addFieldMapメソッドには
	 * 使用できません。<BR>
	 * 
	 * @param loopFieldName
	 *            ループフィールド名
	 * @return 指定されたループフィールド名に対応するデフォルトのループフィールドマップ
	 */
	public FieldMap getDefaultLoopFieldMap(String loopFieldName) {
		return (FieldMap) loopFieldMap.get(loopFieldName);
	}

	/**
	 * 画面上の表示・入力データよりDTOオブジェクトを作成します。<BR>
	 * 取得したMapを変更しただけでは画面表示には反映されません。<BR>
	 * 画面に反映するときには必ずsetDtoメソッドを使用して下さい。<BR>
	 * 基本的にはチェックボックス以外の入力情報はStringオブジェクト、チェックボックスはBooleanオブジェクト<BR>
	 * として値が格納されます。<BR>
	 * Selectタグでの複数選択はTAB文字で区切られたStringとなります。<BR>
	 * フィールド名の変更や他のクラスオブジェクトに変更してMapオブジェクトを作成したいときは<BR>
	 * コンバーターを指定してください。
	 * 
	 * @param converters
	 *            コンバーター
	 * @return DTO
	 */
	public Map<String, Object> getDto(Converter... converters) {
		return DtoConverter.getDto(stratumFieldMap, converters);
	}

	/**
	 * 画面上の表示・入力データよりDTOオブジェクトを作成します。<BR>
	 * 取得したMapを変更しただけでは画面表示には反映されません。<BR>
	 * 画面に反映するときには必ずsetDtoメソッドを使用して下さい。<BR>
	 * 基本的にはチェックボックス以外の入力情報はStringオブジェクト、チェックボックスはBooleanオブジェクト<BR>
	 * として値が格納されます。<BR>
	 * Selectタグでの複数選択はTAB文字で区切られたStringとなります。<BR>
	 * フィールド名の変更や他のクラスオブジェクトに変更してMapオブジェクトを作成したいときは<BR>
	 * コンバーターを指定してください。
	 * 
	 * @param converters
	 *            コンバーター
	 * @param inputCtrlOnly
	 *            true=入力データのみ抽出します
	 * @return DTO
	 */
	public Map<String, Object> getDto(boolean inputCtrlOnly, Converter... converters) {
		return DtoConverter.getDto(stratumFieldMap, inputCtrlOnly, converters);
	}

	/**
	 * DTOオブジェクトを画面の各フィールドに反映させます。<BR>
	 * ループはListオブジェクトにMapオブジェクトが格納されるようにします。<BR>
	 * 項目が存在しない場合フィールドマップ上の値の置き換えは行なわれません。<BR>
	 * 項目が存在し値がnullの時はループは0回ループ、チェックボックスはfalse、その他は空文字がセットされます。<BR>
	 * Selectタグでの複数選択はTAB文字で区切られたStringとします。<BR>
	 * フィールド名の変更や他のクラスオブジェクトに変更してMapオブジェクトを作成したいときは<BR>
	 * コンバーターを設定することにより可能となります。
	 * 
	 * @param dto
	 *            DTO
	 * @param converters
	 *            コンバーター
	 */
	public void setDto(Map<String, Object> dto, Converter... converters) {
		DtoConverter.setDto(this, dto, stratumFieldMap, converters);
	}

	/**
	 * DTOオブジェクトを画面の各フィールドに反映させます。<BR>
	 * ループはListオブジェクトにMapオブジェクトが格納されるようにします。<BR>
	 * 項目が存在しない場合フィールドマップ上の値の置き換えは行なわれません。<BR>
	 * 項目が存在し値がnullの時はループは0回ループ、チェックボックスはfalse、その他は空文字がセットされます。<BR>
	 * Selectタグでの複数選択はTAB文字で区切られたStringとします。<BR>
	 * フィールド名の変更や他のクラスオブジェクトに変更してMapオブジェクトを作成したいときは<BR>
	 * コンバーターを設定することにより可能となります。
	 * 
	 * 
	 * @param dto
	 *            DTO
	 * @param inputCtrlOnly
	 *            true=入力データのみ反映します
	 * @param converters
	 *            コンバーター
	 */
	public void setDto(Map<String, Object> dto, boolean inputCtrlOnly, Converter... converters) {
		DtoConverter.setDto(this, dto, stratumFieldMap, inputCtrlOnly, converters);
	}

	/**
	 * 画面上の表示・入力データをBeanオブジェクトへ格納します。<BR>
	 * ループデータは対象外となります。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更してBeanオブジェクトへ格納させたいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param beanObject
	 *            データを格納するBeanオブジェクト
	 * @param converters
	 *            コンバーター
	 */
	public void getBean(Object beanObject, Converter... converters) {
		BeanConverter.getBean(beanObject, stratumFieldMap, converters);
	}

	/**
	 * 画面上の表示・入力データをBeanオブジェクトへ格納します。<BR>
	 * ループデータは対象外となります。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更してBeanオブジェクトへ格納させたいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param beanObject
	 *            データを格納するBeanオブジェクト
	 * @param inputCtrlOnly
	 *            true=入力データのみ抽出します
	 * @param converters
	 *            コンバーター
	 */
	public void getBean(Object beanObject, boolean inputCtrlOnly, Converter... converters) {
		BeanConverter.getBean(beanObject, stratumFieldMap, inputCtrlOnly, converters);
	}

	/**
	 * FieldMapオブジェクトの指定されたループフィールドに格納されているデータでListオブジェクトを新規に作成します。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更してBeanオブジェクトへ格納させたいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param beanClass
	 *            Listに格納されるBeanオブジェクトのクラス このクラスはパラメータ無しのパブリックなコンストラクタが使用可能なこと
	 * @param fieldMap
	 *            フィールドマップオブジェクト
	 * @param loopFieldName
	 *            ループのフィールド名
	 * @param converters
	 *            コンバーター
	 * @return Beanが格納されているListオブジェクト
	 */
	public List getBeanList(Class beanClass, FieldMap fieldMap, String loopFieldName, Converter... converters) {
		return BeanConverter.getBeanList(beanClass, fieldMap, loopFieldName, converters);
	}

	/**
	 * FieldMapオブジェクトの指定されたループフィールドに格納されているデータでListオブジェクトを新規に作成します。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更してBeanオブジェクトへ格納させたいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param beanClass
	 *            Listに格納されるBeanオブジェクトのクラス このクラスはパラメータ無しのパブリックなコンストラクタが使用可能なこと
	 * @param fieldMap
	 *            フィールドマップオブジェクト
	 * @param loopFieldName
	 *            ループのフィールド名
	 * @param inputCtrlOnly
	 *            true=入力データのみ抽出します
	 * @param converters
	 *            コンバーター
	 * @return Beanが格納されているListオブジェクト
	 */
	public List getBeanList(Class beanClass, FieldMap fieldMap, String loopFieldName, boolean inputCtrlOnly, Converter... converters) {
		return BeanConverter.getBeanList(beanClass, fieldMap, loopFieldName, inputCtrlOnly, converters);
	}

	/**
	 * FieldMapオブジェクトの指定されたループフィールドに格納されているデータでlistに格納されているBeanオブジェクトを更新します。<BR>
	 * list内のBeanオブジェクト数とloopフィールドのループ数が異なる時は小さい値の要素数だけ更新が行なわれます。<BR>
	 * list内のBeanオブジェクトは全て同じクラスのオブジェクトでなければ動作保証されません。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更してBeanオブジェクトへ格納させたいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param list
	 *            Beanオブジェクトが格納されているリスト
	 * @param fieldMap
	 *            フィールドマップオブジェクト
	 * @param loopFieldName
	 *            ループのフィールド名
	 * @param converters
	 *            コンバーター
	 */
	public void getBeanList(List list, FieldMap fieldMap, String loopFieldName, Converter... converters) {
		BeanConverter.getBeanList(list, fieldMap, loopFieldName, converters);
	}

	/**
	 * FieldMapオブジェクトの指定されたループフィールドに格納されているデータでlistに格納されているBeanオブジェクトを更新します。<BR>
	 * list内のBeanオブジェクト数とloopフィールドのループ数が異なる時は小さい値の要素数だけ更新が行なわれます。<BR>
	 * list内のBeanオブジェクトは全て同じクラスのオブジェクトでなければ動作保証されません。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更してBeanオブジェクトへ格納させたいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param list
	 *            Beanオブジェクトが格納されているリスト
	 * @param fieldMap
	 *            フィールドマップオブジェクト
	 * @param loopFieldName
	 *            ループのフィールド名
	 * @param inputCtrlOnly
	 *            true=入力データのみ抽出します
	 * @param converters
	 *            コンバーター
	 */
	public void getBeanList(List list, FieldMap fieldMap, String loopFieldName, boolean inputCtrlOnly, Converter... converters) {
		BeanConverter.getBeanList(list, fieldMap, loopFieldName, inputCtrlOnly, converters);
	}

	/**
	 * Beanオブジェクトの内容を画面の各フィールドに反映させます。<BR>
	 * ループは対象外とします。<BR>
	 * Beanに項目が存在しない場合フィールドマップ上の値の置き換えは行なわれません。<BR>
	 * Selectタグでの複数選択はTAB文字で区切られたStringとします。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更したいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param beanObject
	 *            BeanObject
	 * @param converters
	 *            コンバーター
	 */
	public void setBean(Object beanObject, Converter... converters) {
		BeanConverter.setBean(this, beanObject, stratumFieldMap, converters);
	}

	/**
	 * Beanオブジェクトの内容を画面の各フィールドに反映させます。<BR>
	 * ループは対象外とします。<BR>
	 * Beanに項目が存在しない場合フィールドマップ上の値の置き換えは行なわれません。<BR>
	 * Selectタグでの複数選択はTAB文字で区切られたStringとします。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更したいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param beanObject
	 *            BeanObject
	 * @param inputCtrlOnly
	 *            true=入力データのみ抽出します
	 * @param converters
	 *            コンバーター
	 */
	public void setBean(Object beanObject, boolean inputCtrlOnly, Converter... converters) {
		BeanConverter.setBean(this, beanObject, stratumFieldMap, inputCtrlOnly, converters);
	}

	/**
	 * Listに格納されているBeanオブジェクトの内容を指定されたループフィールドのFieldMapオブジェクトへ格納します。<BR>
	 * Beanに項目が存在しない場合フィールドマップ上の値の置き換えは行なわれません。<BR>
	 * Selectタグでの複数選択はTAB文字で区切られたStringとします。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更したいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param list
	 *            Beanオブジェクトが格納されているリスト
	 * @param fieldMap
	 *            フィールドマップオブジェクト
	 * @param loopFieldName
	 *            ループのフィールド名
	 * @param converters
	 *            コンバーター
	 */
	public void setBeanList(List list, FieldMap fieldMap, String loopFieldName, Converter... converters) {
		BeanConverter.setBeanList(this, list, fieldMap, loopFieldName, converters);
	}

	/**
	 * Listに格納されているBeanオブジェクトの内容を指定されたループフィールドのFieldMapオブジェクトへ格納します。<BR>
	 * Beanに項目が存在しない場合フィールドマップ上の値の置き換えは行なわれません。<BR>
	 * Selectタグでの複数選択はTAB文字で区切られたStringとします。<BR>
	 * Beanオブジェクトのメンバーの型はString、Boolean、Integer、Long、Date、Time、timestamp、BigDecimalの時には
	 * 自動変換が行われます。
	 * フィールド名の変更や他のクラスオのブジェクトに変更したいときは<BR>
	 * コンバーターを指定することにより可能となります。
	 * 
	 * @param list
	 *            Beanオブジェクトが格納されているリスト
	 * @param fieldMap
	 *            フィールドマップオブジェクト
	 * @param loopFieldName
	 *            ループのフィールド名
	 * @param inputCtrlOnly
	 *            true=入力データのみ抽出の時
	 * @param converters
	 *            コンバーター
	 */
	public void setBeanList(List list, FieldMap fieldMap, String loopFieldName, boolean inputCtrlOnly, Converter... converters) {
		BeanConverter.setBeanList(this, list, fieldMap, loopFieldName, inputCtrlOnly, converters);
	}

	/**
	 * アクションメソッドが呼び出されたイベントのループインデックスを取得します。<BR>
	 * ループ中のボタンがクリックされたとき何番目のボタンがクリックされたかがインデックスとして取得できます。
	 * 
	 * @return アクションループインデックス ループ外のイベントはサイズ0、一番外側のループがインデックス0、以下内側になるほどインデックスが増えます
	 */
	public int[] getActionLoopIndex() {
		return actionLoopIndex;
	}

	/**
	 * ループインデックスの設定<BR>
	 * フレームワーク又はコンテナを使用しないテスト時に使用し通常は使用しません。
	 * 
	 * @param actionLoopIndex
	 *            アクションループインデックス
	 */
	@Deprecated
	public void setActionLoopIndex(int[] actionLoopIndex) {
		this.actionLoopIndex = actionLoopIndex;
	}

	// チェッカー///////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * チェッカーを追加します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param checker
	 *            チェッカー
	 */
	protected void addCheck(String fieldName, Checker... checker) {
		isCheckField(fieldName);
		checkerStocker.addCheck(fieldName, checker);
	}

	/**
	 * チェッカーを追加します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param message
	 *            エラーメッセージ
	 * @param checker
	 *            チェッカー
	 */
	protected void addCheck(String fieldName, String message, Checker... checker) {
		isCheckField(fieldName);
		checkerStocker.addCheck(fieldName, message, checker);
	}

	/**
	 * チェッカーを追加します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param message
	 *            Pirkaメッセージ
	 * @param checker
	 *            チェッカー
	 */
	protected void addCheck(String fieldName, PirkaMessage message, Checker... checker) {
		isCheckField(fieldName);
		checkerStocker.addCheck(fieldName, message, checker);
	}

	/**
	 * チェック＆テラーを追加します。
	 * 
	 * @param checckAndTeller
	 *            チェック＆テラー
	 */
	protected void addCheck(CheckAndTeller... checckAndTeller) {
		checkerStocker.addCheck(checckAndTeller);
	}

	/**
	 * ブレーカーを追加します。
	 */
	protected void addErrorCheckBreak() {
		checkerStocker.addErrorChaeckBreak();
	}

	/**
	 * リターナーを追加します。
	 */
	protected void addErrorCheckReturner() {
		checkerStocker.addErrorChaeckReturner();
	}

	/**
	 * 登録されている全てのチェッカーをクリアします。
	 */
	protected void clearCheck() {
		checkerStocker.clearCheck();
	}

	/**
	 * チェッカーを登録できるフィールドかを確認します。<BR>
	 * チェッカーを登録できないフィールドのときはランタイムエラー
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 */
	private void isCheckField(String fieldName) {
		FieldItem fieldItem = defaultFieldMap.get(fieldName);
		if (fieldItem == null) {
			throw new RuntimeException("無効なフィールド名が指定されました " + fieldName);
		}
		if (!fieldItem.getCtrl().getCtrlProcesser().isInputCtrl()) {
			throw new RuntimeException("入力フィールド以外のフィールド名が指定されました " + fieldName);
		}
	}

	/**
	 * チェッカーストッカーを取得します。
	 * 
	 * @return チェッカーストッカー
	 */
	@Deprecated
	public CheckerStocker getCheckerStocker() {
		return checkerStocker;
	}

	// チェック ///////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * 入力値のチェックを行ないます。<BR>
	 * このチェックは自動チェックと同処理です。<BR>
	 * チェッカーとしてリターナーが登録されていてかつエラーが発生したら<BR>
	 * アクションメソッドないのこのメソッド呼び出し以降の処理は行なわれません。<BR>
	 * onElseメソッドなどでチェックが必要な時にはこのメソッドを使用してください。
	 * 
	 * @return true=正常、false=エラー有り
	 */
	public boolean check() throws AutoCheckRuntimeException {
		autoCheckErrorCount = 0;
		AutoCheck autoCheck = new AutoCheck();
		autoCheckErrorCount = autoCheck.runCheck(checkerStocker, rootFieldMap, stratumFieldMap, errorMessageStocker);
		if (autoCheck.isReturn()) {
			throw new AutoCheckRuntimeException();
		}
		return autoCheckErrorCount == 0;
	}

	/**
	 * 自動チェックまたはcheckメソッドで発生したエラー数を取得します。
	 * 
	 * @return エラー数
	 */
	protected int getAutoCheckErrorCount() {
		return autoCheckErrorCount;
	}

	// エラーメッセージ ///////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * エラーメッセージマネージャーを登録します。<BR>
	 * 独自のエラーメッセージ表示やエラー強調を行うときに使用します。
	 * 
	 * @param errorMessageManager
	 *            エラーメッセージマネージャー
	 */
	public void setErrorMessageManager(ErrorMessageManagerIF errorMessageManager) {
		this.errorMessageManager = errorMessageManager;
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
	 *            エラーメッセージに表示するフィールド名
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
	 *            フィールド名
	 * @param message
	 *            エラーメッセージに表示するエラーメッセージ
	 */
	protected void addError(String fieldName, PirkaMessage message) {
		errorMessageStocker.addError(fieldName, message);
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
	protected void putSession(String keyName, Object object) {
		EntryPointIF entryPoint = PirkaThreadMap.getEntryPointObjct();
		entryPoint.putSession(keyName, object);
	}

	/**
	 * セションより指名されたオブジェクトを取得します。<BR>
	 * サーブレット実行中のみ取得可能である。<BR>
	 * 実行中以外はnullを戻す。
	 * 
	 * @param keyName
	 *            オブジェクトを識別する名前
	 * @return オブジェクト
	 */
	protected Object getSession(String keyName) {
		EntryPointIF entryPoint = PirkaThreadMap.getEntryPointObjct();
		return entryPoint.getSession(keyName);
	}
	
	
	/**
	 * サーブレットリクエストを取得します。<BR>
	 * サーブレット実行中のみ取得可能です。<BR>
	 * 実行中以外はnullを戻します。 通常は使用しません。
	 * 
	 * @return サーブレットリクエスト
	 */
	protected HttpServletRequest getHttpServletRequest() {
		return PirkaThreadMap.getServletReq();
	}

	/**
	 * サーブレットレスポンスを取得します。 <BR>
	 * サーブレット実行中のみ取得可能です。<BR>
	 * 実行中以外はnullを戻します。<BR>
	 * 通常は使用しません。
	 * 
	 * @return サーブレットレスポンス
	 */
	@Deprecated
	protected HttpServletResponse getHttpServletResponse() {
		return PirkaThreadMap.getServletRes();
	}

	// テスト用 ///////////////////////////////////////////////////////////////////////////////////////////////////////////

	// 使用禁止メソッド /////////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * 共通データを設定します。
	 * 
	 * @param windowBaseData
	 *            共通データ
	 */
	@Deprecated
	public void setWindowBaseData(WindowBaseData windowBaseData) {
		this.windowBaseData = windowBaseData;
	}

	/**
	 * 共通データを取得します。
	 * 
	 * @return 共通データ
	 */
	@Deprecated
	public WindowBaseData getWindowBaseData() {
		return windowBaseData;
	}

	/**
	 * ブラウザに送信するHTMLを出力します。<BR>
	 * 
	 * @param os
	 *            アウトプットストリーム
	 */
	@Deprecated
	public void writeRespons(OutputStream os) throws IOException {
		String html = PirkaMakeHtml.makeHtml(this, errorMessageManager, errorMessageStocker);
		os.write(html.getBytes(PirkaThreadMap.getEntryPointObjct().getHtmlStringCharset()));
	}

	/**
	 * HTTPレスポンスヘッダを再作成します。
	 * 
	 * @param res
	 *            レスポンス
	 */
	@Deprecated
	public void remakeHeader(HttpServletResponse res) {
		res.setContentType("text/html; charset=" + PirkaThreadMap.getEntryPointObjct().getResponsHeaderCharset());
		res.setHeader("Cache-Control", "no-cache");
		res.setHeader("Pragma", "no-cache");
	}

	/**
	 * フィールド情報を固定化します。
	 */
	@Deprecated
	public void fixField() {
		rootFieldMap = stratumFieldMap.getRootMap();

	}

	/**
	 * ルートフィールドマップを取得します。
	 * 
	 * @return フィールドマップ
	 */
	@Deprecated
	public Map<String, FieldItem> getRootFieldMap() {
		return rootFieldMap;
	}

	/**
	 * ルートフィールドアイテムを取得します。
	 * 
	 * @param fieldName
	 *            フィールド名称
	 * @return フィールドアイテム
	 */
	@Deprecated
	public FieldItem getRootFieldItem(String fieldName) {
		return rootFieldMap.get(fieldName);
	}

	/**
	 * 戻り先のウインドウオブジェクトを登録します。
	 * 
	 * @param returnWindow
	 *            戻り先のウインドウオブジェクト
	 */
	@Deprecated
	public void setReturnWindow(PirkaWindow returnWindow) {
		this.returnWindow = returnWindow;
	}

	/**
	 * 戻り先のウインドウオブジェクトを取得します。
	 * 
	 * @return 戻り先のウインドウオブジェクト
	 */
	@Deprecated
	public PirkaWindow getReturnWindow() {
		return returnWindow;
	}

	/**
	 * エラーメッセージストッカーを取得します。
	 * 
	 * @return エラーメッセージストッカー
	 */
	@Deprecated
	public ErrorMessageStocker getErrorMessageStocker() {
		return errorMessageStocker;
	}

	/**
	 * デフォルトのこのクラスに対応するHTMLファイル名を取得します。
	 * 
	 * @return HTMLファイル名（パッケージフル修飾）
	 */
	private String getDefaultHtmlFileName() {
		return "/" + getClass().getName().replace('.', '/') + ".html";
	}

	/**
	 * このオブジェクトに対応するHTMLファイル名を取得します。
	 * 
	 * @return HTMLファイル名（パッケージフル修飾）
	 */
	@Deprecated
	public String getHtmlFileName() {
		return htmlFileName;
	}

	// /////////////////////////////////////////////////////////////////////////////////////////////////////////////

}
