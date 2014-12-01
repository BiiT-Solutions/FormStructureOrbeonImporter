package com.biit.orbeon.form;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;

import org.dom4j.DocumentException;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.biit.form.importer.OrbeonSubmittedFormImporter;
import com.biit.form.submitted.SubmittedForm;
import com.biit.form.submitted.SubmittedGroup;
import com.biit.form.submitted.SubmittedQuestion;
import com.biit.orbeon.OrbeonImporter;

/**
 * WARNING: This test depends on a Form installed on Orbeon (De Haag Passage)
 */
@Test
public class OrbeonImporterTest {
	// http://localhost:8080/orbeon/fr/service/persistence/crud/WebForms/Preview_De_Haagse_Passage_ABCD/data/a63cec564b2b2d50fd330c9f2412566811598927/data.xml
	private final static String APP = "WebForms";
	private final static String FORM = "Preview_De_Haagse_Passage_ABCD";
	private final static String DOCUMENT_ID = "a63cec564b2b2d50fd330c9f2412566811598927";

	private final static String SERVER = "localhost";
	private final static int PORT = 8080;
	private final static String PROTOCOL = "http";

	private String xmlText;
	private ISubmittedForm form;

	@Test(groups = "getXml")
	public void getXml() throws MalformedURLException, DocumentException {
		xmlText = OrbeonImporter.getXml(PROTOCOL, SERVER, PORT, APP, FORM, DOCUMENT_ID);
		Assert.assertNotNull(xmlText);
	}

	@Test(groups = "orbeonImport", dependsOnMethods = { "getXml" })
	public void readXml() throws MalformedURLException, DocumentException, UnsupportedEncodingException {
		OrbeonSubmittedFormImporter orbeonImporter = new OrbeonSubmittedFormImporter();
		form = new SubmittedForm(APP, FORM);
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
		ISubmittedObject category = form.getChildren(ICategory.class, "Persoonsgegevens");
		Assert.assertNotNull(category);
		Assert.assertTrue(category instanceof ICategory);

		// Check a group
		ISubmittedObject group = form.getChildren(SubmittedGroup.class, "Aanvrager");
		Assert.assertNotNull(group);
		Assert.assertTrue(group instanceof SubmittedGroup);

		// Check a question
		ISubmittedObject question = form.getChildren(SubmittedQuestion.class, "Achternaam");
		Assert.assertNotNull(question);
		Assert.assertTrue(question instanceof SubmittedQuestion);
		Assert.assertEquals(((SubmittedQuestion) question).getAnswer(), "Name");
	}

}
