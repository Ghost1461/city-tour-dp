package HW2;

public class Landmark {
    private String name;
    private double personalInterest;
    private double visitorLoad;


    public Landmark(String name)
    {
        this.name=name;
    }


    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public double getPersonalInterestS() {
        return personalInterest;
    }

    public void setPersonalInterest(double personalInterest) {
        this.personalInterest = personalInterest;
    }

    public double getVisitorLoad() {
        return visitorLoad;
    }

    public void setVisitorLoad(double visitorLoad) {
        this.visitorLoad = visitorLoad;
    }


}
