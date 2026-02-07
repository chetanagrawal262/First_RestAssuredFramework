package api.payload;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Project {

    private int projectId;
    private int extProjectId;
  //  @JsonProperty("project#")
    private String projectNum; // Excel column ProjectNumber
    private String projectName;
    private String projectType;
    private String projectAbbreviation;
    private String projectArea;
    private String projectSizeLow;
    private String projectSizeHigh;
    private String projectSizeActual;
    private String projectStatus;
    private String projectOperatingCompany;
    private CustomField customField;

    public int getProjectId() { return projectId; }
    public void setProjectId(int projectId) { this.projectId = projectId; }

    public int getExtProjectId() { return extProjectId; }
    public void setExtProjectId(int extProjectId) { this.extProjectId = extProjectId; }

    public String getProjectNum() { return projectNum; }
    public void setProjectNum(String projectNum) { this.projectNum = projectNum; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getProjectType() { return projectType; }
    public void setProjectType(String projectType) { this.projectType = projectType; }

    public String getProjectAbbreviation() { return projectAbbreviation; }
    public void setProjectAbbreviation(String projectAbbreviation) { this.projectAbbreviation = projectAbbreviation; }

    public String getProjectArea() { return projectArea; }
    public void setProjectArea(String projectArea) { this.projectArea = projectArea; }

    public String getProjectSizeLow() { return projectSizeLow; }
    public void setProjectSizeLow(String projectSizeLow) { this.projectSizeLow = projectSizeLow; }

    public String getProjectSizeHigh() { return projectSizeHigh; }
    public void setProjectSizeHigh(String projectSizeHigh) { this.projectSizeHigh = projectSizeHigh; }

    public String getProjectSizeActual() { return projectSizeActual; }
    public void setProjectSizeActual(String projectSizeActual) { this.projectSizeActual = projectSizeActual; }

    public String getProjectStatus() { return projectStatus; }
    public void setProjectStatus(String projectStatus) { this.projectStatus = projectStatus; }

    public String getProjectOperatingCompany() { return projectOperatingCompany; }
    public void setProjectOperatingCompany(String projectOperatingCompany) { this.projectOperatingCompany = projectOperatingCompany; }

    public CustomField getCustomField() { return customField; }
    public void setCustomField(CustomField customField) { this.customField = customField; }

    //custom field 
    public static class CustomField {
        private List<Field> fields;
        public List<Field> getFields() { return fields; }
        public void setFields(List<Field> fields) { this.fields = fields; }

        public static class Field {
            private String fieldName;
            private String fieldValue;
            public String getFieldName() { return fieldName; }
            public void setFieldName(String fieldName) { this.fieldName = fieldName; }
            public String getFieldValue() { return fieldValue; }
            public void setFieldValue(String fieldValue) { this.fieldValue = fieldValue; }
        }
    }
}
