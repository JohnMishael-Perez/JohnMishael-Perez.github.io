package com.portfolio.grcportfolio.service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/**
 * Upload validation helpers. Detects the real file type from magic bytes
 * (never from the browser-provided MIME type or the file extension alone)
 * and reads image dimensions without fully decoding pixel data.
 */
public final class ImageInspector {

    private ImageInspector() {}

    /** Returns "jpg", "png", "webp" or null based on file signatures. */
    public static String detectType(byte[] b) {
        if (b == null || b.length < 12) return null;
        if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if ((b[0] & 0xFF) == 0x89 && b[1] == 0x50 && b[2] == 0x4E && b[3] == 0x47
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "png";
        }
        if (b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }
        return null;
    }

    /** Returns {width, height} or null when dimensions cannot be determined. */
    public static int[] readDimensions(byte[] bytes, String type) {
        if ("webp".equals(type)) {
            return readWebpDimensions(bytes);
        }
        try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (iis == null) return null;
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (!readers.hasNext()) return null;
            ImageReader reader = readers.next();
            try {
                reader.setInput(iis, true, true);
                return new int[] { reader.getWidth(0), reader.getHeight(0) };
            } finally {
                reader.dispose();
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static int[] readWebpDimensions(byte[] b) {
        try {
            if (b.length < 30) return null;
            String fourcc = new String(b, 12, 4, StandardCharsets.US_ASCII);
            if ("VP8X".equals(fourcc)) {
                int w = 1 + ((b[24] & 0xFF) | ((b[25] & 0xFF) << 8) | ((b[26] & 0xFF) << 16));
                int h = 1 + ((b[27] & 0xFF) | ((b[28] & 0xFF) << 8) | ((b[29] & 0xFF) << 16));
                return new int[] { w, h };
            }
            if ("VP8L".equals(fourcc)) {
                if ((b[20] & 0xFF) != 0x2F) return null;
                int bits = (b[21] & 0xFF) | ((b[22] & 0xFF) << 8)
                        | ((b[23] & 0xFF) << 16) | ((b[24] & 0xFF) << 24);
                return new int[] { 1 + (bits & 0x3FFF), 1 + ((bits >> 14) & 0x3FFF) };
            }
            if ("VP8 ".equals(fourcc)) {
                if ((b[23] & 0xFF) != 0x9D || (b[24] & 0xFF) != 0x01 || (b[25] & 0xFF) != 0x2A) {
                    return null;
                }
                int w = ((b[26] & 0xFF) | ((b[27] & 0xFF) << 8)) & 0x3FFF;
                int h = ((b[28] & 0xFF) | ((b[29] & 0xFF) << 8)) & 0x3FFF;
                return new int[] { w, h };
            }
            return null;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
