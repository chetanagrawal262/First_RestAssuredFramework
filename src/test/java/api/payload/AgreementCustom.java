package api.payload;

import java.util.List;

public class AgreementCustom {

    private List<AgreementCustomFields> fields;

    public List<AgreementCustomFields> getFields() {
        return fields;
    }

    public void setFields(List<AgreementCustomFields> fields) {
        this.fields = fields;
    }
}
