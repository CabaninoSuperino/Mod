package com.example.technique;

public interface TechniqueCastAttachment {
    boolean jitsufight$isCastingTechnique();
    TechniqueContext jitsufight$getTechniqueContext();
    void jitsufight$startTechniqueCast(TechniqueContext context);
    void jitsufight$clearTechniqueCast();
    int jitsufight$getRemainingCastTicks();
    void jitsufight$setRemainingCastTicks(int ticks);
}
