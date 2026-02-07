package api.payload;

import com.fasterxml.jackson.annotation.JsonInclude;
//import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProjectStateCounty {

    private int stateCountyID;
    private String extStateCountyID;
    private String projectState; 
    private String projectCounty;
    private String stateCountyAbbreviation;
    private int stateCountyOrder;
    
    public int getStateCountyID() { return stateCountyID; }
    public void setStateCountyID(int stateCountyID) { this.stateCountyID = stateCountyID; }

    public String getExtStateCountyID() { return extStateCountyID; }
    public void setExtStateCountyID(String extStateCountyID) { this.extStateCountyID = extStateCountyID; }

    public String getProjectState() { return projectState; }
    public void setProjectState(String projectState) { this.projectState = projectState; }

    public String getProjectCounty() { return projectCounty; }
    public void setProjectCounty(String projectCounty) { this.projectCounty = projectCounty; }

    public String getStateCountyAbbreviation() { return stateCountyAbbreviation; }
    public void setStateCountyAbbreviation(String stateCountyAbbreviation) { this.stateCountyAbbreviation = stateCountyAbbreviation; }

    public int getStateCountyOrder() { return stateCountyOrder; }
    public void setStateCountyOrder(int stateCountyOrder) { this.stateCountyOrder = stateCountyOrder; }
}
    
