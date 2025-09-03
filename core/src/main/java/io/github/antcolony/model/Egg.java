package io.github.antcolony.model;

import io.github.antcolony.controller.Settings;

public class Egg {
    public static final int EGG_HATCH_TIME = Settings.getEggHatchTime();
    private int age = 0;

    /**
     * increases the eggs age by one
     * @return true if the egg is ready to hatch
     * */
    public boolean hatch(){
        age++;
        return age >= EGG_HATCH_TIME;
    }

    public int getAge() {
        return age;
    }
}
