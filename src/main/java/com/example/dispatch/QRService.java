package com.example.dispatch;

import io.nayuki.qrcodegen.QrCode;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Service;


@Service
public class QRService {

    public byte[] generateQr(String content) throws Exception {

        QrCode qr = QrCode.encodeText(
                content,
                QrCode.Ecc.MEDIUM
        );

        int scale = 15;
        int border = 4;

        int size = (qr.size + border * 2) * scale;

        BufferedImage image = new BufferedImage(
                size,
                size,
                BufferedImage.TYPE_INT_RGB
        );

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {

                int moduleX = (x / scale) - border;
                int moduleY = (y / scale) - border;

                boolean black =
                        moduleX >= 0 &&
                                moduleY >= 0 &&
                                moduleX < qr.size &&
                                moduleY < qr.size &&
                                qr.getModule(moduleX, moduleY);

                image.setRGB(
                        x, y,
                        black ? 0x000000 : 0xFFFFFF
                );
            }
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        ImageIO.write(image, "PNG", output);

        return output.toByteArray();
    }
}