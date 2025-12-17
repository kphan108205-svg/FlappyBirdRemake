package io.github.some_example_name;

import com.badlogic.gdx.math.MathUtils;

public class DifficultyManager {
    public enum Phase { P0, P1, P2, P3, P4 }
    public enum Challenge { NONE, WIND, SMALL_GAP, QUICK, DARK }

    private Phase phase = Phase.P0;
    private Challenge challenge = Challenge.NONE;

    private float baselineSpeed = 240f;
    private float baselineGap = 240f;

    private float challengeTimer = 0f;
    private float challengeDuration = 8f;   // Thời gian thử thách diễn ra
    private float cooldownTimer = 0f;       
    private float challengeCooldown = 12f;  // Thời gian hồi sau thử thách
    private int nextChallengeAt = 15;       // Điểm số thử thách bắt đầu xuất hiện

    private float gravityOscAmp = 0f;
    private float challengeSpeedBonus = 0f;
    private float challengeGapPenalty = 0f;
    private float windT = 0f;

    public void updatePhase(int score) {
        Phase np = phaseForScore(score);
        if (np != phase) {
            phase = np; applyBaselineForPhase(phase);
        }
    }

    private Phase phaseForScore(int s) {
        if (s >= 50) return Phase.P4;
        if (s >= 35) return Phase.P3;
        if (s >= 20) return Phase.P2;
        if (s >= 10) return Phase.P1;
        return Phase.P0;
    }

    // Tốc độ và khoảng cách ống cơ bản theo từng phasephase
    private void applyBaselineForPhase(Phase ph) {
        switch(ph) {
            case P0: baselineSpeed = 240f; baselineGap = 240f; break;
            case P1: baselineSpeed = 290f; baselineGap = 210f; break;
            case P2: baselineSpeed = 340f; baselineGap = 190f; break;
            case P3: baselineSpeed = 390f; baselineGap = 170f; break;
            case P4: baselineSpeed = 440f; baselineGap = 150f; break;
        }
    }

    public void maybeStartChallenge(int score) {
        if (challenge != Challenge.NONE) return;
        if (cooldownTimer > 0f) return;
        if (score < nextChallengeAt) return;

        int pick = MathUtils.random(1,4);

        challenge = Challenge.values()[pick];
        challengeTimer = challengeDuration;
        challengeSpeedBonus = 0f; 
        challengeGapPenalty = 0f; 
        gravityOscAmp = 0f;
        windT = 0f;

        switch(challenge) {
            case NONE: 
                    break;
            case WIND: 
                    gravityOscAmp = 600f; 
                    break;
            case SMALL_GAP: 
                    challengeGapPenalty = -70f; 
                    break;
            case QUICK: 
                    challengeSpeedBonus = 100f; 
                    break;
            case DARK: 
                    break;
        }
        nextChallengeAt += 15;
    }

    public void update(float delta) {
        if (challenge == Challenge.NONE) {
            if (cooldownTimer > 0f) cooldownTimer -= delta;
            return;
        }

        challengeTimer -= delta;

        if (challenge == Challenge.WIND) {
            windT += delta;
        }

        if (challengeTimer <= 0f) {
            challenge = Challenge.NONE;
            challengeSpeedBonus = 0f; challengeGapPenalty = 0f; gravityOscAmp = 0f;
            cooldownTimer = challengeCooldown;
        }
    }

    public float getGravityOscAmp() { return gravityOscAmp; }
    public float getEffectiveSpeed() { return Math.min(440f, baselineSpeed + challengeSpeedBonus); }
    public float getEffectiveGap() { return Math.max(150f, baselineGap + challengeGapPenalty); }

    public Challenge getCurrentChallenge() { return challenge; }

    public float getWindT() { return windT; }

    public void reset() {
        phase = Phase.P0;
        applyBaselineForPhase(phase);

        challenge = Challenge.NONE;
        challengeTimer = 0f;
        cooldownTimer = 0f;
        nextChallengeAt = 15;
        challengeSpeedBonus = 0f;
        challengeGapPenalty = 0f;
        gravityOscAmp = 0f;
        windT = 0f;
    }

    // Debug: Ép buộc thử thách kích hoạt
    public void debugForceChallenge(Challenge c) {
        challenge = c;
        challengeTimer = challengeDuration;
        cooldownTimer = 0f;
        challengeSpeedBonus = 0f;
        challengeGapPenalty = 0f;
        gravityOscAmp = 0f;
        windT = 0f;

        switch (c) {
            case NONE:
                    challengeTimer = 0f;
                    challenge = Challenge.NONE;
                    break;
            case WIND:
                    gravityOscAmp = 600f;
                    break;
            case SMALL_GAP:
                    challengeGapPenalty = -70f;
                    break;
            case QUICK:
                    challengeSpeedBonus = 100f;
                    break;
            case DARK:
                    break;
        }
    }
}