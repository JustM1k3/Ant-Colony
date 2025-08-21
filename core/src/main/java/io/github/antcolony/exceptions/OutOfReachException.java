package io.github.antcolony.exceptions;

public class OutOfReachException extends RuntimeException{
    public OutOfReachException(){
        super("An accessed GameElement was out of reach!");
    }
}
