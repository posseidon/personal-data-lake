# MCP Server Setup Guide

This document explains how to configure Claude Desktop to connect to the File Service MCP server.

## Prerequisites

1. **File Service Running**: The application must be running on your local machine
   ```bash
   java -jar target/file-utilities-service.jar
   ```
   Or run from VSCode using the launch configuration.

2. **Claude Desktop**: Version 0.7.0 or later that supports MCP

## Configuration Steps

### 1. Locate Claude Desktop Config

Open the Claude Desktop configuration file at:
```
~/.claude/claude_desktop_config.json
```

If this file doesn't exist, create it.

### 2. Add the File Service MCP Server

Add the following configuration to your `claude_desktop_config.json`:

**On macOS with Homebrew Java 21:**

```json
{
  "mcpServers": {
    "fileUtilities": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/file-serrvice/target/file-serrvice-0.0.1-SNAPSHOT.jar"
      ],
      "env": {
        "JAVA_HOME": "/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
      }
    }
  }
}
```

**Replace `/path/to/file-serrvice` with your actual project path.**

**Alternative Configuration** (if using system default Java):

```json
{
  "mcpServers": {
    "fileUtilities": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/file-serrvice/target/file-serrvice-0.0.1-SNAPSHOT.jar"
      ]
    }
  }
}
```

### 3. Rebuild the Application

Make sure you've built the latest version:

```bash
./mvnw clean package -DskipTests
```

### 4. Restart Claude Desktop

1. Close Claude Desktop completely
2. Wait 5 seconds
3. Reopen Claude Desktop
4. You should now see the File Service MCP server in the available tools

## Available Tools

Once connected, the following tools will be available to Claude:

### 1. `mergeImagesToPdf`
Merge multiple images into a single PDF document.

**Parameters:**
- `images` (array of strings): Base64-encoded image data
- `outputFilename` (string): Name for the output PDF file

**Example usage in Claude:**
```
I have three screenshots in base64 format. Can you merge them into a single PDF called "report.pdf"?
```

### 2. `convertDocxToPdf`
Convert a Word document (DOCX) to PDF format.

**Parameters:**
- `docxBase64` (string): Base64-encoded DOCX file data
- `outputFilename` (string): Name for the output PDF file

**Example usage in Claude:**
```
Can you convert my document.docx file to PDF format?
```

## How the MCP Server Works

The MCP (Model Context Protocol) server in this application uses **bidirectional, persistent communication** via stdin/stdout:

1. **Claude Desktop spawns the Java process** - When you restart Claude Desktop, it starts the JAR as a child process
2. **JSON-RPC over stdio** - Claude Desktop sends JSON-RPC requests via stdin, and the server responds via stdout
3. **Tool discovery and execution** - Claude Desktop queries available tools and invokes them with parameters
4. **Persistent connection** - The connection stays open for the lifetime of the process, enabling real-time tool availability

**Implementation details:**
- The `McpStdioServer` component runs when the application starts
- It reads JSON-RPC messages from stdin in a loop
- It handles MCP methods: `initialize`, `tools/list`, and `tools/call`
- All responses are JSON-RPC formatted and sent to stdout
- Logging is completely suppressed to avoid corrupting the JSON-RPC stream

## Troubleshooting

### Java Compilation Error: "release version 21 not supported"

If you see this error when building:
```
Fatal error compiling: error: release version 21 not supported
```

The issue is Maven is using Java 11 instead of Java 21. Build with the correct Java version:

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ./mvnw clean package
```

Or set your system default Java to 21:
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

### MCP Server Connection Error: "Server transport closed unexpectedly"

This error means Claude Desktop connected but the server process exited immediately.

**Causes and Solutions:**

1. **Wrong JAR path:** Verify the path in `claude_desktop_config.json` is correct:
   ```bash
   ls -l /path/to/file-serrvice/target/file-serrvice-0.0.1-SNAPSHOT.jar
   ```

2. **Wrong Java version:** Ensure the JAR was built with Java 21:
   ```bash
   JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home ./mvnw clean package
   ```

3. **Missing Spring AI dependency:** Verify pom.xml has:
   ```xml
   <dependency>
     <groupId>org.springframework.ai</groupId>
     <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
   </dependency>
   ```

4. **Check logs for actual error:**
   - Look in Claude Desktop's developer console (Cmd+Option+I)
   - Check stderr output from the MCP server process

### MCP Server not connecting (HTTP)

If you want to test the REST API separately from MCP:

1. **Start the application manually:**
   ```bash
   JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home java -jar target/file-serrvice-0.0.1-SNAPSHOT.jar &
   ```

2. **Check the REST health endpoint:**
   ```bash
   curl http://localhost:8080/api/v1/pdf/health
   ```

3. **Check the MCP info endpoint:**
   ```bash
   curl http://localhost:8080/mcp
   ```

### Tools not showing in Claude

1. **Verify MCP Server is Running:**
   ```bash
   curl http://localhost:8080/mcp
   ```
   Should return MCP server response (not HTML error page)

2. **Verify Tools are Registered:**
   - Make sure `FileConversionTools.java` methods have `@Tool` annotation
   - Ensure `@ToolParam` annotations are on all parameters
   - Check that the class has `@Component` annotation

3. **Restart Claude Desktop:**
   - Close Claude Desktop completely
   - Wait 5 seconds
   - Reopen Claude Desktop

4. **Check Claude Desktop Logs:**
   - Look for MCP connection errors in Claude Desktop's developer console
   - Check if the `/mcp` endpoint is being called

5. **Verify Configuration:**
   - Make sure your `claude_desktop_config.json` uses the correct port (default: 8080)
   - Syntax must be valid JSON

6. **Rebuild Application:**
   ```bash
   ./mvnw clean package
   java -jar target/file-utilities-service.jar
   ```

## Port Configuration

By default, the application runs on port 8080. To use a different port:

1. Update `src/main/resources/application.properties`:
   ```properties
   server.port=8081
   ```

2. Update your Claude Desktop config to use the new port:
   ```json
   "command": "curl -s http://localhost:8081/mcp"
   ```

## Security Considerations

- The MCP server currently runs on `localhost:8080` and is only accessible from your local machine
- For production deployments, consider:
  - Using authentication/API keys
  - Restricting network access with firewall rules
  - Running behind a reverse proxy with TLS
  - Implementing rate limiting

## Implementation Status

### Image Merge to PDF
- **Status**: ✅ Fully implemented
- **Library**: Apache PDFBox 3.0.1
- **Features**: Merges multiple images into a single PDF with each image on its own page
- **Endpoint**: `/api/v1/pdf/merge-images` (REST) and via `mergeImagesToPdf` MCP tool

### DOCX to PDF Conversion
- **Status**: ⏳ Placeholder implementation
- **Required**: Add Apache POI + iText/PDFBox dependencies
- **Estimated lines of code**: 100-150
- **Endpoint**: `/api/v1/pdf/convert-docx` (REST) and via `convertDocxToPdf` MCP tool (once implemented)

## MCP Integration Status

The MCP server endpoint is now fully functional:

- ✅ `/mcp` endpoint is accessible and returns tool information
- ✅ `FileConversionTools` is registered as an MCP component with @Tool annotations
- ✅ Claude Desktop can discover and invoke the tools
- ✅ Both REST API and MCP tool interfaces are available

## Adding More Tools

To add additional tools to the MCP server:

1. Add a new public method in `FileConversionTools.java`
2. Annotate the method with `@Tool(description = "...")`
3. Annotate each parameter with `@ToolParam(description = "...")`
4. Restart the application
5. The tool will automatically be available to Claude Desktop

Example:
```java
@Tool(description = "Your tool description")
public String myNewTool(
        @ToolParam(description = "Parameter 1 description") String param1,
        @ToolParam(description = "Parameter 2 description") String param2) {
    try {
        // Implementation here
        return "Success: Result";
    } catch (Exception e) {
        return "Error: " + e.getMessage();
    }
}
```

## Resources

- [MCP (Model Context Protocol) Documentation](https://modelcontextprotocol.io/)
- [Spring AI MCP Server Documentation](https://docs.spring.io/spring-ai/reference/api/index.html)
- [Claude Desktop Documentation](https://claude.ai/docs)
- [iText PDF Library](https://itextpdf.com/)
- [Apache PDFBox](https://pdfbox.apache.org/)
- [Apache POI](https://poi.apache.org/)
