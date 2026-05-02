package com.example.myapplication.viewmodel.api

interface IJobViewModel : IJobPosting, IJobDiscovery, IJobManagement {
    var userCity: String
}
