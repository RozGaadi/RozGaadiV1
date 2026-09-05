package com.rozgaadi.viewmodel.api

import com.rozgaadi.model.impl.Job

interface IJobPosting {
    var jobTitle: String
    var jobDescription: String
    var jobAddress: String
    var jobRequirements: String
    var providerPhone: String
    var countryCode: String
    var secondaryPhone: String
    var secondaryCountryCode: String
    var jobType: String
    var countOfPeople: String
    var laborCostPerPerson: String
    var foodProvided: Boolean
    var hiringType: String
    var selectedImageUri: android.net.Uri?
    var isPosting: Boolean
    var isDetectingAddress: Boolean
    var editingJobId: String?
    var validationErrors: Set<String>

    fun postJob(providerId: String, providerName: String, onComplete: (Boolean) -> Unit)
    fun uploadJobImage(uri: android.net.Uri, onComplete: (String?) -> Unit)
    fun initializeProviderDetails(phone: String)
    fun onFieldChanged(field: String)
    fun prepareEdit(job: Job)
    fun clearForm()
}
