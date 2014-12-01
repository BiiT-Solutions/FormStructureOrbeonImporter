package com.biit.form.submitted;

import com.biit.orbeon.form.IQuestion;
import com.biit.orbeon.form.SubmittedObject;

public class SubmittedQuestion extends SubmittedObject implements IQuestion {
	private String answer;

	public SubmittedQuestion(String tag) {
		super();
		setTag(tag);
		setText(tag);
	}

	@Override
	public void setAnswer(String answer) {
		this.answer = answer;
	}

	@Override
	public String getAnswer() {
		return answer;
	}

}
