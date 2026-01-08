# File Utilities MCP Server

A Model Context Protocol (MCP) server providing file conversion, image processing, and web scraping utilities built with Spring Boot and Spring AI.

## Overview

This MCP server exposes 8 tools for file and image processing operations that can be integrated with Claude Desktop and other LLM clients supporting the Model Context Protocol.

## Available Tools

### Image Conversion Tools

#### 1. `imageToBase64`
Convert an image file to base64 encoding and save it to /tmp/.

**Parameters:**
- `imagePath` (string): Absolute path to the image file to convert

**Returns:** Absolute path to the base64 file (.b64 extension)

**Example:**
```
Convert /Users/username/photo.jpg to base64
```

#### 2. `mergeImagesToPdf`
Merge multiple base64-encoded image files into a single PDF document.

**Parameters:**
- `imagePaths` (array of strings): List of absolute paths to base64-encoded image files (.b64)
- `outputFilename` (string): Desired output PDF filename

**Returns:** Success message with output file path and size

**Example:**
```
Merge /tmp/image1.b64, /tmp/image2.b64, /tmp/image3.b64 into output.pdf
```

#### 3. `preprocessImagesInDirectory`
Preprocess all images in a directory for OCR. Applies denoising, deskewing, contrast enhancement, and binarization.

**Parameters:**
- `directoryPath` (string): Absolute path to the directory containing images
- `outputSubdir` (string): Subdirectory name for output files (e.g., 'processed')

**Returns:** Status message with count of processed files

**Example:**
```
Preprocess all images in /Users/username/scans and save to /Users/username/scans/processed
```

#### 4. `splitImagesInDirectory`
Split all images in a directory vertically into left and right halves. Useful for scanned documents with two pages per image.

**Parameters:**
- `directoryPath` (string): Absolute path to the directory containing images
- `outputSubdir` (string): Subdirectory name for output files (e.g., 'split')

**Returns:** Status message with count of processed files

**Example:**
```
Split all images in /Users/username/scans and save to /Users/username/scans/split
```

### PDF Utility Tools

#### 5. `splitPdf`
Split a PDF document into multiple parts based on specified page ranges.

**Parameters:**
- `pdfFilePath` (string): Absolute path to the source PDF file
- `pageRanges` (string): Page ranges to extract, comma-separated (e.g., '1-3,5-7,10')

**Returns:** Success message with list of output files

**Example:**
```
Split document.pdf into pages 1-3, 5-7, and page 10
```

#### 6. `extractPdfToImages`
Extract all pages from a PDF document as PNG images.

**Parameters:**
- `pdfFilePath` (string): Absolute path to the source PDF file
- `dpi` (integer): DPI for output images (150 for screen, 300 for print)

**Returns:** Success message with list of output image files

**Example:**
```
Extract all pages from document.pdf at 300 DPI
```

### Web Scraping Tools

#### 7. `scrapeTextToPdf`
Scrape text content from a URL and convert it to a PDF document.

**Parameters:**
- `url` (string): URL to scrape text content from
- `outputFilename` (string): Desired output PDF filename

**Returns:** Success message with output file path and size

**Example:**
```
Scrape text from https://example.com and save to article.pdf
```

#### 8. `scrapeHtmlToPdf`
Scrape HTML content from a URL and convert it to a PDF document (preserves formatting).

**Parameters:**
- `url` (string): URL to scrape HTML content from
- `outputFilename` (string): Desired output PDF filename

**Returns:** Success message with output file path and size

**Example:**
```
Scrape HTML from https://example.com and save to webpage.pdf
```

## Technology Stack

- **Runtime:** Java 21 (OpenJDK)
- **Framework:** Spring Boot 3.5.8
- **MCP Support:** Spring AI 1.1.2 (MCP Server)
- **Build Tool:** Maven
- **Libraries:**
  - Apache PDFBox 3.0.1 (PDF processing)
  - OpenCV/JavaCV 1.5.10 (image processing)
  - Jsoup 1.18.3 (web scraping)
  - OpenHTMLToPDF 1.1.35 (HTML to PDF conversion)

## Prerequisites

- Java 21 or higher
- Maven 3.6+ (or use included wrapper)
- Git

## Building the Server

### Using Maven Wrapper (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd file-serrvice

# Build the project
./mvnw clean package
```

### Using System Maven

```bash
mvn clean package
```

The compiled JAR will be located at:
```
target/file-serrvice-0.0.1-SNAPSHOT.jar
```

## Integration with LLM Clients

### Claude Desktop

#### macOS Configuration

1. Build the project:
   ```bash
   ./mvnw clean package
   ```

2. Edit Claude Desktop config file:
   ```bash
   nano ~/Library/Application\ Support/Claude/claude_desktop_config.json
   ```

3. Add the MCP server configuration:
   ```json
   {
     "mcpServers": {
       "file-utilities": {
         "command": "java",
         "args": [
           "-jar",
           "/absolute/path/to/file-serrvice/target/file-serrvice-0.0.1-SNAPSHOT.jar"
         ]
       }
     }
   }
   ```

4. Replace `/absolute/path/to/file-serrvice/` with your actual project path

5. Restart Claude Desktop

#### Linux Configuration

1. Build the project:
   ```bash
   ./mvnw clean package
   ```

2. Edit Claude Desktop config file:
   ```bash
   nano ~/.config/Claude/claude_desktop_config.json
   ```

3. Add the MCP server configuration:
   ```json
   {
     "mcpServers": {
       "file-utilities": {
         "command": "java",
         "args": [
           "-jar",
           "/absolute/path/to/file-serrvice/target/file-serrvice-0.0.1-SNAPSHOT.jar"
         ],
         "env": {
           "JAVA_HOME": "/usr/lib/jvm/java-21-openjdk"
         }
       }
     }
   }
   ```

4. Adjust `JAVA_HOME` to match your Java installation path

5. Restart Claude Desktop

#### Windows Configuration

1. Build the project:
   ```powershell
   mvnw.cmd clean package
   ```

2. Edit Claude Desktop config file:
   ```powershell
   notepad %APPDATA%\Claude\claude_desktop_config.json
   ```

3. Add the MCP server configuration:
   ```json
   {
     "mcpServers": {
       "file-utilities": {
         "command": "java.exe",
         "args": [
           "-jar",
           "C:\\absolute\\path\\to\\file-serrvice\\target\\file-serrvice-0.0.1-SNAPSHOT.jar"
         ],
         "env": {
           "JAVA_HOME": "C:\\Program Files\\Java\\jdk-21"
         }
       }
     }
   }
   ```

4. Replace paths with your actual installation paths (use double backslashes)

5. Restart Claude Desktop

### Other MCP-Compatible Clients

#### Continue.dev (VS Code Extension)

1. Install the Continue extension in VS Code

2. Open Continue settings (`.continue/config.json` in your home directory)

3. Add the MCP server:
   ```json
   {
     "mcpServers": [
       {
         "name": "file-utilities",
         "command": "java",
         "args": [
           "-jar",
           "/absolute/path/to/file-serrvice/target/file-serrvice-0.0.1-SNAPSHOT.jar"
         ]
       }
     ]
   }
   ```

#### Cody (Sourcegraph AI)

1. Open Cody settings

2. Navigate to MCP servers configuration

3. Add server:
   ```json
   {
     "file-utilities": {
       "command": "java",
       "args": [
         "-jar",
         "/absolute/path/to/file-serrvice/target/file-serrvice-0.0.1-SNAPSHOT.jar"
       ]
     }
   }
   ```

#### Generic MCP Client (stdio)

Any MCP client supporting the stdio transport can use this server:

```json
{
  "transport": "stdio",
  "command": "java",
  "args": [
    "-jar",
    "/path/to/file-serrvice-0.0.1-SNAPSHOT.jar"
  ]
}
```

## Verifying Installation

After configuring your LLM client and restarting it:

1. Look for "file-utilities-mcp" in your client's available tools
2. Try a simple command like:
   ```
   Convert /path/to/image.jpg to base64
   ```
3. The server should respond with the path to the generated .b64 file

## Usage Examples

### Example 1: Convert Screenshots to PDF

```
I have three screenshots in /Users/username/Desktop:
- screenshot1.png
- screenshot2.png
- screenshot3.png

Can you convert them to base64 and merge them into a single PDF called screenshots.pdf?
```

The LLM will:
1. Call `imageToBase64` for each image
2. Call `mergeImagesToPdf` with the base64 files
3. Create screenshots.pdf

### Example 2: Prepare Scanned Documents for OCR

```
I have scanned documents in /Users/username/Documents/scans.
Please preprocess them for OCR and save the results to a 'processed' subfolder.
```

The LLM will call `preprocessImagesInDirectory` to denoise, deskew, and enhance all images.

### Example 3: Extract PDF Pages

```
Extract pages 1-5 and page 10 from /Users/username/report.pdf
```

The LLM will call `splitPdf` with the appropriate page ranges.

### Example 4: Save Web Article as PDF

```
Save the article at https://example.com/article to article.pdf with full formatting
```

The LLM will call `scrapeHtmlToPdf` to preserve the HTML formatting.

## Troubleshooting

### Server Not Starting

1. Verify Java version:
   ```bash
   java -version
   ```
   Should show Java 21 or higher

2. Test the JAR directly:
   ```bash
   java -jar target/file-serrvice-0.0.1-SNAPSHOT.jar
   ```
   Should start without errors

3. Check logs in your LLM client for error messages

### Tools Not Appearing

1. Verify the config file path is correct for your OS
2. Ensure the JAR path in the config is absolute, not relative
3. Restart your LLM client completely (not just reload)
4. Check that the config JSON is valid (no trailing commas, proper escaping)

### Permission Errors

On Linux/macOS, ensure the JAR is executable:
```bash
chmod +x target/file-serrvice-0.0.1-SNAPSHOT.jar
```

### Path Issues on Windows

- Always use double backslashes in JSON: `C:\\Users\\...`
- Or use forward slashes: `C:/Users/...`
- Ensure no spaces in path without proper escaping

### Java Not Found

Set `JAVA_HOME` in the configuration:

**macOS/Linux:**
```json
"env": {
  "JAVA_HOME": "/path/to/java-21"
}
```

**Windows:**
```json
"env": {
  "JAVA_HOME": "C:\\Program Files\\Java\\jdk-21"
}
```

## Development

### Running Tests

```bash
./mvnw test
```

### Adding New Tools

1. Create a new `@Service` class
2. Add methods annotated with `@Tool`
3. Use `@ToolParam` for parameter descriptions
4. Rebuild the project
5. Update this README

### Project Structure

```
file-serrvice/
├── src/
│   ├── main/
│   │   ├── java/hu/elte/inf/pet/common/file_serrvice/
│   │   │   ├── mcp/                    # MCP tool definitions
│   │   │   │   ├── ImageConversionTools.java
│   │   │   │   ├── PdfUtilityTool.java
│   │   │   │   ├── FileConversionTools.java
│   │   │   │   └── HtmlConversionTools.java
│   │   │   └── service/                # Business logic
│   │   │       ├── ImageMergeService.java
│   │   │       ├── WebScraperService.java
│   │   │       └── pdf/
│   │   └── resources/
│   │       └── application.yml         # MCP configuration
│   └── test/                           # Unit tests
├── pom.xml
├── README.md                           # This file
└── CLAUDE.md                           # Project documentation
```

## Performance Notes

The MCP tools are optimized for minimal memory usage:

- **imageToBase64**: Uses streaming I/O with 8KB buffer (constant memory)
- **mergeImagesToPdf**: Pre-sized arrays, single decoder instance
- **Image processing**: OpenCV native operations for optimal performance

## License

[Add your license information here]

## Contributing

[Add contributing guidelines here]

## Support

For issues and questions:
- GitHub Issues: [Add repository URL]
- Documentation: See CLAUDE.md for detailed project information

## Version History

- **1.0.0** (Current)
  - Initial release with 8 MCP tools
  - Image conversion and processing
  - PDF utilities
  - Web scraping capabilities
