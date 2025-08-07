package io.github.antcolony.exceptions;

public class TraceDoesNotExistException extends RuntimeException{
    public TraceDoesNotExistException(){
        super("A trace of this ID does not exist!");
    }
}
