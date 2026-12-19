package jp.oarts.pirka.core.analyzer.html;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.HtmlPartsType;

/**
 * モックアップ用に記述されたタグ及び属性の変更及び削除を行なう。
 * 
 * @author ito
 * 
 */
public class HtmlMockupAnalyzer implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8675705373946109821L;

	/** ピリカモックアップ用タグ */
	public static final String PIRKA_MOCK_TAG_NAME = "pirka_mockup";

	/** ピリカモックアップ用置き換え属性プリフィクス */
	public static final String PIRKA_MOCK_CHANGE_OPTION_PREFIX_NAME = "pirka_change_";

	/** ピリカモックアップ用削除属性プリフィクス */
	public static final String PIRKA_MOCK_DELETE_OPTION_PREFIX_NAME = "pirka_delete_";

	/**
	 * モックアップ情報をカットする
	 * 
	 * @param list
	 * @return
	 * @throws IOException
	 */
	public static List<HtmlParts> cutMockup(List<HtmlParts> orgHtmlPartsList) throws IOException {

		// モックアップのタグ処理
		List<HtmlParts> list = cutMockupTag(orgHtmlPartsList);

		// ピリカ属性処理
		changeMockupOption(list);

		return list;
	}

	/**
	 * モックアップタグをカットし、モックアップタグ内のコメントを有効とする
	 * 
	 * @param list
	 * @return
	 * @throws IOException
	 */
	private static List<HtmlParts> cutMockupTag(List<HtmlParts> orgHtmlPartsList) throws IOException {

		List<HtmlParts> inputList = HtmlTools.cloneHtmlPartsList(orgHtmlPartsList);
		List<HtmlParts> rtnList = new ArrayList<HtmlParts>();

		// ピリカタグ処理（ピリカタグ内のコメントを外しそのコメント内のHTMLを有効とする、また、ピリカタグ内のコメント以外のパーツは外す）
		for (HtmlParts parts : inputList) {
			if (parts.getType() != HtmlPartsType.TAG) {
				rtnList.add(parts);
			} else {
				if (PIRKA_MOCK_TAG_NAME.equalsIgnoreCase(parts.getTagName())) {
					if (parts.getChild() != null) {
						for (HtmlParts subParts : parts.getChild()) {
							if (subParts.getType() == HtmlPartsType.COMMENT) {
								String comment = subParts.getOrgString();
								List<HtmlParts> subList = HtmlSplitAnalyzer.getHtmlParts(comment.substring(4, comment.length() - 3));
								for (HtmlParts splitSubParts : subList) {
									rtnList.add(splitSubParts);
								}
							}
						}
					} else {
						// 何もしない
					}
				} else {
					rtnList.add(parts);
					if (parts.getChild() != null) {
						parts.setChild(cutMockupTag(parts.getChild()));
					}
				}
			}
		}

		return rtnList;
	}

	/**
	 * ピリカ用の属性でモックアップ用の属性を全て置き換える
	 * 
	 * @param list
	 *            HTMLパーツりスト
	 */
	private static void changeMockupOption(List<HtmlParts> list) {
		for (HtmlParts parts : list) {

			if (parts.getType() == HtmlPartsType.TAG) { // タグについて処理を行なう
				// changeMockupOption(parts.getOption());
				changeMockupOption(parts);

				// 子供がいたら子供についても行なう。
				if (parts.getChild() != null) {
					changeMockupOption(parts.getChild());
				}
			}

		}
	}

	/**
	 * 属性情報の変換<BR>
	 * 指定された属性マップからピリカ変更属性の変更及びピリカ削除属性の削除を行なう
	 * 
	 * @param optionMap
	 *            属性マップ
	 */
	private static void changeMockupOption(HtmlParts parts) {

		Map<String, String> optionMap = parts.getOption();
		int prefixChangeLength = PIRKA_MOCK_CHANGE_OPTION_PREFIX_NAME.length();
		int prefixDeleteLength = PIRKA_MOCK_DELETE_OPTION_PREFIX_NAME.length();

		if (optionMap != null) {
			String[] keys = optionMap.keySet().toArray(new String[0]); // 属性キー一覧を取得

			for (String key : keys) {
				if (key.length() > prefixDeleteLength && key.substring(0, prefixDeleteLength).equalsIgnoreCase(PIRKA_MOCK_DELETE_OPTION_PREFIX_NAME)) { // プレフィクスが削除か？
					String newKey = key.substring(prefixDeleteLength); // ピリカマークを削除した属性名を求める
					if ("name".equalsIgnoreCase(newKey)) {
						parts.setName(null);
					} 
					optionMap.remove(newKey); // 属性を削除
					optionMap.remove(key); // ピリカマーク属性名を削除
				} else if (key.length() > prefixChangeLength && key.substring(0, prefixChangeLength).equalsIgnoreCase(PIRKA_MOCK_CHANGE_OPTION_PREFIX_NAME)) { // プレフィクスが置き換えか？
					String newKey = key.substring(prefixChangeLength); // ピリカマークを削除した属性名を求める
					if ("name".equalsIgnoreCase(newKey)) {
						parts.setName(optionMap.get(key));
					}
					optionMap.put(newKey, optionMap.get(key)); // その属性名で値を登録
					optionMap.remove(key); // ピリカマーク属性名を削除
				}
			}
		}

	}

	public static void main(String[] args) {
		try {
			List<HtmlParts> list = cutMockup(HtmlSplitAnalyzer.getHtmlParts(HtmlIncludeAnalyzer.include("/jp/oarts/pirka/core/win/Test.html")));
			System.out.println(HtmlTools.toSimpleString(list));

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
