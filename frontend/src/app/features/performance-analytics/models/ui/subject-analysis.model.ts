export interface SubjectAnalysis {
    subject: string;
    score: number;
    total: number;
    rank: number;
    totalStudents: number;
    accuracy: number;
    timeSpent: number;
    maxTime: number;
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
    topic: string;
    correct: number;
    total: number;
}
