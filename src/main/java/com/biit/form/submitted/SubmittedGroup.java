package com.biit.form.submitted;

import java.util.List;

import com.biit.orbeon.form.IGroup;
import com.biit.orbeon.form.ISubmittedObject;
import com.biit.orbeon.form.SubmittedObject;

public class SubmittedGroup extends SubmittedObject implements IGroup {
	private boolean repeatable = false;
	private int numberOfIterations = 0;

	public SubmittedGroup(String tag) {
		super();
		setTag(tag);
		setText(tag);
	}

	@Override
	public boolean isRepeatable() {
		return repeatable;
	}

	@Override
	public void setRepeatable(boolean repeatable) {
		this.repeatable = repeatable;
	}

	public void setNumberOfIterations(int numberOfIterations) {
		this.numberOfIterations = numberOfIterations;
	}

	public int getNumberOfIterations() {
		return numberOfIterations;
	}

	@Override
	public void increaseNumberOfIterations() {
		setRepeatable(true);
		numberOfIterations++;
	}

	@Override
	public List<ISubmittedObject> getIteration(int iteration) {
		if (iteration > numberOfIterations) {
			return null;
		}
		int childrenByIteration = getChildren().size() / numberOfIterations;

		return getChildren().subList(iteration * childrenByIteration,
				iteration * childrenByIteration + childrenByIteration);
	}

}
