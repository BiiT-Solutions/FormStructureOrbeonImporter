package com.biit.form.importer;

import java.io.ByteArrayInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Node;
import org.dom4j.XPathException;
import org.dom4j.io.SAXReader;

import com.biit.form.importer.exceptions.ElementNameWithoutTranslation;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedObject;
import com.biit.logger.BiitCommonLogger;
import com.biit.orbeon.configuration.OrbeonConfigurationReader;

public class OrbeonElementTranslator {
	private Map<String, String> formTagsToName;
	private String formXml;

	public OrbeonElementTranslator() {
		formTagsToName = new HashMap<>();
	}

	public OrbeonElementTranslator(String protocol, String server, int port, String orbeonApplication, String orbeonFormName, String orbeonLanguage)
			throws MalformedURLException, DocumentException, ElementNameWithoutTranslation {
		formTagsToName = new HashMap<>();
		getXml(protocol, server, port, orbeonApplication, orbeonFormName);
		translateXml(orbeonLanguage);
	}

	public OrbeonElementTranslator(String orbeonApplication, String orbeonFormName, String orbeonLanguage) throws MalformedURLException, DocumentException,
			ElementNameWithoutTranslation {
		formTagsToName = new HashMap<>();
		getXml(orbeonApplication, orbeonFormName);
		translateXml(orbeonLanguage);
	}

	public OrbeonElementTranslator(String formXml, String orbeonLanguage) throws MalformedURLException, DocumentException, ElementNameWithoutTranslation {
		this.formXml = formXml;
		translateXml(orbeonLanguage);
	}

	/**
	 * Read the form answers of a orbeon form.
	 * 
	 * @param orbeonApplication
	 *            The application name of the form.
	 * @param orbeonFormName
	 *            The form name.
	 * @param orbeonDocumentId
	 *            The document ID of the submitted answers.
	 * @return a form with all user answers.
	 * @throws MalformedURLException
	 * @throws DocumentException
	 * @throws ElementNameWithoutTranslation
	 */
	public Map<String, String> readFormElementsTranslation(ISubmittedForm form) throws MalformedURLException, DocumentException, ElementNameWithoutTranslation {
		return translateXml(getXml(form.getApplicationName(), form.getName()));
	}

	/**
	 * Read the form answers of a orbeon form.
	 * 
	 * @param server
	 *            The IP of the server that hosts the orbeon web application.
	 * @param port
	 *            The port of the server that hosts the orbeon web application.
	 * @param orbeonApplication
	 *            The application name of the form.
	 * @param orbeonFormName
	 *            The form name.
	 * @param orbeonDocumentId
	 *            The document ID of the submitted answers.
	 * @return a form with all user answers.
	 * @throws MalformedURLException
	 * @throws DocumentException
	 * @throws ElementNameWithoutTranslation
	 */
	public Map<String, String> readFormElementsTranslation(String protocol, String server, int port, ISubmittedForm form) throws MalformedURLException,
			DocumentException, ElementNameWithoutTranslation {
		return translateXml(getXml(protocol, server, port, form.getApplicationName(), form.getName()));
	}

	/**
	 * Gets the XML of a orbeon application.
	 * 
	 * @param orbeonApplication
	 *            The application name of the form.
	 * @param orbeonFormName
	 *            The form name.
	 * @param orbeonDocumentId
	 *            The document ID of the submitted answers.
	 * @return a form with all user answers.
	 * @throws MalformedURLException
	 * @throws DocumentException
	 */
	public String getXml(String orbeonApplication, String orbeonFormName) throws MalformedURLException, DocumentException {
		return getXml(OrbeonConfigurationReader.getInstance().getOrbeonProtocol(), OrbeonConfigurationReader.getInstance().getOrbeonServer(),
				OrbeonConfigurationReader.getInstance().getOrbeonPort(), orbeonApplication, orbeonFormName);
	}

	/**
	 * Gets the XML of a orbeon application.
	 * 
	 * @server orbeon server IP.
	 * @port orbeon server port.
	 * @param orbeonApplication
	 *            The application name of the form.
	 * @param orbeonFormName
	 *            The form name.
	 * @return a form with all user answers.
	 * @throws MalformedURLException
	 * @throws DocumentException
	 */
	public String getXml(String protocol, String server, int port, String orbeonApplication, String orbeonFormName) throws MalformedURLException,
			DocumentException {
		if (formXml != null) {
			return formXml;
		}

		String xmlURL = protocol + "://" + server + ":" + port + "/orbeon/fr/service/persistence/crud/" + orbeonApplication + "/" + orbeonFormName
				+ "/form/form.xhtml";
		SAXReader xmlReader = new SAXReader();

		final Document xmlResponse = xmlReader.read(new URL(xmlURL));
		if (xmlResponse != null) {
			formXml = xmlResponse.asXML();
			return formXml;
		}
		return null;
	}

	/**
	 * Create a relationship between element tags and its names of previously
	 * xml read.
	 * 
	 * @param language
	 *            orbeon language
	 * @return
	 * @throws DocumentException
	 * @throws ElementNameWithoutTranslation
	 */
	public Map<String, String> translateXml(String orbeonLanguage) throws DocumentException, ElementNameWithoutTranslation {
		if (formXml != null) {
			return translateXml(formXml, StandardCharsets.UTF_8, orbeonLanguage);
		}
		throw new ElementNameWithoutTranslation("Element translations not initialized. Call 'readXml()' method first.");
	}

	/**
	 * Create a relationship between element tags and its names.
	 * 
	 * @param form
	 *            form object to be filled up.
	 * @param xmlText
	 *            with the form information. Assumed in UTF-8.
	 * @return
	 * @throws DocumentException
	 * @throws ElementNameWithoutTranslation
	 */
	public Map<String, String> translateXml(String xmlText, String orbeonLanguage) throws DocumentException, ElementNameWithoutTranslation {
		return translateXml(xmlText, StandardCharsets.UTF_8, orbeonLanguage);
	}

	/**
	 * Create a relationship between element tags and its names.
	 * 
	 * @param form
	 *            form object to be filled up.
	 * @param xmlText
	 *            with the form information.
	 * @param encoding
	 *            codification of xmlText.
	 * @return
	 * @throws DocumentException
	 * @throws ElementNameWithoutTranslation
	 */
	public Map<String, String> translateXml(String xmlText, Charset encoding, String orbeonLanguage) throws DocumentException, ElementNameWithoutTranslation {
		formTagsToName = new HashMap<String, String>();
		if (xmlText != null && xmlText.length() > 0) {
			try {
				// Remove BOM if necessary.
				if (xmlText.indexOf("<") > 0) {
					xmlText = xmlText.substring(xmlText.indexOf("<"));
					BiitCommonLogger.info(this.getClass(), xmlText);
				}

				byte[] xmlBytes = xmlText.getBytes(encoding); // Charset.forName("UTF-8")
				ByteArrayInputStream arrayInputStream = new ByteArrayInputStream(xmlBytes);

				SAXReader xmlReader = new SAXReader();
				final Document xmlResponse = xmlReader.read(arrayInputStream);
				final Node formElement = xmlResponse.getRootElement();
				// Form structure resource has de the "fr-form-resources".
				Node resourcesSection = formElement.selectSingleNode("//xf:instance[@id='fr-form-resources']");
				// Get the language.
				Node language = resourcesSection.selectSingleNode("//resources/resource[@xml:lang='" + orbeonLanguage + "']");
				formTagsToName.putAll(readNode(language));
			} catch (XPathException xpe) {
				throw new ElementNameWithoutTranslation("XML is invalid or not found!");
			} catch (Exception spe) {
				BiitCommonLogger.errorMessageNotification(this.getClass(), spe);
				BiitCommonLogger.severe(this.getClass(), "XML content: " + xmlText);
			}
		}
		return formTagsToName;
	}

	@SuppressWarnings("unchecked")
	private Map<String, String> readNode(Node root) {
		if (root == null) {
			return new HashMap<>();
		}
		HashMap<String, String> tagsToName = new HashMap<String, String>();
		List<Node> nodes = root.selectNodes("child::node()");
		for (Node node : nodes) {
			Node label = node.selectSingleNode("./label");
			if (node != null && label != null) {
				// Filter answers.
				if (!node.getName().equals("item")) {
					tagsToName.put(getFilteredPath(node), label.getStringValue());
					tagsToName.putAll(readNode(node));
				}
			}
		}
		return tagsToName;
	}

	/**
	 * Removes XForms header of node.
	 * 
	 * @param node
	 * @return
	 */
	private String getFilteredPath(Node node) {
		String path = node.getPath();
		// /xh:html/xh:head/xf:model/xf:instance/resources/resource/ (57 chars)
		return path.substring(57);
	}

	/**
	 * Create a relationship between element tags and its names.
	 * 
	 * @param server
	 *            The IP of the server that hosts the orbeon web application.
	 * @param port
	 *            The port of the server that hosts the orbeon web application.
	 * @param orbeonApplication
	 *            The application name of the form.
	 * @param orbeonFormName
	 *            The form name.
	 * @param orbeonDocumentId
	 *            The document ID of the submitted answers.
	 * @return
	 * @throws DocumentException
	 * @throws MalformedURLException
	 * @throws ElementNameWithoutTranslation
	 */
	public Map<String, String> readXml(String protocol, String server, int port, String orbeonApplication, String orbeonFormName) throws DocumentException,
			MalformedURLException, ElementNameWithoutTranslation {
		return translateXml(getXml(protocol, server, port, orbeonApplication, orbeonFormName));
	}

	/**
	 * Create a relationship between element tags and its names.
	 * 
	 * @param orbeonApplication
	 *            The application name of the form.
	 * @param orbeonFormName
	 *            The form name.
	 * @param orbeonDocumentId
	 *            The document ID of the submitted answers.
	 * @return
	 * @throws DocumentException
	 * @throws MalformedURLException
	 * @throws ElementNameWithoutTranslation
	 */
	public Map<String, String> readXml(ISubmittedForm form) throws DocumentException, MalformedURLException, ElementNameWithoutTranslation {
		return translateXml(getXml(form.getApplicationName(), form.getName()));
	}

	public String getElementName(ISubmittedForm form, String elementTag) throws ElementNameWithoutTranslation {
		if (!formTagsToName.isEmpty()) {
			return formTagsToName.get(elementTag);
		}
		throw new ElementNameWithoutTranslation("Element translations not initialized. Call 'readXml()' method first.");
	}

	/**
	 * Sets the text of form elements.
	 * 
	 * @param root
	 *            starting form element. This element and all this children will
	 *            be translated to text.
	 * @return a list of elements that have failed in the translation.
	 * @throws ElementNameWithoutTranslation
	 */
	public List<ISubmittedObject> setLabels(ISubmittedObject root) throws ElementNameWithoutTranslation {
		if (root == null) {
			return new ArrayList<>();
		}
		List<ISubmittedObject> elementsWithError = new ArrayList<>();
		if (!formTagsToName.isEmpty()) {
			for (ISubmittedObject element : root.getChildren()) {
				String text = formTagsToName.get(element.getPathName());
				if (text != null) {
					element.setText(text);
				} else {
					elementsWithError.add(element);
				}
				elementsWithError.addAll(setLabels(element));
			}
		} else {
			throw new ElementNameWithoutTranslation("Element translations not initialized. Call 'readXml()' method first.");
		}
		return elementsWithError;
	}

	public Map<String, String> getFormTagsToName() {
		return formTagsToName;
	}

}
