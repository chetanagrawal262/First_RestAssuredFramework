package api.payload;

public class ProjectCreateRevenue {

	private int revenueDataID;
    private String extRevenueDataID;
    private String dataMonthYear;
    private String turbineClass;
    private double mermWh;
    private double salesRevenue;
    private double recRevenue;
    private double bilateralTradeRevenue;
	
	
	
    public int getRevenueDataID() {
        return revenueDataID;
    }

    public void setRevenueDataID(int revenueDataID) {
        this.revenueDataID = revenueDataID;
    }

    public String getExtRevenueDataID() {
        return extRevenueDataID;
    }

    public void setExtRevenueDataID(String extRevenueDataID) {
        this.extRevenueDataID = extRevenueDataID;
    }

    public String getDataMonthYear() {
        return dataMonthYear;
    }

    public void setDataMonthYear(String dataMonthYear) {
        this.dataMonthYear = dataMonthYear;
    }

    public String getTurbineClass() {
        return turbineClass;
    }

    public void setTurbineClass(String turbineClass) {
        this.turbineClass = turbineClass;
    }

    public double getMermWh() {
        return mermWh;
    }

    public void setMermWh(double mermWh) {
        this.mermWh = mermWh;
    }

  
    
    
    
    
    public double getSalesRevenue() {
        return salesRevenue;
    }

    public void setSalesRevenue(double salesRevenue) {
        this.salesRevenue = salesRevenue;
    }

    public double getRecRevenue() {
        return recRevenue;
    }

    public void setRecRevenue(double recRevenue) {
        this.recRevenue = recRevenue;
    }

    public double getBilateralTradeRevenue() {
        return bilateralTradeRevenue;
    }

    public void setBilateralTradeRevenue(double bilateralTradeRevenue) {
        this.bilateralTradeRevenue = bilateralTradeRevenue;
    }
}
	
	
	

