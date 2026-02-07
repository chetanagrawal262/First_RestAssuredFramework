package api.payload;

public class ProjectDocument {

    private int projectDocumentID;
    private String extProjectDocumentID;
    private String documentCategory;
    private String documentDescription;
    private String documentName;
    private String documentContent;
    private String documentDraftFinal;
    private String documentExternalLink;

    public int getProjectDocumentID() {
        return projectDocumentID;
    }

    public void setProjectDocumentID(int projectDocumentID) {
        this.projectDocumentID = projectDocumentID;
    }

    public String getExtProjectDocumentID() {
        return extProjectDocumentID;
    }

    public void setExtProjectDocumentID(String extProjectDocumentID) {
        this.extProjectDocumentID = extProjectDocumentID;
    }

    public String getDocumentCategory() {
        return documentCategory;
    }

    public void setDocumentCategory(String documentCategory) {
        this.documentCategory = documentCategory;
    }

    public String getDocumentDescription() {
        return documentDescription;
    }

    public void setDocumentDescription(String documentDescription) {
        this.documentDescription = documentDescription;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public String getDocumentContent() {
        return documentContent;
    }

    public void setDocumentContent(String documentContent) {
        this.documentContent = documentContent;
    }

    public String getDocumentDraftFinal() {
        return documentDraftFinal;
    }

    public void setDocumentDraftFinal(String documentDraftFinal) {
        this.documentDraftFinal = documentDraftFinal;
    }

    public String getDocumentExternalLink() {
        return documentExternalLink;
    }

    public void setDocumentExternalLink(String documentExternalLink) {
        this.documentExternalLink = documentExternalLink;
    }
}