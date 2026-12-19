package jp.oarts.pirka.core.app;

import java.util.*;
import java.io.*;

import javax.servlet.http.HttpServletRequest;

import jp.oarts.pirka.core.kernel.PirkaUploadManager;

/**
 * リクエストをパースするクラス
 * 
 * @author ito
 * 
 */
public class ReqParser implements Serializable {

	private static final String MULTIPPART_STRING = "multipart/form-data";

	private static final String AJAX_STRING = "application/x-www-form-urlencoded";

	private static final String CONTENT_DISPOSITION_HEAD = "content-disposition:";

	/**
	 * HTTPリクエストを解析しリクエストマップとファイル番号リストに値を格納する
	 * 
	 * @param req
	 *            リクエスト
	 * @param reqMap
	 *            リクエストマップ
	 * @throws IOException
	 */
	public static void parserAjax(HttpServletRequest req, Map<String, String[]> reqMap) throws IOException {
		Enumeration en = req.getParameterNames();
		while (en.hasMoreElements()) {
			String name = (String) en.nextElement();
			name = convertKanji(name);
			String[] values = req.getParameterValues(name);
			for (int i = 0; i < values.length; i++) {
				values[i] = new String(values[i].getBytes("8859_1"), "UTF-8");
			}
			reqMap.put(name, values);
		}
	}

	private static void parserAjax(InputStream is, Map<String, String[]> reqMap) throws IOException {
		ByteArrayOutputStream baos = null;
		try {
			byte[] buff = new byte[2048];
			baos = new ByteArrayOutputStream();
			while (true) {
				int len = is.read(buff);
				if (len <= 0) {
					break;
				}
				baos.write(buff, 0, len);
			}
			baos.flush();
			System.out.println(new String(baos.toByteArray(), "UTF-8"));
		} finally {
			if (baos != null) {
				baos.close();
			}
			if (is != null) {
				is.close();
			}
		}

	}

	/**
	 * HTTPリクエストを解析しリクエストマップとファイル番号リストに値を格納する
	 * 
	 * @param req
	 *            リクエスト
	 * @param reqMap
	 *            リクエストマップ
	 * @param fileNoList
	 *            ファイル番号リスト
	 * @throws IOException
	 */
	public static void parser(HttpServletRequest req, Map<String, String[]> reqMap, List<Long> fileNoList) throws IOException {

		String contentType = req.getContentType();

		if (contentType != null && contentType.toLowerCase().indexOf(MULTIPPART_STRING) >= 0) { // アップロード系のフォーマットかの判定
			// マルチパート（アップロード）
			multipartParser(req.getInputStream(), reqMap, fileNoList);
		} else {
			// シングルパート
			singleParser(req, reqMap);
		}
	}

	/**
	 * シングルパートの解析
	 * 
	 * @param req
	 *            リクエスト
	 * @param reqMap
	 *            解析分解されたパラメータマップ
	 * @throws エラー時
	 */
	private static void singleParser(HttpServletRequest req, Map<String, String[]> reqMap) throws IOException {

		Enumeration en = req.getParameterNames();
		while (en.hasMoreElements()) {
			String name = (String) en.nextElement();
			name = convertKanji(name);
			String[] values = req.getParameterValues(name);
			for (int i = 0; i < values.length; i++) {
				values[i] = convertKanji(values[i]);
			}
			reqMap.put(name, values);
		}

	}

	/**
	 * マルチパートの解析
	 * 
	 * @param sis
	 *            インプットストリーム
	 * @param reqMap
	 *            解析分解されたパラメータマップ
	 * @throws エラー時
	 */
	private static void multipartParser(InputStream sis, Map<String, String[]> reqMap, List<Long> fileNoList) throws IOException {

		// 以下のロジックのファイル登録部と漢字変換とループは見直す

		HashMap<String, List> paramMap = new HashMap<String, List>();
		BufferedOutputStream bos = null;
		byte[] tempBuff = new byte[1024];
		byte[] tempValue = new byte[256];
		int tempValueOffset = 0;
		boolean bFileOut = false;
		long fileNo = 0;

		try {
			do {
				// ファイルデータの終端文字パターンをキープ
				byte[] boundaryTemp = readByteLine(sis, tempBuff);

				// ファイルデータの終端文字パターンが0バイトだとデータ無しと判断
				if (boundaryTemp.length <= 0)
					throw new EOFException("終端文字パターン無し");

				// ファイルデータの終端文字パターンの先頭にCRLFを付加
				byte[] boundary = new byte[boundaryTemp.length + 2];
				System.arraycopy(boundaryTemp, 0, boundary, 2, boundaryTemp.length);
				boundary[0] = 0x0d;
				boundary[1] = 0x0a;

				// マルチパート分ループ
				while (true) {
					bFileOut = false;

					// content-disposition行を読む
					String contentDisposition = readStringLine(sis, tempBuff);

					// content-disposition行の先頭文字列がCONTENT_DISPOSITION_HEADかチェックする
					if (contentDisposition.length() <= CONTENT_DISPOSITION_HEAD.length())
						throw new EOFException("CONTENT_DISPOSITION_HEAD長エラー");
					if (!contentDisposition.substring(0, CONTENT_DISPOSITION_HEAD.length()).toLowerCase().equals(CONTENT_DISPOSITION_HEAD))
						throw new EOFException("CONTENT_DISPOSITION_HEADエラー");

					// content-disposition行のよりname及びfilenameを取り出す
					String name = "";
					String filename = "";

					contentDisposition = contentDisposition.substring(CONTENT_DISPOSITION_HEAD.length()).trim();
					StringTokenizer st = new StringTokenizer(contentDisposition, ";");
					int count = st.countTokens();
					if (count < 1)
						break;

					for (int i = 0; i < count; i++) {
						StringTokenizer st2 = new StringTokenizer(st.nextToken().trim(), "=");
						if (st2.countTokens() == 2) {
							String key = st2.nextToken().toLowerCase().trim();
							String value = st2.nextToken();
							if (key.equals("name")) {
								name = cutDC(value);
							} else if (key.equals("filename")) {
								filename = cutDC(value);
							}
						}
					}

					// content-disposition行のよりname及びfilenameが取り出せないときは中止
					bFileOut = false;
					bos = null;
					if (!filename.equals("")) {
						// System.out.println("filename="+filename) ;
						fileNo = PirkaUploadManager.getFileNo();
						fileNoList.add(fileNo);
						File tempFile = PirkaUploadManager.getFile(fileNo);
						bos = new BufferedOutputStream(new FileOutputStream(tempFile));
						bFileOut = true;
					}

					// 空行まで読み飛ばす
					while (true) {
						if (readStringLine(sis, tempBuff).equals(""))
							break;
					}

					tempValueOffset = 0;
					int offset = 0;
					int length = 0;
					long outCount = 0;
					while (true) {
						int readCount = sis.read(tempBuff, offset++, 1);
						if (readCount <= 0) {
							throw new EOFException("データ読み取り中にEOF");
						}
						if (offset >= boundary.length) {
							if (checkEnd(tempBuff, offset - boundary.length, boundary) == true) {
								break;
							} else {
								if (bFileOut == true) {
									if (bos != null) {
										bos.write(tempBuff, offset - boundary.length, 1);
										outCount++;
									}
								} else {
									if (tempValueOffset < tempValue.length) {
										tempValue[tempValueOffset++] = tempBuff[offset - boundary.length];
									} else {
										byte[] t = tempValue;
										tempValue = new byte[t.length + 100];
										System.arraycopy(t, 0, tempValue, 0, t.length);
										tempValue[tempValueOffset++] = tempBuff[offset - boundary.length];
									}
								}
							}

							if (offset >= tempBuff.length) {
								System.arraycopy(tempBuff, offset - boundary.length + 1, tempBuff, 0, boundary.length - 1);
								offset = boundary.length - 1;
							}
						}
					}
					if (bFileOut) {
						if (bos != null) {
							bos.close();
							bos = null;
						}
						setParam(name, filename, paramMap);
						setParam(name, "" + fileNo, paramMap);
						// paramMap.put(name, ""+fileNo+"\t"+filename) ;
					} else {
						byte[] tempByte = new byte[tempValueOffset];
						System.arraycopy(tempValue, 0, tempByte, 0, tempValueOffset);
						// paramMap.put(name, new String(tempByte, "JISAutoDetect")) ;
						// setParam(name, new String(tempByte, "JISAutoDetect")) ;
						setParam(name, tempByte, paramMap);
					}
					// Skip one line
					readStringLine(sis, tempBuff);
				}
			} while (false);
		} catch (EOFException e) {
		} catch (IOException e) {
			throw e;
		} finally {
			sis.close();
		}

		for (String key : paramMap.keySet()) {
			reqMap.put(key, (String[]) paramMap.get(key).toArray(new String[0]));
		}
	}

	/**
	 * 指定されたサーブレットインプットストリームよりCRLFまでのデータを読み込む。 ただし、CRLFが作業バッファで指定された領域長まで存在しないときは領域長までとする。
	 * 
	 * @param is
	 *            サーブレットインプットストリーム
	 * @param tempBuff
	 *            作業バッファ
	 * @return 読み込んだ領域（ただし、何も読み込まないうちにストリームが空になったらnullを返す）
	 */
	private static byte[] readByteLine(InputStream is, byte[] tempBuff) throws IOException {
		int offset = 0;
		int mode = 0;
		while (true) {
			if (offset >= tempBuff.length) {
				break;
			}
			if (is.read(tempBuff, offset, 1) < 1) {
				break;
			}

			byte byteData = tempBuff[offset++];
			if (byteData == 0x0d) {
				mode = 1;
			} else if (byteData == 0x0a && mode == 1) {
				mode = 2;
				break;
			} else {
				mode = 0;
			}
		}
		offset -= mode;
		if (offset <= 0) {
			if (mode != 2) {
				throw new EOFException("eof");
			} else {
				return new byte[0];
			}
		}

		byte[] buff = new byte[offset];
		System.arraycopy(tempBuff, 0, buff, 0, offset);

		return buff;
	}

	/**
	 * 指定されたサーブレットインプットストリームよりCRLFまでのデータを読み込む。 ただし、CRLFが作業バッファで指定された領域長まで存在しないときは領域長までとする。
	 * 
	 * @param is
	 *            サーブレットインプットストリーム
	 * @param tempBuff
	 *            作業バッファ
	 * @return 読み込んだ領域のString（ただし、何も読み込まないうちにストリームが空になったらnullを返す）
	 */
	private static String readStringLine(InputStream is, byte[] tempBuff) throws IOException {
		byte[] buff = readByteLine(is, tempBuff);

		if (buff == null) {
			return null;
		}
		return new String(buff, "JISAutoDetect");
	}

	/**
	 * 指定されたバッファのオフセット位置からの値が比較するバッファと等しいか比較する。
	 * 
	 * @param buff
	 *            バッファ
	 * @param offset
	 *            バッファのオフセット
	 * @param checkData
	 *            比較するバッファ
	 * @return true=等しい
	 */
	private static boolean checkEnd(byte[] buff, int offset, byte[] checkData) {
		for (int i = 0; i < checkData.length; i++) {
			if (buff[offset + i] != checkData[i])
				return false;
		}

		return true;
	}

	/**
	 * 指定された文字列がダブルコーテーションに囲まれていたらそれを削除する。
	 * 
	 * @param str
	 *            文字列
	 * @return 削除された文字列
	 */
	private static String cutDC(String str) {
		if (str == null)
			return null;

		if (str.equals("\"\""))
			return "";

		if (str.length() > 1) {
			if (str.substring(0, 1).equals("\"")) {
				str = str.substring(1);
			}
		}
		if (str.length() > 1) {
			if (str.substring(str.length() - 1).equals("\"")) {
				str = str.substring(0, str.length() - 1);
			}
		}

		return str;
	}

	/**
	 * uploadパラメータのファイル名を取りだす。
	 * 
	 * @param str
	 *            文字列
	 * @return 削除された文字列
	 */
	private String cutFileName(String str) {
		if (str == null)
			return null;

		str = cutDC(str);

		int idx;
		idx = str.lastIndexOf("\\");
		if ((idx + 1) < str.length()) {
			str = str.substring(idx + 1);
		}

		idx = str.lastIndexOf("/");
		if ((idx + 1) < str.length()) {
			str = str.substring(idx + 1);
		}

		return str;
	}

	/**
	 * パラメータの追加
	 * 
	 * @param key
	 *            キー
	 * @param value
	 *            登録する値
	 */
	private static void setParam(String key, byte[] value, HashMap<String, List> paramMap) {
		List paramList = (List) paramMap.get(key);
		if (paramList == null) {
			paramList = new LinkedList();
			paramMap.put(key, paramList);
		}
		paramList.add(convertKanji(value));
	}

	/**
	 * パラメータの追加
	 * 
	 * @param key
	 *            キー
	 * @param value
	 *            登録する値
	 */
	private static void setParam(String key, String value, HashMap<String, List> paramMap) {
		// System.out.println("setParam "+key+","+value) ;
		List paramList = (List) paramMap.get(key);
		if (paramList == null) {
			paramList = new LinkedList();
			paramMap.put(key, paramList);
		}
		paramList.add(convertKanji(value));
	}

	/**
	 * 8859_1で変換されている文字列の漢字コード変換を行なう
	 * 
	 * @param value
	 *            バイト列の文字列
	 * @return 変換された文字列
	 */
	private static String convertKanji(byte[] value) {

		try {
			return MSKanjiConv(value);
		} catch (UnsupportedEncodingException e) {
			try {
				return new String(value, "8859_1");
			} catch (UnsupportedEncodingException e2) {
				return new String(value);
			}
		}

	}

	/**
	 * 8859_1で変換されている文字列の漢字コード変換を行なう
	 * 
	 * @param value
	 *            文字列
	 * @return 変換された文字列
	 */
	private static String convertKanji(String value) {

		try {
			return MSKanjiConv(value.getBytes("8859_1"));
		} catch (UnsupportedEncodingException e) {
			return value;
		}

	}

	/**
	 * 日本語を含む文字列をStringオブジェクトに変換する ただし、Shift-jisのときはMS932を優先する
	 * 
	 * @param bytes
	 *            バイト配列
	 * @return 変換された文字列
	 * @throws Exception
	 */
	public static String MSKanjiConv(byte[] bytes) throws UnsupportedEncodingException {

		boolean jisFlg = false; // jisコードフラグ

		// JISコード判定
		for (int i = 0; i < bytes.length; i++) {
			if ((i + 2) < bytes.length && bytes[i] == 0x1b && bytes[i + 1] == 0x24) {
				jisFlg = true;
				break;
			}
		}

		// JISコードの時にはJISバイト列をSHIFT-JISバイト列に変換しMS932で変換
		if (jisFlg) {
			return new String(jis2SJis(bytes), "MS932");
		}

		// EUC-JPで変換した文字列を作成
		String euc = "";
		try {
			euc = new String(bytes, "EUC_JP");
		} catch (UnsupportedEncodingException e) {
		}

		// JISAUTODETECTで変換した文字列を作成
		String JISAutoDetect = "";
		try {
			JISAutoDetect = new String(bytes, "JISAutoDetect");
		} catch (UnsupportedEncodingException e) {
		}

		// MS932で変換した文字列を作成
		String ms932 = "";
		try {
			ms932 = new String(jis2SJis(bytes), "MS932");
		} catch (UnsupportedEncodingException e) {
		}

		// EUCで変換したものとJISAUTODETECTで変換したものが同が違うならばMS932とする
		if (!euc.equals(JISAutoDetect)) {
			return ms932;
		}

		// 変換できなかった文字数がeucよMS932のほうが少なければMS932とする
		if (charCount(ms932, '?') <= charCount(euc, '?')) {
			return ms932;
		}

		// eucとする
		return euc;
	}

	/**
	 * 文字列に含まれるパラメータで指定された文字の文字数を求める
	 * 
	 * @param str
	 *            文字列
	 * @param chr
	 *            文字
	 * @return 文字数
	 */
	private static int charCount(String str, char chr) {
		int count = 0;
		if (str != null) {
			int length = str.length();
			for (int i = 0; i < length; i++) {
				if (str.charAt(i) == chr) {
					count++;
				}
			}
		}
		return count;
	}

	/**
	 * JISバイト列をS-JISバイト列に変換
	 * 
	 * @param buff
	 *            JISバイト列
	 * @return S-JISバイト列
	 */
	private static byte[] jis2SJis(byte[] buff) {
		int op = 0;
		int mode = 1;
		int c1, c2;

		for (int i = 0; i < buff.length; i++) {
			if (buff[i] == 0x1b) {
				if ((i + 2) < buff.length) {
					if (buff[i + 1] == 0x28) { // ASCII または JIS X 0201-1976 Roman Setのはずなので1Byteとします。
						mode = 1;
					} else if (buff[i + 1] == 0x24) { // JIS X 0208-1978(通称：旧JIS) または JIS X 0208-1983(通称：新JIS)のはずなので2Byte文字とします。
						mode = 2;
					}
				}
				i = i + 2;
			} else {
				if (mode == 1) {
					buff[op++] = buff[i];
				} else {
					if ((i + 1) < buff.length) {
						if (buff[i] >= 0) {
							c1 = buff[i];
						} else {
							c1 = 256 + buff[i];

						}
						if (buff[i + 1] >= 0) {
							c2 = buff[i + 1];
						} else {
							c2 = 256 + buff[i + 1];
						}

						if ((c1 % 2) != 0) {
							c1 = ((c1 + 1) / 2) + 0x70;
							c2 = c2 + 0x1f;
						} else {
							c1 = (c1 / 2) + 0x70;
							c2 = c2 + 0x7d;
						}
						if (c1 >= 0xa0) {
							c1 = c1 + 0x40;
						}
						if (c2 >= 0x7f) {
							c2 = c2 + 1;
						}
						if (c1 > 127) {
							buff[op++] = (byte) (c1 - 256);
						} else {
							buff[op++] = (byte) c1;
						}
						if (c2 > 127) {
							buff[op++] = (byte) (c2 - 256);
						} else {
							buff[op++] = (byte) c2;
						}
					}
					i = i + 1;
				}
			}
		}
		byte[] rtn = new byte[op];
		System.arraycopy(buff, 0, rtn, 0, op);
		return rtn;
	}

}
