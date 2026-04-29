package com.example.cashman;

import com.google.cloud.firestore.annotation.PropertyName;

public class IncomeExp {
    private String keyIdentifier;
    private String description;
    private String headerSort;

    private String headerLink;
    private Double amount;
    private String scenarioID;

    private String dateInput;
    private String entity;
    private String costCentre;
    private String type;      // e.g., "Income" or "Expense"
    private String category;  // e.g., "Salaries", "Sales"
    @PropertyName("Cost centre name")
    public String getCostCentreName() {
        return costCentreName;
    }
    @PropertyName("Cost centre name")
    public void setCostCentreName(String costCentreName) {
        this.costCentreName = costCentreName;
    }

    private String costCentreName;
    private String documentNumber;
    private String docHeader;


    public IncomeExp(String s) {
        this.keyIdentifier = "";
        this.description = "";
        this.headerSort = "";
        // this.currentDate = LocalDate.ofEpochDay(0);
        this.dateInput = "";
        this.amount = 0.0;
        this.scenarioID = "";

    }



    public IncomeExp () {

    }


    public IncomeExp(String keyIdentifier, String description,String headerSort, String dateInput, Double amount, String scenarioID,
                     String entity,String costCentre,String documentNumber,String docHeader) {
        this.keyIdentifier = keyIdentifier;
        this.description = description;
        this.headerSort = headerSort;
        this.dateInput = dateInput;
        this.amount = amount;
        this.scenarioID = scenarioID;
        this.entity = entity;
        this.costCentre =costCentre;
        this.documentNumber = documentNumber;
        this.docHeader =docHeader;
    }
    public IncomeExp(String type, String category, double amount) {
        this.type = type;
        this.category = category;
        this.amount = amount;
    }
    @PropertyName("Entity")
    public String getEntity() {
        return entity;
    }
    @PropertyName("Entity")
    public void setEntity(String entity) {
        this.entity = entity;
    }
    @PropertyName("Cost centre")
    public String getCostCentre() {
        return costCentre;
    }
    @PropertyName("Cost centre")
    public void setCostCentre(String costCentre) {
        this.costCentre = costCentre;
    }
    @PropertyName("Document number")
    public String getDocumentNumber() {
        return documentNumber;
    }
    @PropertyName("Document number")
    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }
    @PropertyName("DocHeader")
    public String getDocHeader() {
        return docHeader;
    }
    @PropertyName("DocHeader")
    public void setDocHeader(String docHeader) {
        this.docHeader = docHeader;
    }
    @PropertyName("HeaderLink")
    public String getheaderLink() {
        return headerLink;
    }
    @PropertyName("HeaderLink")
    public void setheaderLink(String headerLink) {
        this.headerLink = headerLink;
    }

    @PropertyName("KeyIdentifier")
    public String getKeyIdentifier() {
        return keyIdentifier;
    }
    @PropertyName("Description")
    public String getDescription() {
        return description;
    }
    @PropertyName("Header Sort")
    public String getHeaderSort() { return headerSort;}
    @PropertyName("Header Sort")
    public void setHeaderSort(String headerSort) { this.headerSort = headerSort; }
    @PropertyName("DateInput")
    public String getDateInput() {
        return dateInput;
    }
    @PropertyName("KeyIdentifier")
    public void setKeyIdentifier(String keyIdentifier) {
        this.keyIdentifier = keyIdentifier;
    }
    @PropertyName("Description")
    public void setDescription(String description) {
        this.description = description;
    }
    @PropertyName("ScenarioID")
    public String getScenarioID() {
        return scenarioID;
    }
    @PropertyName("ScenarioID")
    public void setScenarioID(String scenarioID) {
        this.scenarioID = scenarioID;
    }
    @PropertyName("Amount")
    public Double getAmount() {
        return amount;
    }

    @PropertyName("Amount")
    public void setAmount(Double amount) {
        this.amount = amount;
    }
    @PropertyName("Type")
    public String getType() { return type; }
    @PropertyName("Type")
    public void setType(String type) { this.type = type; }
    @PropertyName("Category")
    public String getCategory() { return category; }
    @PropertyName("Category")
    public void setCategory(String category) { this.category = category; }


    //public void setCurrentDate(LocalDate currentDate) {
    //    currentDateProperty.set(currentDate);
    //}
    @PropertyName("DateInput")
    public void setDateInput(String dateInput) {
        this.dateInput = dateInput;
    }

    @Override
    public String toString() {
        return "IncomeExp{" +
                "keyIdentifier='" + keyIdentifier + '\'' +
                ", description='" + description + '\'' +
                ", headerSort='" + headerSort + '\'' +
                ", dateInput=" + dateInput +
                ", amount=" + amount +
                ", scenarioID=" + scenarioID +
                // include other fields...
                '}';
    }

}


