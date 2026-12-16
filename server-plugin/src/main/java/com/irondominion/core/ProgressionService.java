package com.irondominion.core;

import java.util.Objects;

public final class ProgressionService {
    public static final String[] RANKS = {
        "Novice","Apprentice","Adept","Journeyman","Expert",
        "Veteran","Master","Grandmaster","Transcendent","Saint"
    };
    private final SaintRegistry saints;

    public ProgressionService(ProfileStore profiles, SaintRegistry saints) {
        Objects.requireNonNull(profiles);
        this.saints = Objects.requireNonNull(saints);
    }

    public AwardResult awardDisciplineXp(PlayerProfile profile, String disciplineName, long amount) {
        String discipline = DisciplineRegistry.canonical(disciplineName);
        if (discipline == null || amount <= 0) return AwardResult.INVALID;
        PlayerProfile.DisciplineProgress progress = profile.disciplines()
            .computeIfAbsent(discipline, ignored -> new PlayerProfile.DisciplineProgress());
        progress.addExperience(amount);
        int desiredRank = Math.min(10, 1 + Math.max(0, progress.level() - 1) / 10);
        if (!profile.apexDiscipline().equalsIgnoreCase(discipline)) desiredRank = Math.min(7, desiredRank);
        if (desiredRank > progress.rank()) {
            if (desiredRank == 10 && !saints.claim(profile.uuid(), discipline)) {
                progress.rank(9);
                return AwardResult.SAINT_SEAT_FULL;
            }
            progress.rank(desiredRank);
            return AwardResult.RANK_UP;
        }
        return AwardResult.AWARDED;
    }

    public boolean selectApex(PlayerProfile profile, String disciplineName) {
        String discipline = DisciplineRegistry.canonical(disciplineName);
        if (discipline == null) return false;
        if (!profile.apexDiscipline().isBlank() && !profile.apexDiscipline().equalsIgnoreCase(discipline)) return false;
        profile.disciplines().computeIfAbsent(discipline, ignored -> new PlayerProfile.DisciplineProgress());
        profile.apexDiscipline(discipline);
        return true;
    }

    public enum AwardResult { INVALID, AWARDED, RANK_UP, SAINT_SEAT_FULL }
}
