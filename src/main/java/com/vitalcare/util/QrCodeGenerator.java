package com.vitalcare.util;

import java.io.InputStream;

/**
 * Abstraction for QR code generation and decoding.
 */
public interface QrCodeGenerator {
    byte[] generateQrPngBytes(String content, int width, int height);
    String generateQrBase64(String content, int width, int height);
    String decodeQrImage(InputStream inputStream);
}
