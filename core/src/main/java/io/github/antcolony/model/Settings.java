package io.github.antcolony.model;

public class Settings {

    private static int antMaxCarryCapacity;
    private static int earliestDeathAge;
    private static int latestDeathAge;
    private static int anthillFoodStartAmount;
    private static int antQueenFoodPerEgg;
    private static int queenMaxHP;
    private static int queenDamagePerRound;
    private static int initialAntAmountPerColony;
    private static int eggHatchTime;
    public static Difficulty difficulty;
    private static Speed currentSpeed = Speed.NORMAL;

    private static float gameSpeed = 0.1f;
    private static boolean showPheromones;


    public static void setDifficulty(Difficulty difficulty){
        Settings.difficulty = difficulty;
        switch (difficulty){
            case HARD:
                antMaxCarryCapacity = 10;
                anthillFoodStartAmount = 100;
                earliestDeathAge = 100;
                latestDeathAge = 300;
                antQueenFoodPerEgg = 30;
                queenMaxHP = 100;
                queenDamagePerRound = 3;
                initialAntAmountPerColony = 75;
                eggHatchTime = 20;
                showPheromones = true;
                break;
            case MEDIUM:
                antMaxCarryCapacity = 15;
                earliestDeathAge = 200;
                latestDeathAge = 400;
                anthillFoodStartAmount = 200;
                antQueenFoodPerEgg = 25;
                queenMaxHP = 200;
                queenDamagePerRound = 2;
                initialAntAmountPerColony = 100;
                eggHatchTime = 15;
                showPheromones = true;
                break;
            default:
                antMaxCarryCapacity = 20;
                earliestDeathAge = 300;
                latestDeathAge = 500;
                anthillFoodStartAmount = 300;
                antQueenFoodPerEgg = 20;
                queenMaxHP = 300;
                queenDamagePerRound = 150;
                initialAntAmountPerColony = 200;
                eggHatchTime = 10;
                showPheromones = true;
                break;
        }
    }

    public static void setGameSpeed(Speed speed){
        switch (speed){
            case FAST:
                gameSpeed = 0.05f;
                break;
            case SLOW:
                gameSpeed = 0.25f;
                break;
            default:
                gameSpeed = 0.1f;
                break;
        }
         currentSpeed = speed;
    }

    public static void togglePheromoneVisibility(){
        showPheromones= !showPheromones;
    }

    public static int getAntMaxCarryCapacity() {
        return antMaxCarryCapacity;
    }

    public static boolean getPheromoneVisibility(){
        return showPheromones;
    }

    public static int getEarliestDeathAge() {
        return earliestDeathAge;
    }

    public static int getLatestDeathAge() {
        return latestDeathAge;
    }

    public static int getAnthillFoodStartAmount() {
        return anthillFoodStartAmount;
    }

    public static int getAntQueenFoodPerEgg() {
        return antQueenFoodPerEgg;
    }

    public static int getQueenMaxHP() {
        return queenMaxHP;
    }

    public static int getQueenDamagePerRound() {
        return queenDamagePerRound;
    }

    public static int getEggHatchTime() {
        return eggHatchTime;
    }

    public static Difficulty getDifficulty(){return difficulty;}

    public static float getGameSpeed() {
        return gameSpeed;
    }

    public static Speed getGameSpeedSetting() {
        return currentSpeed;
    }
    public static int getInitialAntAmountPerColony(){
        return initialAntAmountPerColony;
    }

    public enum Difficulty{
        EASY, MEDIUM, HARD
    }

    public enum Speed{
        SLOW, NORMAL, FAST
    }

}
