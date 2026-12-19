package jp.oarts.pirka.ioptool.views.tableview;

import org.eclipse.swt.graphics.Image;

public interface IField {
	  String getColumnHeaderText();
	  Image getColumnHeaderImage();
	  String getValue(Object obj);
	  Image getImage(Object obj);

}
