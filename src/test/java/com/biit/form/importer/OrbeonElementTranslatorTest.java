package com.biit.form.importer;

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
import java.util.Map;

import org.dom4j.DocumentException;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.biit.form.importer.exceptions.ElementNameWithoutTranslation;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.orbeon.OrbeonImporter;

/**
 * WARNING: This test depends on a Form installed on Orbeon (De Haag Passage)
 */
@Test
public class OrbeonElementTranslatorTest {
	// http://localhost:8080/orbeon/fr/service/persistence/crud/WebForms/Preview_De_Haagse_Passage_v5_ABCD/form/form.xhtml
	// http://localhost:8080/orbeon/fr/service/persistence/crud/WebForms/Preview_De_Haagse_Passage_v5_ABCD/data/4e5419027e8bef85c100ebf6c326a98b7da90467/data.xml
	private final static String APP = "WebForms";
	private final static String FORM_NAME = "Preview_De_Haagse_Passage_v5_ABCD";
	private final static String DOCUMENT_ID = "4e5419027e8bef85c100ebf6c326a98b7da90467";

	private final static String SERVER = "localhost";
	private final static int PORT = 8080;
	private final static String PROTOCOL = "http";

	private OrbeonElementTranslator elementTranslator;
	private String xmlText;

	@Test(groups = "getXml")
	public void getXml() throws MalformedURLException, DocumentException {
		elementTranslator = new OrbeonElementTranslator();
		xmlText = elementTranslator.getXml(PROTOCOL, SERVER, PORT, APP, FORM_NAME);
		Assert.assertNotNull(xmlText);
	}

	@Test(groups = "translateElement", dependsOnMethods = { "getXml" })
	public void readXml() throws MalformedURLException, DocumentException, UnsupportedEncodingException,
			ElementNameWithoutTranslation {
		Map<String, String> elementNames = elementTranslator.translateXml("en");
		Assert.assertEquals(elementNames.get("Persoonsgegevens/Namens/Namens/Hulp/Toekomst/Datum"),
				"Wat is de einddatum van de bestaande voorziening?");
	}

	@Test(groups = "translateElement", dependsOnMethods = { "readXml" })
	public void updateForm() throws MalformedURLException, DocumentException, UnsupportedEncodingException,
			ElementNameWithoutTranslation {

		xmlText = OrbeonImporter.getXml(PROTOCOL, SERVER, PORT, APP, FORM_NAME, DOCUMENT_ID);
		Assert.assertNotNull(xmlText);

		OrbeonSubmittedFormImporter orbeonImporter = new OrbeonSubmittedFormImporter();
		SubmittedForm form = new SubmittedForm(APP, FORM_NAME);
		orbeonImporter.readXml(xmlText, form);
		Assert.assertNotNull(form);
		Assert.assertFalse(form.getChildren().isEmpty());
		elementTranslator.setLabels(form);

		Assert.assertEquals(form.getChildren().get(0).getText(), "Persoonsgegevens");
		Assert.assertEquals(form.getChildren().get(0).getChildren().get(2).getText(), "Uw adres gegevens");
	}
}
