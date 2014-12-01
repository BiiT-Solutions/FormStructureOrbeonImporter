package com.biit.form.importer;

import com.biit.form.submitted.SubmittedCategory;
import com.biit.form.submitted.SubmittedForm;
import com.biit.form.submitted.SubmittedGroup;
import com.biit.form.submitted.SubmittedQuestion;
import com.biit.orbeon.OrbeonImporter;
import com.biit.orbeon.form.ICategory;
import com.biit.orbeon.form.IGroup;
import com.biit.orbeon.form.IQuestion;
import com.biit.orbeon.form.ISubmittedForm;
import com.biit.orbeon.form.ISubmittedObject;

public class OrbeonSubmittedFormImporter extends OrbeonImporter {

	@Override
	public ISubmittedForm createForm(String formName, String applicationName) {
		return new SubmittedForm(formName, applicationName);
	}

	@Override
	public IQuestion createQuestion(ISubmittedObject parent, String tag) {
		IQuestion question = new SubmittedQuestion(tag);
		question.setParent(parent);
		return question;
	}

	@Override
	public ICategory createCategory(ISubmittedObject parent, String tag) {
		ICategory category = new SubmittedCategory(tag);
		category.setParent(parent);
		return category;
	}

	@Override
	public IGroup createGroup(ISubmittedObject parent, String tag) {
		IGroup group = new SubmittedGroup(tag);
		group.setParent(parent);
		return group;
	}
}