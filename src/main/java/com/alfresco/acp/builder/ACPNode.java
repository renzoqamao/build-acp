package com.alfresco.acp.builder;

import java.io.*;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Representa un nodo (carpeta o documento) en un paquete ACP de Alfresco.
 */
public class ACPNode {
    
    private String uuid;
    private String name;
    private String displayName;
    private String type;
    private boolean isDocument;
    private String creator;
    private String modifier;
    private ZonedDateTime created;
    private ZonedDateTime modified;
    private String locale;
    private String description;
    private String title;
    
    // Aspectos
    private Set<String> aspects;
    
    // Propiedades personalizadas
    private Map<String, Object> properties;
    
    // Contenido (solo para documentos)
    private File contentFile;
    private String contentPath;
    private String mimeType;
    private long contentSize;
    private String encoding;
    
    // Versionado
    private String versionLabel;
    private boolean autoVersion;
    private boolean initialVersion;
    private String versionType;
    
    ACPNode(String name, String displayName, String type, boolean isDocument) {
        this.uuid = UUID.randomUUID().toString();
        this.name = name;
        this.displayName = displayName != null ? displayName : name;
        this.type = type;
        this.isDocument = isDocument;
        this.creator = "admin";
        this.modifier = "admin";
        this.created = ZonedDateTime.now();
        this.modified = ZonedDateTime.now();
        this.locale = "es_ES_";
        this.aspects = new LinkedHashSet<>();
        this.properties = new LinkedHashMap<>();
        this.encoding = "UTF-8";
        
        // Aspectos básicos según el tipo
        initializeDefaultAspects();
        
        // Versionado por defecto para documentos
        if (isDocument) {
            this.versionLabel = "1.0";
            this.autoVersion = true;
            this.initialVersion = true;
            this.versionType = "MAJOR";
        }
    }
    
    private void initializeDefaultAspects() {
        if (isDocument) {
            // Aspectos para documentos - orden específico de Alfresco
            aspects.add("rn:renditioned");
            aspects.add("cm:versionable");
            aspects.add("cm:titled");
            aspects.add("cm:auditable");
            aspects.add("sys:referenceable");
            aspects.add("cm:taggable");
            aspects.add("sys:localized");
            aspects.add("cm:author");
            aspects.add("cm:thumbnailModification");
        } else {
            // Aspectos para carpetas
            aspects.add("cm:titled");
            aspects.add("cm:auditable");
            aspects.add("sys:referenceable");
            aspects.add("cm:taggable");
            aspects.add("sys:localized");
            aspects.add("cm:author");
        }
    }
    
    // Getters y setters
    
    public String getUuid() {
        return uuid;
    }
    
    void setUuid(String uuid) {
        this.uuid = uuid;
    }
    
    public String getName() {
        return name;
    }
    
    void setCreator(String creator) {
        this.creator = creator;
    }
    
    void setModifier(String modifier) {
        this.modifier = modifier;
    }
    
    void setCreated(ZonedDateTime created) {
        this.created = created;
    }
    
    void setModified(ZonedDateTime modified) {
        this.modified = modified;
    }
    
    void setLocale(String locale) {
        this.locale = locale;
    }
    
    void setDescription(String description) {
        this.description = description;
    }
    
    void setTitle(String title) {
        this.title = title;
    }
    
    void addAspect(String aspect) {
        this.aspects.add(aspect);
    }
    
    void setProperty(String key, Object value) {
        this.properties.put(key, value);
    }
    
    void setContent(File contentFile, String contentPath, String mimeType) {
        this.contentFile = contentFile;
        this.contentPath = contentPath;
        this.mimeType = mimeType;
        this.contentSize = contentFile.length();
    }
    
    void setVersionLabel(String versionLabel) {
        this.versionLabel = versionLabel;
    }
    
    void setAutoVersion(boolean autoVersion) {
        this.autoVersion = autoVersion;
    }
    
    void setInitialVersion(boolean initialVersion) {
        this.initialVersion = initialVersion;
    }
    
    void setVersionType(String versionType) {
        this.versionType = versionType;
    }
    
    public boolean hasContent() {
        return contentFile != null;
    }
    
    public String getContentPath() {
        return contentPath;
    }
    
    public InputStream getContentStream() throws FileNotFoundException {
        if (contentFile == null) {
            throw new IllegalStateException("Este nodo no tiene contenido");
        }
        return new FileInputStream(contentFile);
    }
    
    /**
     * Genera el XML para este nodo
     */
    public String toXML() {
        StringBuilder xml = new StringBuilder();
        
        // Namespace declarations
        String namespaces = generateNamespaces();
        
        // Elemento raíz del nodo
        xml.append("  <").append(type).append(namespaces);
        xml.append(" view:childName=\"cm:").append(encodeChildName(name)).append("\">\n");
        
        // Aspectos
        xml.append("    <view:aspects>\n");
        for (String aspect : aspects) {
            xml.append("      <").append(aspect).append("></").append(aspect).append(">\n");
        }
        xml.append("    </view:aspects>\n");
        
        // ACL (vacío por defecto)
        xml.append("    <view:acl></view:acl>\n");
        
        // Propiedades
        xml.append("    <view:properties>\n");
        
        // Propiedades básicas
        xml.append("      <cm:created>").append(formatDate(created)).append("</cm:created>\n");
        
        // Descripción y título (multilanguage)
        xml.append("      <cm:description>\n");
        xml.append("        <view:mlvalue view:locale=\"").append(locale.substring(0, 2)).append("\">");
        if (description != null) {
            xml.append(escapeXml(description));
        }
        xml.append("</view:mlvalue>\n");
        xml.append("      </cm:description>\n");
        
        xml.append("      <cm:creator>").append(escapeXml(creator)).append("</cm:creator>\n");
        xml.append("      <sys:node-uuid>").append(uuid).append("</sys:node-uuid>\n");
        xml.append("      <cm:name>").append(escapeXml(name)).append("</cm:name>\n");
        
        // Contenido (solo para documentos) - DEBE IR ANTES de sys:store-identifier
        if (this.isDocument && hasContent()) {
            // Formato: contentUrl=uuid/content0.pdf|mimetype=application/pdf|size=48232|encoding=UTF-8|locale=es_ES_
            // La ruta completa ya incluye uuid/contentN.pdf
            String contentData = String.format("contentUrl=%s|mimetype=%s|size=%d|encoding=%s|locale=%s",
                contentPath, mimeType, contentSize, encoding, locale);
            xml.append("      <cm:content>").append(contentData).append("</cm:content>\n");
        }
        
        xml.append("      <sys:store-identifier>SpacesStore</sys:store-identifier>\n");
        
        // Propiedades de versionado (solo para documentos) - DESPUÉS de store-identifier
        if (isDocument) {
            xml.append("      <cm:versionLabel>").append(versionLabel).append("</cm:versionLabel>\n");
            xml.append("      <cm:autoVersion>").append(autoVersion).append("</cm:autoVersion>\n");
            xml.append("      <cm:initialVersion>").append(initialVersion).append("</cm:initialVersion>\n");
            xml.append("      <cm:versionType>").append(versionType).append("</cm:versionType>\n");
            xml.append("      <cm:autoVersionOnUpdateProps>false</cm:autoVersionOnUpdateProps>\n");
        }
        
        xml.append("      <cm:title>\n");
        xml.append("        <view:mlvalue view:locale=\"").append(locale.substring(0, 2)).append("\">");
        if (title != null) {
            xml.append(escapeXml(title));
        }
        xml.append("</view:mlvalue>\n");
        xml.append("      </cm:title>\n");
        
        xml.append("      <cm:taggable>\n");
        xml.append("        <view:value view:isNull=\"true\"></view:value>\n");
        xml.append("      </cm:taggable>\n");
        
        // Propiedades personalizadas
        for (Map.Entry<String, Object> entry : properties.entrySet()) {
            xml.append("      <").append(entry.getKey()).append(">");
            xml.append(escapeXml(String.valueOf(entry.getValue())));
            xml.append("</").append(entry.getKey()).append(">\n");
        }
        
        xml.append("      <sys:store-protocol>workspace</sys:store-protocol>\n");
        xml.append("      <sys:node-dbid>").append(Math.abs(uuid.hashCode())).append("</sys:node-dbid>\n");
        xml.append("      <sys:locale>").append(locale).append("</sys:locale>\n");
        xml.append("      <cm:modifier>").append(escapeXml(modifier)).append("</cm:modifier>\n");
        xml.append("      <cm:modified>").append(formatDate(modified)).append("</cm:modified>\n");
        xml.append("      <cm:author></cm:author>\n");
        
        // Thumbnail modification (solo para documentos)
        if (isDocument) {
            xml.append("      <cm:lastThumbnailModification>\n");
            xml.append("        <view:values>\n");
            xml.append("          <view:value>doclib:").append(System.currentTimeMillis()).append("</view:value>\n");
            xml.append("        </view:values>\n");
            xml.append("      </cm:lastThumbnailModification>\n");
        }
        
        xml.append("    </view:properties>\n");
        
        // Cierre del elemento
        xml.append("  </").append(type).append(">\n");
        
        return xml.toString();
    }
    
    /**
     * Genera los namespaces necesarios
     */
    private String generateNamespaces() {
        return " xmlns=\"\" " +
               "xmlns:aos=\"http://www.alfresco.org/model/aos/1.0\" " +
               "xmlns:inwf=\"http://www.alfresco.org/model/workflow/invite/nominated/1.0\" " +
               "xmlns:srftcustom=\"http://www.alfresco.org/model/solrfacetcustomproperty/1.0\" " +
               "xmlns:rma=\"http://www.alfresco.org/model/recordsmanagement/1.0\" " +
               "xmlns:dl=\"http://www.alfresco.org/model/datalist/1.0\" " +
               "xmlns:rmc=\"http://www.alfresco.org/model/rmcustom/1.0\" " +
               "xmlns:webdav=\"http://www.alfresco.org/model/webdav/1.0\" " +
               "xmlns:cmisext=\"http://www.alfresco.org/model/cmis/1.0/cs01ext\" " +
               "xmlns:rme=\"http://www.alfresco.org/model/recordsmanagemententerprise/1.0\" " +
               "xmlns:dp=\"http://www.alfresco.org/model/distributionpolicies/1.0/model\" " +
               "xmlns:view=\"http://www.alfresco.org/view/repository/1.0\" " +
               "xmlns:download=\"http://www.alfresco.org/model/download/1.0\" " +
               "xmlns:twitter=\"http://www.alfresco.org/model/publishing/twitter/1.0\" " +
               "xmlns:act=\"http://www.alfresco.org/model/action/1.0\" " +
               "xmlns:reg=\"http://www.alfresco.org/system/registry/1.0\" " +
               "xmlns:usr=\"http://www.alfresco.org/model/user/1.0\" " +
               "xmlns:rmr=\"http://www.alfresco.org/model/recordsmanagementreport/1.0\" " +
               "xmlns:ia=\"http://www.alfresco.org/model/calendar\" " +
               "xmlns:alf=\"http://www.alfresco.org\" " +
               "xmlns:rmv=\"http://www.alfresco.org/model/recordableversion/1.0\" " +
               "xmlns:iptcxmp=\"http://www.alfresco.org/model/content/metadata/IPTCXMP/1.0\" " +
               "xmlns:clf=\"http://www.alfresco.org/model/classifiedcontent/1.0\" " +
               "xmlns:app=\"http://www.alfresco.org/model/application/1.0\" " +
               "xmlns:surf=\"http://www.alfresco.org/model/surf/1.0\" " +
               "xmlns:ver=\"http://www.alfresco.org/model/versionstore/1.0\" " +
               "xmlns:test=\"http://www.mycompany.com/model/finance/1.0\" " +
               "xmlns:module=\"http://www.alfresco.org/system/modules/1.0\" " +
               "xmlns:lnk=\"http://www.alfresco.org/model/linksmodel/1.0\" " +
               "xmlns:Iptc4xmpExt=\"http://iptc.org/std/Iptc4xmpExt/2008-02-29/\" " +
               "xmlns:photoshop=\"http://ns.adobe.com/photoshop/1.0/\" " +
               "xmlns:sync=\"http://www.alfresco.org/model/sync/1.0\" " +
               "xmlns:plus=\"http://ns.useplus.org/ldf/xmp/1.0/\" " +
               "xmlns:dynsc=\"http://www.alfresco.org/model/dynsecuritymarks/1.0\" " +
               "xmlns:rc=\"http://www.alfresco.org/model/remotecredentials/1.0\" " +
               "xmlns:emailserver=\"http://www.alfresco.org/model/emailserver/1.0\" " +
               "xmlns:hwf=\"http://www.alfresco.org/model/hybridworkflow/1.0\" " +
               "xmlns:stcp=\"http://www.alfresco.org/model/sitecustomproperty/1.0\" " +
               "xmlns:dod=\"http://www.alfresco.org/model/dod5015/1.0\" " +
               "xmlns:cmis=\"http://www.alfresco.org/model/cmis/1.0/cs01\" " +
               "xmlns:trx=\"http://www.alfresco.org/model/transfer/1.0\" " +
               "xmlns:jsc=\"http://www.fme.de/alfresco/models/jsconsole\" " +
               "xmlns:rn=\"http://www.alfresco.org/model/rendition/1.0\" " +
               "xmlns:exif=\"http://www.alfresco.org/model/exif/1.0\" " +
               "xmlns:youtube=\"http://www.alfresco.org/model/publishing/youtube/1.0\" " +
               "xmlns:xmpRights=\"http://ns.adobe.com/xap/1.0/rights/\" " +
               "xmlns:cmm=\"http://www.alfresco.org/model/custommodelmanagement/1.0\" " +
               "xmlns:imwf=\"http://www.alfresco.org/model/workflow/invite/moderated/1.0\" " +
               "xmlns:fm=\"http://www.alfresco.org/model/forum/1.0\" " +
               "xmlns:rule=\"http://www.alfresco.org/model/rule/1.0\" " +
               "xmlns:linkedin=\"http://www.alfresco.org/model/publishing/linkedin/1.0\" " +
               "xmlns:slideshare=\"http://www.alfresco.org/model/publishing/slideshare/1.0\" " +
               "xmlns:sys=\"http://www.alfresco.org/model/system/1.0\" " +
               "xmlns:smf=\"http://www.alfresco.org/model/content/smartfolder/1.0\" " +
               "xmlns:wf=\"http://www.alfresco.org/model/workflow/1.0\" " +
               "xmlns:sc=\"http://www.alfresco.org/model/securitymarks/1.0\" " +
               "xmlns:qshare=\"http://www.alfresco.org/model/qshare/1.0\" " +
               "xmlns:ver2=\"http://www.alfresco.org/model/versionstore/2.0\" " +
               "xmlns:srft=\"http://www.alfresco.org/model/solrfacet/1.0\" " +
               "xmlns:audio=\"http://www.alfresco.org/model/audio/1.0\" " +
               "xmlns:blg=\"http://www.alfresco.org/model/blogintegration/1.0\" " +
               "xmlns:bpm=\"http://www.alfresco.org/model/bpm/1.0\" " +
               "xmlns:st=\"http://www.alfresco.org/model/site/1.0\" " +
               "xmlns:imap=\"http://www.alfresco.org/model/imap/1.0\" " +
               "xmlns:d=\"http://www.alfresco.org/model/dictionary/1.0\" " +
               "xmlns:cg=\"http://www.alfresco.org/model/guide/1.0\" " +
               "xmlns:custom=\"custom.model\" " +
               "xmlns:facebook=\"http://www.alfresco.org/model/publishing/facebook/1.0\" " +
               "xmlns:cm=\"http://www.alfresco.org/model/content/1.0\" " +
               "xmlns:cmiscustom=\"http://www.alfresco.org/model/cmis/custom\" " +
               "xmlns:devicesync=\"http://www.alfresco.org/model/devicesync/1.0\" " +
               "xmlns:cs=\"http://www.alfresco.org/model/classificationsources/1.0\" " +
               "xmlns:abs=\"http://www.alfresco.com/model/activiti-bpm-suite/1.0\" " +
               "xmlns:Iptc4xmpCore=\"http://iptc.org/std/Iptc4xmpCore/1.0/xmlns/\" " +
               "xmlns:gd2=\"http://www.alfresco.org/model/googledocs/2.0\" " +
               "xmlns:flickr=\"http://www.alfresco.org/model/publishing/flickr/1.0\" " +
               "xmlns:resetpasswordwf=\"http://www.alfresco.org/model/workflow/resetpassword/1.0\" " +
               "xmlns:alfcmis=\"http://www.alfresco.org/model/cmis/1.0/alfcmis\" " +
               "xmlns:pub=\"http://www.alfresco.org/model/publishing/1.0\" " +
               "xmlns:dc=\"http://purl.org/dc/elements/1.1/\" " +
               "xmlns:rmwf=\"http://www.alfresco.org/model/rmworkflow/1.0\"";
    }
    
    /**
     * Codifica el nombre del hijo para el atributo childName
     */
    private String encodeChildName(String name) {
        // Codificar caracteres especiales siguiendo el formato de Alfresco
        StringBuilder encoded = new StringBuilder();
        for (char c : name.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '-' || c == '.') {
                encoded.append(c);
            } else {
                encoded.append(String.format("_x%04x_", (int) c));
            }
        }
        return encoded.toString();
    }
    
    /**
     * Formatea una fecha al formato ISO 8601
     */
    private String formatDate(ZonedDateTime date) {
        return date.format(DateTimeFormatter.ISO_INSTANT);
    }
    
    /**
     * Escapa caracteres especiales XML
     */
    private String escapeXml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&apos;");
    }
}
