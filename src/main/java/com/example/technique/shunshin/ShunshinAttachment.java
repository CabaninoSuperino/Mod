package com.example.technique.shunshin;

import java.util.UUID;

public interface ShunshinAttachment {
    void jitsufight$activateShunshin(UUID cloneUuid, int activeTicks);
    boolean jitsufight$isShunshinActive();
    boolean jitsufight$isShunshinOnCooldown();
    void jitsufight$triggerShunshinDash();
    void jitsufight$clearShunshin();
}
