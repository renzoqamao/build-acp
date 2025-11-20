package pe.com.custom;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.ZonedDateTime;

import com.alfresco.acp.builder.ACPBuilder;
import com.alfresco.acp.builder.ACPNode;
import com.alfresco.acp.builder.ACPNodeBuilder;

/**
 * Ejemplo de uso del ACPBuilder para crear paquetes ACP de Alfresco.
 */
public class Main {
    
    public static void main(String[] args) {
        try {
            // Ejemplo 1: Crear un ACP con una carpeta
            createFolderExample();
            
            // Ejemplo 2: Crear un ACP con un documento
            createDocumentExample();
            
            // Ejemplo 3: Crear un ACP completo con carpeta y documentos
            createCompleteExample();
            
            System.out.println("¡ACPs creados exitosamente!");
            
        } catch (Exception e) {
            System.err.println("Error al crear ACPs: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Ejemplo 1: Crear un ACP con una carpeta (expediente)
     */
    private static void createFolderExample() throws IOException {
        ACPBuilder builder = new ACPBuilder()
            .withExportedBy("admin")
            .withExportPath("/app:company_home/st:sites/cm:only-me/cm:documentLibrary");
        
        // Crear una carpeta de tipo expediente
        builder.createFolder("Expediente 2025", "expediente1")
            .withType("test:expediente","content")
            .withProperty("test:seccion", "archivo general")
            .withDescription("Expediente de ejemplo para el año 2025")
            .withTitle("Expediente Principal")
            .build();
        
        // Exportar a archivo
        builder.exportToFile(new File("expediente.acp"));
        System.out.println("✓ ACP de carpeta creado: expediente.acp");
    }
    
    /**
     * Ejemplo 2: Crear un ACP con un documento
     */
    private static void createDocumentExample() throws IOException {
        // Primero creamos un archivo PDF de prueba
        File tempPdf = createTempPdfFile();
        
        ACPBuilder builder = new ACPBuilder()
            .withExportedBy("admin")
            .withExportPath("/app:company_home/st:sites/cm:only-me/cm:documentLibrary");
        
        // Crear un documento de tipo contrato
        builder.createDocument("Contrato_2025.pdf", "contrato_2025.pdf")
            .withType("test:contrato", "content")
            .withProperty("test:numero", "12345")
            .withContent(tempPdf, "application/pdf")
            .withDescription("Contrato de servicios año 2025")
            .withTitle("Contrato Principal")
            .withVersionLabel("1.0")
            .build();
        
        // Exportar a archivo
        builder.exportToFile(new File("contrato.acp"));
        System.out.println("✓ ACP de documento creado: contrato.acp");
    }
    
    /**
     * Ejemplo 3: Crear un ACP completo con carpeta y varios documentos
     */
    private static void createCompleteExample() throws IOException {
        // Crear archivos de prueba
        File pdfFile = createTempPdfFile();
        File txtFile = createTempTxtFile();
        
        ACPBuilder builder = new ACPBuilder()
            .withExportedBy("admin")
            .withExportPath("/app:company_home/st:sites/cm:only-me/cm:documentLibrary")
            .withExporterVersion("25.1.0 (custom-builder)");
        
        // Crear carpeta principal
        builder.createFolder("Proyecto 2025", "proyecto2025")
            .withType("test:expediente","content")
            .withProperty("test:seccion", "proyectos")
            .withDescription("Documentación del proyecto 2025")
            .withCreated(ZonedDateTime.now().minusDays(30))
            .build();
        
        // Crear primer documento
        builder.createDocument("Propuesta_Tecnica.pdf", "propuesta_tecnica.pdf")
            .withType("test:contrato","content")
            .withProperty("test:numero", "PT-2025-001")
            .withContent(pdfFile, "application/pdf")
            .withDescription("Propuesta técnica del proyecto")
            .withCreated(ZonedDateTime.now().minusDays(25))
            .withModified(ZonedDateTime.now().minusDays(20))
            .build();
        
        // Crear segundo documento
        builder.createDocument("Especificaciones.txt", "especificaciones.txt")
            .withType("cm:content","content")
            .withContent(txtFile, "text/plain")
            .withDescription("Especificaciones técnicas")
            .withCreated(ZonedDateTime.now().minusDays(15))
            .build();
        
        // Crear tercer documento con propiedades personalizadas
        builder.createDocument("Presupuesto.pdf", "presupuesto.pdf")
            .withType("test:contrato","content")
            .withProperty("test:numero", "PPTO-2025-001")
            .withProperty("test:monto", "150000")
            .withContent(pdfFile, "application/pdf")
            .withDescription("Presupuesto detallado del proyecto")
            .withVersionLabel("2.1")
            .withVersionType("MINOR")
            .build();
        
        // Exportar a archivo
        builder.exportToFile(new File("proyecto_completo.acp"));
        System.out.println("✓ ACP completo creado: proyecto_completo.acp");
    }
    
    /**
     * Crea un archivo PDF temporal de prueba
     */
    private static File createTempPdfFile() throws IOException {
        File tempFile = File.createTempFile("test_", ".pdf");
        tempFile.deleteOnExit();
        
        // Contenido mínimo de un PDF válido
        String pdfContent = "%PDF-1.4\n" +
            "1 0 obj\n" +
            "<< /Type /Catalog /Pages 2 0 R >>\n" +
            "endobj\n" +
            "2 0 obj\n" +
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>\n" +
            "endobj\n" +
            "3 0 obj\n" +
            "<< /Type /Page /Parent 2 0 R /Resources << /Font << /F1 << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> >> >> " +
            "/MediaBox [0 0 612 792] /Contents 4 0 R >>\n" +
            "endobj\n" +
            "4 0 obj\n" +
            "<< /Length 44 >>\n" +
            "stream\n" +
            "BT /F1 12 Tf 100 700 Td (Documento de prueba) Tj ET\n" +
            "endstream\n" +
            "endobj\n" +
            "xref\n" +
            "0 5\n" +
            "0000000000 65535 f\n" +
            "0000000009 00000 n\n" +
            "0000000058 00000 n\n" +
            "0000000115 00000 n\n" +
            "0000000317 00000 n\n" +
            "trailer\n" +
            "<< /Size 5 /Root 1 0 R >>\n" +
            "startxref\n" +
            "410\n" +
            "%%EOF";
        
        Files.write(tempFile.toPath(), pdfContent.getBytes());
        return tempFile;
    }
    
    /**
     * Crea un archivo TXT temporal de prueba
     */
    private static File createTempTxtFile() throws IOException {
        File tempFile = File.createTempFile("test_", ".txt");
        tempFile.deleteOnExit();
        
        String content = "ESPECIFICACIONES TÉCNICAS\n\n" +
            "1. Requisitos funcionales\n" +
            "   - RF-001: El sistema debe permitir...\n" +
            "   - RF-002: El usuario podrá...\n\n" +
            "2. Requisitos no funcionales\n" +
            "   - RNF-001: Tiempo de respuesta < 2 segundos\n" +
            "   - RNF-002: Disponibilidad del 99.9%\n\n" +
            "3. Restricciones técnicas\n" +
            "   - Java 11 o superior\n" +
            "   - PostgreSQL 13+\n" +
            "   - Spring Boot 2.7.x\n";
        
        Files.write(tempFile.toPath(), content.getBytes());
        return tempFile;
    }
}
