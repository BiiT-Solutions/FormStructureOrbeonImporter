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

import org.dom4j.DocumentException;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.biit.form.importer.OrbeonSubmittedFormImporter;
import com.biit.form.submitted.ISubmittedCategory;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedObject;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.form.submitted.implementation.SubmittedGroup;
import com.biit.form.submitted.implementation.SubmittedQuestion;
import com.biit.orbeon.OrbeonImporter;

/**
 * WARNING: This test depends on a Form installed on Orbeon (De Haag Passage)
 */
@Test
public class OrbeonImporterTest {
	// http://localhost:8080/orbeon/fr/service/persistence/crud/WebForms/Preview_De_Haagse_Passage_ABCD/data/a63cec564b2b2d50fd330c9f2412566811598927/data.xml
	private final static String APP = "WebForms";
	private final static String FORM_NAME = "Preview_De_Haagse_Passage_ABCD";
	private final static String DOCUMENT_ID = "a63cec564b2b2d50fd330c9f2412566811598927";

	private final static String SERVER = "localhost";
	private final static int PORT = 8080;
	private final static String PROTOCOL = "http";

	private String xmlText;
	private ISubmittedForm form;

	@Test(groups = "getXml")
	public void getXml() throws MalformedURLException, DocumentException {
		xmlText = OrbeonImporter.getXml(PROTOCOL, SERVER, PORT, APP, FORM_NAME, DOCUMENT_ID);
		Assert.assertNotNull(xmlText);
	}

	@Test(groups = "orbeonImport", dependsOnMethods = { "getXml" })
	public void readXml() throws MalformedURLException, DocumentException, UnsupportedEncodingException {
		OrbeonSubmittedFormImporter orbeonImporter = new OrbeonSubmittedFormImporter();
		form = new SubmittedForm(APP, FORM_NAME);
		orbeonImporter.readXml(xmlText, form);
		Assert.assertNotNull(form);
		Assert.assertFalse(form.getChildren().isEmpty());
	}

	@Test(groups = "searchChildren", dependsOnMethods = { "readXml" })
	public void checkFormStructure() {
		// Check some categories.
		Assert.assertEquals(form.getChildren().get(0).getTag(), "Persoonsgegevens");
		Assert.assertEquals(form.getChildren().get(1).getTag(), "Financiën");
		Assert.assertEquals(form.getChildren().get(15).getTag(), "Toestemming-2");

		// Check children of one category.
		ISubmittedObject category = form.getChild(ISubmittedCategory.class, "Persoonsgegevens");
		Assert.assertNotNull(category);
		Assert.assertTrue(category instanceof ISubmittedCategory);

		// Check a group
		ISubmittedObject group = form.getChild(SubmittedGroup.class, "Aanvrager");
		Assert.assertNotNull(group);
		Assert.assertTrue(group instanceof SubmittedGroup);

		// Check a question
		ISubmittedObject question = form.getChild(SubmittedQuestion.class, "Achternaam");
		Assert.assertNotNull(question);
		Assert.assertTrue(question instanceof SubmittedQuestion);
		Assert.assertEquals(((SubmittedQuestion) question).getAnswers().iterator().next(), "Name");
	}

}
