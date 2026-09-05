package com.rozgaadi.model.api

interface IJob {
    var id: String
    var type: String
    var title: String
    var description: String
    var city: String
    var address: String
    var providerId: String
    var providerName: String
    var providerPhone: String
    var secondaryPhone: String
    var countOfPeople: Int
    var laborCostPerPerson: Double
    var requirements: String
    var postedAt: Long
    var status: String
    var assignedWorkerId: String?
    var imageUrl: String?
    var foodProvided: Boolean
    var hiringType: String // "Daily" or "Monthly"
}
