package com.alfresco.acp.builder;

import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.apache.commons.compress.archivers.zip.Zip64Mode;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream.UnicodeExtraFieldPolicy;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Builder para crear archivos ACP (Alfresco Content Package) compatibles con Alfresco.
 * 
 * Uso:
 * <pre>
 * ACPBuilder builder = new ACPBuilder()
 *     .withExportedBy("admin")
 *     .withExportPath("/app:company_home/st:sites/cm:mysite/cm:documentLibrary");
 * 
 * // Crear una carpeta
 * ACPNode folder = builder.createFolder("Mi Carpeta", "myFolder")
 *     .withType("test:expediente","folder")
 *     .withProperty("test:seccion", "archivo")
 *     .build();
 * 
 * // Crear un archivo con contenido
 * File pdfFile = new File("documento.pdf");
 * ACPNode document = builder.createDocument("Documento.pdf", "documento.pdf")
 *     .withType("test:contrato","content")
 *     .withProperty("test:numero", "12345")
 *     .withContent(pdfFile, "application/pdf")
 *     .build();
 * 
 * // Exportar a ACP
 * builder.exportToFile(new File("export.acp"));
 * </pre>
 */
public class ACPBuilder {
    
    private String exportedBy = "admin";
    private String exportPath = "/app:company_home";
    private String exporterVersion = "25.1.0 (custom-builder)";
    private ZonedDateTime exportDate;
    private List<ACPNode> nodes;
    private int contentCounter = 0;
    
    public ACPBuilder() {
        this.exportDate = ZonedDateTime.now();
        this.nodes = new ArrayList<>();
    }
    
    /**
     * Establece el usuario que realiza la exportación
     */
    public ACPBuilder withExportedBy(String exportedBy) {
        this.exportedBy = exportedBy;
        return this;
    }
    
    /**
     * Establece la ruta de exportación
     */
    public ACPBuilder withExportPath(String exportPath) {
        this.exportPath = exportPath;
        return this;
    }
    
    /**
     * Establece la versión del exportador
     */
    public ACPBuilder withExporterVersion(String exporterVersion) {
        this.exporterVersion = exporterVersion;
        return this;
    }
    
    /**
     * Establece la fecha de exportación
     */
    public ACPBuilder withExportDate(ZonedDateTime exportDate) {
        this.exportDate = exportDate;
        return this;
    }
    
    /**
     * Crea un builder para una carpeta
     */
    public ACPNodeBuilder createFolder(String displayName, String systemName) {
        return new ACPNodeBuilder(this, displayName, systemName, false);
    }
    
    /**
     * Crea un builder para un documento
     */
    public ACPNodeBuilder createDocument(String displayName, String systemName) {
        return new ACPNodeBuilder(this, displayName, systemName, true);
    }
    
    /**
     * Añade un nodo al builder
     */
    void addNode(ACPNode node) {
        this.nodes.add(node);
    }
    
    /**
     * Genera la ruta de contenido para un archivo
     * Esta ruta debe coincidir exactamente con la ubicación en el ZIP
     * Formato: content/content0.pdf (estructura interna del ZIP)
     * Pero en el XML se referencia como: uuid/content0.pdf
     */
    String generateContentPath(String extension, String uuid) {
        String filename = "content" + contentCounter++ + "." + extension;
        // Guardar para uso interno (estructura del ZIP)
        return uuid + "/" + filename;
    }
    
    /**
     * Obtiene el siguiente contador de contenido (deprecated, usar generateContentPath)
     */
    @Deprecated
    int getNextContentCounter() {
        return contentCounter++;
    }
    
    /**
     * Exporta el ACP a un archivo
     */
    public void exportToFile(File outputFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            exportToStream(fos);
        }
    }
    
    /**
     * Exporta el ACP a un stream
     */
    public void exportToStream(OutputStream outputStream) throws IOException {
        // Crear el archivo ZIP con configuración compatible con Alfresco
        ZipArchiveOutputStream zipStream = new ZipArchiveOutputStream(outputStream);
        zipStream.setEncoding("UTF-8");
        zipStream.setCreateUnicodeExtraFields(UnicodeExtraFieldPolicy.ALWAYS);
        zipStream.setUseLanguageEncodingFlag(true);
        zipStream.setFallbackToUTF8(true);
        zipStream.setUseZip64(Zip64Mode.Always);
        
        try {
            // Añadir archivos de contenido al ZIP primero
            for (ACPNode node : nodes) {
                if (node.hasContent()) {
                    String contentPath = node.getContentPath();
                    ZipArchiveEntry contentEntry = new ZipArchiveEntry(contentPath);
                    zipStream.putArchiveEntry(contentEntry);
                    
                    try (InputStream contentStream = node.getContentStream()) {
                        copyStream(zipStream, contentStream);
                    }
                    
                    zipStream.closeArchiveEntry();
                }
            }
            
            // Generar el XML de metadatos
            String xmlContent = generateXML();
            
            // Añadir el archivo XML de metadatos (debe ir después del contenido)
            ZipArchiveEntry xmlEntry = new ZipArchiveEntry("export.xml");
            zipStream.putArchiveEntry(xmlEntry);
            zipStream.write(xmlContent.getBytes(StandardCharsets.UTF_8));
            zipStream.closeArchiveEntry();
            
        } finally {
            zipStream.close();
        }
    }
    
    /**
     * Genera el contenido XML del ACP
     */
    private String generateXML() {
        StringBuilder xml = new StringBuilder();
        
        // XML Header
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<view:view xmlns:view=\"http://www.alfresco.org/view/repository/1.0\">\n");
        
        // Metadata
        xml.append("  <view:metadata>\n");
        xml.append("    <view:exportBy>").append(escapeXml(exportedBy)).append("</view:exportBy>\n");
        xml.append("    <view:exportDate>").append(formatDate(exportDate)).append("</view:exportDate>\n");
        xml.append("    <view:exporterVersion>").append(escapeXml(exporterVersion)).append("</view:exporterVersion>\n");
        xml.append("    <view:exportOf>").append(escapeXml(exportPath)).append("</view:exportOf>\n");
        xml.append("  </view:metadata>\n");
        
        // Nodes
        for (ACPNode node : nodes) {
            xml.append(node.toXML());
        }
        
        xml.append("</view:view>");
        
        return xml.toString();
    }
    
    /**
     * Copia un stream a otro
     */
    private void copyStream(OutputStream output, InputStream input) throws IOException {
        byte[] buffer = new byte[8192];
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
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
