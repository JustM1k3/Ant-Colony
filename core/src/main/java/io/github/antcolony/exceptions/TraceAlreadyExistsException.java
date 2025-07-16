package io.github.antcolony.exceptions;

public class TraceAlreadyExistsException extends RuntimeException{
    public TraceAlreadyExistsException(){
        super("A PheromoneTrace of this ID already exists");
    }
}
