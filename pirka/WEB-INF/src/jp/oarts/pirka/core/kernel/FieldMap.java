package jp.oarts.pirka.core.kernel;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jp.oarts.pirka.core.ajax.AjaxScript;
import jp.oarts.pirka.core.ctrl.SelectList;
import jp.oarts.pirka.core.ctrl.proc.CtrlProcesser;
import jp.oarts.pirka.core.ctrl.proc.CtrlProcesserManager;
import jp.oarts.pirka.core.general.HtmlCtrlParts;
import jp.oarts.pirka.core.util.field.FieldItem;
import jp.oarts.pirka.core.util.format.FieldFormat;
import jp.oarts.pirka.core.util.format.PirkaFormatUtil;

/**
 * 画面上のデータを保持するマップクラス
 * 
 * @author ito
 * 
 */
public class FieldMap implements Serializable {

	/** フィールドマップ */
	protected HashMap<String, FieldItem> fieldMap;

	/** ループに追加できるフィールドマップフラグ */
	private boolean canAddLoopFieldMap;

	/**
	 * コンストラクタ
	 */
	public FieldMap() {
		this(false);
	}

	/**
	 * コンストラクタ
	 * 
	 * @param canAddLoopFieldMap
	 *            ループに追加できるフィールドマップフラグ
	 */
	public FieldMap(boolean canAddLoopFieldMap) {
		this.canAddLoopFieldMap = canAddLoopFieldMap;
		fieldMap = new HashMap<String, FieldItem>();
	}

	// データメソッド ///////////////////////////////////////////////////////////////////////////////////////

	// データ設定 ////////////////////////////////////

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, String value) {
		checkFieldName(fieldName);
		FieldItem fieldItem = fieldMap.get(fieldName);
		fieldItem.getCtrl().getCtrlProcesser().setValue(value == null ? "" : value, fieldItem);
	}

	/**
	 * 指定されたフィールド名に対応するグループフィールドでvalueと同じ値をもつフィールドのチェックをONにし、それ以外はOFFとします。<BR>
	 * ラジオボタンで使用します。
	 * 
	 * @param fieldName
	 *            フィールド名（グループのフィールド名でかつサフィックスを除いた名前）
	 * 
	 * @param value
	 *            値
	 */
	public void setGroupValue(String fieldName, String value) {
		setGroupValueMain(this, fieldName, value == null ? "" : value, 0);
	}

	private void setGroupValueMain(FieldMap fieldMap, String fieldName, String value, int groupLevel) {

		String[] fieldNames = fieldMap.getFieldNames();
		for (String name : fieldNames) {
			FieldItem fieldItem = fieldMap.getFieldItem(name);
			if (fieldItem.getCtrl().getCtrlProcesser().isGroupItem()) {
				if (fieldName.equals(fieldItem.getCtrl().getBaseName()) && groupLevel == fieldItem.getCtrl().getGroupLevel()) {
					if (value.equals(fieldItem.getValue())) {
						fieldItem.setChecked(true);
					} else {
						fieldItem.setChecked(false);
					}
				}
			}
			if (fieldItem.getCtrl().getCtrlProcesser().isLoop()) {
				List<FieldMap> loopList = (List<FieldMap>) fieldItem.getValue();
				for (FieldMap childMap : loopList) {
					setGroupValueMain(childMap, fieldName, value, groupLevel + 1);
				}
			}

		}
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに複数値を格納します。<BR>
	 * selectタグのマルチ選択時に使用します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param values
	 *            値
	 */
	public void setValue(String fieldName, String[] values) {

		StringBuilder sb = new StringBuilder();
		for (String value : values) {
			if (sb.length() > 0) {
				sb.append('\t');
			}
			sb.append(value);
		}

		setValue(fieldName, sb.toString());
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, boolean value) {
		checkFieldName(fieldName);
		FieldItem fieldItem = fieldMap.get(fieldName);
		fieldItem.getCtrl().getCtrlProcesser().setValue(value, fieldItem);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, Boolean value) {
		checkFieldName(fieldName);
		FieldItem fieldItem = fieldMap.get(fieldName);
		fieldItem.getCtrl().getCtrlProcesser().setValue(value == null ? false : value.booleanValue(), fieldItem);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, int value) {
		setValue(fieldName, "" + value);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, Integer value) {
		if (value != null) {
			setValue(fieldName, "" + value);
		} else {
			setValue(fieldName, "");
		}
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, long value) {
		setValue(fieldName, "" + value);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, Long value) {
		if (value != null) {
			setValue(fieldName, "" + value);
		} else {
			setValue(fieldName, "");
		}
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, BigDecimal value) {
		if (value == null) {
			setValue(fieldName, "");
		} else {
			setValue(fieldName, value.toString());
		}
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, Date value) {
		if (value == null) {
			setValue(fieldName, "");
		} else {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
			setValue(fieldName, sdf.format(value));
		}
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, Time value) {
		if (value == null) {
			setValue(fieldName, "");
		} else {
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
			setValue(fieldName, sdf.format(value));
		}
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドに値を格納します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @param value
	 *            値
	 */
	public void setValue(String fieldName, Timestamp value) {
		if (value == null) {
			setValue(fieldName, "");
		} else {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
			setValue(fieldName, sdf.format(value));
		}
	}

	/**
	 * 指定されたフィールドマップをこのループのindexで指定された位置に格納します。
	 * 
	 * @param fieldName
	 *            ループフィールド名
	 * @param index
	 *            インデックス
	 * @param fieldMapValue
	 *            フィールドマップ（ループに対応するフィールドマップ）
	 */
	public void setFieldMap(String fieldName, int index, FieldMap fieldMapValue) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		List<FieldMap> list = (List<FieldMap>) fieldMap.get(fieldName).getValue();
		list.set(index, fieldMapValue);
	}

	/**
	 * 指定されたフィールドマップをこのループの最後に追加します。
	 * 
	 * @param fieldName
	 *            ループフィールド名
	 * @param fieldMapValue
	 *            フィールドマップ（ループに対応するフィールドマップ）
	 */
	public void addFieldMap(String fieldName, FieldMap fieldMapValue) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		if (!fieldMapValue.canAddLoopFieldMap()) {
			throw new RuntimeException("指定されたフィールドマップは追加できません");
		}
		List<FieldMap> list = (List<FieldMap>) fieldMap.get(fieldName).getValue();
		list.add(fieldMapValue);
	}

	/**
	 * 指定されたindex位置のフィールドマップをこのループから削除します。
	 * 
	 * @param fieldName
	 *            ループフィールド名
	 * @param index
	 *            削除を行うインデックス（0起点）
	 */
	public void removeFieldMap(String fieldName, int index) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		List<FieldMap> list = (List<FieldMap>) fieldMap.get(fieldName).getValue();
		list.remove(index);
	}

	/**
	 * 登録されている全フィールドマップを指定されたループフィールドから削除します
	 * 
	 * @param fieldName
	 *            ループフィールド名
	 */
	public void clearFieldMap(String fieldName) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		List<FieldMap> list = (List<FieldMap>) fieldMap.get(fieldName).getValue();
		list.clear();
	}

	/**
	 * 全データを空にします。
	 */
	public void clearAllValue() {

		Map<String, String> groupMap = createGroupMap(this);

		for (String fieldName : fieldMap.keySet()) {
			FieldItem fieldItem = fieldMap.get(fieldName);
			CtrlProcesser cp = fieldItem.getCtrl().getCtrlProcesser();
			if (cp.isInputCtrl() && !cp.isGroupItem()) {
				if (cp.isCheckCtrl()) {
					setValue(fieldName, false);
				} else {
					setValue(fieldName, "");
				}
			} else if (cp.isSwitch()) {
				setValue(fieldName, false);
			} else if (cp.isLoop()) {
				clearFieldMap(fieldName);
			}
		}

		for (String fieldName : groupMap.keySet()) {
			setGroupValue(fieldName, "");
		}
	}

	// データ取得 ////////////////////////////

	/**
	 * 指定されたフィールド名を持つコントロールフィールドより値を取得します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @return value 値
	 */
	public String getValueString(String fieldName) {
		checkFieldName(fieldName);
		if (fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		return (String) fieldMap.get(fieldName).getValue();
	}

	/**
	 * 指定されたフィールド名に対応するグループフィールドの値を取得します。<BR>
	 * ラジオボタンで使用します。
	 * 
	 * @param fieldName
	 *            フィールド名（グループのフィールド名でかつサフィックスを除いた名前）
	 * 
	 * @return 値
	 */
	public String getGroupValue(String fieldName) {
		return getGroupValueMain(this, fieldName, 0);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドより値を取得します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @return value 値
	 */
	private String getGroupValueMain(FieldMap fieldMap, String fieldName, int groupLevel) {

		String[] fieldNames = fieldMap.getFieldNames();
		for (String name : fieldNames) {
			FieldItem fieldItem = fieldMap.getFieldItem(name);
			if (fieldItem.getCtrl().getCtrlProcesser().isGroupItem()) {
				if (fieldName.equals(fieldItem.getCtrl().getBaseName()) && groupLevel == fieldItem.getCtrl().getGroupLevel()) {
					if (fieldItem.isChecked()) {
						return (String) fieldItem.getValue();
					}
				}
			}
			if (fieldItem.getCtrl().getCtrlProcesser().isLoop()) {
				List<FieldMap> loopList = (List<FieldMap>) fieldItem.getValue();
				for (FieldMap childMap : loopList) {
					String ret = getGroupValueMain(childMap, fieldName, groupLevel + 1);
					if (ret.length() > 0) {
						return ret;
					}
				}
			}
		}
		return "";
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドより値を取得します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @return value 値
	 */
	public String[] getValueStrings(String fieldName) {
		checkFieldName(fieldName);
		if (fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		if (getValueString(fieldName).length() <= 0) {
			return new String[0];
		}
		return getValueString(fieldName).split("\\t");
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりboolean値を取得します。<BR>
	 * 格納されている値がboolean値では無い時はfalseが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return value 値
	 */
	public boolean getValueBoolean(String fieldName) {
		checkFieldName(fieldName);
		if (fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		Object booleanValue = fieldMap.get(fieldName).getValue();
		if (!(booleanValue instanceof Boolean)) {
			return false;
		}
		return (Boolean) booleanValue;
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりIntegerを取得します。<BR>
	 * 格納されている値がint値では無い時はnullが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return Integerオブジェクト
	 */
	public Integer getValueIntObject(String fieldName) {
		String value = getValueString(fieldName);
		return PirkaFormatUtil.parseInteger(value);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりint値を取得します。<BR>
	 * 格納されている値がint値では無い時は0が戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return int値
	 */
	public int getValueInt(String fieldName) {
		return getValueInt(fieldName, 0);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりint値を取得します。<BR>
	 * 格納されている値がint値では無い時はdefaultValueが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param defaultValue
	 *            デフォルト値
	 * @return int値
	 */
	public int getValueInt(String fieldName, int defaultValue) {

		String value = getValueString(fieldName);

		if (value == null) {
			return defaultValue;
		}

		Integer intValue = PirkaFormatUtil.parseInteger(value);
		if (intValue == null) {
			return defaultValue;
		}
		return intValue;
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりLongオブジェクトを取得します。<BR>
	 * 格納されている値がlong値では無い時はnullが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return Long
	 */
	public Long getValueLongObject(String fieldName) {
		String value = getValueString(fieldName);
		return PirkaFormatUtil.parseLong(value);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりlong値を取得します。<BR>
	 * 格納されている値がlong値では無い時は0が戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return long値
	 */
	public long getValueLong(String fieldName) {
		return getValueLong(fieldName, 0);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりlong値を取得します。<BR>
	 * 格納されている値がlong値では無い時はdefaultValueが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param defaultValue
	 *            デフォルト値
	 * @return long値
	 */
	public long getValueLong(String fieldName, long defaultValue) {

		String value = getValueString(fieldName);

		if (value == null) {
			return defaultValue;
		}

		Long longValue = PirkaFormatUtil.parseLong(value);
		if (longValue == null) {
			return defaultValue;
		}
		return longValue;
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりBigDecimalオブジェクトを取得します。<BR>
	 * 格納されている値が数値では無い時はnullが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return BigDecimalブジェクト
	 */
	public BigDecimal getValueBigDecimal(String fieldName) {
		String value = getValueString(fieldName);
		return PirkaFormatUtil.parseBigDecimal(value);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりjava.sql.Dateオブジェクトを取得します。<BR>
	 * 格納されている値が日付では無い時はnullが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return java.sql.Dateオブジェクト
	 */
	public Date getValueDate(String fieldName) {
		String value = getValueString(fieldName);
		return PirkaFormatUtil.parseDate(value);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりjava.sql.Timeオブジェクトを取得します。<BR>
	 * 格納されている値が時刻では無い時はnullが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return java.sql.Timeオブジェクト
	 */
	public Time getValueTime(String fieldName) {
		String value = getValueString(fieldName);
		return PirkaFormatUtil.parseTime(value);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールドよりjava.sql.Timestampオブジェクトを取得します。<BR>
	 * 格納されている値が日付時刻では無い時はnullが戻されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return java.sql.Timeオブジェクト
	 */
	public Timestamp getValueTimestamp(String fieldName) {
		String value = getValueString(fieldName);
		return PirkaFormatUtil.parseTimestamp(value);
	}

	/**
	 * ループフィールドに格納されているフィールドマップ数を取得します。
	 * 
	 * @param fieldName
	 *            ループフィールド名
	 * @return フィールドマップ数
	 */
	public int getFieldMapSize(String fieldName) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		List<FieldMap> list = (List<FieldMap>) fieldMap.get(fieldName).getValue();
		return list.size();
	}

	/**
	 * ループフィールドに格納されているフィールドマップを取得します。
	 * 
	 * @param fieldName
	 *            ループフィールド名
	 * @param index
	 *            インデックス
	 * @return フィールドマップ
	 */
	public FieldMap getFieldMap(String fieldName, int index) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		List<FieldMap> list = (List<FieldMap>) fieldMap.get(fieldName).getValue();
		return list.get(index);
	}

	/**
	 * ループに格納されているフィールドマップの配列を取得します。
	 * 
	 * @param fieldName
	 *            ループフィールド名
	 * @return フィールドマップ配列
	 */
	public FieldMap[] getFieldMaps(String fieldName) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isLoop()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		List<FieldMap> list = (List<FieldMap>) fieldMap.get(fieldName).getValue();
		return (FieldMap[]) list.toArray(new FieldMap[0]);
	}

	/**
	 * 指定されたフィールド名を持つコントロールフィールド（ファイルアップロード）よりInputStreamを取得します。<BR>
	 * 未入力時又はInputStreamが取得できないときはnullを返します。<BR>
	 * 取り出したストリームはクローズしなければフレームワークが自動的にクローズします。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * 
	 * @return InputStreamオブジェクト
	 */
	public InputStream getInputStream(String fieldName) throws IOException {
		checkFieldName(fieldName);
		long fileNo = fieldMap.get(fieldName).getFileNo();
		if (fileNo > 0) {
			return PirkaUploadManager.getInputStream(fileNo);
		}
		return null;
	}

	// コントロールメソッド////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * 属性名単独で使用する属性（zzz=bbbではない形式）を設定します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param optionName
	 *            属性名
	 */
	public void setOption(String fieldName, String optionName) {
		setOption(fieldName, optionName, null);
	}

	/**
	 * 属性を設定します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param optionName
	 *            属性名
	 * @param optionValue
	 *            属性値 nullを指定すると属性名のみの単独属性となります
	 */
	public void setOption(String fieldName, String optionName, String optionValue) {
		checkFieldName(fieldName);

		if ("name".equalsIgnoreCase(optionName)) {
			throw new RuntimeException("name属性は変更できません");
		}
		if ("type".equalsIgnoreCase(optionName)) {
			throw new RuntimeException("type属性は変更できません");
		}
		if ("value".equalsIgnoreCase(optionName)) {
			throw new RuntimeException("value属性は変更できません。データメソッドを使用してください。");
		}

		Map<String, String> map = fieldMap.get(fieldName).getCtrl().getOptionMap();
		map.put(optionName.toLowerCase(), optionValue);
	}

	/**
	 * 属性マップを設定します。マップのキーは属性名、値は属性値となります。<BR>
	 * 属性名に英大文字を使用すると強制的に英小文字に置き換わります。<BR>
	 * また、name,type,value属性が存在しても強制的に削除されます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param optionMap
	 *            オプション値
	 */
	public void setOption(String fieldName, Map<String, String> optionMap) {
		optionMap.remove("name");
		optionMap.remove("type");
		optionMap.remove("value");

		String[] keys = optionMap.keySet().toArray(new String[0]);
		for (String key : keys) {
			String toLowKey = key.toLowerCase();
			if (!key.equals(toLowKey)) {
				String value = optionMap.get(key);
				optionMap.remove(key);
				optionMap.put(key, value);
			}
		}

		fieldMap.get(fieldName).getCtrl().setOptionMap(optionMap);
	}

	/**
	 * 属性が存在しているかの確認を行ないます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param optionName
	 *            属性名
	 * @return true=存在している
	 */
	public boolean isOptionExist(String fieldName, String optionName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().getOptionMap().containsKey(optionName.toLowerCase());
	}

	/**
	 * 属性値を取得します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param optionName
	 *            属性名
	 * @return 属性値 属性が登録されていない又は属性名のみの単独属性時はnull
	 */
	public String getOption(String fieldName, String optionName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().getOptionMap().get(optionName.toLowerCase());
	}

	/**
	 * 属性マップを取得します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return 属性マップ
	 */
	public Map<String, String> getOption(String fieldName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().getOptionMap();
	}

	/**
	 * 属性を削除します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param optionName
	 *            削除する属性名
	 */
	public void clearOption(String fieldName, String optionName) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().getOptionMap().remove(optionName.toLowerCase());
	}

	/**
	 * 設定されている属性を全て削除します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 */
	public void clearOption(String fieldName) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().getOptionMap().clear();
	}

	/**
	 * 選択一覧リストを設定します。<BR>
	 * SELCETタグで使用します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param selectList
	 *            選択一覧リスト
	 */
	public void setSelectList(String fieldName, SelectList selectList) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setSelectList(selectList);
	}

	/**
	 * 選択一覧リストを取得します。<BR>
	 * SELCETタグで使用します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return 選択一覧リスト
	 */
	public SelectList getSelectList(String fieldName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().getSelectList();
	}

	/**
	 * 選択一覧リストの全項目を削除します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 */
	public void clearSelectList(String fieldName) {
		checkFieldName(fieldName);
		SelectList selectList = fieldMap.get(fieldName).getCtrl().getSelectList();
		if (selectList != null) {
			selectList.clear();
		}
	}

	/**
	 * Ajaxスクリプトを設定します。<BR>
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param ajaxScript
	 *            Ajaxスクリプト
	 */
	public void setAjaxScript(String fieldName, AjaxScript ajaxScript) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setAjaxScript(ajaxScript);
	}

	/**
	 * Ajaxスクリプトを取得します。<BR>
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return Ajaxスクリプト
	 */
	public AjaxScript getAjaxScript(String fieldName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().getAjaxScript();
	}

	/**
	 * エラーフラグを設定します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param errorFlag
	 *            エラーフラグ
	 */
	public void setError(String fieldName, boolean errorFlag) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).setErrorFlag(errorFlag);
	}

	/**
	 * エラー常態かを確認します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return true=エラー
	 */
	public boolean isError(String fieldName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).isErrorFlag();
	}

	/**
	 * 表示フォーマットを設定します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param fieldFormat
	 *            フォーマット
	 */
	public void setFormat(String fieldName, FieldFormat fieldFormat) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isFormatCtrl()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		fieldMap.get(fieldName).getCtrl().setFormat(fieldFormat);
	}

	/**
	 * 表示フォーマットを取得します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return フォーマット
	 */
	public FieldFormat getFormat(String fieldName) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isFormatCtrl()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		return fieldMap.get(fieldName).getCtrl().getFormat();
	}

	/**
	 * 表示フォーマットを削除します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 */
	public void clearFormat(String fieldName) {
		checkFieldName(fieldName);
		if (!fieldMap.get(fieldName).getCtrl().getCtrlProcesser().isFormatCtrl()) {
			throw new RuntimeException("指定されたフィールドにはこのメソッドは使用できません");
		}
		fieldMap.get(fieldName).getCtrl().setFormat(null);
	}

	/**
	 * WEB特殊文字自動変換機能を設定します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param safeFlag
	 *            true=EB特殊文字自動変換を行なう
	 */
	public void setSafeMode(String fieldName, boolean safeFlag) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setWebSafe(safeFlag);
	}

	/**
	 * WEB特殊文字自動変換機能設定を確認します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return true=EB特殊文字自動変換を行なう
	 */
	public boolean isSafeMode(String fieldName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().isWebSafe();
	}

	/**
	 * タグ効果の指定を行います。<BR>
	 * DIV,SPANタグで使用します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param tagEffective
	 *            true=タグを表示する。false=タグを表示しない（開始タグから終了タグに挟まれたHTMLは表示される）
	 */
	public void setTagEffective(String fieldName, boolean tagEffective) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setTagEffective(tagEffective);
	}

	/**
	 * タグ効果の取得を行います。<BR>
	 * DIV,SPANタグで使用します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return true=タグを表示する。false=タグを表示しない（開始タグから終了タグに挟まれたHTMLは表示される）
	 */
	public boolean isTagEffective(String fieldName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().isTagEffective();
	}

	/**
	 * グループレベルの指定を行います。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param groupLevel
	 *            グループレベル
	 */
	public void setGroupLoopLevel(String fieldName, int groupLevel) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setGroupLevel(groupLevel);
	}

	/**
	 * グループレベルの取得を行います。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return グループレベル
	 */
	public int getGroupLevel(String fieldName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().getGroupLevel();
	}

	/**
	 * サフィックス付加指定を行います。<BR>
	 * （ID,forのサフィックス付加指定/ループ中のLABELタグとそれに関連ずけられるコントロールで使用）
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param suffixFlag
	 *            true=ID属性,for属性の値にループサフィックス付加
	 */
	public void setSuffixFlag(String fieldName, boolean suffixFlag) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setSuffix(suffixFlag);
	}

	/**
	 * イメージオブジェクトの設定を行います。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param image
	 *            イメージ名
	 */
	public void setImage(String fieldName, PirkaImage image) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setImage(image);
	}

	/**
	 * 自動チェック実行を設定します。<BR>
	 * サブミットボタン等のアクションメソッドを呼び出すコントロールフィールド以外に設定しても無効です。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param autoCheckFlag
	 *            true=自動チェックを行なう
	 */
	public void setAutoCheck(String fieldName, boolean autoCheckFlag) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setAutoCheck(autoCheckFlag);
	}

	/**
	 * 正式なフィールド名の設定を行います。<BR>
	 * この設定を行なわなければフィールド名が用いられます。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param officialFieldName
	 *            正式なフィールド
	 */
	public void setOfficialFieldName(String fieldName, String officialFieldName) {
		checkFieldName(fieldName);
		fieldMap.get(fieldName).getCtrl().setOfficialFieldName(officialFieldName);
	}

	/**
	 * 正式なフィールド名の取得を行います。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return 正式なフィールド
	 */
	public String getOfficialFieldName(String fieldName) {
		checkFieldName(fieldName);
		return fieldMap.get(fieldName).getCtrl().getOfficialFieldName();
	}

	/**
	 * Aタグをクリックしたときにサブミットを発行する設定を行います。<BR>
	 * href属性の設定及びonClick属性の設定は無効となります。 clearSubmitScriptメソッドで削除すると無効となった属性値は復活します。<BR>
	 * 実行時のブラウザの設定はJavaScriptが有効でなければ正しく動作しません。<BR>
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param formName
	 *            サブミットを行うFORMタグ名（ループ中に存在するFORMタグは使用できません）
	 */
	public void setSubmitScript(String fieldName, String formName) {
		checkFieldName(fieldName);
		if (fieldMap.get(fieldName).getCtrl().getCtrlProcesser() != CtrlProcesserManager.getDefaultCtrlProcesser("a")) { // オブジェクト同士の比較
			throw new RuntimeException("指定されたフィールドはAタグではありません " + fieldName);
		}

		HtmlCtrlParts ctrl = fieldMap.get(fieldName).getCtrl();
		ctrl.setSubmitFlag(true);
		ctrl.setFormName(formName);
	}

	/**
	 * Aタグをクリックしたときにサブミットを発行する設定を削除します。<BR>
	 * 
	 * @param fieldName
	 *            フィールド名
	 */
	public void clearSubmitScript(String fieldName) {
		checkFieldName(fieldName);
		if (fieldMap.get(fieldName).getCtrl().getCtrlProcesser() != CtrlProcesserManager.getDefaultCtrlProcesser("a")) { // オブジェクト同士の比較
			throw new RuntimeException("指定されたフィールドはAタグではありません " + fieldName);
		}

		fieldMap.get(fieldName).getCtrl().setSubmitFlag(false);
	}

	// 以下使用禁止メソッド ///////////////////////////////////////////////////////////////////////////////////////////////////////////

	/**
	 * フィールドマップよりループ階層をなくしたルートマップを作成します。
	 * 
	 * @return ルートマップ
	 */
	@Deprecated
	public Map<String, FieldItem> getRootMap() {
		Map<String, FieldItem> rootMap = new HashMap<String, FieldItem>();
		remakeRootMap(rootMap, fieldMap, "");
		return rootMap;
	}

	/**
	 * ルートマップ作成の主処理
	 * 
	 * @param map
	 *            フィールドマップ
	 * @param loopSuffix
	 *            スープサックス
	 */
	@Deprecated
	protected void remakeRootMap(Map<String, FieldItem> rootMap, HashMap<String, FieldItem> map, String loopSuffix) {
		for (String fieldName : map.keySet()) {

			FieldItem fieldItem = map.get(fieldName);
			rootMap.put(fieldName + loopSuffix, fieldItem);
			if (fieldItem.getCtrl().getCtrlProcesser().isLoop()) {
				Object object = fieldItem.getValue();
				if (object != null && object instanceof List) {
					List<FieldMap> list = (List<FieldMap>) object;

					for (int index = 0; index < list.size(); index++) {
						FieldMap childMap = (FieldMap) list.get(index);
						remakeRootMap(rootMap, childMap.fieldMap, loopSuffix + '$' + index);
					}
				}

			}

		}
	}

	/**
	 * このオブジェクトのクローンを返します。<BR>
	 * 作成されたクローンはループフィールドへ追加可能です。
	 * 
	 * @return このオブジェクトのクローン
	 */
	@Deprecated
	public Object cloneLoop() {
		return clone(true);
	}

	/**
	 * このオブジェクトのクローンを返します。
	 * 
	 * @return このオブジェクトのクローン
	 */
	@Deprecated
	public Object clone() {
		return clone(false);
	}

	/**
	 * このオブジェクトのクローンを返します。
	 * 
	 * @param canAddLoopFieldMap
	 *            ループに追加できるフィールドマップフラグ
	 * @return このオブジェクトのクローン
	 */
	@Deprecated
	public Object clone(boolean canAddLoopFieldMap) {

		FieldMap newMap = new FieldMap(canAddLoopFieldMap);
		for (String key : fieldMap.keySet()) {
			FieldItem fieldItem = fieldMap.get(key);

			if (fieldItem.getValue() != null && fieldItem.getValue() instanceof List) {
				List<FieldMap> list = new ArrayList();
				for (FieldMap fieldMap : (List<FieldMap>) fieldItem.getValue()) {
					list.add((FieldMap) fieldMap.clone());
				}
				newMap.setFieldItem(key, new FieldItem(list, fieldItem.isChecked(), fieldItem.getFileNo(), (HtmlCtrlParts) fieldItem.getCtrl().clone(), fieldItem.getFormat(), fieldItem
						.getLoopDeepLevel()));
			} else {
				newMap.setFieldItem(key, new FieldItem(fieldItem.getValue(), fieldItem.isChecked(), fieldItem.getFileNo(), (HtmlCtrlParts) fieldItem.getCtrl().clone(), fieldItem.getFormat(),
						fieldItem.getLoopDeepLevel()));
			}
		}
		return newMap;
	}

	/**
	 * 指定されたフィールド名が既に存在しているかの確認します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return true=存在している
	 */
	@Deprecated
	public boolean containsKey(String fieldName) {
		return fieldMap.containsKey(fieldName);
	}

	/**
	 * フィールド名の一覧を返します。
	 * 
	 * 
	 * @return フィールド名の一覧
	 */
	@Deprecated
	public String[] getFieldNames() {
		return fieldMap.keySet().toArray(new String[0]);
	}

	/**
	 * フィールドアイテムを設定します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @param fieldItem
	 *            フィールドアイテム
	 */
	@Deprecated
	public void setFieldItem(String fieldName, FieldItem fieldItem) {
		fieldMap.put(fieldName, fieldItem);
	}

	/**
	 * フィールドアイテムを取得します。
	 * 
	 * @param fieldName
	 *            フィールド名
	 * @return フィールドアイテム
	 */
	@Deprecated
	public FieldItem getFieldItem(String fieldName) {
		return fieldMap.get(fieldName);
	}

	/**
	 * 管理しているフィールドマップのマップオブジェクトを取得します。
	 * 
	 * @return フィールドマップのマップオブジェクト
	 */
	@Deprecated
	Map<String, FieldItem> getMap() {
		return fieldMap;
	}

	/**
	 * フィールドマップよりグループマップを作成します。
	 * 
	 * @param fieldMap
	 *            フィールドマップ
	 * @return グループマップ
	 */
	private static Map<String, String> createGroupMap(FieldMap fieldMap) {
		Map<String, String> groupMap = new HashMap<String, String>();
		createGroupMapMain(groupMap, fieldMap, 0);

		return groupMap;

	}

	/**
	 * グループマップメイン処理
	 * 
	 * @param groupMap
	 *            グループマップ
	 * @param fieldMap
	 *            フィールドマップ
	 * @param groupLevel
	 *            グループレベル
	 */
	private static void createGroupMapMain(Map<String, String> groupMap, FieldMap fieldMap, int groupLevel) {

		String[] fieldNames = fieldMap.getFieldNames();
		for (String fieldName : fieldNames) {
			FieldItem fieldItem = fieldMap.getFieldItem(fieldName);
			CtrlProcesser cp = fieldItem.getCtrl().getCtrlProcesser();
			if (cp.isGroupItem() && fieldItem.getCtrl().getGroupLevel() == groupLevel) {
				groupMap.put(fieldItem.getCtrl().getBaseName(), fieldItem.getCtrl().getBaseName());
			}

			if (cp.isLoop()) {
				List<FieldMap> list = (List<FieldMap>) fieldItem.getValue();
				for (FieldMap childFieldMap : list) {
					createGroupMapMain(groupMap, childFieldMap, groupLevel + 1);
				}

			}
		}

	}

	/**
	 * フィールド名がフィールドマップに存在するかチェックを行なう。<BR>
	 * 存在しないときはランタイムエラーとなる。
	 * 
	 * @param フィールド名
	 */
	private void checkFieldName(String fieldName) {
		if (!fieldMap.containsKey(fieldName)) {
			throw new RuntimeException("無効なフィールド名が指定されました " + fieldName);
		}
	}

	/**
	 * ループに追加できるフィールドマップ判定
	 * 
	 * @return true 追加可能
	 */
	public boolean canAddLoopFieldMap() {
		return canAddLoopFieldMap;
	}
}
