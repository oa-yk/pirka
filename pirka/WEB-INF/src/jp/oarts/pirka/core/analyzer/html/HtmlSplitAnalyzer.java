package jp.oarts.pirka.core.analyzer.html;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Serializable;
import java.io.StringReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.TreeMap;

import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.HtmlPartsType;

/**
 * HTMLファイルを分解するクラス
 * 
 * @author ito
 * 
 */
public class HtmlSplitAnalyzer  implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 6298559473325517048L;

	/**
	 * 文字列のHTMLファイルイメージを読み込みHTML部品リストを作成する。
	 * 
	 * @param html
	 *            HTMLファイルイメージ
	 * @return 部品リス
	 * @throws IOException
	 */
	public static List<HtmlParts> getHtmlParts(String html) {
		Reader r = null;
		try {
			r = new StringReader(html);
			return getHtmlParts(r);
		} catch (IOException e) {
			// ストリングリーダーなのでエラーは無いはず
			throw new RuntimeException("IOエラーが発生しました");
		} finally {
			if (r != null) {
				try {
					r.close();
				} catch (IOException e) {
					// ストリングリーダーなのでエラーは無いはず
					throw new RuntimeException("IOエラーが発生しました");
				}
			}
		}
	}

	/**
	 * リーダーよりHTMLファイルイメージを読み込みHTML部品リストを作成する。
	 * 
	 * @param r
	 *            リーダー
	 * @return 部品リスト
	 * @throws IOException
	 */
	public static ArrayList<HtmlParts> getHtmlParts(Reader r) throws IOException {

		Stack<String> deepStack = new Stack<String>();
		int deep = 0;
		String[] parts = split(r);
		HtmlParts[] htmlPatrs = new HtmlParts[parts.length];

		for (int i = parts.length - 1; i >= 0; i--) {

			htmlPatrs[i] = new HtmlParts();

			HtmlPartsType type = getType(parts[i]);

			htmlPatrs[i].setType(type);
			htmlPatrs[i].setOrgString(parts[i]);

			String tagName = "";
			if (type == HtmlPartsType.TAG || type == HtmlPartsType.TAG_END) {
				tagName = getTagName(parts[i]);
				TreeMap<String, String> optionMap = HtmlTools.getOptionMap(parts[i]);
				htmlPatrs[i].setOption(optionMap);
				String name = optionMap.get("name");
				if (name != null && name.length() > 0) {
					htmlPatrs[i].setName(name);
				}
			}
			htmlPatrs[i].setTagName(tagName);

			if (htmlPatrs[i].getType() == HtmlPartsType.TAG_END) {
				deepStack.push(tagName);
				htmlPatrs[i].setDeep(deep);
				deep++;
			} else if (htmlPatrs[i].getType() == HtmlPartsType.TAG) {
				if (deepStack.size() > 0 && deepStack.peek().equals(tagName)) {
					deep--;
					htmlPatrs[i].setDeep(deep);
					deepStack.pop();
				} else {
					htmlPatrs[i].setDeep(deep);
				}
			} else {
				htmlPatrs[i].setDeep(deep);
			}

		}

		if (htmlPatrs.length > 0 && htmlPatrs[0].getDeep() != 0) {
			throw new RuntimeException("HTMLの解析に失敗しました。タグの階層に誤りがあります。");
		}

		ArrayList<HtmlParts> list = new ArrayList<HtmlParts>();

		gatherHtmlParts(list, 0, 0, htmlPatrs);

		return list;

	}

	/**
	 * HTMLの部品を集める
	 * 
	 * @param list
	 *            集めた部品を格納するリスト
	 * @param deep
	 *            現在のタグの階層（深さ）
	 * @param offset
	 *            処理を開始するbaseListのオフセット
	 * @param baseList
	 *            HTMLパーツの一覧
	 * @return タグの階層（深さ）
	 */
	private static int gatherHtmlParts(ArrayList<HtmlParts> list, int deep, int offset, HtmlParts[] baseList) {

		for (int i = offset; i < baseList.length; i++) {
			if (baseList[i].getDeep() < deep) {
				return i;
			}

			if (baseList[i].getType() == HtmlPartsType.TAG) {

				if (i < baseList.length - 1) {
					if (baseList[i + 1].getDeep() > deep) {
						ArrayList<HtmlParts> childList = new ArrayList<HtmlParts>();
						list.add(baseList[i]);
						baseList[i].setChild(childList);

						int nextOffset = gatherHtmlParts(childList, baseList[i + 1].getDeep(), i + 1, baseList);
						if (nextOffset < 0) {
							return -1;
						}
						baseList[i].setEndTag(baseList[nextOffset].getOrgString());
						i = nextOffset;
					} else if (baseList[i + 1].getDeep() == deep && baseList[i + 1].getType() == HtmlPartsType.TAG_END) {
						ArrayList<HtmlParts> childList = new ArrayList<HtmlParts>();
						list.add(baseList[i]);
						baseList[i].setChild(childList);

						// int nextOffset = gatherHtmlParts(childList, baseList[i + 1].getDeep(), i + 1, baseList);
						// if (nextOffset < 0) {
						// return -1;
						// }
						baseList[i].setEndTag(baseList[i + 1].getOrgString());
						i = i + 1;
					} else {
						list.add(baseList[i]);
					}
				}
			} else {
				list.add(baseList[i]);
			}
		}
		return -1;

	}

	/**
	 * パラメータで与えられた文字列がHTML上のコメント、開始タグ、終了タグ、文字列のどれに該当するかを調べそのタイプを返す。
	 * 
	 * @param str
	 *            文字列
	 * @return HTML部品タイプ
	 */
	private static HtmlPartsType getType(String str) {

		if (str.length() >= 7 && str.substring(0, 4).equals("<!--") && str.substring(str.length() - 3).equals("-->")) {
			return HtmlPartsType.COMMENT;
		}

		if (str.length() >= 4 && str.substring(0, 2).equals("</") && HtmlTools.isTagChar(str.charAt(2)) && str.charAt(str.length() - 1) == '>') {
			return HtmlPartsType.TAG_END;
		}

		if (str.length() >= 3 && str.charAt(0) == '<' && HtmlTools.isTagChar(str.charAt(1)) && str.charAt(str.length() - 1) == '>') {
			return HtmlPartsType.TAG;
		}

		return HtmlPartsType.STRING;

	}

	/**
	 * 開始タグ、終了タグよりタグ名を取り出す。取り出したタグ名は英小文字に変換する。
	 * 
	 * @param str
	 *            タグ文字列
	 * @return タグ名称（英小文字）
	 */
	private static String getTagName(String str) {

		int offset = 0;
		if (str.charAt(1) == '/') {
			offset = 2;
		} else {
			offset = 1;
		}

		StringBuilder sb = new StringBuilder();
		for (int i = offset; i < str.length(); i++) {
			char c = str.charAt(i);
			if (!HtmlTools.isTagInSeparator(c) && c != '>') {
				sb.append(c);
			} else {
				break;
			}
		}

		return sb.toString().toLowerCase();
	}

	/**
	 * リーダーからデータを読み込み文字列、コメント、開始タグ、終了タグに分ける。
	 * 
	 * @param r
	 *            リーダー
	 * @return スプリットした文字列の配列
	 * @throws IOException
	 */
	private static String[] split(Reader r) throws IOException {

		boolean startFlag = false;
		StringBuilder sb = new StringBuilder();
		ArrayList<String> parts = new ArrayList<String>();

		while (true) {
			int cint = r.read();
			if (cint < 0) {
				break;
			}
			char c = (char) cint;

			if (!startFlag) {
				if (c == '<') {
					if (sb.length() > 0) {
						parts.add(sb.toString());
						sb.setLength(0);
					}
					startFlag = true;
				}
				sb.append(c);
			} else {
				sb.append(c);
				if (c == '!') {
					commentStart(sb, r, parts);
				} else if (HtmlTools.isTagChar(c)) {
					tagStart(sb, r, parts);
				} else if (c == '/') {
					endTagStart(sb, r, parts);
				}
				startFlag = false;
			}
		}

		if (sb.length() > 0) {
			parts.add(sb.toString());
			sb.setLength(0);
		}

		return parts.toArray(new String[0]);
	}

	/**
	 * リーダーよりコメント終端までを取り出しストリングビルダーオブジェクト及びリストへ格納する。 <b> 現在リーダーから読み出している文字列がコメントでなければリストへは保存しない。
	 * 
	 * @param sb
	 *            ストリングビルダーオブジェクト
	 * @param r
	 *            リーダー
	 * @param parts
	 *            リスト
	 * @throws IOException
	 */
	private static void commentStart(StringBuilder sb, Reader r, ArrayList<String> parts) throws IOException {

		while (true) {
			int cint = r.read();
			if (cint < 0) {
				break;
			}
			char c = (char) cint;

			sb.append(c);
			if (sb.length() <= 4) {
				if (c != '-') {
					return;
				}
			} else {
				if (c == '>' && sb.length() >= 7 && sb.charAt(sb.length() - 2) == '-' && sb.charAt(sb.length() - 3) == '-') {
					parts.add(sb.toString());
					sb.setLength(0);
					return;
				}

			}
		}

	}

	/**
	 * リーダーよりタグの終端までを取り出しストリングビルダーオブジェクト及びリストへ格納する。<b> 現在リーダーから読み出している文字列が開始タグでなければリストへは保存しない。
	 * 
	 * @param sb
	 *            ストリングビルダーオブジェクト
	 * @param r
	 *            リーダー
	 * @param parts
	 *            リスト
	 * @throws IOException
	 */
	static void tagStart(StringBuilder sb, Reader r, ArrayList<String> parts) throws IOException {

		while (true) {
			int cint = r.read();
			if (cint < 0) {
				break;
			}
			char c = (char) cint;

			sb.append(c);
			if (c == '>') {
				parts.add(sb.toString());
				sb.setLength(0);
				return;
			} else if (c == '\"' || c == '\'') {
				HtmlTools.stringStart(sb, r, c);
			}
		}

	}

	/**
	 * リーダーよりタグの終端までを取り出しストリングビルダーオブジェクト及びリストへ格納する。 現在リーダーから読み出している文字列が終了タグでなければリストへは保存しない。
	 * 
	 * @param sb
	 *            ストリングビルダーオブジェクト
	 * @param r
	 *            リーダー
	 * @param parts
	 *            リスト
	 * @throws IOException
	 */
	static void endTagStart(StringBuilder sb, Reader r, ArrayList<String> parts) throws IOException {

		while (true) {
			int cint = r.read();
			if (cint < 0) {
				break;
			}
			char c = (char) cint;

			sb.append(c);
			if (sb.length() == 3 && !HtmlTools.isTagChar(c)) {
				return;
			}
			if (c == '>') {
				parts.add(sb.toString());
				sb.setLength(0);
				return;
			} else if (c == '\"' || c == '\'') {
				HtmlTools.stringStart(sb, r, c);
			}
		}

	}

	/**
	 * テストメイン
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		BufferedReader br = null;

		int no = 0;
		try {
			// br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
			// br = new BufferedReader(new InputStreamReader(HtmlSplit.class
			// .getResourceAsStream("test.html"), "JISAutoDetect"));

			URL url = HtmlSplitAnalyzer.class.getResource("/jp/oarts/hbj/control/view/FatalErrorDefaultWindow.html");
			System.out.println("URL=" + url.toString());

			br = new BufferedReader(new InputStreamReader(url.openStream(), "JISAutoDetect"));

			ArrayList<HtmlParts> htmlParts = getHtmlParts(br);
			for (HtmlParts part : htmlParts) {
				no++;
				System.out.println(no + ":" + part.toString());
			}

			// for (HtmlParts htmlPart : htmlParts) {
			// no++;
			// System.out.println(no + ":" + htmlPart.toString());
			//
			// }

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (br != null) {
				try {
					br.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

}
