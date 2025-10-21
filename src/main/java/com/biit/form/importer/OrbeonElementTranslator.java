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

import com.biit.form.importer.exceptions.ElementNameWithoutTranslation;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedObject;
import com.biit.logger.BiitCommonLogger;
import com.biit.orbeon.configuration.OrbeonConfigurationReader;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Node;
import org.dom4j.XPathException;
import org.dom4j.io.SAXReader;

import java.io.ByteArrayInputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrbeonElementTranslator {
    private static final int HEADER_LENGTH = 57;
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
        formTagsToName = new HashMap<>();
        this.formXml = formXml;
        translateXml(orbeonLanguage);
    }

    /**
     * Read the form answers of an orbeon form.
     *
     * @return a form with all user answers.
     * @throws MalformedURLException
     * @throws DocumentException
     * @throws ElementNameWithoutTranslation
     */
    public Map<String, String> readFormElementsTranslation(ISubmittedForm form) throws MalformedURLException,
            DocumentException, ElementNameWithoutTranslation {
        return translateXml(getXml(form.getApplicationName(), form.getName()));
    }

    /**
     * Read the form answers of a orbeon form.
     *
     * @param server The IP of the server that hosts the orbeon web application.
     * @param port   The port of the server that hosts the orbeon web application.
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
     * Gets the XML of an orbeon application.
     *
     * @param orbeonApplication The application name of the form.
     * @param orbeonFormName    The form name.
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
     * @param orbeonApplication The application name of the form.
     * @param orbeonFormName    The form name.
     * @param server server IP.
     * @param port server port.
     * @return a form with all user answers.
     * @throws MalformedURLException
     * @throws DocumentException
     */
    public String getXml(String protocol, String server, int port, String orbeonApplication, String orbeonFormName) throws MalformedURLException,
            DocumentException {
        if (formXml != null) {
            return formXml;
        }

        final String xmlURL = protocol + "://" + server + ":" + port + "/orbeon/fr/service/persistence/crud/" + orbeonApplication + "/" + orbeonFormName
                + "/form/form.xhtml";
        final SAXReader xmlReader = new SAXReader();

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
     * @param orbeonLanguage orbeon language
     * @return
     * @throws DocumentException
     * @throws ElementNameWithoutTranslation
     */
    public Map<String, String> translateXml(String orbeonLanguage) throws DocumentException, ElementNameWithoutTranslation {
        if (formXml != null) {
            return translateXml(formXml, StandardCharsets.UTF_8, orbeonLanguage);
        }
        throw new ElementNameWithoutTranslation("Element xml data not initialized. Call 'getXml()' method first.");
    }

    /**
     * Create a relationship between element tags and its names.
     *
     * @param xmlText with the form information. Assumed in UTF-8.
     * @return
     * @throws ElementNameWithoutTranslation
     */
    public Map<String, String> translateXml(String xmlText, String orbeonLanguage) throws ElementNameWithoutTranslation {
        return translateXml(xmlText, StandardCharsets.UTF_8, orbeonLanguage);
    }

    /**
     * Create a relationship between element tags and its names.
     *
     * @param xmlText  with the form information.
     * @param encoding codification of xmlText.
     * @return
     * @throws ElementNameWithoutTranslation
     */
    public Map<String, String> translateXml(String xmlText, Charset encoding, String orbeonLanguage) throws ElementNameWithoutTranslation {
        formTagsToName = new HashMap<String, String>();
        if (xmlText != null && xmlText.length() > 0) {
            try {
                // Remove BOM if necessary.
                if (xmlText.indexOf("<") > 0) {
                    xmlText = xmlText.substring(xmlText.indexOf("<"));
                }

                final byte[] xmlBytes = xmlText.getBytes(encoding); // Charset.forName("UTF-8")
                final ByteArrayInputStream arrayInputStream = new ByteArrayInputStream(xmlBytes);

                final SAXReader xmlReader = new SAXReader();
                final Document xmlResponse = xmlReader.read(arrayInputStream);
                final Node formElement = xmlResponse.getRootElement();
                // Form structure resource has de the "fr-form-resources".
                final Node resourcesSection = formElement.selectSingleNode("//xf:instance[@id='fr-form-resources']");
                // Get the language.
                final Node language = resourcesSection.selectSingleNode("//resources/resource[@xml:lang='" + orbeonLanguage + "']");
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
        final HashMap<String, String> tagsToName = new HashMap<String, String>();
        final List<Node> nodes = root.selectNodes("child::node()");
        for (Node node : nodes) {
            final Node label = node.selectSingleNode("./label");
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
        final String path = node.getPath();
        // /xh:html/xh:head/xf:model/xf:instance/resources/resource/ (57 chars)
        return path.substring(HEADER_LENGTH);
    }

    /**
     * Create a relationship between element tags and its names.
     *
     * @param server            The IP of the server that hosts the orbeon web application.
     * @param port              The port of the server that hosts the orbeon web application.
     * @param orbeonApplication The application name of the form.
     * @param orbeonFormName    The form name.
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
     * @param form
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
        throw new ElementNameWithoutTranslation("Element translations not initialized. Call 'translateXml()' method first.");
    }

    /**
     * Sets the text of form elements.
     *
     * @param root starting form element. This element and all this children will
     *             be translated to text.
     * @return a list of elements that have failed in the translation.
     * @throws ElementNameWithoutTranslation
     */
    public List<ISubmittedObject> setLabels(ISubmittedObject root) throws ElementNameWithoutTranslation {
        if (root == null) {
            return new ArrayList<>();
        }
        final List<ISubmittedObject> elementsWithError = new ArrayList<>();
        if (!formTagsToName.isEmpty()) {
            for (ISubmittedObject element : root.getChildren()) {
                final String text = formTagsToName.get(element.getPathName());
                if (text != null) {
                    element.setText(text);
                } else {
                    elementsWithError.add(element);
                }
                elementsWithError.addAll(setLabels(element));
            }
        } else {
            throw new ElementNameWithoutTranslation("Element translations not initialized. Call 'translateXml()' method first.");
        }
        return elementsWithError;
    }

    public Map<String, String> getFormTagsToName() {
        return formTagsToName;
    }

}
