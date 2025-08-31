package io.github.antcolony.exceptions;

public class OutOfReachException extends Exception{
    public OutOfReachException(){
        super("An accessed GameElement was out of reach!");
    }
}
