package api.payload;

public class Agreement {

    private String agreementNumber;
    private String agreementName;
    private String agreementType;
    private String agreementStatus;
    private String agreementLegalDesc;

    private AgreementCustom customField;

    public String getAgreementNumber() {
        return agreementNumber;
    }

    public void setAgreementNumber(String agreementNumber) {
        this.agreementNumber = agreementNumber;
    }

    public String getAgreementName() {
        return agreementName;
    }

    public void setAgreementName(String agreementName) {
        this.agreementName = agreementName;
    }

    public String getAgreementType() {
        return agreementType;
    }

    public void setAgreementType(String agreementType) {
        this.agreementType = agreementType;
    }

    public String getAgreementStatus() {
        return agreementStatus;
    }

    public void setAgreementStatus(String agreementStatus) {
        this.agreementStatus = agreementStatus;
    }

    public String getAgreementLegalDesc() {
        return agreementLegalDesc;
    }

    public void setAgreementLegalDesc(String agreementLegalDesc) {
        this.agreementLegalDesc = agreementLegalDesc;
    }

    public AgreementCustom getCustomField() {
        return customField;
    }

    public void setCustomField(AgreementCustom customField) {
        this.customField = customField;
    }
}
