package io.github.antcolony.controller;

public class Settings {

    private static int antMaxCarryCapacity;
    private static int anthillFoodStartAmount;
    private static int antQueenFoodPerEgg;
    private static int queenMaxHP;
    private static int queenDamagePerRound;
    private static int eggHatchTime;
    public static Difficulty difficulty;



    public static void setDifficulty(Difficulty difficulty){
        Settings.difficulty = difficulty;
        switch (difficulty){
            case hard:
                antMaxCarryCapacity = 10;
                anthillFoodStartAmount = 100;
                antQueenFoodPerEgg = 30;
                queenMaxHP = 100;
                queenDamagePerRound = 3;
                eggHatchTime = 20;
                break;
            case medium:
                antMaxCarryCapacity = 15;
                anthillFoodStartAmount = 200;
                antQueenFoodPerEgg = 25;
                queenMaxHP = 150;
                queenDamagePerRound = 2;
                eggHatchTime = 15;
                break;
            default:
                antMaxCarryCapacity = 20;
                anthillFoodStartAmount = 300;
                antQueenFoodPerEgg = 20;
                queenMaxHP = 200;
                queenDamagePerRound = 1;
                eggHatchTime = 10;
                break;
        }
    }

    public static int getAntMaxCarryCapacity() {
        return antMaxCarryCapacity;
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

    public enum Difficulty{
        easy, medium, hard
    }

}
