package io.github.antcolony.model;

import io.github.antcolony.model.Settings;

public class Statistics {
    private final int colonyID;
    private int totalFoodCollected;
    private int totalAntAmount;
    private int totalAntsHatched;
    private int remainingAnts;
    private int roundsSurvived;
    public Statistics(int colonyID){
        this.colonyID = colonyID;
        this.totalAntAmount = Settings.getInitialAntAmountPerColony();
    }

    public void setTotalFoodCollected(int totalFoodCollected) {
        this.totalFoodCollected = totalFoodCollected;
    }

    public void setTotalAntAmount(int totalAntAmount) {
        this.totalAntAmount = totalAntAmount;
    }

    public void setTotalAntsHatched(int totalAntsHatched) {
        this.totalAntsHatched = totalAntsHatched;
    }

    public void setRemainingAnts(int remainingAnts) {
        this.remainingAnts = remainingAnts;
    }

    public void setRoundsSurvived(int roundsSurvived) {
        this.roundsSurvived = roundsSurvived;
    }

    public int getColonyID() {
        return colonyID;
    }

    public int getTotalFoodCollected() {
        return totalFoodCollected;
    }

    public int getTotalAntAmount() {
        return totalAntAmount;
    }

    public int getTotalAntsHatched() {
        return totalAntsHatched;
    }

    public int getRemainingAnts() {
        return remainingAnts;
    }

    public int getRoundsSurvived() {
        return roundsSurvived;
    }

    @Override
    public String toString(){
        return "\n==========================================\n" +
            "Kolonie: " + colonyID + "\n" +
            "Gesammelte Nahrung: " + totalFoodCollected + "\n" +
            "Ameisen insgesamt: " + totalAntAmount + "\n" +
            "Ameisen geschluepft: " + totalAntsHatched + "\n" +
            "Ueberlebende Ameisen: " + remainingAnts + "\n" +
            "Runden Ueberlebt: " + roundsSurvived + "\n" +
            "==========================================\n";
    }
}
