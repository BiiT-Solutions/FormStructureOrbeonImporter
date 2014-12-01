package com.biit.form.submitted;

import com.biit.orbeon.form.ICategory;
import com.biit.orbeon.form.SubmittedObject;

public class SubmittedCategory extends SubmittedObject implements ICategory {

	public SubmittedCategory(String tag) {
		super();
		setTag(tag);
		// Needed to make compatible the different importers
		setText(tag);
	}
}
