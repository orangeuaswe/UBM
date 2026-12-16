package com.UBM.BMW.service;

public record EngineResolution(String chassisCode, String engineCode, String confidence, String source, String note, String variant, String transmission, String drive, Integer powerHP)
{
    public EngineResolution(String chassisCode, String engineCode, String confidence, String source, String note)
    {
        this(chassisCode, engineCode, confidence, source, note, null, null, null, null);
    }
    public boolean engineResolved()
    {
        return engineCode != null;
    }
    public boolean specResolved()
    {
        return transmission != null && drive != null && powerHP != null;
    }
}
