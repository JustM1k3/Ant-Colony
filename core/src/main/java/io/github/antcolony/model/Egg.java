package io.github.antcolony.model;

public class Egg {
    public static final int EGG_HATCH_TIME = 15;
    private int age = 0;
    public boolean hatch(){
        age++;
        return age >= EGG_HATCH_TIME;
    }

    public int getAge() {
        return age;
    }
}
