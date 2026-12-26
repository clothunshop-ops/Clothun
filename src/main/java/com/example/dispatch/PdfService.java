package com.example.dispatch;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

@Service
@RequiredArgsConstructor
public class PdfService {

    private final SpringTemplateEngine templateEngine;
    private final QRService qrService;
    private final ObjectMapper objectMapper;
    private final GoogleRouteMapService googleRouteMapService;
    private final BasePicService basePicService;


@Data
public static class DispatchQrData {

    @JsonProperty("a")
    private String driverName;

    @JsonProperty("b")
    private String via;

    @JsonProperty("c")
    private String driverLicenseNumber;

    @JsonProperty("d")
    private String driverPhoneNumber;

    @JsonProperty("e")
    private String vehicleNumber;

    @JsonProperty("f")
    private String destinationAddress;

    @JsonProperty("g")
    private Object dateTimeOfDispatch;

    @JsonProperty("h")
    private Object totalDistanceInKms;

    @JsonProperty("i")
    private String dispatchSlipNumber;

    @JsonProperty("j")
    private String mapImage;

    @JsonProperty("k")
    private String requiredTime;
}

public byte[] generateDispatchPdf(
        DispatchRecord record,
        List<String> fields,
        String mapImage) throws Exception {

    // 1. Get actual route distance
    double distanceKm = googleRouteMapService.getRouteDistanceKm(
            record.getMineAddress(),
            record.getDestinationAddress()
    );

    System.out.println("Route distance: " + distanceKm);

    record.setTotalDistanceInKms(String.valueOf(distanceKm));

    // 2. Upload map image
    System.out.println("Original map size: "
            + (mapImage != null ? mapImage.length() : 0));

    String mapImageUrl = null;

    if (mapImage != null && !mapImage.isBlank()) {
        mapImageUrl = basePicService.uploadBase64Image(mapImage);
    }

    System.out.println("BasePic URL: " + mapImageUrl);

    // 3. Prepare QR data
    Map<String, Object> recordData;

    Integer iden = record.getIden();

    System.out.println("********* : "+ iden);

    if (Integer.valueOf(0).equals(iden)) {

        // IDEN = 0: Send complete DispatchRecord
        recordData = objectMapper.convertValue(
                record,
                new TypeReference<Map<String, Object>>() {}
        );

        System.out.println("QR MODE: COMPLETE RECORD");

    } else if (Integer.valueOf(1).equals(iden)) {

    DispatchQrData selectedData = new DispatchQrData();

    selectedData.setDriverName(record.getDriverName());
    selectedData.setVia(record.getVia());
    selectedData.setDriverLicenseNumber(record.getDriverLicenseNumber());
    selectedData.setDriverPhoneNumber(record.getDriverPhoneNumber());
    selectedData.setVehicleNumber(record.getVehicleNumber());
    selectedData.setDestinationAddress(record.getDestinationAddress());
    selectedData.setDateTimeOfDispatch(record.getDateTimeOfDispatch());
    selectedData.setTotalDistanceInKms(record.getTotalDistanceInKms());
    selectedData.setDispatchSlipNumber(record.getDispatchSlipNumber());
    selectedData.setRequiredTime(record.getRequiredTime());

    recordData = objectMapper.convertValue(
            selectedData,
            new TypeReference<Map<String, Object>>() {}
    );

    System.out.println("QR MODE: SELECTED FIELDS");
}else {
        throw new IllegalArgumentException(
                "Invalid iden value: " + iden
        );
    }

    // 4. Add map image URL
    if (mapImageUrl != null) {
        if(record.getIden()==0){
        recordData.put("mapImage", mapImageUrl);
    }else{
         recordData.put("j", mapImageUrl);
    }
    }

    // 5. Remove null and empty string values
    recordData.entrySet().removeIf(entry ->
            entry.getValue() == null ||
            (entry.getValue() instanceof String &&
                    ((String) entry.getValue()).isBlank())
    );

    System.out.println("Final QR Data: " + recordData);

    // 6. Convert selected data into JSON
    String jsonData = objectMapper.writeValueAsString(recordData);

    System.out.println("QR JSON: " + jsonData);

    // 7. GZIP compression
    ByteArrayOutputStream compressed = new ByteArrayOutputStream();

    try (GZIPOutputStream gzip =
                 new GZIPOutputStream(compressed)) {

        gzip.write(jsonData.getBytes(StandardCharsets.UTF_8));
    }

    // 8. Base64 URL encoding
    String encodedData = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(compressed.toByteArray());
 String qrUrl = "https://mimas-tn-gov.github.io/mimas/index.html";
    // 9. Create frontend URL
    if(Integer.valueOf(0).equals(iden)) {
     qrUrl =
            "https://mimas-tn-gov.github.io/mimas/index.html?d="
                    + encodedData;
    }else{
         qrUrl =
            "https://mimas-tn-gov.github.io/mimas/page1.html?d="
                    + encodedData;
    }

    System.out.println("QR URL: " + qrUrl);

    System.out.println("Original JSON size: "
            + jsonData.getBytes(StandardCharsets.UTF_8).length
            + " bytes");

    System.out.println("Compressed size: "
            + compressed.size() + " bytes");

    System.out.println("Encoded data size: "
            + encodedData.length() + " characters");

    System.out.println("Complete QR URL size: "
            + qrUrl.length() + " characters");

    // 10. Generate QR
    byte[] qrBytes = qrService.generateQr(qrUrl);

    String qrCode = "data:image/png;base64,"
            + Base64.getEncoder().encodeToString(qrBytes);

    // 11. Load logo and signature
    String logo = loadImage("logo.png");
    String signature = loadImage("signature.png");
    String mimalogo = loadImage("mimalogo.png");
    String bglogo = loadImage("bglogo.png");

    // 12. Split fields across three pages
    int firstEnd = Math.min(10, fields.size());
    int secondEnd = Math.min(21, fields.size());

    List<String> page1Fields = fields.subList(0, firstEnd);
    List<String> page2Fields = fields.subList(firstEnd, secondEnd);
    List<String> page3Fields = fields.subList(secondEnd, fields.size());

    // 13. Thymeleaf context
    Context context = new Context();

    // Generate route map for PDF
    String routeMap = googleRouteMapService.generateRouteMap(
            record.getMineAddress(),
            record.getDestinationAddress()
    );

    context.setVariable("routeMap", routeMap);
    context.setVariable("record", record);

// QR data is separate, if you need it in the template
context.setVariable("recordData", recordData);

    context.setVariable("page1Fields", page1Fields);
    context.setVariable("page2Fields", page2Fields);
    context.setVariable("page3Fields", page3Fields);

    context.setVariable("qrCode", qrCode);
    context.setVariable("logo", logo);
    context.setVariable("signature", signature);
    context.setVariable("mimalogo", mimalogo);
    context.setVariable("bglogo", bglogo);

    // 14. Process HTML template
    String html = templateEngine.process("dispatch-pdf", context);

    // 15. Generate PDF
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

    PdfRendererBuilder builder = new PdfRendererBuilder();

    builder.useFont(
            () -> getFont("LiberationSans-Regular.ttf"),
            "Liberation Sans",
            400,
            PdfRendererBuilder.FontStyle.NORMAL,
            true
    );

    builder.useFont(
            () -> getFont("LiberationSans-Bold.ttf"),
            "Liberation Sans",
            700,
            PdfRendererBuilder.FontStyle.NORMAL,
            true
    );

    builder.withHtmlContent(html, null);
    builder.toStream(outputStream);
    builder.run();

    return outputStream.toByteArray();
}

    private String loadImage(String filename) throws Exception {

        ClassPathResource resource =
                new ClassPathResource("static/images/" + filename);

        if (!resource.exists()) {
            throw new FileNotFoundException(
                    "Image not found: " + filename
            );
        }

        try (InputStream input = resource.getInputStream()) {

            byte[] bytes = input.readAllBytes();

            if (bytes.length == 0) {
                throw new IllegalStateException(
                        "Image file is empty: " + filename
                );
            }

            System.out.println(
                    filename + " loaded successfully. Size: "
                            + bytes.length + " bytes"
            );

            return "data:image/png;base64,"
                    + Base64.getEncoder().encodeToString(bytes);
        }
    }

    private InputStream getFont(String filename) {
    try {
        ClassPathResource resource =
                new ClassPathResource("fonts/" + filename);

        if (!resource.exists()) {
            throw new FileNotFoundException(
                    "Font not found: " + filename
            );
        }

        return resource.getInputStream();

    } catch (IOException e) {
        throw new RuntimeException(
                "Unable to load font: " + filename, e
        );
    }
}

}