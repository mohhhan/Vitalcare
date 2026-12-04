package com.vitalcare.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Base64;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Component;

/**
 * Concrete ZXing implementation of QrCodeGenerator.
 */
@Component
public class ZxingQrCodeGenerator implements QrCodeGenerator {

    @Override
    public byte[] generateQrPngBytes(String content, int width, int height) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate QR code: " + ex.getMessage(), ex);
        }
    }

    @Override
    public String generateQrBase64(String content, int width, int height) {
        byte[] pngBytes = generateQrPngBytes(content, width, height);
        return Base64.getEncoder().encodeToString(pngBytes);
    }

    @Override
    public String decodeQrImage(InputStream inputStream) {
        try {
            BufferedImage image = ImageIO.read(inputStream);
            if (image == null) {
                throw new IllegalArgumentException("Uploaded file is not a valid image.");
            }
            BinaryBitmap bitmap = new BinaryBitmap(
                    new HybridBinarizer(new BufferedImageLuminanceSource(image)));
            Result result = new MultiFormatReader().decode(bitmap);
            return result.getText();
        } catch (Exception ex) {
            throw new IllegalArgumentException("Unable to decode QR code from the uploaded image.", ex);
        }
    }
}
