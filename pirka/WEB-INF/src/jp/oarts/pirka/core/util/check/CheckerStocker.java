package jp.oarts.pirka.core.util.check;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jp.oarts.pirka.core.kernel.PirkaThreadMap;

/**
 * チェッカーストッカー
 * 
 * @author ito
 * 
 */
public class CheckerStocker  implements Serializable{

	/** Pirkaメッセージクラスオブジェクト */
	private Class pirkaMessageClass;

	/** ストックリスト */
	private List<CheckerItem> checkerList;

	/**
	 * コンストラクタ
	 */
	public CheckerStocker() {
		checkerList = new ArrayList<CheckerItem>();
		pirkaMessageClass = PirkaThreadMap.getEntryPointObjct().getPirkaMessageEnumClass();
	}

	/**
	 * 登録されているチェッカーアイテム数を取得する
	 * 
	 * @return チェッカーアイテム数
	 */
	public int size() {
		return checkerList.size();
	}

	/**
	 * 指定されたインデックスに対応するチェッカーアイテムのモードを取得する
	 * 
	 * @param index
	 *            インデックス（0～size()-1）
	 * @return モード
	 */
	public int getMode(int index) {
		return checkerList.get(index).getMode();
	}

	/**
	 * 指定されたインデックスに対応するチェッカーアイテムを取得する
	 * 
	 * @param index
	 *            インデックス（0～size()-1）
	 * @return チェッカーアイテム
	 */
	public CheckerItem getCheckItem(int index) {
		return checkerList.get(index);
	}

	/**
	 * チェッカーの追加
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param checker
	 *            チェッカー
	 */
	public void addCheck(String fieldName, Checker... checker) {
		if (pirkaMessageClass != null) {
			throw new RuntimeException("PirkaMessageが登録されているためこのメソッドは使用できません");
		}
		checkerList.add(new CheckerItem(fieldName, checker));
	}

	/**
	 * チェッカーの追加
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param message
	 *            エラーメッセージ
	 * @param checker
	 *            チェッカー
	 */
	public void addCheck(String fieldName, String message, Checker... checker) {
		if (pirkaMessageClass != null) {
			throw new RuntimeException("PirkaMessageが登録されているためこのメソッドは使用できません");
		}
		checkerList.add(new CheckerItem(fieldName, message, checker));
	}

	/**
	 * チェッカーの追加
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param message
	 *            Pirkaメッセージ
	 * @param checker
	 *            チェッカー
	 */
	public void addCheck(String fieldName, PirkaMessage message, Checker... checker) {
		if (pirkaMessageClass == null) {
			throw new RuntimeException("PirkaMessageが未登録のためこのメソッドは使用できません");
		}
		if (pirkaMessageClass != message.getClass()) { // クラスオブジェクトの比較
			throw new RuntimeException("登録されたPirkaMessageと違います");
		}
		checkerList.add(new CheckerItem(fieldName, message, checker));
	}

	/**
	 * チェック＆テラーの追加
	 * 
	 * @param checckAndTeller
	 *            チェック＆テラー
	 */
	public void addCheck(CheckAndTeller... checckAndTeller) {
		checkerList.add(new CheckerItem(checckAndTeller));
	}

	/**
	 * ブレーカーの追加
	 */
	public void addErrorChaeckBreak() {
		checkerList.add(CheckerItem.BREAKER);
	}

	/**
	 * リターナーの追加
	 */
	public void addErrorChaeckReturner() {
		checkerList.add(CheckerItem.RETURNER);
	}

	/**
	 * 登録されている全てのチェッカーをクリアする
	 */
	public void clearCheck() {
		checkerList.clear();
	}

}
