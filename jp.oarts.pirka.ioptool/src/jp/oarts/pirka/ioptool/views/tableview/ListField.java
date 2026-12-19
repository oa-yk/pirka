package jp.oarts.pirka.ioptool.views.tableview;

import java.util.List;

import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;

public class ListField implements IField {

	private Image columnHeaderImage;
	private String columnHeaderText;
	private Image image;
	private String value;
	private String editType;
	private List<InterfaceSelectLine> interfaces;
	private List<SelectLine> selectValues;
	private String pluginName;
	private String itemName;
	private boolean isAttachItem;
	private int backgroundColor;	// 0:無色,1:赤,2:青,3:グレー
	private int foregroundColor;	// 0:無色,1:赤,2:青,3:グレー
	
	
	/**
	 * コンストラクタ
	 * @param columnHeaderImage
	 * @param columnHeaderText
	 */
	public ListField(Image columnHeaderImage,String columnHeaderText){
		setColumnHeaderImage(columnHeaderImage);
		setColumnHeaderText(columnHeaderText);
		setAttachItem(false);
		setPluginName("");
		setItemName("");
		setBackgroundColor(Integer.valueOf(0));
		setForegroundColor(Integer.valueOf(0));
	}


	/**
	 * @return columnHeaderImage
	 */
	public Image getColumnHeaderImage() {
		return columnHeaderImage;
	}


	/**
	 * @param columnHeaderImage セットする columnHeaderImage
	 */
	public void setColumnHeaderImage(Image columnHeaderImage) {
		this.columnHeaderImage = columnHeaderImage;
	}


	/**
	 * @return columnHeaderText
	 */
	public String getColumnHeaderText() {
		return columnHeaderText;
	}


	/**
	 * @param columnHeaderText セットする columnHeaderText
	 */
	public void setColumnHeaderText(String columnHeaderText) {
		this.columnHeaderText = columnHeaderText;
	}


	/**
	 * @return image
	 */
	public Image getImage() {
		return image;
	}


	/**
	 * @param image セットする image
	 */
	public void setImage(Image image) {
		this.image = image;
	}


	/**
	 * @return value
	 */
	public String getValue() {
		return value;
	}


	/**
	 * @param value セットする value
	 */
	public void setValue(String value) {
		this.value = value;
	}


	/**
	 * @return editType
	 */
	public String getEditType() {
		return editType;
	}


	/**
	 * @param editType セットする editType
	 */
	public void setEditType(String editType) {
		this.editType = editType;
	}


	/**
	 * @return interfaces
	 */
	public List<InterfaceSelectLine> getInterfaces() {
		return interfaces;
	}


	/**
	 * @param interfaces セットする interfaces
	 */
	public void setInterfaces(List<InterfaceSelectLine> interfaces) {
		this.interfaces = interfaces;
	}


	/**
	 * @return selectValues
	 */
	public List<SelectLine> getSelectValues() {
		return selectValues;
	}


	/**
	 * @param selectValues セットする selectValues
	 */
	public void setSelectValues(List<SelectLine> selectValues) {
		this.selectValues = selectValues;
	}


	@Override
	public Image getImage(Object obj) {
		// TODO 自動生成されたメソッド・スタブ
		return null;
	}


	@Override
	public String getValue(Object obj) {
		// TODO 自動生成されたメソッド・スタブ
		return null;
	}


	/**
	 * @return pluginName
	 */
	public String getPluginName() {
		return pluginName;
	}


	/**
	 * @param pluginName セットする pluginName
	 */
	public void setPluginName(String pluginName) {
		this.pluginName = pluginName;
	}


	/**
	 * @return itemName
	 */
	public String getItemName() {
		return itemName;
	}


	/**
	 * @param itemName セットする itemName
	 */
	public void setItemName(String itemName) {
		this.itemName = itemName;
	}


	/**
	 * @return isAttachItem
	 */
	public boolean isAttachItem() {
		return isAttachItem;
	}


	/**
	 * @param isAttachItem セットする isAttachItem
	 */
	public void setAttachItem(boolean isAttachItem) {
		this.isAttachItem = isAttachItem;
	}


	/**
	 * @return backgroundColor
	 */
	public int getBackgroundColor() {
		return backgroundColor;
	}


	/**
	 * @param backgroundColor セットする backgroundColor
	 */
	public void setBackgroundColor(int backgroundColor) {
		this.backgroundColor = backgroundColor;
	}


	/**
	 * @return foregroundColor
	 */
	public int getForegroundColor() {
		return foregroundColor;
	}


	/**
	 * @param foregroundColor セットする foregroundColor
	 */
	public void setForegroundColor(int foregroundColor) {
		this.foregroundColor = foregroundColor;
	}
	

}
