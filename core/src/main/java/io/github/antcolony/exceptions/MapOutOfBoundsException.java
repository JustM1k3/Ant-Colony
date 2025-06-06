package io.github.antcolony.exceptions;

public class MapOutOfBoundsException extends RuntimeException{
    public MapOutOfBoundsException(){
        super("This Location is out of bounds!");
    }
}
