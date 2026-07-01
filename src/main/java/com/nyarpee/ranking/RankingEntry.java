package com.nyarpee.ranking;

import java.util.UUID;

public class RankingEntry {

    private final UUID subjectId;
    private final String name;
    private final int score;

    public RankingEntry(UUID subjectId, String name, int score) {
        this.subjectId = subjectId;
        this.name = name;
        this.score = score;
    }

    public UUID getSubjectId() {
        return subjectId;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }
}
