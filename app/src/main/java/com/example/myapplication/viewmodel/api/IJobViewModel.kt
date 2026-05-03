package com.example.myapplication.viewmodel.api

interface IJobViewModel : IJobPosting, IJobDiscovery, IJobManagement {
    var userCity: String
    var seenNearbyJobsCount: Int
    var seenApprovalsCount: Int
    var seenHiringInterestsCount: Int
    fun markEarnHubAsViewed(userId: String)
    fun markHireHubAsViewed(userId: String)
    fun loadUserSeenStats(userId: String)
}
