package jp.oarts.pirka.core.analyzer.html;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Reader;
import java.io.Serializable;
import java.io.StringReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import jp.oarts.pirka.core.general.HtmlParts;
import jp.oarts.pirka.core.general.HtmlPartsType;
import jp.oarts.pirka.core.kernel.PirkaThreadMap;

/**
 * HTMLのインクルード処理
 * 
 * HTMLファイルに記載されている以下の構文のコメントをそのコメントに記述してある ファイルよりHTMLを抜き出しインクルード（展開）する
 * 
 * <!--#include dir="○○○" packege="△△△" file="◇◇◇" -->
 * 
 * 
 * ○○○ HTMLファイル時として扱われた時のファイル格納ディレクトリ（相対パス、絶対パス） 相対ディレクトリが指定されるとインクルードコメントが記載されているファイルからの相対となる
 * 
 * △△△ HTMLリソースファイルとして扱われた時のファイル格納パケージ名
 * 
 * ◇◇◇ HTMLファイル名、拡張子がhtmlの場合はそのファイルのbodyタグの内側のみインクルードされる
 * 
 * 注意！ <!--#include dir="○○○" packege="△△△" file="◇◇◇" -->の解釈はタグ構造を無視して行なわれます。
 * 
 * @author ito
 * 
 */
public class HtmlIncludeAnalyzer implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -663258848497282089L;

	/** インクルードコメント開始文字列 */
	private static final String INCLUDE_START_STRING = "<!--#include";

	/** インクルードコメント終了文字列 */
	private static final String INCLUDE_END_STRING = "-->";

	/** インクルードコメント内ディレクトリ指定属性名 */
	private static final String DIR_STRING = "dir";

	/** インクルードコメント内パッケージ指定属性名 */
	private static final String PACKEGE_STRING = "packege";

	/** インクルードコメント内ファイル名指定属性名 */
	private static final String FILE_STRING = "file";

	/** インクルードコメント内bodyタグのみのインクルードを行なうファイル名の拡張子（.付き） */
	private static final String HTML_FILE_SAFIX = ".html";

	/**
	 * 指定されたHTMLファイル内のインクルードを展開したストリングを求める
	 * 
	 * @param file
	 *            ファイル
	 * @return 展開されたHTMLファイルイメージ
	 */
	public static String include(File file) throws IOException {
		HtmlIncludeAnalyzer myObject = new HtmlIncludeAnalyzer();

		return myObject.includeMain(file);
	}

	// /**
	// * 指定されたHTMLファイル内のインクルードを展開したストリングを求める
	// *
	// * @param packegeNmae
	// * パッケージ名
	// * @param resourceName
	// * リソース名
	// * @return 展開されたHTMLファイルイメージ
	// */
	// public static String include(String packegeNmae, String resourceName) throws IOException {
	// HtmlInclude myObject = new HtmlInclude();
	//
	// return myObject.includeMain(packegeNmae, resourceName);
	// }

	/**
	 * 指定されたHTMLファイル内のインクルードを展開したストリングを求める
	 * 
	 * @param resourceName
	 *            リソース名
	 * @return 展開されたHTMLファイルイメージ
	 */
	public static String include(String resourceName) throws IOException {
		HtmlIncludeAnalyzer myObject = new HtmlIncludeAnalyzer();

		return myObject.includeMain(resourceName);
	}

	/**
	 * インクルード処理開始
	 * 
	 * @param file
	 *            ファイル
	 * @return インクルードが展開された文字列
	 * @throws IOException
	 */
	private String includeMain(File file) throws IOException {

		return includeMain(new HtmlRealFile(file));
	}

	/**
	 * インクルード処理開始
	 * 
	 * @param resourceName
	 *            リソース名（パッケージ名を含む）
	 * @return インクルードが展開された文字列
	 * @throws IOException
	 */
	// private String includeMain(String packegeName, String file) throws IOException {
	private String includeMain(String file) throws IOException {

		// return includeMain(new HtmlResourceFile(packegeName, file));
		return includeMain(new HtmlResourceFile(file));
	}

	/**
	 * インクルード処理開始
	 * 
	 * @return インクルードが展開された文字列
	 * @throws IOException
	 */
	private String includeMain(HtmlFile htmlFile) throws IOException {

		// 同じHTMLファイルが再帰的に展開されるのを防ぐためのスタック
		Stack<HtmlFile> stack = new Stack<HtmlFile>();
		stack.push(htmlFile);

		// 展開された文字列を格納するストリングバッファ */
		StringBuilder sb = new StringBuilder();

		// インクルード展開メイン処理を呼ぶ
		includeMain(sb, htmlFile, stack, true);

		return sb.toString();
	}

	/**
	 * インクルード展開メイン処理（再起呼び出し）
	 * 
	 * @param sb
	 *            展開結果格納ストリングバッファ
	 * @param file
	 *            HTMLファイル
	 * @param stack
	 *            スタック
	 * @param fullIncludeFlag
	 *            true=ファイル内の全情報をインクルード、false=ファイル内のBodyタグ内のみインクルード
	 * @throws IOException
	 */
	private void includeMain(StringBuilder sb, HtmlFile file, Stack<HtmlFile> stack, boolean fullIncludeFlag) throws IOException {

		int index = 0;
		int indexNext = 0;

		String htmlStr = file.toFileImage();
		if (!fullIncludeFlag) {
			htmlStr = getBody(htmlStr);
		}

		while (true) {
			index = htmlStr.indexOf(INCLUDE_START_STRING, indexNext);
			if (index < 0) {
				break;
			}
			if (index > indexNext) {
				sb.append(htmlStr.substring(indexNext, index));
				indexNext = index;
			}
			int indexCommentEnd = htmlStr.indexOf(INCLUDE_END_STRING, index);
			if (indexCommentEnd < 0) {
				break;
			}

			String comment = htmlStr.substring(indexNext, indexCommentEnd);
			indexNext = indexCommentEnd + INCLUDE_END_STRING.length();

			Map<String, String> map = HtmlTools.getOptionMap(comment);

			String dir = map.get(DIR_STRING);
			String packageName = map.get(PACKEGE_STRING);
			String fileName = map.get(FILE_STRING);
			if (dir == null || dir.length() <= 0 || packageName == null || packageName.length() <= 0 || fileName == null || fileName.length() <= 0) {
				throw new RuntimeException("HTMLファイル中のインクルードの書式にあやまりがあります " + comment);
			}

			HtmlFilePath filePath = new HtmlFilePath(dir, packageName, fileName);
			HtmlFile includeFile = file.createHtmlFile(filePath);

			if (stack.contains(includeFile)) {
				sb.append(comment);
				sb.append(INCLUDE_END_STRING);
			} else {
				stack.push(includeFile);
				if (fileName != null && fileName.length() > HTML_FILE_SAFIX.length() //
						&& HTML_FILE_SAFIX.equalsIgnoreCase(fileName.substring(fileName.length() - HTML_FILE_SAFIX.length()))) {
					includeMain(sb, includeFile, stack, false);
				} else {
					includeMain(sb, includeFile, stack, true);
				}
				stack.pop();
			}
		}

		if (indexNext < htmlStr.length()) {
			sb.append(htmlStr.substring(indexNext));
		}
	}

	/**
	 * HTMLファイルイメージの文字列よりBODYタグで囲まれた文字列を取得する。 <BR>
	 * このときコメントアウトされたBODYタグは対象外とする。
	 * 
	 * @param htmlStr
	 *            HTMLファイルイメージの文字列
	 * @return BODYタグで囲まれた文字列
	 * @throws IOException
	 */
	protected String getBody(String htmlStr) throws IOException {

		Reader r = null;
		try {
			r = new StringReader(htmlStr);
			ArrayList<HtmlParts> htmlPartsList = HtmlSplitAnalyzer.getHtmlParts(r);

			HtmlParts bodyParts = searchTag(htmlPartsList, "body");
			if (bodyParts != null) {
				List<HtmlParts> chaildList = bodyParts.getChild();
				if (chaildList != null) {
					return HtmlTools.makeHtmlString(chaildList);
				}

			}
			return "";
		} finally {
			if (r != null) {
				r.close();
			}
		}
	}

	/**
	 * HTMLパーツリストより指定されたタグを今朝苦する。
	 * 
	 * @param htmlPartsList
	 *            HTMLパーツリスト
	 * @param tagName
	 *            タグ名
	 * @return 検索されたHTMLパーツ
	 * @throws IOException
	 */
	protected HtmlParts searchTag(List<HtmlParts> htmlPartsList, String tagName) {

		tagName = tagName.toLowerCase();
		for (HtmlParts parts : htmlPartsList) {

			if (parts.getType() == HtmlPartsType.TAG) {
				// System.out.println(parts.getTagName());
				if (tagName.equalsIgnoreCase(parts.getTagName())) {
					return parts;
				} else {
					List<HtmlParts> chaildList = parts.getChild();
					if (chaildList != null) {
						HtmlParts seachParts = searchTag(chaildList, tagName);
						if (seachParts != null) {
							return seachParts;
						}
					}
				}
			}
		}
		return null;
	}

	/**
	 * 検索される文字列より指定された文字列を検索しそのインデックスを取得する。英字は大文字と小文字を同じものとして検索する。
	 * 
	 * @param targetString
	 *            検索される文字列
	 * @param searchString
	 *            検索文字列
	 * @param fromIndex
	 *            開始位置（0オリジン）
	 * @return -1 見つからない
	 */
	public int indexIgnoreCaseOf(String targetString, String searchString, int fromIndex) {
		if (targetString == null || targetString.equals("")) {
			return -1;
		}
		if (searchString == null || searchString.equals("")) {
			return -1;
		}
		if (0 > (targetString.length() - searchString.length())) {
			return -1;
		}
		if (fromIndex < 0) {
			fromIndex = 0;
		}
		searchString = searchString.toLowerCase(); // 検索用文字列"searchString"中の全ての半角英大/小文字を半角英小文字にする
		int len = (targetString.length() - searchString.length());
		for (int index = fromIndex; index <= len; index++) {
			if (Character.toLowerCase(targetString.charAt(index)) == searchString.charAt(0) && loop(targetString, searchString, index)) {
				return index;
			}
		}
		return -1;
	}

	/**
	 * 
	 * @param targetString
	 * @param searchString
	 * @param index
	 * @return true=同じ
	 */
	private static boolean loop(String targetString, String searchString, int index) {

		for (int j = 1; j < searchString.length(); j++) {
			if (Character.toLowerCase(targetString.charAt(index + j)) != searchString.charAt(j)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * HTMLファイルパス
	 */
	class HtmlFilePath {
		/** ディレクトリ */
		public String dir;

		/** パッケージ名 */
		public String pakageName;

		/** ファイル名 */
		public String fileNmae;

		/**
		 * コンストラクタ
		 * 
		 * @param dir
		 *            ディレクトリ
		 * @param pakageName
		 *            パッケージ名
		 * @param fileNmae
		 *            ファイル名
		 */
		public HtmlFilePath(String dir, String pakageName, String fileNmae) {
			this.dir = dir;
			this.pakageName = pakageName;
			this.fileNmae = fileNmae;
		}
	}

	/**
	 * HTMLファイルインターフェース
	 * 
	 */
	interface HtmlFile {

		/**
		 * ファイルの内容をStringとして取り出す
		 * 
		 * @return ファイルの内容
		 */
		public String toFileImage() throws IOException;

		/**
		 * 指定されたHTMLファイルパスより新たなHTMLファイルパス作成する
		 * 
		 * @param htmlFilePath
		 *            HTMLファイルパス
		 * @return 新たなHTMLファイルパス
		 * @throws IOException
		 */
		public HtmlFile createHtmlFile(HtmlFilePath htmlFilePath) throws IOException;

	}

	/**
	 * HTMLファイル（実ファイル）
	 */
	class HtmlRealFile implements HtmlFile {

		/** ファイル */
		private File file;

		/**
		 * コンストラクタ
		 * 
		 * @param file
		 *            ファイルオブジェクト
		 */
		public HtmlRealFile(File file) throws IOException {
			this.file = file.getCanonicalFile();
		}

		/**
		 * ファイルの内容をStringとして取り出す
		 * 
		 * @return ファイルの内容
		 */
		public String toFileImage() throws IOException {

			byte[] buffer = new byte[4096];
			BufferedInputStream bis = null;
			ByteArrayOutputStream baos = null;

			try {
				bis = new BufferedInputStream(new FileInputStream(file));
				baos = new ByteArrayOutputStream();

				while (true) {
					int length = bis.read(buffer);
					if (length <= 0) {
						break;
					}
					baos.write(buffer, 0, length);
				}
				baos.flush();
				// return new String(baos.toByteArray(), "JISAutoDetect");
				// return new String(baos.toByteArray(), PirkaThreadMap.getEntryPointObjct().getResourceHtmlFileCharset());
				return new String(baos.toByteArray()); // 実ファイルの場合はOSのキャラクタセットを使用

			} finally {
				if (baos != null) {
					baos.close();
				}
				if (bis != null) {
					bis.close();
				}
			}
		}

		/**
		 * 指定されたHTMLファイルパスより新たなHTMLファイルパス作成する 相対パス・絶対パスを意識して構築する
		 * 
		 * @param htmlFilePath
		 *            HTMLファイルパス
		 * @return 新たなHTMLファイルパス
		 * @throws IOException
		 */
		public HtmlFile createHtmlFile(HtmlFilePath htmlFilePath) throws IOException {

			File newDir = new File(htmlFilePath.dir);
			File baseDir = null;

			if (newDir.isAbsolute()) {
				baseDir = newDir;
			} else {
				baseDir = new File(file.getParentFile(), htmlFilePath.dir);
			}

			return (HtmlFile) (new HtmlRealFile(new File(baseDir, htmlFilePath.fileNmae)));
		}

		/**
		 * 指定さたオブジェクトが自オブジェクトと等しいか判定を行なう
		 * 
		 * @param object
		 *            オブジェクト
		 * @return true=等しい
		 */
		public boolean equals(Object object) {
			if (object == null || !(object instanceof HtmlRealFile)) {
				return false;
			}
			return file.equals(((HtmlRealFile) object).file);

		}
	}

	/**
	 * HTMLファイル（リソースファイル）
	 */
	class HtmlResourceFile implements HtmlFile {

		// /** パッケージ名 */
		// private String packegeName;

		// /** パッケージディレクトリ */
		// private String packegeDir;

		/** リソースファイル名 */
		private String file;

		/**
		 * コンストラクタ
		 * 
		 * @param file
		 *            リソースファイル名
		 */
		public HtmlResourceFile(String packegeName, String file) {
			this.file = "/" + packegeName.replace('.', '/') + "/" + file;
		}

		/**
		 * コンストラクタ
		 * 
		 * @param file
		 *            リソースファイル名
		 */
		public HtmlResourceFile(String file) {
			this.file = file;
		}

		/**
		 * ファイルの内容をStringとして取り出す
		 * 
		 * @return ファイルの内容
		 */
		public String toFileImage() throws IOException {

			byte[] buffer = new byte[4096];
			BufferedInputStream bis = null;
			ByteArrayOutputStream baos = null;

			try {
				URL url = HtmlIncludeAnalyzer.class.getResource(file);
				if (url == null) {
					throw new IOException("リソースファイルが見つかりません file=" + file);
				}
				bis = new BufferedInputStream(url.openStream());
				baos = new ByteArrayOutputStream();

				while (true) {
					int length = bis.read(buffer);
					if (length <= 0) {
						break;
					}
					baos.write(buffer, 0, length);
				}
				baos.flush();
				return new String(baos.toByteArray(), PirkaThreadMap.getEntryPointObjct().getResourceHtmlFileCharset());

			} finally {
				if (baos != null) {
					baos.close();
				}
				if (bis != null) {
					bis.close();
				}
			}
		}

		/**
		 * 指定されたHTMLファイルパスより新たなHTMLファイルパス作成する
		 * 
		 * @param htmlFilePath
		 *            HTMLファイルパス
		 * @return 新たなHTMLファイルパス
		 * @throws IOException
		 */
		public HtmlFile createHtmlFile(HtmlFilePath htmlFilePath) {

			if(htmlFilePath.pakageName==null || htmlFilePath.pakageName.length() <= 0){
				return (HtmlFile) (new HtmlResourceFile(htmlFilePath.fileNmae));
			}else{
				return (HtmlFile) (new HtmlResourceFile(htmlFilePath.pakageName, htmlFilePath.fileNmae));
			}
		}

		/**
		 * 指定さたオブジェクトが自オブジェクトと等しいか判定を行なう
		 * 
		 * @param object
		 *            オブジェクト
		 * @return true=等しい
		 */
		public boolean equals(Object object) {
			if (object == null || !(object instanceof HtmlResourceFile)) {
				return false;
			}
			return file.equals(((HtmlResourceFile) object).file);

		}
	}

	/**
	 * テスト用メイン
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		try {
			System.out.println("--- HTMLリソースファイルテスト---------------------------");
			System.out.println(include("/jp/oarts/pirka/core/analyzer/test/test1.html"));
//			System.out.println("--- HTMLファイルテスト---------------------------");
//			System.out.println(include(new File("E:/Job/oa/make/pirka/test/include/test1.html")));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
