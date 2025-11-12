package com.biit.orbeon.form;

/*-
 * #%L
 * Form Structure Orbeon Importer
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.util.List;

import com.biit.form.submitted.implementation.SubmittedObject;
import org.dom4j.DocumentException;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.biit.form.importer.OrbeonSubmittedFormImporter;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedGroup;
import com.biit.form.submitted.ISubmittedObject;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.form.submitted.implementation.SubmittedGroup;
import com.biit.form.submitted.implementation.SubmittedQuestion;

@Test
public class RepeatedGroupTest {
	// http://localhost:8080/orbeon/fr/service/persistence/crud/WebForms/RepeatedGroups_v1/data/6a4b145073de79bc04b0ecb1cda59e0ec1e97ee9/data.xml
	private final static String APP = "WebForms";
	private final static String FORM_NAME = "RepeatedGroups_v1";

	private String xmlText = "<form xmlns:xxi=\"http://orbeon.org/oxf/xml/xinclude\" xmlns:xh=\"http://www.w3.org/1999/xhtml\" xmlns:xi=\"http://www.w3.org/2001/XInclude\" xmlns:ev=\"http://www.w3.org/2001/xml-events\" xmlns:saxon=\"http://saxon.sf.net/\" xmlns:xs=\"http://www.w3.org/2001/XMLSchema\" xmlns:xxf=\"http://orbeon.org/oxf/xml/xforms\" xmlns:xbl=\"http://www.w3.org/ns/xbl\" xmlns:fb=\"http://orbeon.org/oxf/xml/form-builder\" xmlns:sql=\"http://orbeon.org/oxf/xml/sql\" xmlns:p=\"http://www.orbeon.com/oxf/pipeline\" xmlns:fr=\"http://orbeon.org/oxf/xml/form-runner\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:xf=\"http://www.w3.org/2002/xforms\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:exf=\"http://www.exforms.org/exf/1-0\"><liferay_email_address/><Category1><Group1><Group1-iterator><Question>Answer1</Question><Question2/></Group1-iterator><Group1-iterator><Question/><Question2>input1</Question2></Group1-iterator></Group1><Group2><Group2-iterator><Question-2>input2</Question-2><Question2-2/></Group2-iterator><Group2-iterator><Question-2/><Question2-2>input3</Question2-2></Group2-iterator></Group2></Category1></form>";
	private ISubmittedForm form;

	@Test(groups = "orbeonImport")
	public void readXml() throws MalformedURLException, DocumentException, UnsupportedEncodingException {
		OrbeonSubmittedFormImporter orbeonImporter = new OrbeonSubmittedFormImporter();
		form = new SubmittedForm(APP, FORM_NAME);
		orbeonImporter.readXml(xmlText, form);
		Assert.assertNotNull(form);
		Assert.assertFalse(form.getChildren().isEmpty());
	}

	@Test(groups = "repeatedGroup", dependsOnMethods = { "readXml" })
	public void checkRepeatedGroup1() {
		// Check a group
		ISubmittedObject child = form.getChild(SubmittedGroup.class, "Group1");
		Assert.assertNotNull(child);
		Assert.assertTrue(child instanceof SubmittedGroup);
		ISubmittedGroup group = (SubmittedGroup) child;
		Assert.assertTrue(group.isRepeatable());

		List<SubmittedObject> firstIterationAnswers = group.getIteration(0);
		Assert.assertEquals(firstIterationAnswers.size(), 2);
		Assert.assertTrue(firstIterationAnswers.get(0) instanceof SubmittedQuestion);
		Assert.assertEquals(((SubmittedQuestion) firstIterationAnswers.get(0)).getAnswers().iterator().next(), "Answer1");
		Assert.assertEquals(((SubmittedQuestion) firstIterationAnswers.get(1)).getAnswers().iterator().next(), "");

		List<SubmittedObject> secondIterationAnswers = group.getIteration(1);
		Assert.assertTrue(secondIterationAnswers.get(0) instanceof SubmittedQuestion);
		Assert.assertEquals(((SubmittedQuestion) secondIterationAnswers.get(0)).getAnswers().iterator().next(), "");
		Assert.assertEquals(((SubmittedQuestion) secondIterationAnswers.get(1)).getAnswers().iterator().next(), "input1");
	}

	@Test(groups = "repeatedGroup", dependsOnMethods = { "readXml" })
	public void checkRepeatedGroup2() {
		// Check a group
		SubmittedGroup child2 = form.getChild(SubmittedGroup.class, "Group2");
		Assert.assertNotNull(child2);
		Assert.assertTrue(((ISubmittedGroup) child2).isRepeatable());

		List<SubmittedObject> firstIterationAnswers = ((ISubmittedGroup) child2).getIteration(0);
		Assert.assertEquals(firstIterationAnswers.size(), 2);
		Assert.assertTrue(firstIterationAnswers.get(0) instanceof SubmittedQuestion);
		Assert.assertEquals(((SubmittedQuestion) firstIterationAnswers.get(0)).getAnswers().iterator().next(), "input2");
		Assert.assertEquals(((SubmittedQuestion) firstIterationAnswers.get(1)).getAnswers().iterator().next(), "");

		List<SubmittedObject> secondIterationAnswers = ((ISubmittedGroup) child2).getIteration(1);
		Assert.assertTrue(secondIterationAnswers.get(0) instanceof SubmittedQuestion);
		Assert.assertEquals(((SubmittedQuestion) secondIterationAnswers.get(0)).getAnswers().iterator().next(), "");
		Assert.assertEquals(((SubmittedQuestion) secondIterationAnswers.get(1)).getAnswers().iterator().next(), "input3");
	}
}
