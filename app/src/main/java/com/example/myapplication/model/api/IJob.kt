package com.example.myapplication.model.api

interface IJob {
    var id: String
    var type: String
    var title: String
    var description: String
    var city: String
    var providerId: String
    var providerName: String
    var countOfPeople: Int
    var laborCostPerPerson: Double
}
