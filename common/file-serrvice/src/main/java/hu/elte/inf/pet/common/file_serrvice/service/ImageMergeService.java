package hu.elte.inf.pet.common.file_serrvice.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ImageMergeService {

	public byte[] mergeImagesToPdf(byte[]... imageDatas) throws IOException {
		if (imageDatas == null || imageDatas.length == 0) {
			throw new IllegalArgumentException("No images provided");
		}

		try (PDDocument document = new PDDocument()) {
			for (byte[] imageData : imageDatas) {
				if (imageData != null) {
					addImageToDocument(document, imageData);
				}
			}

			ByteArrayOutputStream out = new ByteArrayOutputStream();
			document.save(out);
			return out.toByteArray();
		}
	}

	private void addImageToDocument(PDDocument document, byte[] imageData) throws IOException {
		PDImageXObject image = PDImageXObject.createFromByteArray(document, imageData, "image");

		float imageWidth = image.getWidth();
		float imageHeight = image.getHeight();

		PDRectangle pageSize = new PDRectangle(imageWidth, imageHeight);
		PDPage page = new PDPage(pageSize);
		document.addPage(page);

		try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
			contentStream.drawImage(image, 0, 0, imageWidth, imageHeight);
		}
	}
}
