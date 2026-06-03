package com.rozgaadi.viewmodel.api

import com.rozgaadi.model.impl.Job

interface IJobPosting {
    var jobTitle: String
    var jobDescription: String
    var jobAddress: String
    var jobLatitude: Double?
    var jobLongitude: Double?
    var jobRequirements: String
    var providerPhone: String
    var countryCode: String
    var secondaryPhone: String
    var secondaryCountryCode: String
    var jobType: String
    var countOfPeople: String
    var laborCostPerPerson: String
    var isPosting: Boolean
    var isDetectingAddress: Boolean
    var addressSuggestions: List<String>
    var editingJobId: String?
    var validationErrors: Set<String>

    fun validatePosting(): Boolean
    fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit)
    fun fetchAddressSuggestions(query: String, geocoder: android.location.Geocoder)
    fun resolveAddress(address: String, geocoder: android.location.Geocoder, onResolved: () -> Unit = {})
    fun initializeProviderDetails(phone: String)
    fun onFieldChanged(field: String)
    fun prepareEdit(job: Job)
    fun clearForm()
}
