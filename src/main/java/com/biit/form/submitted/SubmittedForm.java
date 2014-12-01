package com.biit.form.submitted;

import com.biit.orbeon.form.ISubmittedForm;
import com.biit.orbeon.form.SubmittedObject;

public class SubmittedForm extends SubmittedObject implements ISubmittedForm {

	private String applicationName;
	private String formName;

	public SubmittedForm(String applicationName, String formName) {
		super();
		this.formName = formName;
		this.applicationName = applicationName;
	}

	public String getApplicationName() {
		return applicationName;
	}

	@Override
	public String getTag() {
		return getFormName();
	}

	public String getFormName() {
		return formName;
	}

	public String getId() {
		if ((this.getApplicationName() != null) && (this.getFormName() != null)) {
			return this.getApplicationName() + "/" + this.getFormName();
		}
		return null;
	}

}
