package jp.oarts.pirka.ioptool.views.util;

import org.eclipse.jface.viewers.ComboBoxCellEditor;
import org.eclipse.jface.viewers.ICellModifier;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.swt.widgets.Item;

public class CellModifier implements ICellModifier {
	private TableViewer viewer;

	public CellModifier(TableViewer viewer) {
		this.viewer = viewer;
	}

	@Override
	public boolean canModify(Object element, String property) {

		
		
		return true;
	}

	@Override
	public Object getValue(Object element, String property) {
		String[] elements = (String[])element;
		String[] str = property.split(":");
		if (str[0].matches("SELECT")){
			String[] el = elements[Integer.parseInt(str[1])].split(":");
			int cnt = Integer.parseInt(el[1]);
			return cnt;
		} else if(str[0].matches("CHECK")){
			String value = elements[Integer.parseInt(str[1])];
			if (value.compareTo("○")==0) {
				return 0;
			} else {
				return 1;
			}
		} else if(str[0].matches("TEXT") || str[0].matches("TEXT_AREA")){
			return elements[Integer.parseInt(str[1])];
		}
		
		return "";
//		return null;
	}

	@Override
	public void modify(Object element, String property, Object value) {
		Object item = ((Item) element).getData();
		String[] elements = (String[])item;
		String[] str = property.split(":");
		if (str[0].matches("SELECT")||str[0].matches("CHECK")){
			// コンボの選択肢をvalue の行に変更
			ComboBoxCellEditor celleditor = (ComboBoxCellEditor) viewer.getCellEditors()[Integer.parseInt(str[1])];
			elements[Integer.parseInt(str[1])] = celleditor.getItems()[(Integer)value];
		} else if(str[0].matches("TEXT") || str[0].matches("TEXT_AREA")){
			// 入力値をセット
			elements[Integer.parseInt(str[1])]=(String)value;
		}
		element = elements;
		viewer.update(element, null);

	}

}
