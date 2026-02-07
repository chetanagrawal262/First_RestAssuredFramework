package api.payload;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProjectMilestoneDate {

    private int milestoneID;
    private String extMilestoneID;
    private String milestoneDateName;
    private String milestoneExpectedStartDate;
    private String milestoneExpectedEndDate;
    private String milestoneActualStartDate;
    private String milestoneActualEndDate;
    private int milestonePercentComplete;

    public int getMilestoneID() {
        return milestoneID;
    }

    public void setMilestoneID(int milestoneID) {
        this.milestoneID = milestoneID;
    }

    public String getExtMilestoneID() {
        return extMilestoneID;
    }

    public void setExtMilestoneID(String extMilestoneID) {
        this.extMilestoneID = extMilestoneID;
    }

    public String getMilestoneDateName() {
        return milestoneDateName;
    }

    public void setMilestoneDateName(String milestoneDateName) {
        this.milestoneDateName = milestoneDateName;
    }

    public String getMilestoneExpectedStartDate() {
        return milestoneExpectedStartDate;
    }

    public void setMilestoneExpectedStartDate(String milestoneExpectedStartDate) {
        this.milestoneExpectedStartDate = milestoneExpectedStartDate;
    }

    public String getMilestoneExpectedEndDate() {
        return milestoneExpectedEndDate;
    }

    public void setMilestoneExpectedEndDate(String milestoneExpectedEndDate) {
        this.milestoneExpectedEndDate = milestoneExpectedEndDate;
    }

    public String getMilestoneActualStartDate() {
        return milestoneActualStartDate;
    }

    public void setMilestoneActualStartDate(String milestoneActualStartDate) {
        this.milestoneActualStartDate = milestoneActualStartDate;
    }

    public String getMilestoneActualEndDate() {
        return milestoneActualEndDate;
    }

    public void setMilestoneActualEndDate(String milestoneActualEndDate) {
        this.milestoneActualEndDate = milestoneActualEndDate;
    }

    public int getMilestonePercentComplete() {
        return milestonePercentComplete;
    }

    public void setMilestonePercentComplete(int milestonePercentComplete) {
        this.milestonePercentComplete = milestonePercentComplete;
    }
}
