package jp.oarts.pirka.core.util.converter;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import jp.oarts.pirka.core.util.format.PirkaFormatUtil;

/**
 * 定義済みのデータコンバーター
 * 
 * @author ito
 * 
 */
public enum DataConverterDefined implements DataConverter {

	/** 文字列コンバーター */
	STRING(new DataConverter() {
		public Object win2Target(Object windowFieldData) {
			return windowFieldData == null ? "" : windowFieldData.toString();
		}

		public Object target2Win(Object targetData) {
			return targetData == null ? "" : targetData.toString();
		}

	}),

	/** Integerコンバーター */
	INTEGER(new DataConverter() {
		public Object win2Target(Object windowFieldData) {
			if (windowFieldData instanceof String) {
				return PirkaFormatUtil.parseInteger((String) windowFieldData);
			}
			return null;
		}

		public Object target2Win(Object targetData) {
			if (targetData instanceof Integer) {
				return targetData.toString();
			}

			return "";
		}

	}),

	/** Longコンバーター */
	LONG(new DataConverter() {
		public Object win2Target(Object windowFieldData) {
			if (windowFieldData instanceof String) {
				return PirkaFormatUtil.parseLong((String) windowFieldData);
			}
			return null;
		}

		public Object target2Win(Object targetData) {
			if (targetData instanceof Long) {
				return targetData.toString();
			}

			return "";
		}

	}),

	/** 日付コンバータ */
	DATE(new DataConverter() {
		public Object win2Target(Object windowFieldData) {
			if (windowFieldData instanceof String) {
				return PirkaFormatUtil.parseDate((String) windowFieldData);
			}
			return null;
		}

		public Object target2Win(Object targetData) {
			if (targetData instanceof Date) {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
				return sdf.format((String) targetData);
			}

			return "";
		}

	}),

	/** 時間コンバーター */
	TIME(new DataConverter() {
		public Object win2Target(Object windowFieldData) {
			if (windowFieldData instanceof String) {
				return PirkaFormatUtil.parseTime((String) windowFieldData);
			}
			return null;
		}

		public Object target2Win(Object targetData) {
			if (targetData instanceof Time) {
				SimpleDateFormat sdf = new SimpleDateFormat("HHmmss");
				return sdf.format((String) targetData);
			}

			return "";
		}

	}),

	/** 日付時間コンバーター */
	TIMESTAMP(new DataConverter() {
		public Object win2Target(Object windowFieldData) {
			if (windowFieldData instanceof String) {
				return PirkaFormatUtil.parseTimestamp((String) windowFieldData);
			}
			return null;
		}

		public Object target2Win(Object targetData) {
			if (targetData instanceof Timestamp) {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd HHmmss");
				return sdf.format((String) targetData);
			}

			return "";
		}

	}),

	/** ビッグデシマルコンバーター */
	BIGDECIMAL(new DataConverter() {
		public Object win2Target(Object windowFieldData) {
			if (windowFieldData instanceof String) {
				return PirkaFormatUtil.parseBigDecimal((String) windowFieldData);
			}
			return null;
		}

		public Object target2Win(Object targetData) {
			if (targetData instanceof BigDecimal) {
				return targetData.toString();
			}

			return "";
		}

	}),

	;

	/** データコンバータオブジェクト */
	private DataConverter dataConverter;

	/**
	 * コンストラクタ
	 */
	private DataConverterDefined(DataConverter dataConverter) {
		this.dataConverter = dataConverter;
	}

	/**
	 * 画面で入力された文字列データをDTOまたはBeanに格納するオブジェクトに変換します。
	 * 
	 * @param windowFieldData
	 *            画面で入力された文字列又はBooleanオブジェクトデータ
	 * @return 変換されたオブジェクト
	 */
	public Object win2Target(Object windowFieldData) {
		return dataConverter.win2Target(windowFieldData);
	}

	/**
	 * DTO又はBeanに格納されているオブジェクトを画面上の文字列データに変換します。
	 * 
	 * @param targetData
	 *            ターゲットに格納されているオブジェクト
	 * @return 画面上の文字列または、Booleanオブジェクトデータ
	 */
	public Object target2Win(Object targetData) {
		return dataConverter.target2Win(targetData);
	}
}