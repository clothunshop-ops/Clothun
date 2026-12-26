package com.example.dispatch;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dispatch_record", indexes = @Index(columnList = "driverPhoneNumber"))
public class DispatchRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    private LocalDateTime createdAt;

    private String hsnCode;
    private String dateTimeOfDispatch;
    private String leaseId;
    private String mineCode;
    private String mineAddress;
    private String leaseNameAndAddress;
    private String districtName;
    private String headOfficeAddress;
    private String talukName;
    private String branchOfficeAddress;
    private String village;
    private String surveyNumber;
    private String extent;
    private String mineralName;
    private String bulkPermitNumber;
    private String classification;
    private String orderReference;
    private String leasePeriod;
    private String dispatchSlipNumber;
    private String withinTamilNadu;
    private String deliveredTo;
    private String vehicleNumber;
    private String vehicleType;
    private String destinationAddress;
    private String totalDistanceInKms;
    private String travellingDate;
 
    private String requiredTime;
    private String quantityInMT;
    private String driverName;
    private String via;
    private String driverLicenseNumber;
    private String driverPhoneNumber;
    private String lesseeAuthorizedPersonName;
    private int iden;

    public void setIden(int iden){
        this.iden = iden;
    }

    public int getIden(){
         return iden;
    }

       public void setMineAddress(String mineAddress) {
        this.mineAddress = mineAddress;
    }

    public String getMineAddress(){
        return mineAddress;
    }

    @PrePersist
    void onCreate() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public String getHsnCode() { return hsnCode; }
    public void setHsnCode(String hsnCode) { this.hsnCode = hsnCode; }

    public String getDateTimeOfDispatch() { return dateTimeOfDispatch; }
    public void setDateTimeOfDispatch(String dateTimeOfDispatch) { this.dateTimeOfDispatch = dateTimeOfDispatch; }

    public String getLeaseId() { return leaseId; }
    public void setLeaseId(String leaseId) { this.leaseId = leaseId; }

    public String getMineCode() { return mineCode; }
    public void setMineCode(String mineCode) { this.mineCode = mineCode; }

    public String getLeaseNameAndAddress() { return leaseNameAndAddress; }
    public void setLeaseNameAndAddress(String leaseNameAndAddress) { this.leaseNameAndAddress = leaseNameAndAddress; }

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }

    public String getHeadOfficeAddress() { return headOfficeAddress; }
    public void setHeadOfficeAddress(String headOfficeAddress) { this.headOfficeAddress = headOfficeAddress; }

    public String getTalukName() { return talukName; }
    public void setTalukName(String talukName) { this.talukName = talukName; }

    public String getBranchOfficeAddress() { return branchOfficeAddress; }
    public void setBranchOfficeAddress(String branchOfficeAddress) { this.branchOfficeAddress = branchOfficeAddress; }

    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }

    public String getSurveyNumber() { return surveyNumber; }
    public void setSurveyNumber(String surveyNumber) { this.surveyNumber = surveyNumber; }

    public String getExtent() { return extent; }
    public void setExtent(String extent) { this.extent = extent; }

    public String getMineralName() { return mineralName; }
    public void setMineralName(String mineralName) { this.mineralName = mineralName; }

    public String getBulkPermitNumber() { return bulkPermitNumber; }
    public void setBulkPermitNumber(String bulkPermitNumber) { this.bulkPermitNumber = bulkPermitNumber; }

    public String getClassification() { return classification; }
    public void setClassification(String classification) { this.classification = classification; }

    public String getOrderReference() { return orderReference; }
    public void setOrderReference(String orderReference) { this.orderReference = orderReference; }

    public String getLeasePeriod() { return leasePeriod; }
    public void setLeasePeriod(String leasePeriod) { this.leasePeriod = leasePeriod; }

    public String getDispatchSlipNumber() { return dispatchSlipNumber; }
    public void setDispatchSlipNumber(String dispatchSlipNumber) { this.dispatchSlipNumber = dispatchSlipNumber; }

    public String getWithinTamilNadu() { return withinTamilNadu; }
    public void setWithinTamilNadu(String withinTamilNadu) { this.withinTamilNadu = withinTamilNadu; }

    public String getDeliveredTo() { return deliveredTo; }
    public void setDeliveredTo(String deliveredTo) { this.deliveredTo = deliveredTo; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getDestinationAddress() { return destinationAddress; }
    public void setDestinationAddress(String destinationAddress) { this.destinationAddress = destinationAddress; }

    public String getTotalDistanceInKms() { return totalDistanceInKms; }
    public void setTotalDistanceInKms(String totalDistanceInKms) { this.totalDistanceInKms = totalDistanceInKms; }

    public String getTravellingDate() { return travellingDate; }
    public void setTravellingDate(String travellingDate) { this.travellingDate = travellingDate; }

    public String getRequiredTime() { return requiredTime; }
    public void setRequiredTime(String requiredTime) { this.requiredTime = requiredTime; }

    public String getQuantityInMT() { return quantityInMT; }
    public void setQuantityInMT(String quantityInMT) { this.quantityInMT = quantityInMT; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getVia() { return via; }
    public void setVia(String via) { this.via = via; }

    public String getDriverLicenseNumber() { return driverLicenseNumber; }
    public void setDriverLicenseNumber(String driverLicenseNumber) { this.driverLicenseNumber = driverLicenseNumber; }

    public String getDriverPhoneNumber() { return driverPhoneNumber; }
    public void setDriverPhoneNumber(String driverPhoneNumber) { this.driverPhoneNumber = driverPhoneNumber; }

    public String getLesseeAuthorizedPersonName() { return lesseeAuthorizedPersonName; }
    public void setLesseeAuthorizedPersonName(String lesseeAuthorizedPersonName) { this.lesseeAuthorizedPersonName = lesseeAuthorizedPersonName; }
}
