# ACP Builder - Generador de Paquetes Alfresco

Builder en Java para crear archivos ACP (Alfresco Content Package) compatibles con Alfresco Community y Enterprise.

## 📋 Requisitos

### Software Necesario

- **Java 11 o superior** (JDK)
  - Verifica tu versión: `java -version`
  - Descarga: [OpenJDK](https://adoptium.net/) o [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)

- **Maven 3.6+** (solo para compilar)
  - Verifica tu versión: `mvn -version`
  - Descarga: [Apache Maven](https://maven.apache.org/download.cgi)

## 🚀 Inicio Rápido

### Opción 1: Usar el JAR Precompilado

Si ya tienes el JAR compilado:

```bash
# Ejecutar los ejemplos incluidos
java -cp acp-builder-1.2.1-jar-with-dependencies.jar pe.com.custom.Main

# Esto generará 3 archivos ACP de ejemplo:
# - expediente.acp
# - contrato.acp
# - proyecto_completo.acp
```

### Estructura del Proyecto

```
acp-builder/
├── src/
│   ├── main/java/com/alfresco/acp/builder/
│       ├── ACPBuilder.java         # Builder principal
│       ├── ACPNode.java           # Representación de nodos
│       ├── ACPNodeBuilder.java    # Builder de nodos
│       └── Main.java              # Ejemplos
├── pom.xml                        # Configuración Maven
└── README.md                      # Este archivo
```

### Crear tu Propio Proyecto

#### 1. Con Maven

```xml
<dependency>
    <groupId>pe.com.custom</groupId>
    <artifactId>build-acp</artifactId>
    <version>1.0.0</version>
</dependency>
```

#### 2. Incluir las Clases en tu Proyecto

Copia las clases del paquete `com.alfresco.acp.builder` a tu proyecto.

## 📝 Ejemplos de Código

### Ejemplo 1: Crear una Carpeta

```java
import com.alfresco.acp.builder.ACPBuilder;
import java.io.File;

public class EjemploBasico {
    public static void main(String[] args) throws Exception {
        ACPBuilder builder = new ACPBuilder()
            .withExportedBy("admin")
            .withExportPath("/app:company_home/cm:MiCarpeta");
        
        // Crear carpeta
        builder.createFolder("Expediente 2025", "expediente_2025")
            .withType("cm:folder","folder")
            .withDescription("Mi primera carpeta")
            .build();
        
        // Exportar
        builder.exportToFile(new File("mi_carpeta.acp"));
        System.out.println("✓ ACP creado: mi_carpeta.acp");
    }
}
```

### Ejemplo 2: Crear un Documento con Contenido

```java
import com.alfresco.acp.builder.ACPBuilder;
import java.io.File;

public class EjemploDocumento {
    public static void main(String[] args) throws Exception {
        ACPBuilder builder = new ACPBuilder()
            .withExportedBy("admin");
        
        // Archivo a incluir
        File miPdf = new File("documento.pdf");
        
        // Crear documento
        builder.createDocument("Mi Documento.pdf", "mi_documento.pdf")
            .withType("cm:content","content")
            .withContent(miPdf, "application/pdf")
            .withDescription("Este es mi documento")
            .build();
        
        builder.exportToFile(new File("documento.acp"));
        System.out.println("✓ Documento ACP creado");
    }
}
```

### Ejemplo 3: Documento con Tipo Personalizado

```java
import com.alfresco.acp.builder.ACPBuilder;
import java.io.File;

public class EjemploCustom {
    public static void main(String[] args) throws Exception {
        ACPBuilder builder = new ACPBuilder();
        
        File archivo = new File("contrato.pdf");
        
        // Documento con tipo personalizado
        builder.createDocument("Contrato 2025.pdf", "contrato_2025.pdf")
            .withType("test:contrato","content")
            .withProperty("test:numero", "CTR-2025-001")
            .withProperty("test:monto", "150000")
            .withContent(archivo, "application/pdf")
            .withDescription("Contrato de servicios")
            .withTitle("Contrato Principal")
            .build();
        
        builder.exportToFile(new File("contrato_custom.acp"));
    }
}
```

### Ejemplo 4: Múltiples Documentos

```java
import com.alfresco.acp.builder.ACPBuilder;
import java.io.File;

public class EjemploMultiple {
    public static void main(String[] args) throws Exception {
        ACPBuilder builder = new ACPBuilder();
        
        // Carpeta contenedora
        builder.createFolder("Proyecto 2025", "proyecto_2025")
            .withType("cm:folder","folder")
            .build();
        
        // Documento 1
        builder.createDocument("Propuesta.pdf", "propuesta.pdf")
            .withContent(new File("propuesta.pdf"), "application/pdf")
            .build();
        
        // Documento 2
        builder.createDocument("Presupuesto.xlsx", "presupuesto.xlsx")
            .withContent(new File("presupuesto.xlsx"), 
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .build();
        
        builder.exportToFile(new File("proyecto.acp"));
    }
}
```

## 📚 Tipos MIME Comunes

| Archivo | Tipo MIME |
|---------|-----------|
| PDF | `application/pdf` |
| Word (.docx) | `application/vnd.openxmlformats-officedocument.wordprocessingml.document` |
| Word (.doc) | `application/msword` |
| Excel (.xlsx) | `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` |
| Excel (.xls) | `application/vnd.ms-excel` |
| PowerPoint (.pptx) | `application/vnd.openxmlformats-officedocument.presentationml.presentation` |
| Texto | `text/plain` |
| HTML | `text/html` |
| XML | `application/xml` |
| JSON | `application/json` |
| ZIP | `application/zip` |
| JPG | `image/jpeg` |
| PNG | `image/png` |


> Importante: Este es un ejemplo de creación de ACP desde el filesystem. Cree previamente los [tipos documentales](./testModel.zip). Así que si se necesita algo mas especifico modificar o usar las clases del paquete `com.alfresco.acp.builder`