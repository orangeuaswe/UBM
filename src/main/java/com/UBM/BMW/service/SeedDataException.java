package com.UBM.BMW.service;
import java.util.List;
public class SeedDataException extends RuntimeException
{
    private final List<String> errors;
    public SeedDataException(List<String> errors)
    {
        super("Invalid seed data:\n -" + String.join("\n -", errors));
        this.errors = List.copyOf(errors);
    }
    public List<String> errors()
    {
        return errors;
    }
}
