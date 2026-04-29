package com.example.cashman;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.LocalDate;

public class TreasuryDealSlip {
   // private final StringProperty dealID;
//    private final StringProperty counterparty;
//    private final StringProperty amount;
//    private final StringProperty status;
//    private final StringProperty interestRate;
//    private final StringProperty maturityDate;
//    private final StringProperty startDate;
//    private final StringProperty purpose;
//    private final StringProperty maturityFrequency;
//    private final StringProperty bankAccount;
//    private final StringProperty deal_Type;

    private final StringProperty dealID = new SimpleStringProperty("");
    private final StringProperty counterparty = new SimpleStringProperty("");
    private final StringProperty amount = new SimpleStringProperty("");
    private final StringProperty status = new SimpleStringProperty("");
    private final StringProperty interestRate = new SimpleStringProperty("");
    private final StringProperty maturityDate = new SimpleStringProperty("");
    private final StringProperty startDate = new SimpleStringProperty("");
    private final StringProperty purpose = new SimpleStringProperty("");
    private final StringProperty maturityFrequency = new SimpleStringProperty("");
    private final StringProperty bankAccount = new SimpleStringProperty("");
    private final StringProperty deal_Type = new SimpleStringProperty("");



    public TreasuryDealSlip(String dealID,
                            String counterparty,
                            String amount,
                            String status,
                            String interestRate,
                            String maturityDate,
                            String startDate,
                            String purpose,
                            String maturityFrequency,
                            String bankAccount,
                            String deal_Type) {

        this.dealID.set(dealID);
        this.counterparty.set(counterparty);
        this.amount.set(amount);
        this.status.set(status);
        this.interestRate.set(interestRate);
        this.maturityDate.set(maturityDate);
        this.startDate.set(startDate);
        this.purpose.set(purpose);
        this.maturityFrequency.set(maturityFrequency);
        this.bankAccount.set(bankAccount);
        this.deal_Type.set(deal_Type);
    }

    public TreasuryDealSlip() {

    }


    // Getters and setters

    public StringProperty dealIDProperty() { return dealID; }
    public String getDealID() { return dealID.get(); }
    public void setDealID(String dealID) { this.dealID.set(dealID); }

    public StringProperty counterpartyProperty() { return counterparty; }
    public String getCounterparty() { return counterparty.get(); }
    public void setCounterparty(String counterparty) { this.counterparty.set(counterparty); }

    public StringProperty amountProperty() { return amount; }
    public String getAmount() { return amount.get(); }
    public void setAmount(String amount) { this.amount.set(amount); }

    public StringProperty statusProperty() { return status; }
    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }

    public StringProperty interestRateProperty() { return interestRate; }
    public String getInterestRate() { return interestRate.get(); }
    public void setInterestRate(String interestRate) { this.interestRate.set(interestRate); }

    public StringProperty maturityDateProperty() { return maturityDate; }
    public LocalDate getMaturityDate() { return LocalDate.parse(maturityDate.get()); }
    public void setMaturityDate(String maturityDate) { this.maturityDate.set(maturityDate); }

    public StringProperty startDateProperty() { return startDate; }
    public LocalDate getStartDate() { return LocalDate.parse(startDate.get()); }
    public void setStartDate(String startDate) { this.startDate.set(startDate); }

    public StringProperty purposeProperty() { return purpose; }
    public String getPurpose() { return purpose.get(); }
    public void setPurpose(String purpose) { this.purpose.set(purpose); }

    public StringProperty dealTypeProperty() { return deal_Type; }
    public String getDeal_Type() { return deal_Type.get(); }
    public void setDeal_Type(String purpose) { this.deal_Type.set(purpose); }

    public StringProperty maturityFrequencyProperty() { return maturityFrequency; }
    public String getMaturityFrequency() { return maturityFrequency.get(); }
    public void setMaturityFrequency(String maturityFrequency) { this.maturityFrequency.set(maturityFrequency); }

    public StringProperty bankAccountProperty() { return bankAccount; }
    public String getBankAccount() { return bankAccount.get(); }
    public void setBankAccount(String bankAccount) { this.bankAccount.set(bankAccount); }


}
