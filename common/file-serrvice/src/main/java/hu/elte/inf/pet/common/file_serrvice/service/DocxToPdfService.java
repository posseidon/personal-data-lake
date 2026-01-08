package hu.elte.inf.pet.common.file_serrvice.service;

import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class DocxToPdfService {

	public byte[] convertDocxToPdf(byte[] docxData) throws IOException {
		if (docxData == null || docxData.length == 0) {
			throw new IllegalArgumentException("No DOCX data provided");
		}

		// Placeholder implementation
		// In production, use Apache POI with iText/PDFBox or LibreOffice
		throw new UnsupportedOperationException("DOCX to PDF conversion not yet implemented");
	}
}
