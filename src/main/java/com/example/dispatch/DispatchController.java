package com.example.dispatch;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DispatchController {

    @Autowired
    private PdfService pdfService;
 @Autowired
  private  GoogleRouteMapService googleRouteMapService;


    private static final List<String> FIELDS = List.of(
            "hsnCode",
            "dateTimeOfDispatch",
            "leaseId",
            "mineCode",
            "leaseNameAndAddress",
            "districtName",
            "headOfficeAddress",
            "talukName",
            "branchOfficeAddress",
            "village",
            "surveyNumber",
            "extent",
            "mineralName",
            "bulkPermitNumber",
            "classification",
            "orderReference",
            "leasePeriod",
            "dispatchSlipNumber",
            "withinTamilNadu",
            "deliveredTo",
            "vehicleNumber",
            "vehicleType",
            "destinationAddress",
            "totalDistanceInKms",
            "travellingDate",
            "requiredTime",
            "quantityInMT",
            "driverName",
            "via",
            "driverLicenseNumber",
            "driverPhoneNumber",
            "lesseeAuthorizedPersonName");

    private final DispatchRepository repository;

    public DispatchController(DispatchRepository repository) {
        this.repository = repository;
    }

    // Keeps digits only, and the last 10 of them
    private static String normalize(String phone) {
        String digits = phone.replaceAll("\\D", "");
        return digits.length() > 10 ? digits.substring(digits.length() - 10) : digits;
    }

    @GetMapping("/")
    public String form(@RequestParam(name = "phone", required = false) String phone, Model model) {
        DispatchRecord form = new DispatchRecord();
        if (phone != null && !phone.isBlank()) {
            String number = normalize(phone);
            List<DispatchRecord> history =
                    repository.findByDriverPhoneNumberOrderByIdDesc(number);
            if (history.isEmpty()) {
                form.setDriverPhoneNumber(number);
                model.addAttribute("message", "No previous records for " + number);
            } else {
                // Prefill from the latest trip, but not the per-trip values
                BeanUtils.copyProperties(history.get(0), form,
                        "id", "createdAt", "dispatchSlipNumber",
                        "dateTimeOfDispatch", "travellingDate", "requiredTime");
                model.addAttribute("history", history);
                model.addAttribute("message", history.size()
                        + " previous record(s) found. Form filled from the latest.");
            }
        }
        model.addAttribute("record", form);
        model.addAttribute("fields", FIELDS);
        model.addAttribute("phone", phone);
        return "form";
    }
@Autowired
private ObjectMapper objectMapper;

@PostMapping("/save")
public String save(@ModelAttribute("record") DispatchRecord record) throws Exception {

    System.out.println("\n========== RECEIVED FORM DATA ==========");

    System.out.println(
        objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(record)
    );

    System.out.println("========================================");
        record.setId(null); // always insert, never overwrite an old trip
        record.setDriverPhoneNumber(normalize(record.getDriverPhoneNumber()));
        return "redirect:/records/" + repository.save(record).getId();
    }

    @GetMapping("/records/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("record", find(id));
        model.addAttribute("fields", FIELDS);
        return "view";
    }

    @GetMapping(value = "/records/{id}/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public byte[] qr(@PathVariable Long id) throws Exception {
        DispatchRecord r = find(id);
        String text = "INTERNAL-REF:" + r.getId() + " (not a transit pass)";
        BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 220, 220);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
        return out.toByteArray();
    }

 
@GetMapping("/records/{id}/pdf")
public ResponseEntity<byte[]> generatePdf(@PathVariable Long id)
        throws Exception {

    DispatchRecord record = find(id);

    // Generate route map
    String mapImage = googleRouteMapService.generateRouteMap(
            record.getMineAddress(),
            record.getDestinationAddress()
    );

    byte[] pdf = pdfService.generateDispatchPdf(record, FIELDS, mapImage);

    return ResponseEntity.ok()
            .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    ContentDisposition.attachment()
                            .filename("DispatchSlip" + record.getId() + ".pdf")
                            .build()
                            .toString()
            )
            .contentType(MediaType.APPLICATION_PDF)
            .contentLength(pdf.length)
            .body(pdf);
}


//    @GetMapping("/records/{id}/pdf")
//    public ResponseEntity<byte[]> generatePdf(@PathVariable Long id)
//            throws Exception {
//
//        DispatchRecord record = repository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Record not found"));
//
//        byte[] pdf = service.generateDispatchPdf(record);
//
//        return ResponseEntity.ok()
//                .header(
//                        HttpHeaders.CONTENT_DISPOSITION,
//                        "inline; filename=dispatch-slip.pdf"
//                )
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(pdf);
//    }

    private DispatchRecord find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
