package id.kopma.service;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;

import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;

/** Simpan salinan PNG kecil tanpa bergantung pada lokasi berkas asli. */
public final class FotoProduk {
    private FotoProduk() {}

    public static byte[] siapkan(Path berkas) throws IOException {
        if (!Files.isRegularFile(berkas) || Files.size(berkas) > 5 * 1024 * 1024)
            throw new IllegalArgumentException("Pilih gambar JPG atau PNG hingga 5 MB.");
        try (ImageInputStream in = ImageIO.createImageInputStream(berkas.toFile())) {
            if (in == null) throw new IOException("Foto tidak terbaca.");
            var pembaca = ImageIO.getImageReaders(in);
            if (!pembaca.hasNext())
                throw new IllegalArgumentException("Berkas bukan gambar JPG atau PNG.");
            ImageReader reader = pembaca.next();
            try {
                reader.setInput(in, true, true);
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("jpeg") && !format.equalsIgnoreCase("png"))
                    throw new IllegalArgumentException("Gunakan format JPG atau PNG.");
                int w = reader.getWidth(0), h = reader.getHeight(0);
                if (w <= 0 || h <= 0 || (long) w * h > 32_000_000 || Math.max(w, h) > 12000)
                    throw new IllegalArgumentException(
                            "Resolusi foto terlalu besar. Maksimum 32 megapiksel.");
                var param = reader.getDefaultReadParam();
                int langkah = Math.max(1, Math.max(w, h) / 512);
                param.setSourceSubsampling(langkah, langkah, 0, 0);
                BufferedImage sumber = reader.read(0, param);
                double skala = 192.0 / Math.max(w, h);
                int lebar = Math.max(1, (int) Math.round(w * skala)),
                        tinggi = Math.max(1, (int) Math.round(h * skala));
                BufferedImage hasil = new BufferedImage(192, 192, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = hasil.createGraphics();
                g.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.drawImage(sumber, (192 - lebar) / 2, (192 - tinggi) / 2, lebar, tinggi, null);
                g.dispose();
                var out = new ByteArrayOutputStream();
                ImageIO.write(hasil, "png", out);
                return out.toByteArray();
            } finally {
                reader.dispose();
            }
        }
    }
}
