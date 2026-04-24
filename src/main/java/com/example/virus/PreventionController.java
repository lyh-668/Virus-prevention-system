package com.example.virus;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api")
public class PreventionController {

    private final List<CheckResult> history = new CopyOnWriteArrayList<>();

    private enum RiskLevel {
        LOW("低风险", 0),
        MEDIUM("中风险", 30),
        HIGH("高风险", 60),
        CRITICAL("极高风险", 90);

        private final String displayName;
        private final int threshold;

        RiskLevel(String displayName, int threshold) {
            this.displayName = displayName;
            this.threshold = threshold;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getThreshold() {
            return threshold;
        }
    }

    private static class SymptomInfo {
        final String name;
        final int days;
        final int baseScore;
        final int scorePerDay;
        final int maxScore;
        final boolean isRedFlag;

        SymptomInfo(String name, int days, int baseScore, int scorePerDay, int maxScore, boolean isRedFlag) {
            this.name = name;
            this.days = days;
            this.baseScore = baseScore;
            this.scorePerDay = scorePerDay;
            this.maxScore = maxScore;
            this.isRedFlag = isRedFlag;
        }

        boolean hasSymptom() {
            return days > 0;
        }

        int calculateScore() {
            if (days <= 0) return 0;
            int score = baseScore + (days - 1) * scorePerDay;
            return Math.min(score, maxScore);
        }

        int getLevelUpgradeCount() {
            int upgrades = 0;
            if (days >= 3) upgrades++;
            if (days >= 7) upgrades++;
            return upgrades;
        }
    }

    private int calculateAgeGroupScore(String ageGroup) {
        if (ageGroup == null) return 0;
        switch (ageGroup) {
            case "0-17":
                return 5;
            case "18-44":
                return 0;
            case "45-64":
                return 10;
            case "65+":
                return 25;
            default:
                return 0;
        }
    }

    private String getSymptomDescription(String name, int days) {
        if (days <= 0) return null;
        return name + "（" + days + "天）";
    }

    private RiskLevel upgradeRiskLevel(RiskLevel current, int levels) {
        RiskLevel[] allLevels = RiskLevel.values();
        int currentIndex = current.ordinal();
        int newIndex = Math.min(currentIndex + levels, allLevels.length - 1);
        return allLevels[newIndex];
    }

    private RiskLevel getRiskLevelByScore(int score) {
        if (score >= RiskLevel.CRITICAL.getThreshold()) return RiskLevel.CRITICAL;
        if (score >= RiskLevel.HIGH.getThreshold()) return RiskLevel.HIGH;
        if (score >= RiskLevel.MEDIUM.getThreshold()) return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }

    @PostMapping("/check")
    public CheckResult check(@RequestBody CheckRequest request) {
        List<SymptomInfo> symptoms = List.of(
            new SymptomInfo("发热", request.getFeverDays(), 30, 5, 70, false),
            new SymptomInfo("咳嗽", request.getCoughDays(), 20, 3, 45, false),
            new SymptomInfo("乏力", request.getFatigueDays(), 10, 2, 25, false),
            new SymptomInfo("咽痛", request.getSoreThroatDays(), 8, 2, 20, false),
            new SymptomInfo("流涕", request.getRunnyNoseDays(), 5, 1, 15, false),
            new SymptomInfo("呼吸困难", request.getDyspneaDays(), 50, 15, 120, true)
        );

        int baseScore = 0;
        RiskLevel baseRiskLevel = RiskLevel.LOW;
        int totalUpgrades = 0;
        boolean hasRedFlag = false;
        boolean needsUrgentCare = false;
        List<String> symptomDetails = new ArrayList<>();
        List<String> durationWarnings = new ArrayList<>();

        for (SymptomInfo symptom : symptoms) {
            if (symptom.hasSymptom()) {
                baseScore += symptom.calculateScore();
                symptomDetails.add(getSymptomDescription(symptom.name, symptom.days));

                int upgrades = symptom.getLevelUpgradeCount();
                if (upgrades > 0) {
                    totalUpgrades += upgrades;
                    if (symptom.days >= 3) {
                        durationWarnings.add(symptom.name + "持续" + symptom.days + "天");
                    }
                    if (symptom.days >= 7) {
                        needsUrgentCare = true;
                    }
                }

                if (symptom.isRedFlag) {
                    hasRedFlag = true;
                    if (symptom.days >= 1 && baseRiskLevel.ordinal() < RiskLevel.MEDIUM.ordinal()) {
                        baseRiskLevel = RiskLevel.MEDIUM;
                    }
                    if (symptom.days >= 3 && baseRiskLevel.ordinal() < RiskLevel.HIGH.ordinal()) {
                        baseRiskLevel = RiskLevel.HIGH;
                    }
                    if (symptom.days >= 4) {
                        needsUrgentCare = true;
                    }
                }
            }
        }

        if (request.isHasChronicDisease()) {
            baseScore += 20;
            symptomDetails.add("有基础病");
        }

        int ageScore = calculateAgeGroupScore(request.getAgeGroup());
        if (ageScore > 0) {
            baseScore += ageScore;
        }

        if (request.isCloseContact()) {
            baseScore += 35;
            symptomDetails.add("近7天有密切接触史");
        }

        RiskLevel scoreBasedLevel = getRiskLevelByScore(baseScore);
        RiskLevel initialLevel = scoreBasedLevel.ordinal() > baseRiskLevel.ordinal() ? scoreBasedLevel : baseRiskLevel;
        RiskLevel finalLevel = upgradeRiskLevel(initialLevel, totalUpgrades);

        List<String> suggestions = new ArrayList<>();
        
        if (!symptomDetails.isEmpty()) {
            suggestions.add("症状明细：" + String.join("、", symptomDetails));
        }

        if (hasRedFlag) {
            suggestions.add("【红旗规则】存在呼吸困难症状，风险已升级！");
        }

        if (!durationWarnings.isEmpty()) {
            suggestions.add("【持续时间提醒】" + String.join("、", durationWarnings) + "，风险已随天数升级。");
        }

        if (needsUrgentCare) {
            suggestions.add("【紧急提醒】症状持续时间较长或存在呼吸困难，请立即就医！");
        }

        if (finalLevel == RiskLevel.CRITICAL) {
            suggestions.add("风险等级：极高风险，请立即进行抗原/核酸检测，并尽快就医。");
            suggestions.add("严格居家隔离，避免与他人接触。");
            suggestions.add("密切监测生命体征，如呼吸困难加重请紧急就医。");
        } else if (finalLevel == RiskLevel.HIGH) {
            suggestions.add("风险等级：高风险，建议尽快进行抗原/核酸检测。");
            suggestions.add("减少外出并单独房间休息。");
            suggestions.add("持续监测体温和症状变化，必要时联系医生。");
        } else if (finalLevel == RiskLevel.MEDIUM) {
            suggestions.add("风险等级：中风险，请佩戴口罩并减少聚集。");
            suggestions.add("保持手卫生和居家通风。");
            suggestions.add("如症状加重或持续多天，请及时就医。");
        } else {
            suggestions.add("风险等级：低风险，请保持良好作息和饮食。");
            suggestions.add("在人群密集场所佩戴口罩。");
            suggestions.add("坚持手卫生和环境清洁。");
        }

        String name = request.getName() == null || request.getName().isBlank() ? "匿名用户" : request.getName().trim();
        CheckResult result = new CheckResult(name, finalLevel.getDisplayName(), baseScore, suggestions, LocalDateTime.now());
        history.add(0, result);
        if (history.size() > 20) {
            history.remove(history.size() - 1);
        }
        return result;
    }

    @GetMapping("/history")
    public List<CheckResult> history() {
        return history;
    }

    @GetMapping("/tips")
    public List<String> tips() {
        return List.of(
                "勤洗手，避免用手触摸眼口鼻。",
                "室内每天通风 2-3 次，每次 20 分钟以上。",
                "出现发热、咳嗽等症状时减少社交并做好防护。",
                "均衡饮食和规律睡眠有助于提升免疫力。",
                "【重要】呼吸困难属于红旗症状，建议立即就医评估。",
                "症状持续3天以上风险升级，持续7天以上强烈建议就医。",
                "老年人和有基础病者属于高风险人群，需特别注意防护。"
        );
    }
}
