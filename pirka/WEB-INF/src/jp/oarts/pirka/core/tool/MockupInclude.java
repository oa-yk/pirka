package jp.oarts.pirka.core.tool;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import jp.oarts.pirka.core.analyzer.html.HtmlIncludeAnalyzer;
import jp.oarts.pirka.core.kernel.Version;

/**
 * モックアップ用インクルードツール
 * 
 * @author ito
 * 
 */
public class MockupInclude {

	/**
	 * インクルードメイン処理
	 * 
	 * @param args
	 *            第一パラメータ：入力HTMLファイル、第二パラメータ：出力HTMLファイル
	 */
	public static void main(String[] args) {
		System.out.println();
		System.out.println("pirka mockup include tool " + Version.version);
		System.out.println();

		// パラメータ数チェック
		if (args.length != 2) {
			System.out.println("パラメータにあやまりがあります。");
			System.out.println("パラメータ：入力HTMLファイル 出力HTMLファイル");
			System.out.println();
			return;
		}

		File file = new File(args[0]);
		if (!file.exists() || !file.isFile()) {
			System.out.println("入力ファイルが読み込みできません");
			System.out.println();
			return;
		}

		String newHtml = "";
		try {
			newHtml = HtmlIncludeAnalyzer.include(file);
		} catch (IOException e) {
			System.out.println("インクルード処理に失敗しました");
			e.printStackTrace();
			System.out.println();
			return;
		}

		FileWriter fw = null;
		try {
			fw = new FileWriter(args[1]);
			fw.write(newHtml);
		} catch (IOException e) {
			System.out.println("ファイル出力に失敗しました");
			e.printStackTrace();
			System.out.println();
			return;
		} finally {
			if (fw != null) {
				try {
					fw.close();
				} catch (IOException e) {
					System.out.println("出力ファイルがクローズできません");
					e.printStackTrace();
					System.out.println();
				}
			}
		}

	}
}
