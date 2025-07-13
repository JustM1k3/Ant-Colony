package io.github.antcolony.exceptions;

public class InvalidDirectionException extends RuntimeException{
    public InvalidDirectionException(){
        super("Invalid direction: This direction is not supported by the method.");
    }
}

