package com.rozgaadi.viewmodel.api

interface IJobViewModel : IJobPosting, IJobDiscovery, IJobManagement {
    var userCity: String
    override var searchLatitude: Double?
    override var searchLongitude: Double?
    var seenNearbyJobsCount: Int
    var seenApprovalsCount: Int
    var seenHiringInterestsCount: Int
    fun markEarnHubAsViewed(userId: String)
    fun markHireHubAsViewed(userId: String)
    fun loadUserSeenStats(userId: String)
}
