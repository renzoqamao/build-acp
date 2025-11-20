package com.alfresco.acp.builder;

import java.io.File;
import java.time.ZonedDateTime;

/**
 * Builder para construir nodos ACP de forma fluida.
 */
public class ACPNodeBuilder {
    
    private ACPBuilder parentBuilder;
    private ACPNode node;
    
    ACPNodeBuilder(ACPBuilder parentBuilder, String displayName, String systemName, boolean isDocument) {
        this.parentBuilder = parentBuilder;
        
        // Determinar el tipo por defecto
        String defaultType = isDocument ? "cm:content" : "cm:folder";
        this.node = new ACPNode(systemName, displayName, defaultType, isDocument);
    }
    
    /**
     * Establece el tipo del nodo (ej: "test:expediente", "test:contrato")
     */
    public ACPNodeBuilder withType(String type, String baseType) {
        this.node = new ACPNode(node.getName(), node.getName(), type, node.hasContent() || baseType.contains("content"));
        return this;
    }
    
    /**
     * Establece el UUID del nodo
     */
    public ACPNodeBuilder withUuid(String uuid) {
        node.setUuid(uuid);
        return this;
    }
    
    /**
     * Establece el creador del nodo
     */
    public ACPNodeBuilder withCreator(String creator) {
        node.setCreator(creator);
        return this;
    }
    
    /**
     * Establece el modificador del nodo
     */
    public ACPNodeBuilder withModifier(String modifier) {
        node.setModifier(modifier);
        return this;
    }
    
    /**
     * Establece la fecha de creación
     */
    public ACPNodeBuilder withCreated(ZonedDateTime created) {
        node.setCreated(created);
        return this;
    }
    
    /**
     * Establece la fecha de modificación
     */
    public ACPNodeBuilder withModified(ZonedDateTime modified) {
        node.setModified(modified);
        return this;
    }
    
    /**
     * Establece el locale
     */
    public ACPNodeBuilder withLocale(String locale) {
        node.setLocale(locale);
        return this;
    }
    
    /**
     * Establece la descripción
     */
    public ACPNodeBuilder withDescription(String description) {
        node.setDescription(description);
        return this;
    }
    
    /**
     * Establece el título
     */
    public ACPNodeBuilder withTitle(String title) {
        node.setTitle(title);
        return this;
    }
    
    /**
     * Añade un aspecto al nodo
     */
    public ACPNodeBuilder withAspect(String aspect) {
        node.addAspect(aspect);
        return this;
    }
    
    /**
     * Establece una propiedad personalizada
     */
    public ACPNodeBuilder withProperty(String key, Object value) {
        node.setProperty(key, value);
        return this;
    }
    
    /**
     * Establece el contenido para un documento
     * @param contentFile Archivo con el contenido
     * @param mimeType Tipo MIME del contenido
     */
    public ACPNodeBuilder withContent(File contentFile, String mimeType) {
        if (!contentFile.exists()) {
            throw new IllegalArgumentException("El archivo de contenido no existe: " + contentFile.getAbsolutePath());
        }
        
        // Determinar la extensión del archivo
        String extension = getFileExtension(contentFile.getName());
        if (extension.isEmpty()) {
            extension = getExtensionFromMimeType(mimeType);
        }
        
        // Generar la ruta del contenido: {UUID}/content0.pdf
        // Esta es la estructura que Alfresco espera
        String contentPath = parentBuilder.generateContentPath(extension, node.getUuid());
        
        node.setContent(contentFile, contentPath, mimeType);
        return this;
    }
    
    /**
     * Establece la etiqueta de versión
     */
    public ACPNodeBuilder withVersionLabel(String versionLabel) {
        node.setVersionLabel(versionLabel);
        return this;
    }
    
    /**
     * Establece si debe auto-versionarse
     */
    public ACPNodeBuilder withAutoVersion(boolean autoVersion) {
        node.setAutoVersion(autoVersion);
        return this;
    }
    
    /**
     * Establece si es la versión inicial
     */
    public ACPNodeBuilder withInitialVersion(boolean initialVersion) {
        node.setInitialVersion(initialVersion);
        return this;
    }
    
    /**
     * Establece el tipo de versión (MAJOR o MINOR)
     */
    public ACPNodeBuilder withVersionType(String versionType) {
        node.setVersionType(versionType);
        return this;
    }
    
    /**
     * Construye el nodo y lo añade al builder padre
     */
    public ACPNode build() {
        parentBuilder.addNode(node);
        return node;
    }
    
    /**
     * Obtiene la extensión de un archivo
     */
    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            return fileName.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }
    
    /**
     * Obtiene una extensión sugerida basada en el tipo MIME
     */
    private String getExtensionFromMimeType(String mimeType) {
        if (mimeType == null) {
            return "bin";
        }
        
        switch (mimeType.toLowerCase()) {
            case "application/pdf":
                return "pdf";
            case "application/msword":
                return "doc";
            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document":
                return "docx";
            case "application/vnd.ms-excel":
                return "xls";
            case "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet":
                return "xlsx";
            case "application/vnd.ms-powerpoint":
                return "ppt";
            case "application/vnd.openxmlformats-officedocument.presentationml.presentation":
                return "pptx";
            case "text/plain":
                return "txt";
            case "text/html":
                return "html";
            case "text/xml":
            case "application/xml":
                return "xml";
            case "application/json":
                return "json";
            case "image/jpeg":
                return "jpg";
            case "image/png":
                return "png";
            case "image/gif":
                return "gif";
            case "image/bmp":
                return "bmp";
            case "application/zip":
                return "zip";
            case "application/x-rar-compressed":
                return "rar";
            default:
                return "bin";
        }
    }
}
