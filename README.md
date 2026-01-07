# Personal Data Lake

A monolithic repository containing a suite of Spring Boot microservices for personal document management, file processing, and intelligent data indexing. All services are built with Java 21 and Spring Boot 3.x.

## Overview

This repository provides a comprehensive data lake solution for managing personal files and documents. It consists of multiple specialized services that work together to process, index, and manage various file types including images, PDFs, Word documents, and more.

## Technology Stack

- **Java**: 21 (OpenJDK)
- **Framework**: Spring Boot 3.5.8
- **Build Tool**: Maven
- **Target Platform**: macOS Sequoia (can be adapted for other platforms)

## Repository Structure

```
personal-data-lake/
├── common/
│   └── file-serrvice/          # Common file utilities service with MCP server
├── document/
│   ├── image-processor/        # Image processing and enhancement service
│   └── pdf-processor/          # PDF manipulation and conversion service
├── file-orchestrator/          # Central orchestration service for file workflows
├── universal-indexer/          # Universal file indexing and search service
└── pom.xml                     # Parent POM for all modules
```

## Projects

### 1. Common - File Service (`common/file-serrvice`)

**Status**: Active
**Port**: 8080 (default)
**Description**: A Spring Boot REST service with MCP (Model Context Protocol) server integration providing core file conversion and manipulation utilities.

#### Key Features

- **Image to PDF Merge**: Combine multiple images into a single PDF document
- **DOCX to PDF Conversion**: Convert Microsoft Word documents to PDF format
- **Image to Base64**: Convert image files to base64 encoding
- **MCP Server Integration**: Direct integration with Claude Desktop for AI-assisted file operations
- **Optimized Performance**: Streaming I/O for minimal memory footprint

#### Technology

- Spring Boot 3.5.8
- Spring AI MCP Server (1.1.2)
- Apache PDFBox (3.0.1)
- Jsoup (1.18.3)
- OpenHTMLtoPDF (1.1.35)
- JavaCV (1.5.10) for image enhancement

#### REST API Endpoints

- `POST /api/v1/pdf/merge-images` - Merge multiple images into PDF
- `POST /api/v1/pdf/convert-docx` - Convert DOCX to PDF

#### MCP Tools

- `mergeImagesToPdf` - Merge image files by path into a single PDF
- `convertDocxToPdf` - Convert base64-encoded Word document to PDF
- `imageToBase64` - Convert image to base64 and save to `/tmp/`

#### Quick Start

```bash
cd common/file-serrvice
mvn clean package
java -jar target/file-serrvice-0.0.1-SNAPSHOT.jar
```

**Documentation**: See `common/file-serrvice/CLAUDE.md` for detailed setup, deployment, and usage instructions.

---

### 2. Document - Image Processor (`document/image-processor`)

**Status**: Planned
**Port**: TBD
**Description**: A specialized service for advanced image processing, enhancement, and format conversion.

#### Planned Features

- **Image Enhancement**: Automatic brightness, contrast, and color correction
- **Format Conversion**: Convert between various image formats (JPEG, PNG, WEBP, TIFF, etc.)
- **Batch Processing**: Process multiple images concurrently
- **OCR Integration**: Extract text from images using OCR
- **Image Optimization**: Compress and optimize images for storage
- **Metadata Extraction**: Extract and manage EXIF and other image metadata
- **Thumbnail Generation**: Create thumbnails with configurable sizes

#### Planned Technology

- Spring Boot 3.5.8
- ImageMagick or similar image processing library
- Tesseract OCR for text extraction
- Apache Commons Imaging for metadata

#### Architecture

The service will expose REST endpoints for image processing operations and can be invoked by the file orchestrator for automated workflows.

---

### 3. Document - PDF Processor (`document/pdf-processor`)

**Status**: Planned
**Port**: TBD
**Description**: A comprehensive service for PDF manipulation, analysis, and extraction.

#### Planned Features

- **PDF Splitting**: Split PDFs by page ranges or bookmarks
- **PDF Merging**: Combine multiple PDFs into one document
- **Page Extraction**: Extract specific pages from PDFs
- **Text Extraction**: Extract text content from PDFs
- **Form Filling**: Populate PDF forms programmatically
- **Digital Signatures**: Sign PDFs digitally
- **Watermarking**: Add text or image watermarks
- **PDF to Image**: Convert PDF pages to images
- **PDF Compression**: Reduce PDF file sizes
- **Metadata Management**: Read and write PDF metadata

#### Planned Technology

- Spring Boot 3.5.8
- Apache PDFBox for PDF manipulation
- iText or similar for advanced PDF operations
- PDF/A support for archival purposes

#### Architecture

The service will provide both synchronous and asynchronous processing capabilities for handling large PDF files efficiently.

---

### 4. File Orchestrator (`file-orchestrator`)

**Status**: Planned
**Port**: TBD
**Description**: The central coordination service that orchestrates complex file processing workflows across multiple services.

#### Planned Features

- **Workflow Engine**: Define and execute multi-step file processing workflows
- **Service Coordination**: Coordinate calls to image-processor, pdf-processor, and other services
- **Batch Job Management**: Schedule and manage batch processing jobs
- **File Routing**: Intelligent routing of files to appropriate processing services
- **Event-Driven Processing**: React to file system events and trigger workflows
- **Monitoring & Logging**: Track processing status and performance metrics
- **Error Handling**: Robust retry logic and error recovery
- **API Gateway**: Single entry point for client applications

#### Planned Technology

- Spring Boot 3.5.8
- Spring Cloud Stream for event-driven architecture
- Camunda or similar workflow engine
- Spring Batch for batch processing
- REST client for inter-service communication

#### Workflow Examples

- Receive image files → Enhance via image-processor → Convert to PDF → Index via universal-indexer
- Receive DOCX files → Convert to PDF → Extract text → Index and store
- Batch process directory of files → Route by type → Process → Archive

---

### 5. Universal Indexer (`universal-indexer`)

**Status**: Planned
**Port**: TBD
**Description**: A universal file indexing and search service that provides intelligent search capabilities across all processed documents.

#### Planned Features

- **Full-Text Search**: Search across document contents
- **Metadata Indexing**: Index file metadata (creation date, author, tags, etc.)
- **Semantic Search**: AI-powered semantic search capabilities
- **Multi-Format Support**: Index PDFs, Word documents, images (via OCR), text files
- **Tag Management**: Tag and categorize files
- **Advanced Filters**: Filter by date, type, size, tags, custom metadata
- **Faceted Search**: Browse indexed files by categories
- **Search API**: RESTful API for search queries
- **Vector Search**: Store and search document embeddings for similarity search

#### Planned Technology

- Spring Boot 3.5.8
- Elasticsearch or Apache Solr for full-text search
- Spring AI for semantic search integration
- PostgreSQL or MongoDB for metadata storage
- Vector database (Pinecone, Weaviate, or pgvector) for semantic search

#### Search Capabilities

- Text-based search with relevance ranking
- Boolean operators (AND, OR, NOT)
- Phrase search and wildcards
- Date range queries
- Faceted navigation by file type, date, tags
- Semantic similarity search using AI embeddings

---

## Building the Project

### Prerequisites

- Java 21 (OpenJDK)
- Maven 3.9+
- macOS Sequoia (or Linux/Windows with appropriate adjustments)

### Build All Modules

From the root directory:

```bash
mvn clean install
```

### Build Individual Module

```bash
cd <module-directory>
mvn clean package
```

### Run Tests

```bash
mvn test
```

## Deployment

Each service can be deployed independently as a standalone Spring Boot application. For production deployment:

1. **Build the JAR**: `mvn clean package`
2. **Run the service**: `java -jar target/<service-name>.jar`
3. **Configure as system service**: Use systemd (Linux), launchd (macOS), or Windows Service

See individual service documentation for specific deployment instructions.

## Configuration

Each service has its own `application.properties` or `application.yml` for configuration. Common configuration includes:

- Server port
- Database connection settings
- File upload limits
- Logging levels
- Service discovery settings (if using service mesh)

## Architecture

### Service Communication

- **REST**: Primary communication protocol between services
- **Event-Driven**: Asynchronous communication via message queues (planned)
- **API Gateway**: File orchestrator acts as the main entry point

### Data Flow

```
Client Request
    ↓
File Orchestrator
    ↓
[Image Processor] → [PDF Processor] → [Universal Indexer]
    ↑
Common File Service
```

## Development Roadmap

### Phase 1 (Current)
- [x] Common File Service with MCP integration
- [ ] Repository structure and parent POM setup

### Phase 2 (Next)
- [ ] Image Processor service implementation
- [ ] PDF Processor service implementation
- [ ] Basic file orchestration

### Phase 3 (Future)
- [ ] Universal Indexer with search capabilities
- [ ] Advanced workflow engine
- [ ] Semantic search integration
- [ ] Web UI for file management

## Contributing

1. Create feature branches from `main`
2. Follow Java code conventions and Spring Boot best practices
3. Write unit tests for new functionality
4. Update documentation for API changes
5. Submit pull requests with clear descriptions

## License

[Specify License]

## Contact

[Your Contact Information]

## Useful Commands

```bash
# Build all modules
mvn clean install

# Build without tests
mvn clean install -DskipTests

# Run specific module
cd <module> && mvn spring-boot:run

# Check dependency tree
mvn dependency:tree

# Update all modules to latest versions
mvn versions:display-dependency-updates
```

## Notes

- All services use Java 21 features and Spring Boot 3.x
- Services are designed to run independently or as part of an orchestrated system
- Each service exposes health check endpoints at `/actuator/health`
- MCP integration allows AI-assisted operations via Claude Desktop
