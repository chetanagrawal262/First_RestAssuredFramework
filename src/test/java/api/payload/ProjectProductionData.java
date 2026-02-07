package api.payload;

public class ProjectProductionData {

    private String dateMonthYear;
    private String turbineName;
    private double production;
    private double dataOverride;

    public String getDateMonthYear() {
        return dateMonthYear;
    }

    public void setDateMonthYear(String dateMonthYear) {
        this.dateMonthYear = dateMonthYear;
    }

    public String getTurbineName() {
        return turbineName;
    }

    public void setTurbineName(String turbineName) {
        this.turbineName = turbineName;
    }

    public double getProduction() {
        return production;
    }

    public void setProduction(double production) {
        this.production = production;
    }

    public double getDataOverride() {
        return dataOverride;
    }

    public void setDataOverride(double dataOverride) {
        this.dataOverride = dataOverride;
    }
}
