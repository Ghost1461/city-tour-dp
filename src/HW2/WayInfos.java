package HW2;

public class WayInfos {//a class for landmark_map_data.txt(for adjacent)

    private Landmark to;
    private double baseScore;
    private double travelTime;

    public WayInfos(Landmark to, double baseScore, double travelTime) {
        this.baseScore = baseScore;
        this.travelTime = travelTime;
        this.to=to;
    }

    public double getBaseScore() {
        return baseScore;
    }

    public double getTravelTime() {
        return travelTime;
    }

    public void setBaseScore(double baseScore) {
        this.baseScore = baseScore;
    }

    public void setTravelTime(double travelTime) {
        this.travelTime = travelTime;
    }

    public Landmark getTo() {
        return to;
    }

    public void setTo(Landmark to) {
        this.to = to;
    }


    public double computeAdjustedScore() {//Point measurement
        double temp = 1 - to.getVisitorLoad() * 0.03 * travelTime;
        temp = Math.max(temp, 0.1);
        double score = baseScore * to.getPersonalInterestS() * temp;
        return score;
    }

}

