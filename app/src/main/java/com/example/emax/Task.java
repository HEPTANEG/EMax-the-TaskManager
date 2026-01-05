package com.example.emax;


class Task {
    public String taskName;
    public long timestamp;
    public int urgencyDegree;
    public int importanceDegree;
    public int priority;


    public Task(String taskName, long timestamp, int urgencyDegree, int importanceDegree) {
        this.taskName = taskName;
        this.timestamp = timestamp;
        this.urgencyDegree = urgencyDegree;
        this.importanceDegree = importanceDegree;
        this.priority = getPriority(urgencyDegree, importanceDegree);

    }

    private static int getPriority(int urgencyDegree, int importanceDegree) {
        int priority;
        switch (urgencyDegree) {
            case 0:
                switch (importanceDegree) {
                    case 0: priority = 1; break;
                    case 1: priority = 2; break;
                    case 2: priority = 3; break;
                    default: priority = 2; break;
                }
                break;
            case 1:
                switch (importanceDegree) {
                    case 0: priority = 4; break;
                    case 1: priority = 6; break;
                    case 2: priority = 7; break;
                    default: priority = 6; break;
                }
                break;
            case 2:
                switch (importanceDegree) {
                    case 0: priority = 5; break;
                    case 1: priority = 8; break;
                    case 2: priority = 9; break;
                    default: priority = 8; break;
                }
                break;
            default: priority = 6;

        }
        return priority;
    }
}