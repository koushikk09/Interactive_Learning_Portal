export interface SubjectAnalysis {
    subject: string;
    score: number;
    rank: number;
    accuracy: number;
    timeSpent: number;
    performance: {
        correct: number;
        wrong: number;
        unattempted: number;
    };
    difficultyBreakdown: {
        easy: number;
        medium: number;
        hard: number;
    };
    difficultyAccuracy: {
        easy: number;
        medium: number;
        hard: number;
    };
    strongTopics: TopicAnalysis[];
    weakTopics: TopicAnalysis[];
}

export interface TopicAnalysis {
    name: string;
    correct: number;
    total: number;
}
