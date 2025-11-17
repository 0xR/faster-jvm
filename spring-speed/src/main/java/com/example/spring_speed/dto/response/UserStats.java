package com.example.spring_speed.dto.response;

public class UserStats {
    private long totalUsers;
    private int recentUsersCount;

    public UserStats() {
    }

    public UserStats(long totalUsers, int recentUsersCount) {
        this.totalUsers = totalUsers;
        this.recentUsersCount = recentUsersCount;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getRecentUsersCount() {
        return recentUsersCount;
    }

    public void setRecentUsersCount(int recentUsersCount) {
        this.recentUsersCount = recentUsersCount;
    }
}
