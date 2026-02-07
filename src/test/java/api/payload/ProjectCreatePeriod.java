package api.payload;

public class ProjectCreatePeriod {

    private Integer periodTypeId;
    private Integer year;
    private String periodStartDate;

    public Integer getPeriodTypeId() {
        return periodTypeId;
    }

    public void setPeriodTypeId(Integer periodTypeId) {
        this.periodTypeId = periodTypeId;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getPeriodStartDate() {
        return periodStartDate;
    }

    public void setPeriodStartDate(String periodStartDate) {
        this.periodStartDate = periodStartDate;
    }
}

